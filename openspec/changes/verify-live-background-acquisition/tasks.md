# Tasks

## Preparation authorized on 2026-11-29

- [x] Migrate existing live acquisition behavior and retain evidence qualifications/IDs.
- [x] Adapt T02c2 B01–B06 for Idle omission, actual fields, current-binary preflight and trainer operation.
- [x] Add a separate npm-based OpenSpec CI validation job.
- [x] Verify documentation, npm/OpenSpec checks and CI YAML locally; record actual results.

## Later owner-operated device session — NOT RUN

- [ ] B01: establish installed identity, current source/storage/sensor readiness and owner-managed settings.
- [ ] B02/B03: execute one visible/native-page/display-off/return sequence with verified boundaries and present-channel receipts.
- [ ] B04/B05/B06: verify session/end/accounting/consistent persisted evidence, restore settings and record dispositions.

Execution is reserved for the later session; this preparation request does not
resume native recording or authorize device/private-input inspection now.
No Calculate/Retry, FIT/import, installation, deletion, second recording, source
restart or new application code is included in this preparation. The owner
subsequently authorized self-review and commit/push/PR publication of the prepared
documentation and CI job. Merge/release and device execution remain separate.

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
  remain NOT RUN in evidence.md; R/N/V references resolve to original acceptance.
- Whitespace checks PASS. No Kotlin/Android/SDK/storage or private-input changes.

The current main a701fb4 merges the prior OpenSpec PR; its tree matches this
preparation baseline before the new files. Final publication review uses a new
branch from that main and retains the scope/privacy/traceability checks above.
This new CI job has not run remotely at this checkpoint; its actual result will
be verified on the PR. Hardware evidence stays in evidence.md as
NOT RUN. No device inspection or recording was performed.
