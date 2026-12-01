# Tasks

The owner approved implementation and synthetic verification after PR #67
merged. Verification uses generated canonical inputs, a fake Karoo SDK source
and temporary SQLite databases. Device trials remain a separate scope.

## 1. Commit and recovery

- [x] 1.1 Extend the existing live input transaction and schema migration with
  the exact-UUID intent. Verify AC01 and the canonical write portion of AC05.
- [x] 1.2 Extend analysis request and terminal persistence with durable identity,
  provenance matching and recovery. Verify AC02 and remaining AC05. Depends on
  1.1. Exercise migration against a pre-feature database with saved and pending runs.

## 2. Worker and Last Ride

- [x] 2.1 Update DiagnosticRuntime, LiveDiagnosticCoordinator and LiveCurveController
  to share dispatch with Calculate and yield to recording. Verify AC03.
  Depends on 1.2.
- [x] 2.2 Update LastRideControls and English string resources with exact-UUID
  state projection. Verify AC03–AC05 and regress LR01–LR05. Depends on 2.1.
- [x] 2.3 Record actual debug, preview and core verification results and
  limitations in the change. Verify strict OpenSpec validation after applying
  the predecessor capability baseline. Keep hardware evidence a separate gate.

## Minimal synthetic acceptance

| ID | Trace | Fixture and passing observation |
| --- | --- | --- |
| AC01 | R03/R07/R09 → V03/V09/V11/V15 | Replay observed Start → Pause → Idle while an older UUID is selected. The successful end transaction creates exactly one intent for the ended UUID and its committed revision. Repeat Idle and retry the transaction with the same identity. Test cold attach, interrupted and ambiguous ends, unsupported provenance, FIT, initial Idle, and pre-feature ended rows. None creates an intent. |
| AC02 | R07/R12 → V09/V14/V16 | Reopen after end commit before dispatch, after durable generation allocation before acknowledgement, and after terminal commit before acknowledgement. With fresh committed Idle, assert one intent and one generation for the test UUID, unchanged pinned provenance and terminal readback. With an already compatible saved result, assert zero additional generations. An unmatched legacy pending run stays visible and yields zero automatic replacements. |
| AC03 | R03/R08/R09/R11 → V10/V11/V13/V15/V17 | Race both Calculate entry points for the same UUID with queued and running auto work. Assert one generation. A different-UUID tap while busy is refused and a stale shortcut cannot redirect. Exercise a different-UUID manual tap accepted before auto arms. Start recording before arm and again during replay on separate runs. Assert canonical writes proceed, replay defers, Last Ride keeps the previous target with waiting status, and resume uses the original generation when already allocated. Commit a newer end and assert that the older completion cannot replace its card. |
| AC04 | R04/R08 → V06/V10 | Generate a missing-only ride and a ride with separate confirmed intervals shorter than 5 s whose sum exceeds 5 s. Both show insufficient coverage and no saved curve even after reopen. In a separate fixture with a continuous 5 s plateau at 150 W and no 30 s interval, assert 150 W at 5 s, the existing reason at 30 s and exact-UUID saved readback. Include a confirmed 0 W window to distinguish it from missing power. |
| AC05 | R03/R07/R08/R12 → V09/V10/V14/V16/V17 | Fault the end transaction, allocation and terminal write separately. Before end commit show blocked storage with the prior committed projection and no new intent. For blocked analysis show the target's storage reason without claiming success. Recover with same request and allocation, bounded retry cadence, unchanged unrelated slots, and no new generation on reopen or ordinary UI refresh. |

## Proposal validation

OpenSpec 2.2.0 strict validation passed for all five items on the main snapshot.
A separate disposable copy verified the predecessor-first merge and strict
validation of the resulting specs. The predecessor and this change remain open
in the proposal snapshot.


## Implementation evidence

The software baseline is main `5201746` (PR #67). The tests use fake SDK
events, generated canonical input and temporary SQLite databases on Robolectric
API 32 and 34.

| ID | Observation |
| --- | --- |
| AC01 | The committed observed end and request share the UUID and revision. Repeated Idle adds no request. Cold attach, interrupted and ambiguous recovery, incompatible provenance, FIT source and pre-feature rows were excluded. |
| AC02 | Reopening with a pending generation rebuilds from the pinned input revision and preserves the generation and original provenance. Reopening after terminal commit before worker readback exposes that generation. Compatible available results are reused. An unmatched pending run stays available for explicit recovery. |
| AC03 | A fake SDK ride was calculated before the Activity opened. Manual picker and Last Ride actions preserve the UUID, and a different manual target can run first. A new ride defers queued or running work and canonical persistence proceeds. The newer Last Ride card retains its own status. |
| AC04 | Two short confirmed segments on either side of a pause produced no result. A 150 W plateau produced 150 W at 5 s with no 30 s record, and a separate confirmed 0 W window was preserved. |
| AC05 | Faulted canonical end, allocation and terminal writes surfaced storage blocking. Repeated worker turns before backoff expiry caused no additional writes. After recovery the same request and any allocated generation were reused. The v1 and v2 migration checks preserved prior input and analysis rows. |

Hardware scheduling, device performance and native save behavior remain
unverified for this change.


The offline Gradle verification completed with 364 debug and 388 preview
passes, 120 core passes, and one opt-in private FIT test skipped. Spotless and
both Android lint variants passed. The subsequent focused debug run passed
the automatic request tests, including the terminal-commit readback and retry
cadence assertions.

```sh
env -u OXYWATT_PRIVATE_FIT_REPLAY_DIR ./gradlew \
  -PkarooDiagnostic=true -PkarooSdkJitpack=true --offline --console=plain \
  spotlessCheck :core:check :app:testDebugUnitTest :app:testPreviewUnitTest \
  :app:lintDebug :app:lintPreview
npm run spec:check
git diff --check
```

## 2026-12-01 extended synthetic verification

Baseline `fa130fb` is the merge of PR #68. The owner deferred the physical ride
to the combined Karoo test session and authorized further simulation. The
additional tests use the live coordinator, analysis worker and native SQLite
on Robolectric.

| Case | Observation |
| --- | --- |
| Long variable ride (AC03/AC04) | A 3,700 s ride at 1 Hz with a 1,200 s interval at 300 W and the remainder at 100 W produced no generation during recording and no admission loss. The automatic result used the committed end revision and matched the independent plateau calculation for all nine durations. The 1,800 s and 3,600 s maxima were 233.33 W and 166.67 W, respectively. |
| Backlog after restart (AC02/AC03) | Reopening with 24 durable requests before dispatch produced one generation per UUID in committed end order. The 20-session display bound did not limit dispatch. Last Ride showed the exact newest UUID and its own saved curve. |

The merged application code was exercised without production code changes.
Installation, real sensor delivery, native save and device runtime remain
outside this synthetic run.

The focused `LivePowerCurveTest` and `LiveCurveRuntimeTest` suites passed
128 executions in debug and 128 in preview, with zero failures or skips.
Both new cases passed on API 32 and 34 in each variant. Spotless, strict
OpenSpec validation and whitespace checks passed.
