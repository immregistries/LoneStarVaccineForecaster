"""Check resolved Maven versions against OSV without vulnerability suppressions."""

import argparse
import json
from pathlib import Path
import re
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[1]
MODULES = ("lonestar-core", "lonestar-test-support", "lonestar-web")
DEPENDENCY = re.compile(
    r"^\s+([^\s:]+):([^\s:]+):jar:(?:[^\s:]+:)?([^\s:]+):"
    r"(compile|runtime|test|provided)(?:\s|$)"
)
ANSI = re.compile(r"\x1b\[[0-9;]*m")


def inventory(root):
    """Read every module's resolved inventory and reject incomplete scans."""
    packages = set()
    for module in MODULES:
        path = root / module / "target/security-dependencies.txt"
        found = 0
        for line in path.read_text(encoding="utf-8").splitlines():
            match = DEPENDENCY.match(ANSI.sub("", line))
            if match:
                group, artifact, version, _ = match.groups()
                found += 1
                if not (group == "org.immregistries" and artifact.startswith("lonestar-")):
                    packages.add((f"{group}:{artifact}", version))
        if not found:
            raise ValueError(f"No resolved dependencies in {path}")
    return sorted(packages)


def query(packages):
    """Query public package coordinates and fail if the response is incomplete."""
    payload = {"queries": [
        {"package": {"ecosystem": "Maven", "name": name}, "version": version}
        for name, version in packages
    ]}
    request = Request(
        "https://api.osv.dev/v1/querybatch",
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urlopen(request, timeout=60) as response:
        results = json.load(response)["results"]
    if len(results) != len(packages):
        raise ValueError("OSV returned an incomplete dependency scan")
    return [
        {"package": name, "version": version, "advisory": vulnerability["id"]}
        for (name, version), result in zip(packages, results)
        for vulnerability in result.get("vulns", [])
    ]


def main():
    """Write scan evidence and return failure for any advisory match."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=ROOT)
    args = parser.parse_args()
    packages = inventory(args.root)
    findings = query(packages)
    report = args.root / "target/security/osv-report.json"
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps({"packages": packages, "findings": findings},
                                indent=2) + "\n", encoding="utf-8")
    print(f"OSV: {len(packages)} packages; {len(findings)} advisory matches")
    for item in findings:
        print(f"{item['package']}@{item['version']}: {item['advisory']}")
    return bool(findings)


if __name__ == "__main__":
    raise SystemExit(main())
