"""Summarize executed Surefire tests and prevent unsafe artifact uploads."""

import base64
import os
import pathlib
import sys
import xml.etree.ElementTree as ET


target = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path("roa-e2e-check/target")
reports = sorted((target / "surefire-reports").glob("TEST-*.xml"))
allure = sorted(path for path in (target / "allure-results").glob("*") if path.is_file())
totals = dict.fromkeys(("tests", "failures", "errors", "skipped"), 0)
for report in reports:
    suite = ET.parse(report).getroot()
    for key in totals:
        totals[key] += int(suite.get(key, "0"))

secrets = [
    os.environ.get(name, "").encode()
    for name in ("ORANGEHRM_SITE_PASSWORD", "ORANGEHRM_ADMIN_PASSWORD", "ORANGEHRM_DB_PASSWORD")
]
if os.environ.get("ORANGEHRM_SITE_PASSWORD"):
    value = f"{os.environ['ORANGEHRM_SITE_USER']}:{os.environ['ORANGEHRM_SITE_PASSWORD']}"
    secrets.append(base64.b64encode(value.encode()))
for report in [*reports, *allure]:
    data = report.read_bytes()
    if any(secret and secret in data for secret in secrets):
        sys.exit("A report contains credentials. Artifact upload was blocked.")

summary = "ROA execution: " + ", ".join(f"{value} {key}" for key, value in totals.items())
print(summary)
if totals["tests"] - totals["skipped"] <= 0:
    sys.exit("No tests executed.")
if output := os.environ.get("GITHUB_OUTPUT"):
    with open(output, "a", encoding="utf-8") as stream:
        stream.write("safe=true\n")
if output := os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(output, "a", encoding="utf-8") as stream:
        stream.write(summary + "\n")
