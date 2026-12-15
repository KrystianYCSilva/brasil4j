"""Build the Maven Central bundle of an already released tag (and optionally upload it).

The bundle is produced from a clean `git archive` of the tag, so published tags are never
touched. Tags released before the `central` profile existed (v0.1.0) get the parent and
module POMs of the first tag that has it, with the version rewritten. Every tag then gets the
metadata overlay: the root POM's url and scm point to the official repository and scm.tag names
the tag; code, developers and build configuration stay as in the tag (ADR-0010).

Required environment: JAVA_HOME pointing to a JDK 21 and MAVEN_GPG_KEY (armored private key).
Optional: MAVEN_GPG_PASSPHRASE. For --upload: CENTRAL_TOKEN_USERNAME and CENTRAL_TOKEN_PASSWORD.
Secret values are never printed.
"""

import argparse
import base64
import hashlib
import io
import os
import re
import shutil
import subprocess
import sys
import tarfile
import tempfile
import uuid
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path
from zipfile import ZipFile

# First tag whose POMs carry the `central` profile; its POMs are the overlay source.
OVERLAY_BASE_TAG = "v0.2.0"
POM_FILES = ("pom.xml", "brasil4j-core/pom.xml", "brasil4j-kotlin/pom.xml")
POM_NS = {"m": "http://maven.apache.org/POM/4.0.0"}
# Official public repository (ADR-0012); the published POM's url and scm always point here.
OFFICIAL_REPO = "brasil4j/brasil4j"
OFFICIAL_REPO_URL = f"https://github.com/{OFFICIAL_REPO}"
FORMER_REPOS = ("KrystianYCSilva/brasil4j",)
UPLOAD_URL = "https://central.sonatype.com/api/v1/publisher/upload"
TAG_PATTERN = re.compile(r"^v(\d+\.\d+\.\d+)$")
REPO_ROOT = Path(__file__).resolve().parent.parent


def fail(message):
    raise SystemExit(f"error: {message}")


def git(*args, binary=False):
    result = subprocess.run(
        ["git", "-C", str(REPO_ROOT), *args], capture_output=True, check=False
    )
    if result.returncode != 0:
        fail(f"git {' '.join(args)}: {result.stderr.decode(errors='replace').strip()}")
    return result.stdout if binary else result.stdout.decode()


def verify_tag(tag):
    if not TAG_PATTERN.match(tag):
        fail(f"tag must look like vX.Y.Z: {tag}")
    git("rev-parse", "--verify", f"refs/tags/{tag}^{{commit}}")
    ancestor = subprocess.run(
        ["git", "-C", str(REPO_ROOT), "merge-base", "--is-ancestor", tag, "origin/main"],
        capture_output=True,
        check=False,
    )
    if ancestor.returncode != 0:
        fail(f"{tag} is not an ancestor of origin/main (fetch first, or the tag is not a release)")


def export_tag(tag, target):
    data = git("archive", "--format=tar", tag, binary=True)
    with tarfile.open(fileobj=io.BytesIO(data)) as archive:
        if hasattr(tarfile, "data_filter"):
            archive.extractall(target, filter="data")
        else:
            archive.extractall(target)


def pom_info(text):
    root = ET.fromstring(text)
    version = root.findtext("m:version", namespaces=POM_NS)
    modules = [m.text for m in root.findall("m:modules/m:module", POM_NS)]
    profiles = [p.text for p in root.findall("m:profiles/m:profile/m:id", POM_NS)]
    return version, modules, profiles


