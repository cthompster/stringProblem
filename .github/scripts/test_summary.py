#!/usr/bin/env python3
"""Turn surefire's XML test reports into a Markdown summary.

The workflow appends the output to $GITHUB_STEP_SUMMARY, so every run's page shows a table of
test classes and each test with its result. Usage:

    python3 .github/scripts/test_summary.py target/surefire-reports

Uses only the standard library. The reports are the ones this build just wrote.
"""

import html
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

PASSED, FAILED, SKIPPED = "✅", "❌", "⏭"


def read_suites(report_dir):
    """Returns (suite name, counts, [(mark, test name, failure message)]) per report file."""
    suites = []
    for path in sorted(Path(report_dir).glob("TEST-*.xml")):
        suite = ET.parse(path).getroot()
        tests = []
        for case in suite.iter("testcase"):
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is not None:
                message = (problem.get("message") or problem.get("type") or "").splitlines()
                tests.append((FAILED, case.get("name"), message[0] if message else ""))
            elif case.find("skipped") is not None:
                tests.append((SKIPPED, case.get("name"), ""))
            else:
                tests.append((PASSED, case.get("name"), ""))
        counts = {key: int(suite.get(key, 0)) for key in ("tests", "failures", "errors", "skipped")}
        counts["time"] = float(suite.get("time", 0))
        suites.append((suite.get("name"), counts, tests))
    return suites


def code(text):
    """Markdown inline code, safe for any backticks in the text."""
    fence = "``" if "`" in text else "`"
    return f"{fence} {text} {fence}" if fence == "``" else f"`{text}`"


def summary(suites):
    if not suites:
        return "## Test results\n\nNo test reports were found: the build stopped before the tests ran.\n"

    total = {key: sum(s[1][key] for s in suites) for key in ("tests", "failures", "errors", "skipped")}
    broken = total["failures"] + total["errors"]
    passed = total["tests"] - broken - total["skipped"]
    headline = f"{FAILED} {broken} of {total['tests']} tests failed" if broken else \
        f"{PASSED} All {passed} tests passed"
    if total["skipped"]:
        headline += f", {total['skipped']} skipped"

    lines = ["## Test results", "", f"**{headline}**", "",
             "| Test class | Tests | Passed | Failed | Skipped | Time |",
             "|---|---:|---:|---:|---:|---:|"]
    for name, counts, _ in suites:
        failed = counts["failures"] + counts["errors"]
        ok = counts["tests"] - failed - counts["skipped"]
        mark = FAILED if failed else PASSED
        lines.append(f"| {mark} {name.replace('|', '/')} | {counts['tests']} | {ok} | {failed}"
                     f" | {counts['skipped']} | {counts['time']:.3f} s |")

    failures = [(suite, test, message) for suite, _, tests in suites
                for mark, test, message in tests if mark == FAILED]
    if failures:
        lines += ["", "### Failures", ""]
        lines += [f"- {FAILED} **{suite}**: {code(test)}" + (f": {code(message)}" if message else "")
                  for suite, test, message in failures]

    lines += ["", "### Every test", ""]
    for name, counts, tests in suites:
        lines += ["<details>", f"<summary>{html.escape(name)} ({counts['tests']} tests)</summary>", ""]
        lines += [f"- {mark} {code(test)}" for mark, test, _ in tests]
        lines += ["", "</details>"]
    return "\n".join(lines) + "\n"


if __name__ == "__main__":
    report_dir = sys.argv[1] if len(sys.argv) > 1 else "target/surefire-reports"
    print(summary(read_suites(report_dir)))
