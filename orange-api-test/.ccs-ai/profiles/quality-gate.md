# Quality gate profile

ROA workflow policy: V1

This model-read profile specifies required validation. Setup creates it once and
preserves edits. Executable hooks use ai-config.yaml.roa separately.

## Build

- Command: mvn -B clean install (verify against the actual project/modules).
- Formatter: none unless configured by this repository.
- Module/dependency scope: changed modules and their dependents.

## Tests

- New/changed tests: required, with actual identities and nonzero execution.
- Regression scope: all (a repository may explicitly define affected coverage).
- Maven profiles: e2e plus the repository's required environment.
- Required environment/application identity: resolve before execution.
- Evidence freshness: finite bound based on verified environment stability; unknown means no reuse across execution windows.
- Excluded tags: none.
- Excluded tests: none.
- Any approved scope exclusions need explicit reasons and disclosure; no exclusion to hide a failure.
- A shared-component change requires dependent-test assessment.

## Application failures

Correct enabled tests exposing verified product defects may yield
PASS_WITH_DOCUMENTED_APPLICATION_FAILURES. This is not a passing suite.
Record test identities, expected/actual, evidence, environment and bug ID when
available. No fabricated ID. Unknown, automation, configuration or environment
failures block the gate. Never weaken, disable or retag a test.

An unchanged test with the same verified assertion on the starting commit may
yield PASS_WITH_PRE_EXISTING_FAILURES after impact analysis and native review.
When both documented failure classes remain, use PASS_WITH_DOCUMENTED_MIXED_FAILURES.
Disclose every failure in the gate and any separately requested PR.

## Review and additional checks

- The native ROA Reviewer is mandatory on current content and evidence, with
  no unresolved blockers. The opposite-provider API review is
  optional and defaults off. Enable it with `roa.independentReview.enabled: true`
  in ai-config.yaml and obtain separate authorization for consumer-data disclosure.
  It requires no opposite coding-agent CLI.
- Applicable shared/ROA/Java/security rules: required.
- Every in-scope scenario maps to actual coverage; missing coverage is reported.
- Additional repository checks: none until the team defines them.
- Learning: optional, most runs produce zero notes; inspect any note's accuracy/secrets.

## Evidence and precedence

Reuse valid unchanged-input build/test/review evidence. Run only missing/stale
checks. Zero tests or missing reports is not success. Formatting changes invalidate
affected evidence. Preserve reports outside build output.

The mandatory ROA floor covers authorization, safety, evidence integrity,
meaningful scope and current review. Combine applicable explicit and enforced
repository policy with that floor. Resolve conflicts before acting. Apply
compatible authorized run choices, then documented defaults. List actual
required tools and commands for affected modules/profiles. Candidate tools,
inactive profiles and recommendations do not establish obligations.