def apply_overlay_if_needed(tag, work):
    """Overlay the central-capable POMs when the tag's root POM has no `central` profile."""
    version = tag[1:]
    tag_version, tag_modules, tag_profiles = pom_info((work / "pom.xml").read_text(encoding="utf-8"))
    if tag_version != version:
        fail(f"root POM version {tag_version} does not match {tag}")
    if "central" in tag_profiles:
        print(f"{tag}: POMs already have the central profile, no overlay")
        return None
    base_version = OVERLAY_BASE_TAG[1:]
    base_pom = git("show", f"{OVERLAY_BASE_TAG}:pom.xml")
    base_version_found, base_modules, base_profiles = pom_info(base_pom)
    if base_version_found != base_version or "central" not in base_profiles:
        fail(f"{OVERLAY_BASE_TAG} is not a valid overlay source")
    if tag_modules != base_modules:
        fail(f"module list of {tag} {tag_modules} differs from {OVERLAY_BASE_TAG} {base_modules}; overlay refused")
    for name in POM_FILES:
        if not (work / name).is_file():
            fail(f"{tag} has no {name}; overlay refused")
        text = git("show", f"{OVERLAY_BASE_TAG}:{name}")
        text = text.replace(f"<version>{base_version}</version>", f"<version>{version}</version>")
        text = text.replace(f"<tag>{OVERLAY_BASE_TAG}</tag>", f"<tag>{tag}</tag>")
        if base_version in text:
            fail(f"{name}: unexpected remaining reference to {base_version} after rewrite")
        (work / name).write_text(text, encoding="utf-8", newline="\n")
    print(f"{tag}: overlaid {', '.join(POM_FILES)} from {OVERLAY_BASE_TAG} with version {version}")
    return OVERLAY_BASE_TAG


def apply_metadata_overlay(tag, work):
    """Point the root POM's project URL and SCM at the official repository; nothing else changes.

    Published POMs are immutable, and the tags still name the former personal repository
    (ADR-0010, ADR-0012). Developer entries, code and build configuration stay as in the tag.
    """
    pom = work / "pom.xml"
    text = pom.read_text(encoding="utf-8")
    if metadata_values(text) == expected_metadata(tag):
        print(f"{tag}: metadata already point to {OFFICIAL_REPO_URL}")
        return
    scm = re.search(r"<scm\b[^>]*>.*?</scm>", text, re.S)
    if scm is None:
        fail(f"{tag}: root POM has no <scm>; metadata overlay refused")
    developers = re.search(r"<developers>.*?</developers>", text, re.S)
    head_end = min(m.start() for m in (scm, developers) if m is not None)
    head, rest = text[:head_end], text[head_end:]
    head, count = re.subn(r"(?<=\n    )<url>[^<]*</url>", f"<url>{OFFICIAL_REPO_URL}</url>", head, count=1)
    if count != 1:
        fail(f"{tag}: project <url> not found before <developers>/<scm>; metadata overlay refused")
    block = scm.group(0)
    replacements = {key[len("scm/"):]: value for key, value in expected_metadata(tag).items() if key.startswith("scm/")}
    for element, value in replacements.items():
        block, count = re.subn(rf"<{element}>[^<]*</{element}>", f"<{element}>{value}</{element}>", block, count=1)
        if count != 1:
            fail(f"{tag}: <scm><{element}> not found; metadata overlay refused")
    rest = rest.replace(scm.group(0), block, 1)
    result = head + rest
    for former in FORMER_REPOS:
        if former in result:
            fail(f"{tag}: reference to {former} remains after the metadata overlay; refused")
    verify_metadata(tag, text, result, replacements)
    pom.write_text(result, encoding="utf-8", newline="\n")
    print(f"{tag}: metadata overlay, url and scm now point to {OFFICIAL_REPO_URL} (code unchanged)")


def expected_metadata(tag):
    return {
        "url": OFFICIAL_REPO_URL,
        "scm/connection": f"scm:git:{OFFICIAL_REPO_URL}.git",
        "scm/developerConnection": f"scm:git:ssh://git@github.com/{OFFICIAL_REPO}.git",
        "scm/url": OFFICIAL_REPO_URL,
        "scm/tag": tag,
    }


def metadata_values(text):
    """Values of the real XML elements (comments ignored); None where missing or not unique."""
    root = ET.fromstring(text)
    values = {}
    for key in ("url", "scm/connection", "scm/developerConnection", "scm/url", "scm/tag"):
        found = root.findall("/".join(f"m:{part}" for part in key.split("/")), POM_NS)
        values[key] = (found[0].text or "").strip() if len(found) == 1 else None
    return values


