"""Tests for scripts/central-bundle.py (metadata overlay and verified upload). Run: python3 scripts/tests/test_central_bundle.py"""
import importlib.util, io, subprocess, sys, tempfile, unittest
from contextlib import redirect_stdout
from unittest import mock
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
spec = importlib.util.spec_from_file_location("cb", REPO / "scripts" / "central-bundle.py")
cb = importlib.util.module_from_spec(spec); spec.loader.exec_module(cb)


def tag_pom(tag):
    return subprocess.run(["git", "-C", str(REPO), "show", f"{tag}:pom.xml"], capture_output=True, text=True, encoding="utf-8", check=True).stdout


class ReleasedPomTest(unittest.TestCase):
    def test_publication_coordinates_and_inheritance_for_each_release(self):
        import xml.etree.ElementTree as ET

        for tag in ("v0.1.0", "v0.2.0", "v0.3.0", "v0.3.1", "v0.3.2"):
            with self.subTest(tag=tag), tempfile.TemporaryDirectory() as tmp:
                work = Path(tmp)
                cb.verify_tag(tag)
                cb.export_tag(tag, work)
                cb.apply_overlay_if_needed(tag, work)
                cb.apply_metadata_overlay(tag, work)
                root = ET.parse(work / "pom.xml")
                ns = cb.POM_NS
                self.assertEqual(tag[1:], root.findtext("m:version", namespaces=ns))
                self.assertEqual(tag, root.findtext("m:scm/m:tag", namespaces=ns))
                for path in ("m:url", "m:scm/m:url"):
                    self.assertEqual("https://github.com/brasil4j/brasil4j",
                                     root.findtext(path, namespaces=ns))
                for module in ("brasil4j-core", "brasil4j-kotlin"):
                    child = ET.parse(work / module / "pom.xml")
                    self.assertEqual(module, child.findtext("m:artifactId", namespaces=ns))
                    for key, expected in (("groupId", "io.github.brasil4j"),
                                          ("artifactId", "brasil4j"), ("version", tag[1:])):
                        self.assertEqual(expected, root.findtext(f"m:{key}", namespaces=ns))
                        self.assertEqual(expected, child.findtext(f"m:parent/m:{key}", namespaces=ns))
                    for field in ("url", "scm"):
                        self.assertIsNone(child.find(f"m:{field}", ns))


class MetadataOverlayTest(unittest.TestCase):
    def run_overlay(self, text, tag):
        work = Path(tempfile.mkdtemp()); (work / "pom.xml").write_text(text, encoding="utf-8")
        cb.apply_metadata_overlay(tag, work)
        return (work / "pom.xml").read_text(encoding="utf-8")

    def test_rewrites_url_and_scm_of_v030(self):
        out = self.run_overlay(tag_pom("v0.3.0"), "v0.3.0")
        self.assertIn("<url>https://github.com/brasil4j/brasil4j</url>", out)
        self.assertIn("<connection>scm:git:https://github.com/brasil4j/brasil4j.git</connection>", out)
        self.assertIn("<developerConnection>scm:git:ssh://git@github.com/brasil4j/brasil4j.git</developerConnection>", out)
        self.assertIn("<tag>v0.3.0</tag>", out)
        self.assertNotIn("KrystianYCSilva/brasil4j", out)
        self.assertNotIn("<tag>HEAD</tag>", out)

    def test_keeps_developer_profile_and_everything_else(self):
        original = tag_pom("v0.2.0")
        out = self.run_overlay(original, "v0.2.0")
        self.assertIn("<id>KrystianYCSilva</id>", out)
        self.assertIn("<url>https://github.com/KrystianYCSilva</url>", out)
        changed = [(a, b) for a, b in zip(original.splitlines(), out.splitlines()) if a != b]
        self.assertEqual(len(original.splitlines()), len(out.splitlines()))
        self.assertEqual(len(changed), 4)  # url, connection, developerConnection, scm url; tag already v0.2.0

    def test_refuses_pom_without_scm(self):
        with self.assertRaises(SystemExit):
            self.run_overlay(tag_pom("v0.1.0"), "v0.1.0")

    def test_url_inside_a_comment_never_counts_as_the_project_url(self):
        original = tag_pom("v0.3.0")
        commented = original.replace("    <url>https://github.com/KrystianYCSilva/brasil4j</url>\n",
                                     "    <!--\n    <url>https://old.example.invalid</url>\n    -->\n"
                                     "    <url>https://github.com/KrystianYCSilva/brasil4j</url>\n", 1)
        self.assertNotEqual(original, commented)
        try:
            out = self.run_overlay(commented, "v0.3.0")
        except SystemExit:
            return  # refusing is acceptable; silently keeping the old project url is not
        project_url = cb.ET.fromstring(out).find("m:url", cb.POM_NS).text
        self.assertEqual(project_url, "https://github.com/brasil4j/brasil4j")

    def test_comment_url_with_an_unknown_project_url_is_refused(self):
        pom = tag_pom("v0.3.0").replace("    <url>https://github.com/KrystianYCSilva/brasil4j</url>\n",
                                        "    <!--\n    <url>https://old.example.invalid</url>\n    -->\n"
                                        "    <url>https://mirror.example.invalid/brasil4j</url>\n", 1)
        with self.assertRaises(SystemExit):
            self.run_overlay(pom, "v0.3.0")

    def test_refuses_when_the_project_url_is_unexpected(self):
        pom = tag_pom("v0.3.0").replace("    <url>https://github.com/KrystianYCSilva/brasil4j</url>\n", "", 1)
        with self.assertRaises(SystemExit):
            self.run_overlay(pom, "v0.3.0")

    def test_already_correct_pom_with_a_commented_url_stays_byte_identical(self):
        canonical = self.run_overlay(tag_pom("v0.3.0"), "v0.3.0")
        commented = canonical.replace("    <url>https://github.com/brasil4j/brasil4j</url>\n",
                                      "    <!--\n    <url>https://old.example.invalid</url>\n    -->\n"
                                      "    <url>https://github.com/brasil4j/brasil4j</url>\n", 1)
        self.assertNotEqual(canonical, commented)
        self.assertEqual(self.run_overlay(commented, "v0.3.0"), commented)

    def test_verification_refuses_a_change_outside_url_and_scm(self):
        original = tag_pom("v0.3.0")
        good = self.run_overlay(original, "v0.3.0")
        tampered = good.replace("<artifactId>junit-bom</artifactId>", "<artifactId>junit-bom-x</artifactId>", 1)
        self.assertNotEqual(good, tampered)
        values = {"connection": "scm:git:https://github.com/brasil4j/brasil4j.git",
                  "developerConnection": "scm:git:ssh://git@github.com/brasil4j/brasil4j.git",
                  "url": "https://github.com/brasil4j/brasil4j", "tag": "v0.3.0"}
        cb.verify_metadata("v0.3.0", original, good, values)  # the real overlay result passes
        with self.assertRaises(SystemExit):
            cb.verify_metadata("v0.3.0", original, tampered, values)

    def test_is_idempotent(self):
        once = self.run_overlay(tag_pom("v0.3.0"), "v0.3.0")
        self.assertEqual(once, self.run_overlay(once, "v0.3.0"))


