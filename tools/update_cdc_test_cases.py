#!/usr/bin/env python3
"""Refresh frozen LoneStar fixtures from CDC's published CDSi workbooks."""

import argparse
from contextlib import contextmanager
from datetime import datetime, timedelta, timezone
from decimal import Decimal, InvalidOperation
import hashlib
from html.parser import HTMLParser
import io
import json
import os
from pathlib import Path
import posixpath
import re
import tempfile
import time
from urllib.error import HTTPError, URLError
from urllib.parse import urljoin, urlparse
from urllib.request import Request, HTTPRedirectHandler, build_opener
import xml.etree.ElementTree as ET
import zipfile

PAGE_URL = "https://www.cdc.gov/iis/cdsi/"
ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "lonestar-test-support/src/test/resources/fits/cdc/cases.json"
MAX_DOWNLOAD = 32 * 1024 * 1024
MAX_WORKBOOK_XML = 256 * 1024 * 1024


def validate_url(url):
    """Allow only HTTPS requests to the CDC's public hosts and default port."""
    parsed = urlparse(url)
    host = parsed.hostname or ""
    if (parsed.scheme != "https" or parsed.username or parsed.password
            or parsed.port not in (None, 443)
            or not (host == "cdc.gov" or host.endswith(".cdc.gov"))):
        raise ValueError("CDC downloads require an HTTPS CDC host")


class CdcRedirectHandler(HTTPRedirectHandler):
    """CdcRedirectHandler: validate redirects before opening a new connection."""

    def redirect_request(self, request, fp, code, message, headers, new_url):
        """Reject redirects outside the approved CDC download boundary."""
        validate_url(new_url)
        return super().redirect_request(request, fp, code, message, headers, new_url)


urlopen = build_opener(CdcRedirectHandler()).open
NS = {"m": "http://schemas.openxmlformats.org/spreadsheetml/2006/main"}
RELATION_ID = "{http://schemas.openxmlformats.org/officeDocument/2006/relationships}id"
# The same group CVX values used by the existing frozen NIST fixture collection.
GROUPS = {
    "DTAP": ("DTAP", "107"), "FLU": ("FLU", "88"),
    "HEPA": ("HepA", "85"), "HEPB": ("HepB", "45"),
    "HIB": ("HIB", "17"), "HPV": ("HPV", "137"),
    "MCV": ("MCV", "108"), "MENINGOCOCCAL": ("MCV", "108"),
    "MENB": ("MEN B", "164"), "MENINGOCOCCALB": ("MEN B", "164"),
    "MMR": ("MMR", "3"), "PCV": ("PCV", "152"),
    "PNEUMOCOCCAL": ("PCV", "152"), "POL": ("POL", "89"),
    "IPOL": ("POL", "89"), "ROTA": ("ROTA", "122"),
    "VAR": ("VAR", "21"), "ZOSTER": ("ZOSTER", "188"),
    "COVID19": ("COVID-19", "213"), "RSV": ("RSV", "304"),
}
STATUSES = {"NOT_COMPLETE", "COMPLETE", "AGED_OUT", "CONTRAINDICATED", "IMMUNE", "NOT_RECOMMENDED"}


class Links(HTMLParser):
    """Links: links behavior."""
    def __init__(self):
        """Initializes this object."""
        super().__init__()
        self.links = []
        self.href = None
        self.parts = []

    def handle_starttag(self, tag, attrs):
        """Performs the handle starttag operation."""
        if tag == "a":
            self.href = dict(attrs).get("href")
            self.parts = []

    def handle_data(self, text):
        """Performs the handle data operation."""
        if self.href:
            self.parts.append(text)

    def handle_endtag(self, tag):
        """Performs the handle endtag operation."""
        if tag == "a" and self.href:
            self.links.append((self.href, " ".join(self.parts)))
            self.href = None


def workbook_kind(value):
    """Performs the workbook kind operation."""
    normalized = re.sub(r"[^a-z]", "", value.lower())
    if "healthychildhoodandadult" in normalized:
        return "healthy"
    if "underlyingconditions" in normalized:
        return "conditions"
    return None


def version(value):
    """Performs the version operation."""
    match = re.search(r"(?:version\s*|[-_]v)(\d+(?:\.\d+)+)", value, re.I)
    if not match:
        raise ValueError(f"No workbook version found in {value!r}")
    return match.group(1)


def version_key(value):
    """Performs the version key operation."""
    return tuple(int(part) for part in value.split("."))