def verify_metadata(tag, original, result, scm_values):
    """Check the rewrite on the XML tree: the direct children carry the expected values and nothing else changed."""
    before, after = ET.fromstring(original), ET.fromstring(result)
    expected = {"m:url": OFFICIAL_REPO_URL, **{f"m:scm/m:{name}": value for name, value in scm_values.items()}}
    for path, value in expected.items():
        found = after.findall(path, POM_NS)
        if len(found) != 1 or (found[0].text or "").strip() != value:
            fail(f"{tag}: {path.replace('m:', '')} is not {value} after the metadata overlay; refused")
        target = before.findall(path, POM_NS)
        if len(target) != 1:
            fail(f"{tag}: {path.replace('m:', '')} is not unique in the tag's POM; metadata overlay refused")
        target[0].text = value
    if ET.tostring(before) != ET.tostring(after):
        fail(f"{tag}: the metadata overlay changed more than url and scm; refused")


SHA256_PATTERN = re.compile(r"^[0-9a-f]{64}$")


def verified_bundle(out_dir, version, expected):
    """Read the built bundle once and return (path, bytes) only if its SHA-256 matches both the
    .sha256 recorded at build time and the value the maintainer checked (--expected-sha256)."""
    bundle = Path(out_dir) / f"brasil4j-{version}-central-bundle.zip"
    record = Path(f"{bundle}.sha256")
    if not bundle.is_file() or not record.is_file():
        fail(f"{bundle} or its .sha256 not found; build and check the bundle first (without --upload)")
    fields = record.read_text(encoding="utf-8").split()
    recorded = fields[0].lower() if fields else ""
    if not SHA256_PATTERN.match(recorded):
        fail(f"{record.name} has no valid SHA-256; build the bundle again; upload refused")
    expected = (expected or "").strip().lower()
    if not SHA256_PATTERN.match(expected):
        fail("--expected-sha256 must be the 64-character SHA-256 you checked; upload refused")
    data = bundle.read_bytes()
    actual = hashlib.sha256(data).hexdigest()
    if actual != recorded or actual != expected:
        fail(f"{bundle.name}: SHA-256 {actual} differs from the recorded {recorded} or the checked {expected}; upload refused")
    print(f"bundle: {bundle}\nsha256: {actual} (matches {record.name} and --expected-sha256)")
    return bundle, data


def require_environment(upload):
    java_home = os.environ.get("JAVA_HOME")
    if not java_home:
        fail("JAVA_HOME is not set; point it to a JDK 21")
    release = Path(java_home, "release")
    match = None
    if release.is_file():
        match = re.search(r'JAVA_VERSION="(\d+)', release.read_text(encoding="utf-8", errors="replace"))
    if not match or match.group(1) != "21":
        fail("JAVA_HOME must be a JDK 21 (the central profile requires [21,22))")
    if not os.environ.get("MAVEN_GPG_KEY"):
        fail("MAVEN_GPG_KEY is not set (armored OpenPGP private key); never store it in files")
    if upload:
        require_upload_tokens()


def require_upload_tokens():
    for name in ("CENTRAL_TOKEN_USERNAME", "CENTRAL_TOKEN_PASSWORD"):
        if not os.environ.get(name):
            fail(f"{name} is not set (required by --upload)")


def run_maven(work):
    wrapper = str(work / ("mvnw.cmd" if os.name == "nt" else "mvnw"))
    command = [wrapper, "-B", "-ntp", "-Pcentral", "clean", "deploy"]
    print(f"running in {work}: {' '.join(['mvnw', *command[1:]])}")
    result = subprocess.run(command, cwd=work, check=False)
    if result.returncode != 0:
        fail(f"Maven failed with exit code {result.returncode}; workdir kept at {work}")
    bundle = work / "target" / "central-publishing" / "central-bundle.zip"
    if not bundle.is_file():
        fail(f"bundle not produced at {bundle}")
    return bundle


