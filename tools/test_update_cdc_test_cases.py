import io
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from urllib.error import HTTPError
import xml.etree.ElementTree as ET
import zipfile

import update_cdc_test_cases as updater


MAIN = updater.NS['m']
REL = 'http://schemas.openxmlformats.org/package/2006/relationships'


def xlsx(records, date1904=False):
    """Performs the xlsx operation."""
    headers = list(dict.fromkeys(key for record in records for key in record))
    sheet = ET.Element(f'{{{MAIN}}}worksheet')
    data = ET.SubElement(sheet, f'{{{MAIN}}}sheetData')
    for row_number, record in enumerate([dict(zip(headers, headers))] + records, 1):
        row = ET.SubElement(data, f'{{{MAIN}}}row', r=str(row_number))
        for column_number, header in enumerate(headers, 1):
            column = ''
            remaining = column_number
            while remaining:
                remaining, digit = divmod(remaining - 1, 26)
                column = chr(65 + digit) + column
            if header not in record:
                continue
            cell = ET.SubElement(row, f'{{{MAIN}}}c', r=f'{column}{row_number}', t='inlineStr')
            text = ET.SubElement(ET.SubElement(cell, f'{{{MAIN}}}is'), f'{{{MAIN}}}t')
            text.text = str(record[header])
    book = ET.Element(f'{{{MAIN}}}workbook')
    ET.SubElement(book, f'{{{MAIN}}}workbookPr', date1904=str(int(date1904)))
    sheets = ET.SubElement(book, f'{{{MAIN}}}sheets')
    ET.SubElement(sheets, f'{{{MAIN}}}sheet', name='Current Cases', sheetId='1', attrib={updater.RELATION_ID: 'rId1'})
    relations = ET.Element(f'{{{REL}}}Relationships')
    ET.SubElement(relations, f'{{{REL}}}Relationship', Id='rId1', Target='worksheets/sheet1.xml')
    output = io.BytesIO()
    with zipfile.ZipFile(output, 'w') as archive:
        archive.writestr('xl/workbook.xml', ET.tostring(book))
        archive.writestr('xl/_rels/workbook.xml.rels', ET.tostring(relations))
        archive.writestr('xl/worksheets/sheet1.xml', ET.tostring(sheet))
    return output.getvalue()


def case(**changes):
    """Performs the case operation."""
    result = {'CDC_Test_ID': 'test-1', 'Test_Case_Name': 'No history', 'DOB': '2020-01-01',
              'Gender': 'F', 'Assessment_Date': '2020-01-15', 'Series_Status': 'Not Complete',
              'Vaccine_Group': 'HepA', 'Earliest_Date': '2021-01-01', 'Recommended_Date': '2021-01-01'}
    result.update(changes)
    return result


def sources(version='4.47'):
    """Performs the sources operation."""
    return [{'kind': kind, 'version': version, 'url': f'https://www.cdc.gov/{kind}-v{version}.xlsx'}
            for kind in ['healthy', 'conditions']]


