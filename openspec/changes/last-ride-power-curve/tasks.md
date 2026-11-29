# Tasks

The owner approved local implementation from PR #62. See the
[synthetic verification evidence](evidence.md) for LR01–LR05.

## 1. Session shortcut

- [x] 1.1 Add the bounded recent-ride projection and Activity entry point.
  Verify **LR01** (R03/R08 → V10/V15): selection uses local end receipt, handles
  ties deterministically, excludes interrupted and FIT sessions, and keeps the
  manual picker available.
- [x] 1.2 Verify **LR02** (R08 → V10): loading, empty, and truncated-without-match
  states have explicit text and no calculation action.

## 2. Calculation and result

- [x] 2.1 Route the rider's action to the existing worker with the displayed
  identity. Verify **LR03** (R03/R07/R12 → V09/V15/V16): an eligible tap starts
  one job for the displayed UUID, repeat taps while busy create no second job,
  and a stale or changed target, new ride, or blocked storage cannot redirect
  calculation or bypass the existing gates.
- [x] 2.2 Verify **LR04** (R04/R08 → V06/V10): pending/running, refused, failed and
  no-coverage states are visible and no older result replaces the target.
- [x] 2.3 Verify **LR05** (R07/R08/R12 → V09/V10/V16): available saved results
  open for the exact live UUID after screen reopen, with existing duration
  reasons and unchanged generation, history membership and field binding.

## 3. Software verification

- [x] 3.1 Run focused synthetic controller and Activity checks, Android debug
  and preview tests for the affected behavior, and OpenSpec validation. Record
  actual results and any unverified hardware behavior in this change.

## 4. Bounded live replay scan

Owner approved the live Calculate scope in the follow-up session.
See [scan investigation](scan-investigation.md) for Scan-1 through Scan-4.

- [x] 4.1 Implement bounded selected-effect reads with compatibility handling (Scan-1).
- [x] 4.2 Verify result identity, write priority and matched performance (Scan-2 through Scan-4).
