import io
import json
import unittest
from contextlib import redirect_stdout
from urllib.parse import parse_qs, urlsplit
from unittest.mock import Mock

from deploy.nacos_import import CONFIG_ROOT, import_configs, read_configs


class NacosImportTest(unittest.TestCase):
    def test_both_profiles_match_checked_in_files(self):
        for profile in ("dev", "test"):
            expected = {path.name for path in CONFIG_ROOT.rglob(f"*-{profile}.*")}
            self.assertEqual(expected | {"blade.yaml"}, set(read_configs(profile, CONFIG_ROOT)))

    def test_import_reads_back_each_published_value_and_fails_on_mismatch(self):
        stored = {}
        def open_request(req, timeout):
            self.assertGreater(timeout, 0)
            url = urlsplit(req.full_url)
            if url.path.endswith("/namespaces"):
                return io.BytesIO(json.dumps({"data": [{"namespace": "vts-test"}]}).encode())
            if req.data is not None:
                form = parse_qs(req.data.decode())
                self.assertEqual(["vts-test"], form["tenant"])
                stored[form["dataId"][0]] = form["content"][0]
                return io.BytesIO(b"true")
            key = parse_qs(url.query)["dataId"][0]
            return io.BytesIO(stored[key].encode() if correct else b"stale")

        opener = Mock()
        opener.open.side_effect = open_request
        with redirect_stdout(io.StringIO()):
            correct = True
            import_configs("test", "http://example.invalid", opener=opener)
            self.assertEqual(set(read_configs("test", CONFIG_ROOT)), set(stored))
            correct = False
            with self.assertRaisesRegex(RuntimeError, "Readback mismatch"):
                import_configs("test", "http://example.invalid", opener=opener)
