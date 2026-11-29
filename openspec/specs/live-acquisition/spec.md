# Live acquisition

## Purpose

Maintain the existing diagnostic live input/lifecycle/persistence contract without
adding application behavior. Sources: T02c1/T02d, T03a–e and the accepted diagnostic
ordering exceptions. R01/R02/R03/R07/R09/R10/R11/R12 and N01 apply.
Software evidence does not establish whole-ride or hidden/screen-off reliability.
T02c2 B01–B06 remain NOT RUN; their current procedure is in the
[verification change](../../changes/verify-live-background-acquisition/runbook.md).

## Requirements

### Requirement: Source-neutral observations retain honest time and missing data
The live adapter SHALL normalize supported readings and controls into canonical
source-neutral observations with local receipt UTC, monotonic time and epoch.
It SHALL NOT invent sensor measurement timestamps or native ride identity.
Missing readings SHALL retain reasons; valid zero and repeated equal callbacks
SHALL remain distinct from absence. Mapping: R01/R02/R07 → V01/V02/V09/V19; B03.

#### Scenario: Equal readings or an unavailable channel
- **WHEN** equal present readings arrive repeatedly or a channel becomes unavailable
- **THEN** present callbacks retain individual receipts while unavailable readings retain their missing reason
- **AND** neither source measurement time nor zero is fabricated

### Requirement: Sessions and segments preserve observed lifecycle boundaries
The Collector SHALL distinguish observed start, cold attach, pause/resume, local
end and interrupted/ambiguous recovery. Pauses, gaps and uncertain recovery SHALL
break analytical coverage. It SHALL NOT automatically merge uncertain sessions
or treat local Idle as native save. Mapping: R03/R07/R09 → V03/V05/V09/V15/V19; B04.

#### Scenario: Observed ride ends or continuity becomes uncertain
- **WHEN** an observed recording pauses/resumes and ends locally, or source/process continuity is lost
- **THEN** persisted controls/session/segments reflect those observations and uncertainty
- **AND** no analytical window bridges a gap or unverified recovery

### Requirement: Explicit Idle metrics are omitted without losing controls
Only metric callbacks received in explicit Idle SHALL be intentionally omitted
from persistence and counted separately. Controls/profiles and Unknown, Recording
and Paused metrics SHALL follow existing admission rules. Rejected-after-stop
callbacks SHALL NOT become intentional omissions. Mapping: R02/R03/R11 → V02/V04/V17; T03e1 E15–E19 and B01/B05.

#### Scenario: Idle changes to Recording
- **WHEN** metrics arrive before and after an observed Idle-to-Recording boundary
- **THEN** Idle metrics increase omission accounting without metric rows, while admitted Recording metrics retain original stamps and order
- **AND** missing Idle metric rows alone do not establish sensor or storage failure

### Requirement: Admission and persistence remain bounded and transactional
Admission SHALL retain N01 shared queued/in-flight bounds, reserved controls and
explicit loss/fail-closed behavior. Persisted batches/effects/checkpoints SHALL
commit transactionally; frozen retries SHALL preserve identity and idempotency.
Storage failures SHALL stay visible without a durability claim for uncommitted
tails. Mapping: R03/R07/R11/R12 → V04/V09/V14/V17/V20; B05/B06.

#### Scenario: Storage cannot commit an admitted batch
- **WHEN** storage fails or a frozen write is retried
- **THEN** admitted work remains pending or explicitly lost under policy, and committed state advances only after a real transaction
- **AND** a retry does not duplicate committed observations or effects

### Requirement: Current-epoch accounting distinguishes intentional omissions
Unsaturated same-epoch counters SHALL reconcile received = committed + pending +
loss + rejected + idleMetricOmitted, including queued/in-flight work in pending.
Committed comparisons SHALL use the displayed revision and matching epoch rather
than unrelated lifetime logs. Mapping: R03/R07/R11 → V04/V09/V17/V20; B05.

#### Scenario: Reconcile a UI snapshot with a later database copy
- **WHEN** a later consistent copy is compared with a captured current-epoch revision
- **THEN** the revision-filtered committed prefix and earlier admitted tail are checked separately, with intentional omissions excluded from durable-row expectations
- **AND** saturated counters or missing timing evidence make exact reconciliation unverified

### Requirement: Acquisition is independent of presentation with conditional residency
Acquisition SHALL be owned outside Activity/field view lifecycles. Attaching or
detaching a field SHALL NOT start a second source/Collector or request analysis.
Hidden/screen-off delivery, startup and process survival SHALL remain conditional
until tested; no artificial keep-alive or backfill promise is implied.
Mapping: R09/R11 → V11/V13/V22; B02/B03/B04.

#### Scenario: Hide the app or switch off the display
- **WHEN** the Activity is hidden or the display is confirmed off during recording
- **THEN** delivery is assessed from persisted present-channel receipts in verified phase intervals
- **AND** status-only logs or a living process do not prove sensor delivery or continuous recording

### Requirement: Live observation creates no automatic physiological or history claim
Acquisition/readout SHALL NOT imply automatic analysis, native save identity,
physiological validity or full history completeness. FIT imports SHALL retain
their distinct provenance. Missing results SHALL stay unavailable rather than
become zero. Mapping: R03/R07/R08/R09/R10/R12 → V09/V10/V11/V12/V16; B04/B06.

#### Scenario: Finish a diagnostic live recording
- **WHEN** the recording ends locally and its inputs are committed
- **THEN** session persistence can be verified independently of any later Calculate action or historical result
- **AND** no automatic calculation, FIT reconciliation or physiological acceptance is inferred
