"""Build the Maven Central bundle of an already released tag (and optionally upload it).

The bundle is produced from a clean `git archive` of the tag, so published tags are never
touched. Tags released before the `central` profile existed (v0.1.0) get the parent and
module POMs of the first tag that has it, with the version rewritten.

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


def upload_request(bundle, version):
    """Build URL, headers (token redacted for display) and multipart body without sending."""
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
    body = head + bundle.read_bytes() + f"\r\n--{boundary}--\r\n".encode()
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": f"multipart/form-data; boundary={boundary}",
    }
    return url, headers, body


def upload(bundle, version, dry_run):
    url, headers, body = upload_request(bundle, version)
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
    parser.add_argument("--upload", action="store_true", help="upload the bundle as USER_MANAGED after building")
    parser.add_argument("--dry-run", action="store_true", help="with --upload, print the request without sending it")
    parser.add_argument("--keep-workdir", action="store_true", help="keep the temporary build directory")
    args = parser.parse_args()
    if args.dry_run and not args.upload:
        fail("--dry-run only makes sense together with --upload")

    verify_tag(args.tag)
    require_environment(args.upload and not args.dry_run)
    version = args.tag[1:]
    work = Path(tempfile.mkdtemp(prefix=f"brasil4j-{version}-"))
    try:
        export_tag(args.tag, work)
        apply_overlay_if_needed(args.tag, work)
        bundle = publish_local(run_maven(work), Path(args.out), version)
        if args.upload:
            upload(bundle, version, args.dry_run)
    finally:
        if not args.keep_workdir and sys.exc_info()[0] is None:
            shutil.rmtree(work, ignore_errors=True)


if __name__ == "__main__":
    main()
