# Proposal

## Why

The next hardware question is whether present sensor readings reach durable live
storage while the Activity is hidden and the display is off. The old T02c2 plan
predates Idle metric omission, custom fields and later installed binaries.

## What Changes

- Migrate the existing live acquisition contract with explicit conditional hardware acceptance.
- Adapt T02c2 B01–B06 into a bounded trainer runbook and an unexecuted evidence record.
- Add a separate CI job using the pinned npm tooling for strict spec and archived-task checks.
- Keep application behavior and all existing evidence unchanged.

## Capabilities

### New Capabilities

None. live-acquisition is a migration of existing contracts, not new software
behavior. This verification/docs/CI change uses skip_specs: true with no delta.

### Modified Capabilities

None. Hardware outcomes remain unknown until the later owner-operated trial.

## Impact

R01/R02/R03/R07/R09/R10/R11/R12, N01 and T02c2 B01–B06 retain their R/V mappings.
Affected files: OpenSpec artifacts/map, legacy routing notes, decision log/Canvas
and .github/workflows/ci.yml. The owner authorized these additions on 2026-11-29;
the recording, device/private-input execution and any Calculate action are for a
separate session. No application, SDK, storage-policy or estimator change.
