"""Check that the shared workflow executed each splitter assignment exactly once."""

import json
import os
from collections import Counter
from pathlib import Path
import sys


plan, reports = map(Path, sys.argv[1:])
shards = {
    f"allure-results-roa-e2e-check-{shard['jobIndex']}": (shard["classes"], shard["totalMethods"])
    for shard in json.loads(plan.read_text(encoding="utf-8"))
}
if len(shards) < 2 or {folder.name for folder in reports.iterdir()} != set(shards):
    sys.exit("The shared workflow's result artifacts differ from the splitter plan.")


def matches(selector, case):
    class_name, _, methods = selector.partition("#")
    case_class, _, method = case.rpartition(".")
    return class_name == case_class and (not methods or method in methods.split("+"))


executed = Counter()
for shard_name, (selectors, expected) in shards.items():
    cases = []
    for report in (reports / shard_name).glob("*-result.json"):
        result = json.loads(report.read_text(encoding="utf-8"))
        if result["status"] != "passed":
            sys.exit(f"{result['fullName']} did not pass in {shard_name}.")
        cases.append(result["fullName"].split("(")[0])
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
