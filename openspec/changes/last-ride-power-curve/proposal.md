# Proposal

## Why

After a ride, the rider needs to locate a session before requesting a power
curve. Give the latest locally ended live ride a direct entry point in OxyWatt.

## What Changes

- Show the most recent locally ended live ride from the bounded recent-session
  view, with an explanation when the ride or calculation is unavailable.
- Provide a single explicit calculation action and show its progress or refusal.
  Let the rider open the saved curve for the same session.
- Keep the existing manual session picker available for older rides.

## Capabilities

### New Capabilities

- `last-ride-power-curve` covers the post-ride shortcut and its result navigation.

### Modified Capabilities

None.

## Impact

This proposal extends the diagnostic Activity and its existing session and curve
controller presentation under T04b4. It supports R04/R07/R08, with R03 and R12
as lifecycle and persistence constraints. Verification maps to V06/V09/V10/V15/V16.
The existing curve engine, saved-field binding, history cohorts, and live
acquisition contracts are reused as dependencies. Automatic calculation,
native save confirmation, and physiological estimates are outside scope.

The owner approved local implementation of the PR #62 scope and synthetic
software verification, then authorized commit, push, and an implementation PR.
Karoo verification, merge, and release are separate.