class CdcUpdaterTest(unittest.TestCase):
    """CdcUpdaterTest: cdc updater test behavior."""
    def test_discovers_both_current_downloads_without_pinning_versions(self):
        """Checks discovers both current downloads without pinning versions."""
        html = '''<a href="/iis/downloads/cdsi-healthy-childhood-and-adult-test-cases-v4.48.xlsx"><span>CDSi Test Cases – Healthy Childhood and Adult, version 4.48</span></a>
        <a href="/iis/downloads/CDSi-underlying-conditions-test-cases-v4.7.xlsx">CDSi Test Cases – Underlying Conditions, version 4.7</a>
        <a href="/supporting-data-v4.99.xlsx">Supporting Data</a>'''
        found = updater.discover(html)
        self.assertEqual(['healthy', 'conditions'], [item['kind'] for item in found])
        self.assertEqual(['4.48', '4.7'], [item['version'] for item in found])
        self.assertTrue(found[0]['url'].startswith('https://www.cdc.gov/iis/downloads/'))
        with self.assertRaises(ValueError):
            updater.discover('<a href="healthy-v4.48.xlsx">Healthy Childhood and Adult</a>')

    def test_imports_dates_doses_and_underlying_observations(self):
        """Checks imports dates doses and underlying observations."""
        row = case(CVX_1='08', Date_Administered_1='43836', MVX_1='MSD',
                   Evaluation_Status_1='Not Valid', Evaluation_Reason_1='Age: Too Young',
                   Observation_Code_1='042', Observation_Text_1='Smoke cigarettes')
        result = updater.normalize(xlsx([row]), sources()[0])[0]
        self.assertEqual('2020-01-06', result['vaccinations'][0]['date'])
        self.assertEqual('8', result['vaccinations'][0]['cvx'])
        self.assertEqual('Not Valid', result['vaccinations'][0]['expectedEvaluations'][0]['status'])
        self.assertNotIn('doseCondition', result['vaccinations'][0])
        self.assertEqual('042', result['observations'][0]['code'])
        self.assertEqual('85', result['expectedForecasts'][0]['vaccineCvx'])
        self.assertEqual('NOT_COMPLETE', result['expectedForecasts'][0]['serieStatus'])
        self.assertEqual(2, result['source']['row'])

    def test_supports_both_excel_date_systems_and_rejects_missing_or_invalid_dates(self):
        """Checks supports both excel date systems and rejects missing or."""
        self.assertEqual('1904-01-01', updater.date_value('0', True))
        self.assertEqual('1900-01-01', updater.date_value('1', False))
        self.assertEqual('1900-03-01', updater.date_value('61', False))
        for value in ['60', '-1', '#VALUE!', 'not a date']:
            with self.assertRaises(ValueError):
                updater.date_value(value, False, True)
        with self.assertRaises(ValueError):
            updater.date_value('', False, True)

    def test_invalid_or_duplicate_cases_are_rejected(self):
        """Checks invalid or duplicate cases are rejected."""
        for rows in [[case(), case()], [case(CVX_1='107')], [case(Series_Status='unrecognized')]]:
            with self.assertRaises(ValueError):
                updater.normalize(xlsx(rows), sources()[0])

    def test_text_only_observations_are_preserved(self):
        """Checks text only observations are preserved."""
        row = case(Observation_Text_1='Anaphylaxis to previous dose')
        fixture = updater.normalize(xlsx([row]), sources()[1])[0]
        self.assertEqual('Anaphylaxis to previous dose', fixture['observations'][0]['text'])

    def test_updated_bundle_removes_retired_cases_and_replace_failure_preserves_snapshot(self):
        """Checks updated bundle removes retired cases and replace failure."""
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory) / 'cases.json'
            old = xlsx([case(), case(CDC_Test_ID='retired-case')])
            new = xlsx([case()])
            updater.refresh(sources(), lambda source: old, output)
            updater.refresh(sources('4.48'), lambda source: new, output)
            saved = output.read_bytes()
            self.assertEqual(2, json.loads(saved)['caseCount'])
            self.assertNotIn('retired-case', saved.decode())
            with patch.object(updater.os, 'replace', side_effect=OSError('replace failed')):
                with self.assertRaises(OSError):
                    updater.refresh(sources('4.49'), lambda source: new, output)
            self.assertEqual(saved, output.read_bytes())
            self.assertEqual(['cases.json'], [file.name for file in output.parent.iterdir()])

    def test_unchanged_runs_preserve_bytes_and_failed_refresh_preserves_last_snapshot(self):
        """Checks unchanged runs preserve bytes and failed refresh preserves."""
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory) / 'cases.json'
            content = xlsx([case()])
            self.assertTrue(updater.refresh(sources(), lambda source: content, output))
            previous = output.read_bytes()
            self.assertFalse(updater.refresh(sources(), lambda source: content, output))
            self.assertEqual(previous, output.read_bytes())
            def corrupt_second(source):
                """Performs the corrupt second operation."""
                return content if source['kind'] == 'healthy' else b'not a workbook'
            with self.assertRaises(zipfile.BadZipFile):
                updater.refresh(sources('4.48'), corrupt_second, output)
            self.assertEqual(previous, output.read_bytes())
            with self.assertRaises(ValueError):
                updater.refresh(sources('4.46'), lambda source: content, output)
            self.assertEqual(previous, output.read_bytes())
            bundle = json.loads(previous)
            self.assertEqual(2, bundle['caseCount'])
            self.assertEqual(64, len(bundle['sources'][0]['sha256']))

    @patch.object(updater, 'urlopen')
    def test_http_403_is_reported_without_repeated_downloads(self, urlopen):
        """Checks http 403 is reported without repeated downloads."""
        urlopen.side_effect = HTTPError('https://www.cdc.gov/file.xlsx', 403, 'Forbidden', {}, None)
        with self.assertRaisesRegex(RuntimeError, 'HTTP 403'):
            updater.download('https://www.cdc.gov/file.xlsx')
        self.assertEqual(1, urlopen.call_count)


class ImportSecurityTests(unittest.TestCase):
    """ImportSecurityTests: reject unsafe downloads and oversized workbooks."""

    def test_rejects_non_cdc_and_insecure_urls(self):
        """Reject untrusted hosts, credentials, ports, and redirect targets."""
        for url in ('http://www.cdc.gov/data.xlsx', 'https://attacker.invalid/data',
                    'https://www.cdc.gov.attacker.invalid/data',
                    'https://user:secret@www.cdc.gov/data', 'https://www.cdc.gov:8443/data'):
            with self.subTest(url=url), self.assertRaises(ValueError):
                updater.validate_url(url)
        with self.assertRaises(ValueError):
            updater.CdcRedirectHandler().redirect_request(
                None, None, 302, '', {}, 'http://127.0.0.1/private')

    @patch.object(updater, 'MAX_DOWNLOAD', 8)
    @patch.object(updater, 'urlopen')
    def test_bounds_downloads(self, open_url):
        """Reject a response that exceeds the configured download budget."""
        open_url.return_value = io.BytesIO(b'123456789')
        with self.assertRaises(ValueError):
            updater.download('https://www.cdc.gov/data.xlsx')

    def test_rejects_xml_entities_in_multiple_encodings(self):
        """Reject entity declarations before parsing UTF-8 or UTF-16 XML."""
        xml = '<!DOCTYPE a [<!ENTITY x "payload">]><a>&x;</a>'
        for encoding in ('utf-8', 'utf-16'):
            with self.subTest(encoding=encoding), self.assertRaises(ValueError):
                updater.parse_xml(xml.encode(encoding))

    @patch.object(updater, 'MAX_WORKBOOK_XML', 1)
    def test_bounds_uncompressed_workbooks(self):
        """Reject a workbook before reading an excessive expanded payload."""
        with self.assertRaises(ValueError):
            list(updater.workbook_rows(xlsx([case()])))


if __name__ == '__main__':
    unittest.main()