def discover(html, page_url=PAGE_URL):
    """Performs the discover operation."""
    parser = Links()
    parser.feed(html)
    found = {}
    for href, label in parser.links:
        url = urljoin(page_url, href)
        if not urlparse(url).path.lower().endswith(".xlsx"):
            continue
        kind = workbook_kind(label + " " + url)
        if kind is None:
            continue
        item = {"kind": kind, "version": version(label + " " + url), "url": url}
        if kind in found and found[kind] != item:
            raise ValueError(f"CDC page has ambiguous {kind} workbook links")
        found[kind] = item
    if set(found) != {"healthy", "conditions"}:
        raise ValueError("CDC page must contain both healthy and underlying-conditions XLSX links")
    return [found["healthy"], found["conditions"]]


def download(url):
    """Download a bounded CDC document with retries for transient failures."""
    validate_url(url)
    request = Request(url, headers={"User-Agent": "LoneStar-CDC-Test-Case-Updater/1.0", "Accept": "*/*"})
    for attempt in range(3):
        try:
            with urlopen(request, timeout=45) as response:
                content = response.read(MAX_DOWNLOAD + 1)
                if len(content) > MAX_DOWNLOAD:
                    raise ValueError("CDC download exceeds 32 MiB")
                return content
        except HTTPError as error:
            if error.code not in {429, 500, 502, 503, 504} or attempt == 2:
                raise RuntimeError(f"CDC download failed with HTTP {error.code}: {url}") from error
        except (URLError, TimeoutError) as error:
            if attempt == 2:
                raise RuntimeError(f"CDC download failed: {url}: {error}") from error
        time.sleep(2 ** attempt)


def xml_text(element):
    """Performs the xml text operation."""
    if element is None:
        return ""
    return "".join(part.text or "" for part in element.findall(".//m:t", NS))


def parse_xml(content):
    """Reject entity declarations before parsing public workbook XML."""
    declarations = content.replace(b"\x00", b"")
    if b"<!DOCTYPE" in declarations or b"<!ENTITY" in declarations:
        raise ValueError("Workbook XML must not declare DTDs or entities")
    return ET.fromstring(content)


def workbook_rows(content):
    """Read workbook rows only within bounded ZIP and XML resources."""
    if len(content) > MAX_DOWNLOAD:
        raise ValueError("Workbook exceeds 32 MiB")
    with zipfile.ZipFile(io.BytesIO(content)) as archive:
        entries = archive.infolist()
        if len(entries) > 10_000 or sum(item.file_size for item in entries) > MAX_WORKBOOK_XML:
            raise ValueError("Workbook decompression exceeds its resource budget")
        strings = []
        if "xl/sharedStrings.xml" in archive.namelist():
            strings = [xml_text(item) for item in parse_xml(archive.read("xl/sharedStrings.xml"))]
        book = parse_xml(archive.read("xl/workbook.xml"))
        properties = book.find("m:workbookPr", NS)
        date1904 = properties is not None and properties.get("date1904") in {"1", "true"}
        relations = {item.get("Id"): item.get("Target") for item in parse_xml(archive.read("xl/_rels/workbook.xml.rels"))}
        matches = []
        for sheet in book.find("m:sheets", NS):
            if "deleted" in sheet.get("name", "").lower():
                continue
            target = relations[sheet.get(RELATION_ID)]
            target = target.lstrip("/") if target.startswith("/") else posixpath.normpath("xl/" + target)
            rows = []
            for row in parse_xml(archive.read(target)).findall("m:sheetData/m:row", NS):
                cells = {}
                for cell in row.findall("m:c", NS):
                    column = re.sub(r"\d", "", cell.get("r", ""))
                    value = cell.find("m:v", NS)
                    text = value.text or "" if value is not None else ""
                    if cell.get("t") == "s":
                        text = strings[int(text)]
                    elif cell.get("t") == "inlineStr":
                        text = xml_text(cell.find("m:is", NS))
                    if text.strip():
                        cells[column] = text.strip()
                rows.append((int(row.get("r")), cells))
            for offset, (_, header) in enumerate(rows):
                if {"cdc_test_id", "test_case_name", "dob", "assessment_date"}.issubset({label.lower() for label in header.values()}):
                    records = [(number, {header[column].lower(): text for column, text in cells.items() if column in header})
                               for number, cells in rows[offset + 1:] if cells]
                    matches.append((sheet.get("name"), records, date1904))
                    break
        if len(matches) != 1:
            raise ValueError(f"Expected one current CDC test-case worksheet, found {len(matches)}")
        return matches[0]