class VerifiedBundleTest(unittest.TestCase):
    def make_bundle(self, digest=None):
        out = Path(tempfile.mkdtemp())
        bundle = out / "brasil4j-0.3.0-central-bundle.zip"
        bundle.write_bytes(b"bundle bytes")
        (out / f"{bundle.name}.sha256").write_text(f"{digest or cb.sha256(bundle)}  {bundle.name}\n", encoding="utf-8")
        return out, bundle

    def test_returns_the_bytes_whose_sha256_matches_record_and_maintainer(self):
        out, bundle = self.make_bundle()
        path, data = cb.verified_bundle(out, "0.3.0", cb.sha256(bundle))
        self.assertEqual((path, data), (bundle, b"bundle bytes"))

    def test_refuses_a_bundle_changed_after_verification(self):
        out, bundle = self.make_bundle(digest="0" * 64)
        with self.assertRaises(SystemExit):
            cb.verified_bundle(out, "0.3.0", cb.sha256(bundle))

    def test_refuses_bundle_and_record_replaced_together_after_the_check(self):
        out, bundle = self.make_bundle()
        checked = cb.sha256(bundle)
        bundle.write_bytes(b"another build")
        (out / f"{bundle.name}.sha256").write_text(f"{cb.sha256(bundle)}  {bundle.name}\n", encoding="utf-8")
        with self.assertRaises(SystemExit):
            cb.verified_bundle(out, "0.3.0", checked)

    def test_refuses_a_missing_bundle(self):
        with self.assertRaises(SystemExit):
            cb.verified_bundle(Path(tempfile.mkdtemp()), "0.3.0", "0" * 64)

    def test_refuses_a_missing_empty_or_malformed_record_with_a_message(self):
        for record in (None, "", "   \n", "not-a-hash  file.zip\n"):
            out, bundle = self.make_bundle()
            sha_file = out / f"{bundle.name}.sha256"
            if record is None:
                sha_file.unlink()
            else:
                sha_file.write_text(record, encoding="utf-8")
            with self.subTest(record=record), self.assertRaises(SystemExit):
                cb.verified_bundle(out, "0.3.0", cb.sha256(bundle))


class UploadEntryPointTest(unittest.TestCase):
    """--upload through main(): no Maven run, and exactly the checked bytes reach the request."""

    def run_main(self, out, expected):
        sent = []

        class Response(io.BytesIO):
            def __enter__(self): return self
            def __exit__(self, *exc): return False

        def fake_urlopen(request, timeout):
            sent.append(request.data)
            return Response(b"deployment-123")

        argv = ["central-bundle.py", "--tag", "v0.3.0", "--out", str(out), "--upload", "--expected-sha256", expected]
        env = {"CENTRAL_TOKEN_USERNAME": "u", "CENTRAL_TOKEN_PASSWORD": "p"}
        with mock.patch.object(sys, "argv", argv), mock.patch.dict("os.environ", env), \
                mock.patch.object(cb.urllib.request, "urlopen", fake_urlopen), \
                mock.patch.object(cb, "run_maven", side_effect=AssertionError("Maven must not run on --upload")), \
                redirect_stdout(io.StringIO()):
            try:
                cb.main()
            except SystemExit:
                pass
        return sent

    def test_sends_the_checked_bytes_without_building(self):
        out, bundle = VerifiedBundleTest().make_bundle()
        sent = self.run_main(out, cb.sha256(bundle))
        self.assertEqual(len(sent), 1)
        self.assertIn(b"\r\n\r\nbundle bytes\r\n--", sent[0])

    def test_sends_nothing_when_the_hash_differs(self):
        out, _ = VerifiedBundleTest().make_bundle()
        self.assertEqual(self.run_main(out, "0" * 64), [])


if __name__ == "__main__":
    unittest.main()
