# Proposal

## Why

Last Ride currently requires a Calculate tap after a local ride end. A committed
local end can trigger preparation of the same observed curve while the existing
worker and acquisition gates protect the next recording.

## What Changes

- Register one durable automatic request for the exact UUID at the committed
  local end of a qualifying Karoo session.
- Use the existing curve worker, result slot and coverage policy. Coordinate
  automatic requests with Calculate and give live acquisition priority.
- Show deferred, blocked, insufficient coverage and saved outcomes for the
  displayed ride in Last Ride.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `last-ride-power-curve` adds automatic calculation to the existing shortcut
  and manual entry point. Its baseline is the completed, unarchived
  [Last Ride change](../last-ride-power-curve/proposal.md).
- `live-acquisition` defines the transactional handoff from a confirmed local end.

## Impact

T03e and T04b4 are the affected runtime seams. R03/R04/R07/R08/R09/R11/R12
map to V03/V06/V09/V10/V11/V13/V14/V15/V16/V17 and the synthetic cases in
[tasks](tasks.md). N01 acquisition bounds apply. Changes are proposed in the
Android worker, persistence and diagnostic UI. The existing replay algorithm,
history cohorts and saved-field binding are reused.

This is a specification for owner review. Historical backfill, native save
confirmation, FIT imports, physiological estimates, storage remediation,
hardware trials and release are outside this slice.
