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

Karoo behavior is **NOT RUN**. This work uses generated and synthetic
fixtures. T02c2 evidence remains in its existing worktree and records.
