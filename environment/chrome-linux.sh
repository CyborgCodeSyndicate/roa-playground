#!/usr/bin/env bash
set -euo pipefail

version=148.0.7778.178
cd "${RUNNER_TEMP:?Run this on a Linux GitHub Actions runner}"
for package in chrome chromedriver; do
  curl -fsSL --retry 3 "https://storage.googleapis.com/chrome-for-testing-public/$version/linux64/$package-linux64.zip" -o "$package.zip"
  unzip -q "$package.zip"
done
{
  echo "ORANGEHRM_CHROME_BINARY=$PWD/chrome-linux64/chrome"
  echo "ORANGEHRM_CHROMEDRIVER_BINARY=$PWD/chromedriver-linux64/chromedriver"
} >> "$GITHUB_ENV"
