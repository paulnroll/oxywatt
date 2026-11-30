# Tasks

Implementation awaits named owner approval. All software acceptance cases below
are planned. Use generated canonical inputs and a fake live source with a real
temporary SQLite repository for transaction and reopen checks.

## 1. Commit and recovery

- [ ] 1.1 Extend the existing live input transaction and schema migration with
  the exact-UUID intent. Verify AC01 and the canonical write portion of AC05.
- [ ] 1.2 Extend analysis request and terminal persistence with durable identity,
  provenance matching and recovery. Verify AC02 and remaining AC05. Depends on
  1.1. Exercise migration against a pre-feature database with saved and pending runs.

## 2. Worker and Last Ride

- [ ] 2.1 Update DiagnosticRuntime, LiveDiagnosticCoordinator and LiveCurveController
  to share dispatch with Calculate and yield to recording. Verify AC03.
  Depends on 1.2.
- [ ] 2.2 Update LastRideControls and English string resources with exact-UUID
  state projection. Verify AC03–AC05 and regress LR01–LR05. Depends on 2.1.
- [ ] 2.3 Record actual debug, preview and core verification results and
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
in the proposal snapshot. AC01–AC05 have no execution evidence yet.
