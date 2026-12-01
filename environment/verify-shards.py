"""Verify that every planned ROA shard ran its assigned Surefire tests once."""

import json
import os
from collections import Counter
from pathlib import Path
import sys
import xml.etree.ElementTree as ET


plan, reports = map(Path, sys.argv[1:])
shards = {
    f"grid-results-{shard['id']}": (shard["classes"], shard["expected"])
    for shard in json.loads(plan.read_text(encoding="utf-8"))
}
shards["native-results"] = (["io.cyborgcode.playground.ui.NativeInterceptionTest"], 1)
if len(shards) < 3 or {folder.name for folder in reports.iterdir()} != set(shards):
    sys.exit("The report artifacts differ from the plan and native Chrome assignment.")


def matches(selector, case):
    class_name, _, methods = selector.partition("#")
    return class_name == case[0] and (not methods or case[1] in methods.split("+"))


executed = Counter()
for shard_name, (selectors, expected) in shards.items():
    cases = []
    for report in (reports / shard_name).rglob("TEST-*.xml"):
        for case in ET.parse(report).getroot().findall("testcase"):
            if any(case.find(result) is not None for result in ("error", "failure", "skipped")):
                sys.exit(f"A test in {shard_name} did not pass.")
            cases.append((case.attrib["classname"], case.attrib["name"].split("(")[0]))
    if len(cases) != expected:
        sys.exit(f"{shard_name} expected {expected} tests and ran {len(cases)}.")
    covered = {selector for selector in selectors if any(matches(selector, case) for case in cases)}
    if covered != set(selectors) or any(not any(matches(selector, case) for selector in selectors) for case in cases):
        sys.exit(f"{shard_name} ran different tests than the splitter selected.")
    executed.update(cases)

if any(count != 1 for count in executed.values()):
    sys.exit("At least one isolated test ran more than once across the jobs.")
summary = f"{len(executed)} distinct isolated tests passed across {len(shards)} jobs."
print(summary)
if output := os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(output, "a", encoding="utf-8") as target:
        target.write(summary + "\n")
