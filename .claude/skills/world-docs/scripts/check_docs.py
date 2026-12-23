import collections
import pathlib
import re
import sys

ID_PATTERN = re.compile(r"\b((?:FR|NFR)-[A-Z]+(?:-\d+)?|OQ-\d+|INV-\d+|AC-\d+|OBJ-\d+|D-\d{3})\b")
DEFINITION_PATTERN = re.compile(r"^\|\s*((?:FR|NFR)-[A-Z]+-\d+|OQ-\d+|INV-\d+|AC-\d+|OBJ-\d+)\s*\|", re.M)
DECISION_PATTERN = re.compile(r"^### (D-\d{3})\b", re.M)
LINK_PATTERN = re.compile(r"\]\(([^)\s]+)\)")
HEADING_PATTERN = re.compile(r"^(#{1,6})\s+(.*?)\s*#*\s*$")


def strip_code(text):
    text = re.sub(r"```.*?```", "", text, flags=re.S)
    return re.sub(r"`[^`\n]*`", "", text)


def slug(title):
    title = re.sub(r"\[([^\]]*)\]\([^)]*\)", r"\1", title.replace("`", ""))
    return re.sub(r"[^\w\- ]", "", title.lower()).replace(" ", "-")


def anchors(path):
    seen = collections.Counter()
    found, duplicates = set(), []
    for line in re.sub(r"```.*?```", "", path.read_text(), flags=re.S).splitlines():
        match = HEADING_PATTERN.match(line)
        if not match:
            continue
        base = slug(match.group(2))
        if seen[base]:
            duplicates.append(base)
            found.add(f"{base}-{seen[base]}")
        else:
            found.add(base)
        seen[base] += 1
    return found, duplicates


def main():
    root = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
    files = [p for p in [root / "README.md", root / "CONTRIBUTING.md"] if p.exists()]
    files += sorted((root / "docs").rglob("*.md"))
    problems = []

    definitions = collections.Counter()
    for path in files:
        if "phase-1" in path.parts:
            definitions.update(DEFINITION_PATTERN.findall(path.read_text()))
    register = root / "docs" / "decisions" / "README.md"
    decisions = DECISION_PATTERN.findall(register.read_text()) if register.exists() else []
    definitions.update(decisions)
    for identifier, count in definitions.items():
        if count > 1:
            problems.append(f"DUPLICATE DEFINITION {identifier} defined {count} times")
    groups = {re.match(r"((?:FR|NFR)-[A-Z]+)", i).group(1) for i in definitions if i.startswith(("FR", "NFR"))}
    next_decision = f"D-{max([int(d[2:]) for d in decisions] or [0]) + 1:03d}"

    cache = {}
    for path in files:
        found, duplicates = anchors(path)
        cache[path] = found
        problems += [f"DUPLICATE HEADING {path.relative_to(root)}: {d}" for d in duplicates]

    for path in files:
        text = strip_code(path.read_text())
        relative = path.relative_to(root)
        for target in LINK_PATTERN.findall(text):
            if re.match(r"^[a-z]+://", target) or target.startswith("mailto:"):
                continue
            file_part, _, anchor = target.partition("#")
            destination = (path.parent / file_part).resolve() if file_part else path
            if not destination.exists():
                problems.append(f"MISSING FILE {relative} -> {target}")
                continue
            if anchor and destination.suffix == ".md":
                if destination not in cache:
                    cache[destination] = anchors(destination)[0]
                if anchor not in cache[destination]:
                    problems.append(f"MISSING ANCHOR {relative} -> {target}")
        for identifier in sorted(set(ID_PATTERN.findall(text))):
            if re.fullmatch(r"(?:FR|NFR)-[A-Z]+", identifier):
                known = identifier in groups
            else:
                known = identifier in definitions or identifier == next_decision
            if not known:
                problems.append(f"UNDEFINED ID {relative}: {identifier}")

    for problem in problems:
        print(problem)
    print(f"checked {len(files)} files: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