def date_value(value, date1904, required=False):
    """Performs the date value operation."""
    if not value or value.strip().lower() in {"n/a", "na", "-"}:
        if required:
            raise ValueError("Required date is missing")
        return None
    value = value.strip()
    try:
        serial = Decimal(value)
        if not serial.is_finite() or serial < 0:
            raise ValueError(f"Invalid Excel date {value!r}")
        # Use cached values from CDC's workbook to keep the saved cases repeatable.
        epoch = datetime(1904, 1, 1) if date1904 else datetime(1899, 12, 30)
        if not date1904 and serial < 60:
            epoch = datetime(1899, 12, 31)
        if not date1904 and int(serial) == 60:
            raise ValueError("Excel's fictitious 1900-02-29 cannot be imported")
        return (epoch + timedelta(days=int(serial))).date().isoformat()
    except InvalidOperation:
        pass
    for pattern in ("%m/%d/%Y", "%Y-%m-%d", "%Y-%m-%dT%H:%M:%S"):
        try:
            return datetime.strptime(value, pattern).date().isoformat()
        except ValueError:
            continue
    raise ValueError(f"Unrecognized date {value!r}")


def numbered_fields(row, prefix):
    """Performs the numbered fields operation."""
    return sorted(int(match.group(1)) for key in row if (match := re.fullmatch(prefix + r"_(\d+)", key)))


def normalize(content, source):
    """Performs the normalize operation."""
    sheet, records, date1904 = workbook_rows(content)
    cases = []
    identities = set()
    for number, row in records:
        if not row.get("cdc_test_id"):
            raise ValueError(f"{sheet} row {number} contains data without a CDC test ID")
        try:
            group_label = row["vaccine_group"].strip()
            group_key = re.sub(r"[^A-Z0-9]", "", group_label.upper())
            group, target_cvx = GROUPS.get(group_key, (group_label, None))
            uid = row["cdc_test_id"]
            identity = (group, uid)
            if identity in identities:
                raise ValueError(f"Duplicate CDC identity {group} {uid}")
            identities.add(identity)
            sex = row["gender"].upper()
            if sex not in {"F", "M"}:
                raise ValueError(f"Unsupported patient sex {sex!r}")
            status = re.sub(r"[\s-]+", "_", row["series_status"].upper())
            if status not in STATUSES:
                raise ValueError(f"Unrecognized CDC series status {status!r}")
            observations = []
            observation_indices = set(numbered_fields(row, "observation_code"))
            observation_indices.update(numbered_fields(row, "observation_text"))
            observation_indices.update(numbered_fields(row, "observation_date"))
            for index in sorted(observation_indices):
                observations.append({
                    "code": row.get(f"observation_code_{index}"),
                    "text": row.get(f"observation_text_{index}"),
                    "date": date_value(row.get(f"observation_date_{index}"), date1904),
                })
            if row.get("med_history_code") or row.get("med_history_text"):
                observations.append({"code": row.get("med_history_code"), "text": row.get("med_history_text")})
            vaccinations = []
            indices = set(numbered_fields(row, "date_administered")) | set(numbered_fields(row, "cvx"))
            for index in sorted(indices):
                cvx = row.get(f"cvx_{index}")
                if not cvx or not re.fullmatch(r"\d+(?:\.0+)?", cvx):
                    raise ValueError(f"Missing or invalid CVX for dose {index}")
                vaccinations.append({
                    "id": str(index), "date": date_value(row.get(f"date_administered_{index}"), date1904, True),
                    "cvx": str(int(Decimal(cvx))), "mvx": row.get(f"mvx_{index}"),
                    "expectedEvaluations": [{"status": row.get(f"evaluation_status_{index}"),
                                             "reason": row.get(f"evaluation_reason_{index}"),
                                             "seriesType": row.get(f"series_type_{index}")}],
                })
            expected = {"vaccineCvx": target_cvx, "serieStatus": status,
                        "earliestDate": date_value(row.get("earliest_date"), date1904),
                        "recommendedDate": date_value(row.get("recommended_date"), date1904),
                        "pastDueDate": date_value(row.get("past_due_date"), date1904),
                        "doseNumber": row.get("forecast_#")}
            fixture = {
                "uid": uid, "testPlanId": "cdc-" + source["kind"],
                "testPlanName": "CDC " + ("Healthy Childhood and Adult" if source["kind"] == "healthy" else "Underlying Conditions") + " v" + source["version"],
                "groupName": group, "title": row["test_case_name"], "patientSex": sex,
                "birthDate": date_value(row.get("dob"), date1904, True),
                "evalDate": date_value(row.get("assessment_date"), date1904, True),
                "vaccinations": vaccinations, "observations": observations, "expectedForecasts": [expected],
                "source": {"publisher": "CDC", "version": source["version"], "url": source["url"],
                           "sheet": sheet, "row": number, "vaccineGroup": group_label, "fields": row},
            }
            if target_cvx is None:
                fixture["unsupportedReason"] = "CDC vaccine group has no forecast CVX mapping: " + group_label
            cases.append(fixture)
        except (KeyError, ValueError) as error:
            raise ValueError(f"{source['kind']} {sheet} row {number}: {error}") from error
    if not cases:
        raise ValueError(f"No CDC cases found in {source['kind']} workbook")
    return sorted(cases, key=lambda item: (item["groupName"], item["uid"]))


