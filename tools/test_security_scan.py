"""Check that security inventories and OSV responses cannot silently omit data."""

import io
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import security_scan as scanner


class SecurityScanTests(unittest.TestCase):
    """SecurityScanTests: check inventory completeness and advisory reporting."""

    def test_inventory_handles_color_and_classifier(self):
        """Read colored Maven output and retain classifier package versions."""
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for module in scanner.MODULES:
                target = root / module / "target"
                target.mkdir(parents=True)
                (target / "security-dependencies.txt").write_text(
                    "   example:library:jar:1.2.3:compile\x1b[36m -- module demo\n"
                    "   example:classified:jar:tests:2.0:test\n",
                    encoding="utf-8",
                )
            self.assertEqual([("example:classified", "2.0"),
                              ("example:library", "1.2.3")], scanner.inventory(root))

    def test_missing_inventory_fails(self):
        """Reject missing inventories rather than reporting a clean scan."""
        with tempfile.TemporaryDirectory() as directory:
            with self.assertRaises(FileNotFoundError):
                scanner.inventory(Path(directory))

    @patch.object(scanner, "urlopen")
    def test_advisory_matches_are_reported(self, open_url):
        """Preserve package identity and every returned advisory identifier."""
        open_url.return_value = io.BytesIO(json.dumps(
            {"results": [{"vulns": [{"id": "EXAMPLE-1"}]}]}
        ).encode())
        self.assertEqual([{"package": "example:library", "version": "1.0",
                           "advisory": "EXAMPLE-1"}],
                         scanner.query([("example:library", "1.0")]))

    @patch.object(scanner, "urlopen")
    def test_incomplete_response_fails(self, open_url):
        """Reject missing OSV results rather than silently passing packages."""
        open_url.return_value = io.BytesIO(b'{"results": []}')
        with self.assertRaises(ValueError):
            scanner.query([("example:library", "1.0")])


if __name__ == "__main__":
    unittest.main()
