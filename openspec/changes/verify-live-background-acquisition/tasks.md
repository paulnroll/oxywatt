# Tasks

## Preparation authorized on 2026-11-29

- [x] Migrate existing live acquisition behavior and retain evidence qualifications/IDs.
- [x] Adapt T02c2 B01–B06 for Idle omission, actual fields, current-binary preflight and trainer operation.
- [x] Add a separate npm-based OpenSpec CI validation job.
- [x] Verify documentation, npm/OpenSpec checks and CI YAML locally; record actual results.

## Owner-operated device checks

- [ ] B01: establish installed identity, current source/storage/sensor readiness and owner-managed settings.
- [ ] B02/B03: execute one visible/native-page/display-off/return sequence with verified boundaries and present-channel receipts.
- [ ] B04/B05/B06: verify session/end/accounting/consistent persisted evidence, restore settings and record dispositions.

The [hardware evidence](evidence.md) records the separately authorized device
sessions. On November 30, the extended ride verified native-page persistence.
The short follow-up verified display-off and return receipts, session end,
end-of-ride counter balance, and database consistency. The initial visible
Recording hold, field visibility and original Auto Pause setting remain
unverified. The full short protocol stays open.

## Preparation evidence

Local verification on 2026-11-29 PASS:

- Exact CI installation command npm ci --ignore-scripts --no-fund --no-audit
  installed 66 pinned packages; npm scripts use the local OpenSpec 2.2.0 CLI.
- npm run spec:check validates both baseline capabilities and this active change
  in strict mode: three passed, no warnings. The intentional skip_specs info
  describes migration/verification without a product behavior delta.
- Archived-task validation PASS. No active hardware task is checked complete.
- CI YAML parses; the Node 24 job and all three run commands match the tested
  commands. Existing Gradle and FIT jobs are unchanged.
- Twelve changed/new Markdown files, 290 relative links/anchors PASS. B01–B06
  were still unexecuted at this preparation checkpoint. R/N/V references resolved
  to the original acceptance checks.
- Whitespace checks PASS. No Kotlin/Android/SDK/storage or private-input changes.

Main a701fb4 was the preparation baseline. PR #60 merged the runbook and
specification CI job at 8c12141. The device sessions were authorized and
performed separately, as recorded in the evidence.