@contextmanager
def update_lock(output):
    """Performs the update lock operation."""
    key = hashlib.sha256(str(output.resolve()).encode()).hexdigest()[:20]
    lock_path = Path(tempfile.gettempdir()) / ("lonestar-cdc-" + key + ".lock")
    with lock_path.open("a+b") as lock:
        lock.seek(0)
        if os.name == "nt":
            import msvcrt
            lock.write(b"0")
            lock.flush()
            lock.seek(0)
            msvcrt.locking(lock.fileno(), msvcrt.LK_NBLCK, 1)
        else:
            import fcntl
            fcntl.flock(lock.fileno(), fcntl.LOCK_EX | fcntl.LOCK_NB)
        try:
            yield
        finally:
            if os.name == "nt":
                lock.seek(0)
                msvcrt.locking(lock.fileno(), msvcrt.LK_UNLCK, 1)
            else:
                fcntl.flock(lock.fileno(), fcntl.LOCK_UN)


def refresh(sources, fetch, output=OUTPUT):
    # Download and validate both releases before replacing the single saved bundle.
    """Performs the refresh operation."""
    cases = []
    metadata = []
    for source in sources:
        content = fetch(source)
        imported = normalize(content, source)
        cases.extend(imported)
        metadata.append({**source, "sha256": hashlib.sha256(content).hexdigest(), "caseCount": len(imported)})
    bundle = {"schemaVersion": 1, "sourcePage": PAGE_URL, "sources": metadata,
              "caseCount": len(cases), "testCases": cases}
    with update_lock(output):
        if output.exists():
            old = json.loads(output.read_text(encoding="utf-8"))
            previous = {item["kind"]: item for item in old["sources"]}
            for source in metadata:
                if source["kind"] in previous and version_key(source["version"]) < version_key(previous[source["kind"]]["version"]):
                    raise ValueError("Refusing to replace a newer saved CDC release with " + source["version"])
            comparable = {key: value for key, value in old.items() if key != "updatedAt"}
            if comparable == bundle:
                print("CDC test cases are unchanged")
                return False
        bundle["updatedAt"] = datetime.now(timezone.utc).isoformat()
        output.parent.mkdir(parents=True, exist_ok=True)
        temporary = None
        try:
            with tempfile.NamedTemporaryFile(mode="w", encoding="utf-8", newline="\n", dir=output.parent, suffix=".tmp", delete=False) as stream:
                temporary = Path(stream.name)
                json.dump(bundle, stream, indent=2, ensure_ascii=False, allow_nan=False)
                stream.write("\n")
            os.replace(temporary, output)
        finally:
            if temporary is not None and temporary.exists():
                temporary.unlink()
    print(f"Updated {len(cases)} CDC cases in {output}")
    for source in metadata:
        print(f"  {source['kind']} v{source['version']}: {source['caseCount']} cases")
    return True


def local_sources(directory):
    """Performs the local sources operation."""
    found = {}
    for file in directory.glob("*.xlsx"):
        if file.name.startswith("~$"):
            continue
        kind = workbook_kind(file.name)
        if kind is None:
            continue
        filename = re.sub(r" \(\d+\)(?=\.xlsx$)", "", file.name)
        item = {"kind": kind, "version": version(filename), "url": "https://www.cdc.gov/iis/downloads/" + filename, "file": file}
        if kind not in found or version_key(item["version"]) > version_key(found[kind]["version"]):
            found[kind] = item
    if set(found) != {"healthy", "conditions"}:
        raise ValueError("Local directory must contain both CDC workbooks with versioned filenames")
    return [found["healthy"], found["conditions"]]


def main():
    """Runs the command-line entry point."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--local-workbooks", type=Path, help="Import downloaded CDC workbooks without network access")
    parser.add_argument("--output", type=Path, default=OUTPUT)
    args = parser.parse_args()
    if args.local_workbooks:
        sources = local_sources(args.local_workbooks)
        files = {item["kind"]: item.pop("file") for item in sources}
        fetch = lambda source: files[source["kind"]].read_bytes()
    else:
        sources = discover(download(PAGE_URL).decode("utf-8-sig"))
        fetch = lambda source: download(source["url"])
    refresh(sources, fetch, args.output)


if __name__ == "__main__":
    try:
        main()
    except (ValueError, RuntimeError, OSError, zipfile.BadZipFile, ET.ParseError) as error:
        raise SystemExit("CDC refresh failed; saved cases were preserved. " + str(error)) from error