def sha256(path):
    digest = hashlib.sha256()
    with open(path, "rb") as stream:
        for chunk in iter(lambda: stream.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


def publish_local(bundle, out_dir, version):
    out_dir.mkdir(parents=True, exist_ok=True)
    destination = out_dir / f"brasil4j-{version}-central-bundle.zip"
    shutil.copyfile(bundle, destination)
    digest = sha256(destination)
    Path(f"{destination}.sha256").write_text(f"{digest}  {destination.name}\n", encoding="utf-8")
    with ZipFile(destination) as archive:
        entries = archive.namelist()
    print(f"bundle: {destination}\nsha256: {digest}\nentries ({len(entries)}):")
    for entry in sorted(entries):
        print(f"  {entry}")
    return destination


def upload_request(bundle, data, version):
    """Build URL, headers (token redacted for display) and multipart body from the checked bytes."""
    name = f"brasil4j-{version}"
    url = f"{UPLOAD_URL}?publishingType=USER_MANAGED&name={name}"
    user = os.environ.get("CENTRAL_TOKEN_USERNAME", "")
    password = os.environ.get("CENTRAL_TOKEN_PASSWORD", "")
    token = base64.b64encode(f"{user}:{password}".encode()).decode()
    boundary = uuid.uuid4().hex
    head = (
        f"--{boundary}\r\n"
        f'Content-Disposition: form-data; name="bundle"; filename="{bundle.name}"\r\n'
        "Content-Type: application/octet-stream\r\n\r\n"
    ).encode()
    body = head + data + f"\r\n--{boundary}--\r\n".encode()
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": f"multipart/form-data; boundary={boundary}",
    }
    return url, headers, body


def upload(bundle, data, version, dry_run):
    url, headers, body = upload_request(bundle, data, version)
    if dry_run:
        print("dry-run: nothing is sent")
        print(f"POST {url}")
        print("Authorization: Bearer <redacted>")
        print(f"Content-Type: multipart/form-data (part 'bundle' = {bundle.name}, {len(body)} bytes)")
        return
    request = urllib.request.Request(url, data=body, headers=headers, method="POST")
    try:
        with urllib.request.urlopen(request, timeout=300) as response:
            deployment_id = response.read().decode().strip()
    except urllib.error.HTTPError as error:
        fail(f"Central rejected the upload: HTTP {error.code} {error.reason}")
    print(f"deployment id: {deployment_id}")
    print("USER_MANAGED: open the Central Portal Deployments page, validate and press Publish manually.")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--tag", required=True, help="released tag, for example v0.3.0")
    parser.add_argument("--out", default="target/central-bundles", help="output directory (default: %(default)s)")
    parser.add_argument("--upload", action="store_true",
                        help="upload, as USER_MANAGED, the bundle already built and checked in --out (no rebuild)")
    parser.add_argument("--expected-sha256", help="with --upload, the SHA-256 of the bundle you checked (required)")
    parser.add_argument("--dry-run", action="store_true", help="with --upload, print the request without sending it")
    parser.add_argument("--keep-workdir", action="store_true", help="keep the temporary build directory")
    args = parser.parse_args()
    if args.dry_run and not args.upload:
        fail("--dry-run only makes sense together with --upload")

    verify_tag(args.tag)
    version = args.tag[1:]
    if args.upload:
        if not args.dry_run:
            require_upload_tokens()
        bundle, data = verified_bundle(Path(args.out), version, args.expected_sha256)
        upload(bundle, data, version, args.dry_run)
        return
    require_environment(False)
    work = Path(tempfile.mkdtemp(prefix=f"brasil4j-{version}-"))
    try:
        export_tag(args.tag, work)
        apply_overlay_if_needed(args.tag, work)
        apply_metadata_overlay(args.tag, work)
        print(f"{args.tag}: building commit {git('rev-parse', f'{args.tag}^{{commit}}').strip()}")
        publish_local(run_maven(work), Path(args.out), version)
    finally:
        if not args.keep_workdir and sys.exc_info()[0] is None:
            shutil.rmtree(work, ignore_errors=True)


if __name__ == "__main__":
    main()
