# OxyWatt

Open Cycling Performance Analytics.

Offline-first cycling analytics for Hammerhead Karoo 3, with a device-independent Kotlin calculation engine. The intended product derives power observations and cautiously estimates FTP and VO₂max from ordinary rides, retaining explainable history and trends.

**Status: JVM contracts and replay fixtures are in place. The T02a diagnostic host installs and launches on Karoo 3.**

Start with the [OpenSpec capability map and workflow](openspec/README.md).
Migration is incremental: T08b1's saved-curve-field contract has moved; the
[review packet](docs/spdd/review.md), [Canvas](docs/spdd/reasons-canvas.md) and
[implementation plan](docs/spdd/implementation-plan.md) retain legacy context.

## Documentation map

- [OpenSpec contracts and npm tooling](openspec/README.md)
- [Product requirements](docs/product/requirements.md) and [roadmap](docs/product/roadmap.md)
- [SDK feasibility](docs/discovery/karoo-sdk-feasibility.md), [scientific research](docs/discovery/scientific-research.md), [risks](docs/discovery/risk-assessment.md)
- [Domain model](docs/architecture/domain-model.md), [context](docs/architecture/context.md), [boundaries](docs/architecture/bounded-contexts.md), [modules](docs/architecture/module-structure.md), [flow](docs/architecture/data-flow.md)
- [Power curve](docs/algorithms/power-curve.md), [FTP](docs/algorithms/ftp-estimation.md), [VO₂max](docs/algorithms/vo2max-estimation.md), [validation](docs/algorithms/validation-strategy.md)
- [Decisions](docs/spdd/decision-log.md), [agent workflow](AGENTS.md)

The first milestone ends at architectural review. Production code requires explicit approval of a named slice. Scientific validity and device reliability are not established by this documentation. The owner approved T01a–T01e, T02a/T02b/T02d and T03a. Later packages require named approval.

Personal FIT files and local measurement databases must stay out of Git. The open-source license remains an owner decision; no project license has yet been granted.

## JVM core checks

Use JDK 25 and run `./gradlew :core:check --console=plain` (Windows: `gradlew.bat :core:check`). The wrapper pins Gradle 9.1.0 with a SHA-256 checksum; Kotlin is pinned to 2.3.20, targeting JVM/release 17. First run downloads Gradle and Maven dependencies. The default build includes only `:core`. The [T02a diagnostic task](docs/spdd/tasks/t02a-diagnostic-host.md) explains how to build and install the opt-in Android host. The [T02b probe task](docs/spdd/tasks/t02b-karoo-probe.md) records the first ride-state checks on the device. Tests establish contract behavior, not adapter equivalence or device reliability. See [T01a evidence](docs/spdd/tasks/t01a-canonical-input.md).

## Code formatting and CI

OpenSpec CI uses the pinned npm lockfile to run `npm run spec:check` and archived
task validation. See the [specification map](openspec/README.md), including the
[T02c2 trainer runbook](openspec/changes/verify-live-background-acquisition/runbook.md).
These checks validate documents; the device trial remains NOT RUN.

Use `./gradlew spotlessApply` to format Kotlin and Gradle Kotlin DSL, and `./gradlew spotlessCheck` to verify formatting. Spotless 8.11.0 uses ktfmt 0.64 with Kotlin style (4-space block indentation). Generated files and local caches are outside the formatting targets.

`./gradlew check --console=plain` runs formatting and JVM core checks; `:core:check` also includes formatting. GitHub Actions runs an explicit formatting step followed by JVM core checks and `:core:build` (including the JAR) on every push and pull request, using Temurin JDK 25. CI reports formatting errors without modifying files and uploads available HTML/XML test reports, including on failure. See [formatting/CI task](docs/spdd/tasks/t01a-formatting-ci.md).

## Defensive security review

Run `npm run security:review` to check for the local review skill and print an example prompt. Open this checkout in Codex and enter:

```text
$oxywatt-security-review Review the current diff for exposure of private ride data.
```

You can also specify FIT fixtures, Android component permissions, APK contents, CI, or signing. The skill lives at `.agents/skills/oxywatt-security-review/SKILL.md`. The npm command provides usage instructions. Codex runs the review. The skill is local to this checkout and is omitted from Git, so a fresh clone requires its own local copy.

## Developer FIT replay

[T01e instructions and evidence](docs/spdd/tasks/t01e-fit-replay.md) cover strict FIT export and virtual replay. Personal inputs and decoded projections remain under ignored `fixtures/private/`; public CI verifies a generated synthetic fixture with fitdecode 0.11.0. The JVM private-file replay is opt-in.

SDK adapter integration tests are opt-in and run under Robolectric at API 32 and 34:

```sh
./gradlew -PkarooDiagnostic=true -PkarooSdkJitpack=true :app:testDebugUnitTest :app:assembleDebug :app:lintDebug :app:verifyReleaseDependencyIsolation --console=plain
```

Set `ANDROID_HOME` to an SDK with platform 36 and Build Tools 36.0.0. The explicit JitPack option selects the public build of SDK tag 1.1.9; omit it to use the original GitHub Packages coordinate with local package credentials. Fake 0.1.1 remains test-only. The manual **Opt-in Android SDK integration** workflow runs the same checks without changing default JVM CI. See [T02d scope and evidence](docs/spdd/tasks/t02d-karoo-adapter-tests.md); these tests do not establish real sensor delivery or device residency.
