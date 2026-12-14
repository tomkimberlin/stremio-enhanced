"""Check this source preview locally. No device, connection, account or APK is needed."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
from tempfile import TemporaryDirectory

ROOT = Path(__file__).resolve().parent
VERSION = "1.14.1"
ABI = "arm64-v8a"
BASE = "5c88fd9931e5f2430599c0f915931a18517f509778a3aa0016cc20ea5ee19e28"
SIZE = 78_091_022
DOCUMENTS = (
    ".gitattributes", ".gitignore", "README.md", "SECURITY.md", "review.py",
    "docs/brand/icon.svg",
    "docs/brand/wordmark.svg",
    "docs/screenshots/v0.3.0-rc.1/add-format.png",
    "docs/screenshots/v0.3.0-rc.1/audio-order.png",
    "docs/screenshots/v0.3.0-rc.1/audio-priority.png",
    "docs/screenshots/v0.3.0-rc.1/autoplay.png",
    "docs/screenshots/v0.3.0-rc.1/avoid-commentary.png",
    "docs/screenshots/v0.3.0-rc.1/choose-format.png",
    "docs/screenshots/v0.3.0-rc.1/edit-format.png",
    "docs/screenshots/v0.3.0-rc.1/essentials-mobile.png",
    "docs/screenshots/v0.3.0-rc.1/essentials.png",
    "docs/screenshots/v0.3.0-rc.1/home-theater-mobile.png",
    "docs/screenshots/v0.3.0-rc.1/home-theater.png",
    "docs/screenshots/v0.3.0-rc.1/reset.png",
    "docs/screenshots/v0.3.0-rc.1/subtitle-order.png",
    "docs/guide.md", "docs/provenance.md", "docs/ranking.svg", "docs/release-notes.md",
)
SOURCES = (
    "src/tv/enhancements/Autoplay.java",
    "src/tv/enhancements/PgsPreference.java",
    "src/tv/enhancements/SubtitleFormat.java",
    "src/AudioPreference.java",
    "tests/AudioPreferenceTest.java",
    "src/FormatOrder.java",
    "tests/Fixture.java",
    "tests/PlaybackTest.java",
    "tests/FormatOrderTest.java",
    "tests/PreferenceExample.java",
)


def require(ok, message):
    if not ok:
        raise ValueError(message)


def fingerprint(path, limit):
    require(not path.is_symlink() and path.is_file(), "Expected an ordinary local file.")
    require(0 < path.stat().st_size <= limit, "Unexpected file size.")
    h = hashlib.sha256()
    with path.open("rb") as source:
        for block in iter(lambda: source.read(131072), b""):
            h.update(block)
    return h.hexdigest()


def check_sources():
    stamp = ROOT / "SHA256SUMS"
    require(stamp.is_file() and not stamp.is_symlink() and stamp.stat().st_size < 8192,
            "SHA256SUMS is missing or invalid. Use a fresh source preview.")
    found = set()
    for line in stamp.read_text("ascii").splitlines():
        row = re.fullmatch(r"([a-f0-9]{64})  ([A-Za-z0-9_./-]+)", line)
        require(row is not None, "Invalid checksum row.")
        expected, name = row.groups()
        path = ROOT / name
        require(not name.startswith("/") and all(x not in ("", ".", "..") for x in name.split("/"))
                and name not in found and path.resolve() == path and ROOT in path.parents,
                "Unexpected path or duplicate checksum.")
        require(fingerprint(path, 300000) == expected, "Source mismatch in " + name)
        found.add(name)
    require(set(SOURCES + DOCUMENTS) == found, "Unexpected or incomplete source inventory.")
    return len(found)


def check_release_docs():
    """Check cross-file release references even after SHA256SUMS is regenerated."""
    notes = (ROOT / "docs/release-notes.md").read_text("utf-8")
    match = re.match(r"^# (\d+\.\d+\.\d+(?:-rc\.\d+)?) ", notes)
    require(match, "Expected the Enhanced version in the release notes heading.")
    version = match.group(1)
    tag = "v" + version
    releases = "https://github.com/tomkimberlin/stremio-enhanced/releases/"
    apk = f"Stremio-Enhanced-{version}-arm64-v8a.apk"
    readme = (ROOT / "README.md").read_text("utf-8")
    guide = (ROOT / "docs/guide.md").read_text("utf-8")
    security = (ROOT / "SECURITY.md").read_text("utf-8")
    require(f" · {version} · " in readme and f"Based on {VERSION}" in readme,
            "Check the Enhanced and upstream versions in the README.")
    require(f"{releases}download/{tag}/{apk})" in readme and apk + ".sha256" in security,
            "Check the APK download and verification instructions against the release notes.")
    for text in (readme, guide, security):
        require(releases + "tag/" + tag + ")" in text, "Check the release links in the documentation.")
    images = set()
    for folder, text in (("", readme), ("docs/", guide)):
        for path in re.findall(r'(?:src|srcset)="([^"]+\.png)"', text):
            images.add(folder + path)
    expected = {path for path in DOCUMENTS if path.endswith(".png")}
    require(images == expected and all(p.startswith(f"docs/screenshots/{tag}/") for p in images),
            "Check the README and guide screenshots against the current release and inventory.")


def check_base(path):
    path = path.expanduser().absolute()
    require(ROOT not in path.resolve().parents, "Keep the official APK outside the source folder.")
    require(not path.is_symlink() and path.is_file() and path.stat().st_size == SIZE
            and fingerprint(path, SIZE) == BASE, "No match. Only the exact Android TV 1.14.1 ARM64 file is recognized.")
    return {"version": VERSION, "version_code": 104545729, "abi": ABI, "sha256": BASE}


def tests():
    env = dict(os.environ)
    for name in ("JAVA_TOOL_OPTIONS", "_JAVA_OPTIONS", "JDK_JAVA_OPTIONS", "JDK_JAVAC_OPTIONS", "CLASSPATH"):
        env.pop(name, None)
    java, javac = shutil.which("java"), shutil.which("javac")
    require(java and javac, "Install JDK 17 or newer and put java and javac on PATH.")
    with TemporaryDirectory(prefix="enhanced-check-") as tmp:
        def run(*args):
            done = subprocess.run(args, cwd=tmp, env=env, capture_output=True, text=True, timeout=60)
            require(done.returncode == 0, "Java check failed. Confirm JDK 17+ is on PATH and use a fresh source preview.")
            return done.stdout.strip()

        run(javac, "-proc:none", "--release", "17", "-encoding", "UTF-8",
            "-classpath", tmp, "-d", tmp, *(ROOT / p for p in SOURCES))
        results = [
            run(java, "-cp", tmp, "PlaybackTest", "application/x-subrip,eng,1,0,1,1",
                "application/pgs,fra,0,0,0,1", "application/pgs,eng,0,0,0,1"),
            run(java, "-cp", tmp, "FormatOrderTest"),
            run(java, "-cp", tmp, "PreferenceExample"),
            run(java, "-cp", tmp, "AudioPreferenceTest"),
        ]
        require(results[0].startswith("40 playback checks passed")
                and results[1].startswith("407 order, legacy and eligibility checks passed")
                and results[2].startswith("English ASS")
                and results[3].startswith("36 audio preference checks passed"), "Unexpected test results.")
        return results


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--test", action="store_true", help="run independent playback checks with JDK 17+")
    parser.add_argument("--base", type=Path, metavar="FILE", help="compare an external Android TV APK by hash only")
    parser.add_argument("--json", action="store_true", help="write a single machine-readable result")
    args = parser.parse_args(argv)
    report = {"scope": "source preview"}
    try:
        report["verified_files"] = check_sources()
        check_release_docs()
        if args.base:
            report["base"] = check_base(args.base)
        if args.test:
            report["tests"] = tests()
        report["ok"] = True
    except (ValueError, OSError, subprocess.SubprocessError) as exc:
        message = str(exc) if isinstance(exc, ValueError) else "Cannot complete the local check. Check file access and tools."
        report = {"ok": False, "error": message}
    if args.json:
        print(json.dumps(report, sort_keys=True))
    elif not report["ok"]:
        print("Stopped. " + report["error"], file=sys.stderr)
    else:
        print(f"Stremio Enhanced · {report['verified_files']} source files verified.")
        if args.base:
            print("The file matches the reviewed Android TV 1.14.1 ARM64 SHA-256.")
        for result in report.get("tests", []):
            print(result)
        if not args.test:
            print("Run with --test to check the playback rules using a local JDK 17+.")
        print("Source preview only. No app was built or installed.")
    return 0 if report["ok"] else 1


if __name__ == "__main__":
    sys.exit(main())
