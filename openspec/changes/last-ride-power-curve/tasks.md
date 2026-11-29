# Tasks

Implementation is pending owner approval. Use synthetic fixtures and the
existing preview and controller test entry points.

## 1. Session shortcut

- [ ] 1.1 Add the bounded recent-ride projection and Activity entry point.
  Verify **LR01** (R03/R08 → V10/V15): selection uses local end receipt, handles
  ties deterministically, excludes interrupted and FIT sessions, and keeps the
  manual picker available.
- [ ] 1.2 Verify **LR02** (R08 → V10): loading, empty, and truncated-without-match
  states have explicit text and no calculation action.

## 2. Calculation and result

- [ ] 2.1 Route the rider's action to the existing worker with the displayed
  identity. Verify **LR03** (R03/R07/R12 → V09/V15/V16): an eligible tap starts
  one job for the displayed UUID, repeat taps while busy create no second job,
  and a stale or changed target, new ride, or blocked storage cannot redirect
  calculation or bypass the existing gates.
- [ ] 2.2 Verify **LR04** (R04/R08 → V06/V10): pending/running, refused, failed and
  no-coverage states are visible and no older result replaces the target.
- [ ] 2.3 Verify **LR05** (R07/R08/R12 → V09/V10/V16): available saved results
  open for the exact live UUID after screen reopen, with existing duration
  reasons and unchanged generation, history membership and field binding.

## 3. Software verification

- [ ] 3.1 Run focused synthetic controller and Activity checks, Android debug
  and preview tests for the affected behavior, and OpenSpec validation. Record
  actual results and any unverified hardware behavior in this change.
