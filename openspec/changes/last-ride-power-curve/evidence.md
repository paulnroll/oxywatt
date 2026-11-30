# Last ride power curve software evidence

The owner approved local implementation and synthetic verification of PR #62.
GitHub reported the PR merged at `1c69a09` with OpenSpec validation, formatting
and JVM checks, and synthetic FIT decoder verification successful in both
reported CI runs. The implementation worktree was created from that revision
of `origin/main`.

| ID | Result | Synthetic observation |
| --- | --- | --- |
| LR01 | PASS | A persisted page with different write and receipt order, tied UTC receipts, a newer interrupted session and a newer FIT row resolves the ended Karoo UUID with the later receipt and greatest tied UUID. The manual picker remains visible and can select another UUID. |
| LR02 | PASS | Robolectric renders loading, empty and truncated-without-match messages and hides Calculate in all three states. The candidate outside the 20-row page is excluded. |
| LR03 | PASS | A rendered Calculate tap uses the displayed UUID even while an older session is selected manually. Repeat taps while pending and running allocate only one generation. A new recording, stale page after a subsequent local end, and a synthetic canonical SQLiteFullException refuse the tap without allocating another generation or redirecting it. |
| LR04 | PASS | The controls render queued, running, stale, Idle and storage messages. A synthetic analysis write failure reports failure for the target with no older curve substituted. A missing-only ride renders insufficient confirmed coverage. |
| LR05 | PASS | A new controller and recreated Android controls open the newest ride's saved generation with its exact UUID, 150.0 W at 5 s and existing unavailable-duration text. The saved record, generation count, observed history entries, aggregate membership and field binding match before and after opening. |

Focused Android debug run on Robolectric SDK 32/34 passed 96 tests
(`DiagnosticActivityTest` and `LivePowerCurveTest`). The initial Activity
assertion failed as expected before the shortcut was implemented. The first
controller regression run detected starvation of card enrichment during
interleaved profile commits. The final focused run passed after the worker
finished enrichments before refreshing on automatic revision changes.

## Verification commands

```sh
env -u OXYWATT_PRIVATE_FIT_REPLAY_DIR ANDROID_HOME="$HOME/Library/Android/sdk" \
  ./gradlew -PkarooDiagnostic=true -PkarooSdkJitpack=true --offline --console=plain \
  spotlessCheck :core:check :app:testDebugUnitTest :app:testPreviewUnitTest \
  :app:lintDebug :app:lintPreview
npm run spec:check
git diff --check
```

The full Gradle run succeeded in 6m 18s. Debug passed 342 tests and preview
passed 366 tests, with zero failures, errors or skips in either Android suite.
Core passed 120 tests and skipped its opt-in private FIT test. Spotless and
both Android lint variants passed. OpenSpec strict validation passed all four
items. Relative Markdown links and `git diff --check` passed.

The initial software verification used generated and synthetic fixtures.
Later Karoo observations are recorded below. T02c2 evidence remains in its
existing worktree and records.

## 0.13.0 Karoo installation and launch

The owner authorized one in-place USB upgrade after the Idle, storage and
signer checks. The local debug APK was built from merged main `f487d31` with
only the local version bump to 0.13.0/code 13. BuildConfig identifies the
baseline revision and marks the checkout dirty. APK signature and package
verification passed.

Preflight observed 0.12.0/code 12, Connected/Idle with the source running,
an acknowledged canonical commit, an empty pending queue and no visible
storage error. The database file was approximately 195 MiB against its
512 MiB cap, with approximately 47.7 GiB free on the data volume. The
installed and prepared APKs had the same verified signing certificate.

`adb install -r` returned Success. Package readback reported 0.13.0/code 13.
The installed APK matched the prepared APK byte-for-byte by SHA-256
`236d952f386ec9f4e2e3ef3dadd039f64179d66b29292f452c943d9bb92c8953`.
Normal Activity launch succeeded. The post-launch readout showed
Connected/Idle, source running and canonical commits acknowledged with no
pending events. The database file remained present. No database contents
were inspected.

The ride-end, Calculate and saved-curve workflow on Karoo was **NOT RUN**
during the installation check. See the separate observation below.

## Existing last ride on Karoo

The owner authorized checking the latest existing ride. The shortcut showed an
observed local end for that ride. Its calculation was already in progress at
first inspection, so the test did not dispatch a Calculate or Retry tap.
The runtime counters advanced through hash and replay and showed zero storage
retry exceptions in the sampled readouts. The shortcut then displayed
**Saved observed curve**.

The saved detail opened before and after returning through HOME. The session
UUID matched the shortcut both times. After reopening, the detail showed a
saved generation, available 5 s and 30 s values, and insufficient confirmed
coverage for the 60 s and 180 s windows. Saved-result readback on the device
passed. Tap dispatch and a new ride-end transition were outside the observed
sequence. The generation number was read after reopening, and no independent
numerical comparison was performed.

## Synthetic scan follow-up

See the [scan investigation](scan-investigation.md) for the matched host
benchmark and proposed T04b4 optimization criteria.

## 2026-11-30 focused synthetic regression

An offline Android debug rerun used the same source tree as main `38ed33f`
with the PR #65 replay optimization. All 136 selected executions passed
(2 `DiagnosticActivityTest`, 96 `LivePowerCurveTest`, 38
`InputRepositoryTest`), with zero failures, errors or skips. This software
run used synthetic inputs.

## 2026-11-30 Calculate and saved read-back on Karoo

The owner authorized one Calculate action on an existing locally ended ride. The
installed 0.13.0/code 13 APK matched the recorded installation digest. The
shortcut showed Ready to calculate for the short T02c2 workout and its displayed
session matched the read-only baseline. The baseline had no analysis for that
session. See the [acquisition evidence](../verify-live-background-acquisition/evidence.md#2026-11-30--controlled-display-off-follow-up).

One tap on Calculate last ride showed Calculating, and a consistent intermediate
copy contained one pending generation for that session. Runtime counters advanced
through hash and replay. The first captured opening of the saved result was about
nine minutes after the tap, including UI navigation. This attached 0.13.0 run
used the build preceding the PR #65 replay optimization.

Open saved curve displayed the same session before and after HOME. The final
read-only copy passed SQLite integrity and foreign-key checks. The pending
generation became AVAILABLE and the newest slot pointed to it. Of the nine
durations, 5, 30, 60 and 180 seconds had stored results. Durations from 300
seconds onward carried the insufficient contiguous coverage reason. Previous
sessions, other analysis runs and slots, aggregate membership and the canonical
revision were unchanged. The trial verified dispatch, persistence and read-back.
Numerical agreement against an independent oracle remains unverified for this
ride. Raw evidence stayed private outside Git.
