#!/usr/bin/env bash
set -euo pipefail

version=148.0.7778.178
destination="${1:-${RUNNER_TEMP:?Provide a Linux Chrome installation directory}}"
mkdir -p "$destination"
cd "$destination"
for package in chrome chromedriver; do
  if [[ -x "$package-linux64/$package" ]]; then continue; fi
  curl -fsSL --retry 3 "https://storage.googleapis.com/chrome-for-testing-public/$version/linux64/$package-linux64.zip" -o "$package.zip"
  unzip -oq "$package.zip"
  rm -- "$package.zip"
done
if [[ -z "${1:-}" ]]; then
  {
    echo "ORANGEHRM_CHROME_BINARY=$PWD/chrome-linux64/chrome"
    echo "ORANGEHRM_CHROMEDRIVER_BINARY=$PWD/chromedriver-linux64/chromedriver"
  } >> "$GITHUB_ENV"
fi
