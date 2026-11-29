# Design

## Existing behavior and evidence

Reviewed source baseline: main dd7edd9 plus the documentation/npm migration.
LiveDiagnosticCoordinator owns a bounded canonical admission/persistence path;
its accept method counts received callbacks, rejects stopped admission, then omits
metric callbacks only after explicitly received Idle. Existing tests cover Idle
bursts, retained controls/Unknown/Paused metrics, frozen FULL retries, control loss,
flush/silence ordering and pause/resume. Software evidence is inherited, not rerun
or upgraded to hardware acceptance by this migration.

The last recorded installation/import evidence is 0.12.0/code 12 from clean
65eda04. It is historical: the later test must establish actual installed identity,
current Idle/storage/source state and absence of an active maintenance import.
Successful FIT import proves neither live continuity nor hidden/screen-off delivery.

## Decisions

- Maintain live acquisition software behavior in the new baseline spec; retain
  original task history/anchors and original B01–B06 identifiers.
- Use a docs/verification change without behavior deltas; keep it active until
  real hardware tasks have honest dispositions. Planning completion is not execution.
- Use current callback/readout evidence for Idle sensor readiness: do not require
  durable Idle metric rows. Exact per-phase present-receipt counts come from
  Recording, not omission counters or status-only logs.
- Record actual OxyWatt field visibility. Prefer an existing native page without
  an OxyWatt field; if unavailable, do not claim no-field independence. No profile
  reconfiguration or binding action belongs to this trial.
- Correct counter reconciliation by including idleMetricOmitted. Saturated counters
  cannot establish an exact equation. Retain same-epoch/revision comparisons.
- Add independent OpenSpec CI on Node 24: lockfile npm ci, spec:check, then archived
  task validation. Existing Gradle/FIT jobs remain unchanged.

## Risks and limits

Sensor dropout, auto-pause, field visibility, USB/charging/ADB, uncertain phase
boundaries and inconsistent database copies can make results partial/unverified.
No process-kill/reconnect, unplugged endurance, four-hour resource, automatic
analysis or physiological claim follows. Readiness failure stops before a ride;
once started the owner controls termination/restoration, without a second trial.

## Verification and rollback

Run npm clean install and both CI validation commands, check YAML syntax/job shape,
relative links/anchors, IDs and whitespace. Do not rerun application suites for
unchanged application code merely to label the plan ready. Remote CI is unobserved
until this workflow change is published and run.

The CI job and routing/artifacts can be reverted independently of application code
and private evidence. No data migration or installation is involved.
