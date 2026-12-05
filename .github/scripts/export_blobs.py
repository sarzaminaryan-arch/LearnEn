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
    for path in paths:
        blob = open(path, "rb").read()
        name = os.path.basename(path).replace(" ", "_")
        digest = hashlib.sha256(blob).hexdigest()
        print(f"BEGIN {name} size={len(blob)} sha256={digest}", flush=True)
        for index, start in enumerate(range(0, len(blob), CHUNK)):
            print(f"CHUNK {name} {index} {post_blob(blob[start:start + CHUNK])}", flush=True)
        print(f"END {name}", flush=True)
    print("EXPORT_DONE", flush=True)


if __name__ == "__main__":
    main()
