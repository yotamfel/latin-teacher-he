"""List upstream card and paradigm changes that may need Hebrew updates."""

import argparse
from pathlib import PurePosixPath
import re
import subprocess


UNIT = re.compile(r"content/stage[1-7]/\d\.\d\d\.md")


def git(*args):
    return subprocess.check_output(["git", *args], encoding="utf-8")


def sections(source):
    chunks = re.split(r"(?m)^## (Card|Paradigm): ", source)
    result = {("Unit", "title, summary and references"): chunks[0].strip()}
    for kind, chunk in zip(chunks[1::2], chunks[2::2], strict=True):
        heading, _, body = chunk.partition("\n")
        key = (kind, heading.partition("|")[0].strip() if kind == "Paradigm" else heading.strip())
        if key in result:
            raise ValueError(f"Duplicate source heading: {key}")
        result[key] = (heading.strip() + "\n" + body.strip())
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("base", help="last translated upstream commit")
    parser.add_argument("head", help="upstream commit to compare")
    args = parser.parse_args()
    base = git("rev-parse", "--verify", "--end-of-options", args.base + "^{commit}").strip()
    head = git("rev-parse", "--verify", "--end-of-options", args.head + "^{commit}").strip()
    changed = git("diff", "--name-status", "--no-renames", base, head, "--",
                  "content/", "pipeline/export_app.py", "app/src/main/assets/content.db")
    if not changed:
        print("No changes in the course source, content database, or exporter.")
    for row in changed.splitlines():
        status, path = row.split("\t", 1)
        if not UNIT.fullmatch(path):
            print(f"{status}\t{path}")
            continue
        before = {} if status == "A" else sections(git("show", f"{base}:{path}"))
        after = {} if status == "D" else sections(git("show", f"{head}:{path}"))
        for key in dict.fromkeys([*before, *after]):
            if before.get(key) == after.get(key):
                continue
            change = "added" if key not in before else "removed" if key not in after else "edited"
            kind, name = key
            print(f"{PurePosixPath(path).stem}\t{kind}\t{change}\t{name}")


if __name__ == "__main__":
    main()
