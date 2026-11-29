# T02c2 trainer runbook

Status: preparation approved 2026-11-29; B01–B06 NOT RUN. The owner will resume the
trial in a new session. Read the current AGENTS.md and obtain that session's named
execution instruction before accessing the device or private canonical evidence.

## Objective and scope

One owner-operated recording with an already paired active channel, preferably
trainer power and HR. A single present channel can establish the narrow delivery
question; unavailable channels remain explicitly untested. No accuracy/physiology
claim. Target phase holds: 30 + 45 + 45 + 30 seconds, at most ten minutes for the
recording/observation sequence, excluding offline evidence inspection.
A normal workout afterwards is separate from this single controlled trial.

References: [migrated contract](../../specs/live-acquisition/spec.md),
[original T02c2 history and B IDs](../../../docs/spdd/tasks/t02c2-short-background-check.md),
[T03e2 snapshot method](../../../docs/spdd/tasks/t03e2-standstill-lifecycle.md),
[T03e1 Idle/storage evidence](../../../docs/spdd/tasks/t03e1-live-diagnostic-persistence.md),
[last recorded FIT/install evidence](https://github.com/paulnroll/oxywatt/blob/dd7edd9/docs/spdd/tasks/t01f-fit-history-recovery.md).

## Preflight — B01

1. Preserve dirty files; use current source/docs without silently switching the
   shared checkout. Identify the actual selected device/package/version/build and
   available APK provenance. Do not assume the recorded 0.12.0 is still installed.
   Any source mismatch is an explicit review point, not authority to install.
2. Check fresh Connected/Idle/source running, acknowledged current-epoch control,
   no storage reason/retry backlog, adequate capped-store headroom and physical
   space using permitted metadata. Confirm no active/pending maintenance import.
   Never stop an existing recording or launch a pending import as part of readiness.
3. Observe present supported channel readings over about 20 seconds using existing
   live readouts/callback evidence. Idle metrics are intentionally omitted: their
   absence from SQLite is expected. Do not infer sensor presence solely from an
   omission count. Record what can actually be observed; require present receipts
   during each later Recording phase for B03.
4. Record existing auto-pause setting. The owner disables it if needed and restores
   the exact original setting after the trial, including failure. No pairing,
   calibration, ride-profile editing or field/binding change.
5. Establish allowed consistent private baseline and source/process/epoch identity.
   Explain the phase sequence, then report readiness and wait for the owner's Start.
   If any readiness condition is unknown or fails, stop without a recording.

## One controlled recording — B02/B03/B04

| Phase | Target hold | Owner action | Evidence boundary |
|---|---|---|---|
| Visible | 30 s | Start native recording, show OxyWatt and maintain sensor activity | Confirm observed Recording/start and Activity visible |
| Native page | 45 s | Switch to an existing native ride page and maintain sensor activity | Confirm Activity hidden and record actual field visibility |
| Display off | 45 s | Use normal sleep button, maintain sensor activity | Confirm actual noninteractive/display-off state before the hold and recheck before wake |
| Return | 30 s | Wake and return to OxyWatt | Confirm display/Activity visible and the same source/process epoch |
| End | After holds | End that recording and handle save/discard personally | Observe committed local end/Idle; never infer native save from Idle |

Do not claim all fields hidden if an OxyWatt field remains visible. Do not change
native profiles to manufacture that condition. During hidden/off holds do not
reopen the app, pull databases, repeatedly poll, inject wakelocks or restart sources.
Use narrow state observations at boundaries and existing receipts for later checks.
Owner action time is not receipt time. Retain device-monotonic boundary uncertainty;
use conservative phase interiors. Boundary checks do not prove uninterrupted screen
off by themselves; retain the owner's no-touch declaration as a limitation.

Unexpected pause, restart, transport loss, storage error or uncertain state makes
continuity partial/fail as applicable. Stop after ten minutes or an unconfirmed
transition/commit exceeding 30 seconds. The owner ends the same recording and
restores settings; no automatic retry/second ride. Do not pedal harder to satisfy
numbers: only observable receipt presence matters.

## Read-back — B03/B04/B05/B06

After normal flush, use read-only consistent private canonical/report snapshots.
Retain T03e2's identical-double-copy/no-active-journal/integrity method, maximum
three attempts; do not force-checkpoint/kill/freeze the app or modify its database.
If a consistent copy cannot be obtained, leave persistence verification incomplete.

| Case | Required disposition evidence | Mapping |
|---|---|---|
| B01 | Actual binary/source/Idle/storage/sensor readiness and owner settings/restoration | R02/R07/R09/R10 → partial V02/V09/V11/V12 |
| B02 | Actual Activity/field/display boundaries, monotonic uncertainty and nonintrusive holds | R09 → partial V11 |
| B03 | At least two distinct present receipts from the qualified channel strictly inside each verified phase; counts and max local gaps; missing/silence retained | R02/R03/R09 → V02/V05/partial V11/V19 |
| B04 | One OBSERVED_START live session, same source/process epoch, actual pause/segment table, final ENDED_LOCALLY, no new analyses/slots/aggregate members | R03/R07/R09/R12 → V03/V05/V09/partial V11/V15/V16 |
| B05 | Unsaturated same-epoch received = committed + pending + loss + rejected + idleMetricOmitted; revision-filtered committed prefix, earlier admitted tail once, zero unexpected loss/rejection/storage errors | R03/R07/R11 → V04/V09/V17/V20 |
| B06 | Read-only integrity/foreign-key/session/effect/checkpoint consistency; claims from committed receipts; aggregate-only public evidence | R07/R10 → V09/V12 |

Mark PASS only for actually established criteria. PARTIAL means some subchecks
passed but the full criterion is incomplete; FAIL requires observed contradiction;
UNVERIFIED means evidence is insufficient. Before execution use NOT RUN. No present
channel data is not rescued by process-alive or status-only logs. Count repeated
equal readings separately; absent data is not zero. The five-second silence policy
is engineering coverage metadata, not a sensor cadence/accuracy requirement.

USB, charging and ADB remain limitations. Results do not prove unplugged endurance,
process-death/force-stop recovery, reconnect, automatic cold startup or full T02c/
T03e/R09 acceptance. Calculation/history presentation would require its own later
scope; this trial does not press Calculate/Retry or validate FTP/VO2max.

## Privacy and completion

Keep snapshots, screenshots, identifiers, exact times/values and reports in a new
owner-only evidence directory outside Git. Inspect OxyWatt only, not unrelated apps
or native ride storage/FITs. Publish only aggregate phase counts/gap categories,
build provenance, B01–B06 dispositions and limitations if publication is later
explicitly authorized. Update evidence.md and legacy cross-references without
rewriting earlier evidence. Never mark this change complete from planning alone.
