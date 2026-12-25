"""Summarise Surefire and Failsafe XML reports by test category.

Prints a Markdown table for the GitHub step summary. Exits 1 when any
category passed to --require ran no tests, so a misnamed class or a broken
include pattern cannot silently drop a whole level of the suite.
"""

import argparse
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path

CATEGORIES = (
    ("e2e", "E2EIT"),
    ("system", "SystemIT"),
    ("integration", "IT"),
    ("architecture", "ArchitectureTest"),
    ("property", "PropertyTest"),
    ("component", "ComponentTest"),
    ("unit", "Test"),
)
REPORT_DIRECTORIES = ("surefire-reports", "failsafe-reports")
COUNTERS = ("tests", "failures", "errors", "skipped")


def category_of(class_name):
    simple_name = class_name.rsplit(".", 1)[-1]
    for category, suffix in CATEGORIES:
        if simple_name.endswith(suffix):
            return category
    return "unclassified"


def collect(target):
    totals = {}
    for directory in REPORT_DIRECTORIES:
        for report in sorted((target / directory).glob("TEST-*.xml")):
            suite = ElementTree.parse(report).getroot()
            category = category_of(suite.get("name", report.stem.removeprefix("TEST-")))
            row = totals.setdefault(category, dict.fromkeys(("classes",) + COUNTERS, 0))
            row["classes"] += 1
            for counter in COUNTERS:
                row[counter] += int(suite.get(counter, "0"))
    return totals


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("target", type=Path, help="the Maven build directory, usually target")
    parser.add_argument("--require", default="", help="comma-separated categories that must have tests")
    arguments = parser.parse_args()

    totals = collect(arguments.target)
    order = [category for category, _ in CATEGORIES] + ["unclassified"]

    print("| Category | Classes | Tests | Failures | Errors | Skipped |")
    print("|---|---:|---:|---:|---:|---:|")
    for category in order:
        if category in totals:
            row = totals[category]
            print(f"| {category} | {row['classes']} | {row['tests']} | {row['failures']} | {row['errors']} | {row['skipped']} |")
    overall = {key: sum(row[key] for row in totals.values()) for key in ("classes",) + COUNTERS}
    print(f"| **total** | {overall['classes']} | {overall['tests']} | {overall['failures']} | {overall['errors']} | {overall['skipped']} |")

    required = [category for category in arguments.require.split(",") if category]
    missing = [category for category in required if totals.get(category, {}).get("tests", 0) == 0]
    if missing:
        message = "No tests ran in required categories: " + ", ".join(missing)
        print(f"\n**{message}**")
        print(message, file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
