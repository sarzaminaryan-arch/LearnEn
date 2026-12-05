"""Temporary helper: publish built APK files as git blobs via the GitHub API."""

import base64
import glob
import hashlib
import json
import os
import subprocess

REPO = os.environ["GITHUB_REPOSITORY"]
CHUNK = 4_000_000


def post_blob(data: bytes) -> str:
    payload = {"content": base64.b64encode(data).decode(), "encoding": "base64"}
    with open("/tmp/payload.json", "w") as f:
        json.dump(payload, f)
    out = subprocess.run(
        [
            "gh", "api", "-X", "POST", f"repos/{REPO}/git/blobs",
            "--input", "/tmp/payload.json", "--jq", ".sha",
        ],
        check=True, capture_output=True, text=True,
    ).stdout.strip()
    return out


def main() -> None:
    paths = sorted(glob.glob("dl/*/*"))
    if not paths:
        raise SystemExit("no artifacts found")
    manifest = []
    for path in paths:
        blob = open(path, "rb").read()
        name = os.path.basename(path).replace(" ", "_")
        digest = hashlib.sha256(blob).hexdigest()
        line = f"BEGIN {name} size={len(blob)} sha256={digest}"
        print(line, flush=True)
        manifest.append(line)
        for index, start in enumerate(range(0, len(blob), CHUNK)):
            chunk_line = f"CHUNK {name} {index} {post_blob(blob[start:start + CHUNK])}"
            print(chunk_line, flush=True)
            manifest.append(chunk_line)
        manifest.append(f"END {name}")
    manifest.append("EXPORT_DONE")
    body = "export-apk manifest:" + chr(10) + chr(10) + "```" + chr(10) + chr(10).join(manifest) + chr(10) + "```"
    subprocess.run(
        ["gh", "api", f"repos/{REPO}/commits/{os.environ['GITHUB_SHA']}/comments", "-f", f"body={body}"],
        check=True, capture_output=True, text=True,
    )
    print("MANIFEST_POSTED", flush=True)


if __name__ == "__main__":
    main()
