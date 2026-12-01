# Decision log

## Live acquisition specification and T02c2 preparation — 2026-11-29

Owner approved adding the existing live acquisition contract, an adapted T02c2
trainer runbook/evidence record and npm-based OpenSpec CI validation. This is
preparation/tooling only; hardware execution is reserved for a later session.
[Change and verification tasks](../../openspec/changes/verify-live-background-acquisition/tasks.md)
retain B01–B06 and R/V mappings. No application behavior, device/private-input,
Calculate/Retry or installation action is performed by this request. The owner
subsequently authorized self-review and commit/push/PR publication of this scope;
merge/release and device execution remain separate.

The adapted plan accounts for intentional Idle metric omissions in readiness and
counter reconciliation, records actual custom-field visibility and rechecks the
installed binary/storage/maintenance state instead of assuming the old 0.4.0
baseline or last-recorded 0.12.0. The original T02c2 deferral is not mistaken for a
completed check. Artifact/CI success cannot establish hidden/screen-off delivery.

## OpenSpec workflow adoption — 2026-11-27

Owner approved incremental migration starting with T08b1 and selected project npm
tooling: exact OpenSpec 2.2.0 devDependency, package-lock.json, ignored node_modules
and npm CLI/check/list scripts. Agent integration is each contributor's choice;
the repository requires no particular installation location for agent skills.

Use the [capability map](../../openspec/README.md) for current authorities:
migrated behavior in OpenSpec, unmigrated contracts in legacy documents, and
original decisions/tasks retained as history/evidence. New changes use the packaged
spec-driven schema; R/N/T/V/F IDs and evidence distinctions retain their meaning.

Owner authorized self-review and commit/push/PR publication of this documentation
and tooling scope. No new application/device/private-input action is included;
merge/release remain separate. Actual verification is recorded in the
[completed adoption change](../../openspec/changes/archive/2026-11-27-adopt-openspec/tasks.md).
Original dated decisions follow unchanged.

2026-11-10. Owner direction is accepted as intent; technical recommendations remain proposed until reviewed. Owner subsequently approved T01a only in this session.

| ID | State | Decision / rationale | Consequence |
|---|---|---|---|
| D01 | OWNER-DECIDED | Independent Collector; both Karoo and FIT supply one canonical input | [ADR 0001](../architecture/adr/0001-source-neutral-core.md); no SDK types in engine |
| D02 | OWNER-DECIDED | FTP and VO₂max are separate models with explicit credibility | [ADR 0002](../architecture/adr/0002-independent-estimators.md); no CP/FTP equivalence |
| D03 | OWNER-DECIDED | Whole-ride acquisition is the principal feasibility gate; M0 ends before code | [ADR 0003](../architecture/adr/0003-collection-feasibility-gate.md); first live slice only after approval |
| D04 | OWNER-APPROVED ARCHITECTURE | Two physical modules, logical contexts inside core | Avoid seven modules before actual implementation needs |
| D05 | PROPOSED | Room local persistence, Compose application screen, optional numeric field | Verify runtime OS/toolchain first; custom field UI is not arbitrary Compose |
| D06 | PROPOSED | Developer FIT replay early; product import/backfill later | Validate real datasets without adding import UI to 0.1 |
| D07 | PROPOSED | One authoritative estimate per unambiguous session, versioned 42-day recency-weighted trend, basic chart | Owner requests smoothing/history now; defaults require review |
| D08 | OPEN / BLOCKING ESTIMATORS | No automatic FTP or passive VO₂max equation yet approved | T05–T07 must resolve; cannot call manual-only product full 0.1 |
| D09 | OPEN / BLOCKING RELEASE | License choice (for example Apache-2.0 or MIT) | Preserve vendor notices; no license file until owner choice |
| D10 | PROPOSED | Conservative session recovery; no silent merging after ambiguous death | Partial recordings may need future FIT reconciliation |
| D11 | OPEN / BLOCKING LIVE VALIDATION | Actual Karoo OS/build, host binding longevity, background start behavior | T02 source evidence is insufficient to claim reliable recording |
| D12 | PROPOSED | Small agent work packages within existing T01–T09, stable shared contracts, one coordinator for integration | [Package plan](tasks/agent-work-packages.md); smaller task contexts and disjoint file ownership; optional concurrency, unchanged product scope and approval gates |
| D13 | OWNER-REQUESTED WORKFLOW | Project developer skill inspired by Ponytail's minimal complete changes, with TDD for domain behavior and appropriate checks for SDK/build/device work | [Developer skill](../../.agents/skills/oxywatt-developer/SKILL.md) supports T01–T09 packages and existing V scenarios; no separate TDD skill or application authorization |

## PR review corrections — Canvas v0.2

Owner requested corrections to all three review findings. These refine the draft; application implementation is still unapproved.

- R03/R08, T08, V15: interrupted/ambiguous/cold-attached sessions and linked recovery fragments are excluded from trend counts and weights; no automatic merging. A new UUID does not establish independence.
- R07/R08/R12, T03/T08, V16: persisted increasing analysis generations and newest-requested pointers select authoritative results; unavailable supersedes available, pending/failed requests have no fallback, and late completions cannot move the pointer backwards.
- N01/R03/R11, T03, V17: replace nominal-duration queue wording with event/payload hard limits, in-flight accounting, reserved control capacity, bounded loss reporting and fail-closed lifecycle recovery.

Changes after approval must record what changed, why, affected requirement/task/test IDs, and whether scope needs reapproval. No automatic GitHub issues, pushes or publication are part of this bootstrap.

## T01a authorization and contract decision

2026-11-10: owner replied “tak to jedziemy” to the explicit T01a + core/adapters architecture approval request. Approved: minimal Kotlin/JVM build, canonical input/time/profile/recording contracts and focused JVM tests (R01/R02/R11; partial V01/V02/V03). No Android scaffold or other package approval. Domain model contract v1 records signatures, units, nullability and epoch semantics before code. Sequence ordering and lifecycle effects remain T03 responsibilities.

JVM bootstrap uses Gradle 9.1.0 (supports installed JDK 25), Kotlin 2.3.20 (documented Gradle range includes 9.1), Java release/JVM target 17. Sources: [Gradle release](https://docs.gradle.org/9.1.0/release-notes.html), [Kotlin compatibility](https://kotlinlang.org/docs/gradle-configure-project.html). This is not an Android toolchain decision; T02 must resolve that matrix.

T01a verification: wrapper `:core:check` passed (7 JVM tests), including assertion red/green evidence for epoch separation and input validation; see task evidence. No device/scientific gate closed.

## PR #3 self-review corrections

R11/V13/T01a: restrict Kotlin to the Java 17 API with `-Xjdk-release=17`; JVM bytecode target alone left newer JDK API usage possible. Temporary Java 21 API probe compiled before and was rejected after the change. Ten JVM contract tests pass, with additional time-boundary/copy-validation/repeated-reading coverage. `elapsedSince` remains clock arithmetic, not a continuity guarantee. No source contract or Android/science approval changed.

The owner authorized T01b after T01a, then explicitly paused it to publish/review PR #3 before any T01b changes. Keep that package paused; this PR contains T01a and its review fixes only.

## Formatting and CI tooling approval

2026-11-10: owner accepted Spotless and explicitly requested a CI check. D14 (OWNER-APPROVED): use pinned Spotless 8.11.0 and ktfmt 0.64, Kotlin style (4-space block indentation), for core Kotlin and root/core Gradle Kotlin DSL. Add GitHub Actions push/PR formatting and JVM checks on JDK 25, preserving JVM/release 17. Scope and acceptance: [T01a-format](tasks/t01a-formatting-ci.md), supporting R11 and the JVM portion of V13; no new product requirement or application implementation approval. Sources: [Spotless plugin](https://plugins.gradle.org/plugin/com.diffplug.spotless), [ktfmt](https://kotlin.github.io/ktfmt/).

## CI build and reports extension

2026-11-10: owner requested CI tests and build. Extend D14 / T01a-format / R11 / JVM V13 with explicit `:core:build` after existing formatting and contract checks, and upload available HTML/XML test reports even on failure unless cancelled. Original CI passed on main (run 42910646933); updated workflow requires a new remote run. No application scope expansion.

## T01b resumption and synthetic replay evidence

2026-11-10: after PR #3 merged, owner explicitly resumed T01b (“to jedziemy T01b”). Scope: test-only deterministic canonical traces and independent expectations, R01/R02/R11 and fixture-level V01/V02/V03. Canonical v1 remains unchanged; no production collector, SDK/FIT decoder or Android implementation. [Task/evidence](tasks/t01b-synthetic-replay.md): six new tests pass, 16 total JVM tests; full source equivalence and lifecycle acceptance remain open. T01c requires its own approval.

## T01c developer FIT decoder

After PR #6 merged, the owner authorized the next package, T01c. Use fitdecode 0.11.0 (MIT) in the developer fixture verifier. It decodes a generated binary FIT stream and verifies the checked-in projection used by the JVM tests. The developer fixture verifies units, missing reasons, timer event order and file-record provenance for R01/R02/R11 and partial V01/V02. Real Karoo mapping and downstream checks remain open. See [T01c evidence](tasks/t01c-fit-replay.md).

## T02a diagnostic host

The owner approved T02a after PR #7 merged. Keep the existing Gradle wrapper and make the diagnostic app opt-in so JVM CI runs without Android setup. Pin AGP 9.0.1 and official karoo-ext 1.1.9. Use the sample's min SDK 23 and target SDK 34 as candidates until measured on the device. R02/R09/R11 and setup portions of V02/V11/V13 are tracked in [T02a](tasks/t02a-diagnostic-host.md).

## T02b diagnostic probe

After confirming the diagnostic launcher on Karoo 3, the owner authorized [T02b](tasks/t02b-karoo-probe.md). Observe ride states, channel availability and receipt timing on an extension service instance. Advertise FIT binding for observation without emitting FIT effects. R02/R09 and partial V02/V11 remain subject to device evidence.

## D15 — Simulation-first architecture proposal

2026-11-11. State PROPOSED. The owner requested a design review before production changes. [ADR 0004](../architecture/adr/0004-simulation-first-testing.md) specifies RideDataSource immediately before canonical envelope/session assignment, virtual acquisition time independent of playback speed, deterministic generators, lawful real FIT fixtures and separate SDK/device layers. [Work packages](tasks/simulation-first-development.md) add T01d/T01e/T02d and propose a selective T03 dependency amendment. V18–V22 extend traceability. T02 device acquisition and T05–T07 scientific acceptance require their own evidence. No implementation or new dependency was adopted in this review.

## D16 — Project PR workflow skill

2026-11-11. OWNER-REQUESTED WORKFLOW. Add [oxywatt-pr](../../.agents/skills/oxywatt-pr/SKILL.md) after the PR #9 title correction. Validate commit subjects and PR titles independently, perform self-review, and use the repository GitHub configuration. [Task/evidence](tasks/pr-workflow-skill.md). This skill supports existing authorization boundaries.

## PR #9 review corrections — D15

Source observations now precede Collector-owned session/envelope assignment. The proposed terminal callback acknowledges cancellation, EOF and errors after in-flight delivery drains. This closes the missing interruption signal and the self-cancellation deadlock in the initial proposal. V18 adds timer/input ordering at equal virtual timestamps. V19 adds two rides through one source and terminal lifecycle cases. T02c can run without T02d, and V22 evidence is scoped to each package's implemented capabilities. All architecture changes remain PROPOSED.

## T01d authorization

2026-11-11: owner accepted the simulation-first proposal and named T01d implementation (“no to jedziemy”). D15 architecture is accepted; only T01d implementation is authorized. No external test dependency is adopted. See [T01d](tasks/t01d-simulated-source.md). Other packages retain separate approval gates.

T01d completion: production adds only RideDataSource/SourceObservation; simulation support stays in JVM test sources, without dependencies or Android changes. Virtual acquisition uses a harness-owned timer queue and absolute playback-deadline hook. Source termination never emits a fabricated Idle. All 28 JVM tests and core build pass; scope and deferred Collector/hardware criteria are recorded in the task.

T01d PR #10 additional review: reject recursive virtual-clock advances to prevent time reversal; regression reproduced before the fix. Timer cancellation and exception recovery are covered. All 30 JVM tests pass; no scope or live feasibility change.

## T01e authorization

2026-11-11: owner requested PR publication and the next package, T01e, then supplied a private Karoo FIT. Authorizes local decoding and verification, not redistribution of the input or derived ride data. T01e branches from T01d while PR #10 is reviewed. See [T01e](tasks/t01e-fit-replay.md).

T01e software verification: strict developer export and lazy simulator bridge pass eight synthetic Python checks and 33 JVM tests with the private opt-in enabled (one explicit skip without it). Owner FIT passes CRC/timestamp checks and replays identically at all speeds; original file/projection/hash stay private. Public CI uses generated fixtures only, with no redistribution claim. See the T01e task for limitations and commands.

T01e additional review, 2026-11-11: reproduced and fixed platform newline/hash mismatch and unchecked manifest duration/count. Exact UTF-8 export plus fixture LF attributes preserve byte hashes; EOF validation rejects fabricated acquisition tails and count mismatches. Nine Python checks and 35 JVM tests (private opt-in enabled) pass. Scope remains T01e; see task evidence for streaming-validation limits.

## T02d authorization

2026-11-11: after updating main to merged PR #11, the owner accepted the proposed next package T02d ("no to jedziemy"). Scope: real SDK adapter mapping/lifecycle tests under fake 0.1.1, compatibility spike and test dependency isolation (R01/R02/R09/R11; V20/V22). Preserve probe behavior; no T02c/T03 implementation or hardware acceptance is authorized. [Task](tasks/t02d-karoo-adapter-tests.md).

T02d implementation/evidence: KarooRideDataSource normalizes metrics, recording states and configured profiles without changing canonical v1. Published SDK 1.1.9/fake 0.1.1 with Robolectric 4.17 pass 22 app test executions at API 32/34 plus plain mapper tests; core, debug assembly, lint and release dependency isolation pass. The public JitPack SDK selection is explicit and default GitHub Packages coordinates remain unchanged. Core-library desugaring and bounded Gradle memory address actual compatibility/build failures. Opt-in Android CI is manual only and has not run remotely. [Evidence](tasks/t02d-karoo-adapter-tests.md); no hardware gate closes.

T02d pre-publication self-review reproduced reentrant accept callbacks on API 32/34. Fail-closed rejection prevents nested delivery and preserves terminal acknowledgement after outer callback exit, without buffering or changing canonical v1 (V20). See T02d for red/green evidence.

## T03p — Diagnostic preview plan

2026-11-11. OWNER-REQUESTED PLANNING: after asking whether T03a–d will be visible on Karoo, the owner accepted the offer to plan a small separate preview package. [T03p](tasks/t03p-diagnostic-preview.md) / V23 specifies debug-only simulation/FIT → real Collector/admission/repository → read-only screen, with visible source origin, observed versus committed data and separate demo storage. Minimal shared fixture support and Android stream-reader compatibility are explicit dependencies; no runtime Python or private ride bundling. T03e live wiring still needs T02 acquisition acceptance. This records the requested plan, not T03a–d/T03p code or device-test completion.

## English language requirement

2026-11-11. OWNER-DECIDED: all UI, including diagnostic previews, project documentation, code comments, test names and contribution text must be in English. Conversation with the owner may be in Polish. Replace the Polish T03p sketch with English labels and decimal formatting; preserve resource-based strings for possible future localization only if requested. This changes language requirements, not implementation authorization or task gates. Historical owner quotations remain as originally recorded.

## T03a authorization and lifecycle contract

2026-11-11. OWNER-APPROVED: the owner requested the next package after merged PR #13. Implement T03a core lifecycle/identity/recovery, R02/R03/R07/R11 and V02/V03/V05/V09/V15/V18/V19. [Task](tasks/t03a-collector-lifecycle.md) records bounded effects/checkpoints, explicit versioned per-channel silence policy, observed-start versus partial fragments and new-epoch conservative recovery before implementation. T03c owns durable atomicity/idempotency; no Android/live/UI or later-package authorization follows.

T03a software evidence: bounded core lifecycle and checkpoint effects pass 20 new tests, including exact simulation/FIT replay equality at three speeds, repeated restarts, channel-specific gaps and fail-closed source/time validation. The cross-source Idle regression prevents falsely observed starts. Full core check/build passes (54 pass, one opt-in skip); no Android, database, telemetry buffering or publication changes. See [T03a](tasks/t03a-collector-lifecycle.md) for red/green evidence and remaining V04/T03 gates.

T03a pre-publication review reproduced checkpoint mutation on ID allocation failure and reuse of a known ambiguity-root UUID. Allocate/validate before mutation and reject known root/latest collisions; preserve pending recovery changes on retry. Both regressions now form part of T03a verification; no broader repository or live-slice scope is added.

## T03b authorization and admission contract

2026-11-11. OWNER-APPROVED after PR #14 merged: bounded admission/loss/flush for R03/R11, N01/V17. [Contract](tasks/t03b-bounded-admission.md) precedes code. One in-flight batch retains its charge until commit; bounded loss snapshots survive retries, and control exhaustion requires a new epoch with conservative lifecycle recovery. T03c → T03d → T03p is the later sequence; T03e requires T02 hardware acceptance. No later implementation is authorized.
T03b self-review and evidence: twelve new tests pass; fixed repeated batch application, empty flush and loss ranges surrounding later fragments after failing regressions. Preallocated loss metadata stays outside queue capacity. Full core suite passes (68 pass, one private-FIT skip); no hardware/persistence acceptance is claimed.

## T03c authorization and transaction boundary

2026-11-11. OWNER-APPROVED after PR #15: transactional input batches/checkpoints and recovery, R03/R07/R10/R12, V04/V05/V09/V12 and partial V14/V17. [Contract](tasks/t03c-transactional-inputs.md) precedes code. Use platform SQLiteOpenHelper with no new dependency instead of the conditional Room recommendation; exact retry tokens and revision checks prevent duplicate rows or stale state. Schema v1 has no historical production predecessor; unsupported versions fail without data deletion. T03d/e/p remain gated.
T03c evidence: 16 native file-backed SQLite cases pass on API 32/34, including actual SQLITE_FULL under a page ceiling and two concurrent repository writers. Self-review reproduced and fixed receipt replay before lifecycle and missing recovery effects on epoch change; full-storage cleanup now preserves the primary exception. Full Android/core/build/lint/isolation checks pass (56 app executions, 68 core passes and one private-FIT skip). See the T03c task for exact commands, first-schema migration limits and outstanding hardware/result gates.

## T03d authorization and contract

2026-11-11: owner approved T03d after PR #16 merged. [T03d](tasks/t03d-analysis-persistence.md) freezes additive v1 migration, idempotent generation requests, newest-only result reads and transactional whole-aggregate membership invalidation before code. Synthetic results only; T03p/T03e and physiology remain excluded.

T03d software evidence: shared schema v2 additively migrates populated frozen v1 DDL without changing any legacy row. Seven result-storage cases pass on both API 32/34, covering supersession, reverse completion, retry, rollback, concurrent allocation, slot isolation and migration. Full checks pass (70 app tests; 68 core passes, one opt-in skip). No trend mathematics, physiology or hardware acceptance; see T03d for exact evidence and development limitations.


T03p implementation authorized by the owner on 2026-11-11 after PR #17. Readiness: T03a–d contracts are implemented. Preview uses a dedicated application-scoped worker, separate demo database, bounded latest-value projection, and shared dependency-free simulator fixtures. Portable stream replay preserves exporter validation. No live acquisition, physiology or hardware acceptance is included. R02/R03/R07/R10/R11; V22/V23.


T03p software implementation (2026-11-11, owner-approved after PR #17): isolated debug-derived preview consumes actual T03a/b/c pipeline and schema v2. Shared test fixtures and stream FIT reader remain outside release. Received versus committed values, virtual ages, pending/loss, interruption and storage errors are inspectable. Last committed receipt time is explicitly distinguished from an unavailable durable transaction timestamp. See [T03p evidence](tasks/t03p-diagnostic-preview.md). V22/V23 software checks do not close the on-Karoo screenshot/device claim, T02 or live T03e.


2026-11-11: owner authorized T03p preview-only Karoo installation/launch, synthetic tests, screenshots, scoped fixes and PR publication after merged PR #18. No full T02c/T03e authorization follows. Preparation found no ADB device; local software verification passed with up-to-date tests. Installation and hardware claims remain pending. Existing controls cannot deliberately inject loss/storage errors; no fault panel will be added for screenshots. See [T03p readiness](tasks/t03p-diagnostic-preview.md).


2026-11-11 T03p connected-device follow-up: preview-only install and synthetic runs performed on identified Karoo. Owner-authorized scoped fix uses OffsetDateTime for exported FIT offset timestamps after an Android API 32 behavioral red; no physiological/live feature added. Distinct Activity recreation and force-stop recovery were verified separately. Permission-denied SIGKILL is not a process-death pass; no fault panel was added. [Device evidence](../evidence/t03p-karoo-2026-11-11/README.md) supersedes the earlier no-device status without closing T02/T03e.


2026-11-11: owner offered a real HR sensor and confirmed ready for a limited T02b probe continuation. Existing original APK only; no replacement installation or native recording initiated. Record presence/status and sampled receipt timing, without numeric HR, sensor identifiers or raw logs. No full T02c/T03e approval or gate closure follows. [Evidence](tasks/t02b-karoo-probe.md).


2026-11-11 T02b HR trial: owner confirmed transmitter off, then on. Existing probe showed unavailable/searching and later present. Keep sampled callback delivery intervals distinct from sensor freshness or action-to-reconnect latency; no original-probe restart, installation, pairing change, native recording or numeric HR read by the agent. Record these as partial V02/V11 evidence only; no change to the T02c/T03e gate. [Evidence](tasks/t02b-karoo-probe.md).


2026-11-11: owner explicitly requested postponing live tests until the end and continued simulator-backed work without a bicycle. Proposed next named package is [T04a](tasks/t04a-power-curve-engine.md): pure observed power-duration engine on confirmed intervals, R04/R07/R11 and software V06/V09/V13/V18/V19/V22. This narrows the dependency amendment to core calculations before T03e; it does not accept hardware feasibility, authorize T03e or choose physiology. T04b preprocessing/persistence/device projection and parent T04 live acceptance remain separate. Implementation awaits named T04a approval.


2026-11-11: owner approved named T04a implementation after PR #21 merged. Accepted software-only dependency amendment: pure confirmed-interval engine before T03e. Use one engine per session, exact candidate boundary search, compensated weighted integration and explicit bounded saturation. Numerical-tolerance ties choose earliest comparable start; epochs are not ordered by their local origins. [Contract](tasks/t04a-power-curve-engine.md). Hardware and T04b gates remain open.


T04a implementation/evidence: use direct compensated weighted integration rather than growing cumulative-energy subtraction to avoid cancellation/overflow. This has a documented bounded but potentially quadratic per-append high-rate CPU cost. Self-review fixed a publicly mutable shared duration list after a failing regression. Fourteen new tests pass, including an independent exact-grid oracle and four virtual hours; core 82 passes/one private skip. [Evidence](tasks/t04a-power-curve-engine.md). T04b must review actual preprocessing, persistence and integration workload before claiming a live curve.

2026-11-11, after merged PR #22: owner requested concrete T04b specification and authorized its publication, not implementation. Proposed named package [T04b1](tasks/t04b-persisted-curve.md) completes terminal synthetic persisted replay through saved preview curve before T03e. Reuse ordered T03a effects and T03d generation authority, extend scalar terminal codec with a typed curve rather than a second store or nine independently current slots. Hold uses persisted lifecycle timeout; confirmed horizons never extrapolate across process death. Revision-bounded pages/hash retain reproducibility; conservative pre-call work reservation addresses T04a's potentially quadratic dense-then-long cost. Incremental/live optimization is excluded. Proposed engineering defaults and software-only dependency amendment await T04b1 approval. Deferred T02c/T03e/device gates are not passed; older T02b HR probe and T03p synthetic device evidence do not verify current live acquisition.

T04b1 implemented after owner approval following merged PR #23: [terminal synthetic persisted curve](tasks/t04b-persisted-curve.md). Committed revision-bounded effects are converted with preview-silence-v1 hold/expiry to T04a; one typed T03d generation atomically stores all durations and partial/resource provenance. Existing preview reads saved results after reopen; synthetic curves cannot enter aggregate membership. Software evidence: core 90 passes/one private-FIT skip, debug 92 passes, preview 103 passes; builds/lint/release isolation pass. Dense scans have an explicit conservative pre-call work cap. No live T03e, device action, physiological model or private FIT read; T02c and parent T04 live acceptance remain open.


## T04b2 proposal — 2026-11-11

Owner direction: continue on simulator; live tests at the end, without closing hardware gates. After merged PR #24, measured wrapper pessimism separately from direct integration cost. Recommendation pending named approval: one bounded aggregate index with local weighted means and checked work charging, rather than raising the quadratic reservation cap or subtracting floating-point energy prefixes. Preserve existing slot/generation/readout and version algorithm/work provenance. T02c/T03e and parent T04 live acceptance remain open. See [T04b2 specification](tasks/t04b2-long-variable-scan.md).


## Approved T04b2 implementation — 2026-11-11

Owner approved [T04b2](tasks/t04b2-long-variable-scan.md) after specification PR #25 merged. The existing core/power now uses bounded persistent AVL range means and charged work-v2, with exact candidates/coverage/tolerance retained. Canonical hold-v1, the existing logical slot, scalar-v1/curve-v2, atomic newest-generation storage and durable preview readout remain in the same flow. Independent exact oracles and long synthetic speed/reopen checks provide software evidence; see task for final results and resource bounds. This replaces T04b1's conservative quadratic reservation for new calculations, without rewriting old records. No private FIT, live acquisition or physiological model; T02c/T03e and parent T04 live acceptance remain open.

## T05a proposal after PR #26 — 2026-11-11

Owner requested a concrete specification and authorized its PR publication, not implementation. [T05a](tasks/t05a-fixture-reproducibility.md) extends existing RunManifest/fixture support with rights/recipe/profile descriptors and independent replay expectations. Existing FIT byte manifests, replay hash semantics and generation storage remain authoritative; reject a parallel registry/store or generic experiment runner. Separate fixed-identity semantic comparisons from execution metadata. FTP and VO₂max profiles record missing/unresolved inputs without choosing equations or default physiology. A01–A07 are planned software acceptance, not passed evidence. T05b evaluation/sensitivity/go-no-go, T06/T07 method decisions and lawful independent references remain required. Continue simulator work without private FIT/device access; deferring T02c/T03e/parent T04 live checks does not pass them. Named T05a implementation approval remains pending.


## T05a implementation — 2026-11-11

Owner approved named T05a after PR #27 merged. Reuse explicit development event tables and nullable descriptor linkage in RunManifest, preserving legacy hashes. Rights validation checks declarations, not actual consent; current fixture admission supports synthetic inputs only. Separate FTP/VO₂max profile schemas retain missing inputs and model_not_approved without estimator code. Existing typed replay hashing, generation storage and release isolation remain authoritative. [Evidence](../evidence/t05a-software-2026-11-11/README.md). T05b protocol/sensitivity/go-no-go and later scientific/live acceptance remain open.


## T05b protocol proposal — 2026-11-11

[Canonical T05b specification](tasks/t05b-evaluation-protocol.md). Owner requested specification/publication only. PR #28 is merged and all four remote checks passed; local main advanced to dca3639 before this proposal. Proposed smallest named package: protocol review plus worked synthetic qualification/reporting exercise, no code/framework. Independent protocol-defined FTP and cycling CPET VO₂max references are required; CP is not FTP. No lawful paired dataset secured. Open decisions O1–O5 require explicit resolution before experiment admission; readiness does not select T06/T07 methods or admit a product. Named T05b execution approval is pending. Continue on simulator; no private FIT read or device action; postponed live gates stay open.


## T05b executed protocol exercises — 2026-11-11

Owner approved T05b after merged PR #29. [B01–B08 report](../evidence/t05b-protocol-review/README.md) completes the bounded documentation exercise: separate FTP/VO₂max estimands, ten invented qualification cases, participant split/freeze rehearsal, reconciled coverage/refusal/error arithmetic, conditional sensitivity and explicit O1–O5 decisions. Self-reviewed evidence is ready for owner review; it is not a physiological study. Both experiment admissions remain NO-GO; no lawful matched dataset, justified scientific thresholds/sample plan or method selected. T06/T07 retain independent research/selection and later implementation; no automatic authorization follows. T05 protocol/reproducibility deliverables are now recorded, while parent scientific acceptance and deferred T02c/T03e/parent T04 live gates remain open.


## CI plugin repository repair — 2026-11-11

Owner requested repair of main run 43084264896. Add Maven Central before Plugin Portal in settings plugin management so plugin transitive dependencies do not rely solely on the Portal endpoint. Root project repositories apply to project dependencies, not plugin classpaths. Retain all pinned versions and existing CI checks; verify with an empty Gradle user home. This is a tooling correction under [T01a-format F03/F04](tasks/t01a-formatting-ci.md), with no application or architecture change.


## T06a scope proposal — 2026-11-11

[Named T06a scope](tasks/t06a-ftp-method-audit.md) defines a bounded primary-source FTP audit after merged T05b PR #30. F01–F08 map R05/R07 (plus input/privacy R02/R10) to V07/V09 and conditional V02/V12/V18/V19: search log, equation/protocol/population/reference audit, current-input compatibility, conditional sensitivity, rights/data availability and a reviewable recommendation. Named audit execution approval is pending; this specification chooses no method. O1–O5, experiment admission, separate T06b implementation and later live gates remain explicit. T07a stays independent. No application code, private FIT, dataset download, device action or new framework.


## T06a executed audit — 2026-11-11

Owner approved T06a after specification PR #32 merged. [F01–F08 report](../evidence/t06a-ftp-method-audit/README.md) records the bounded primary-source audit, source-access/correction limits, input compatibility, conditional sensitivity and FTP O1–O5 decisions. Recommendation is to retain model_not_approved for automatic FTP from ordinary rides; no audited candidate qualifies on present evidence. An optional controlled-protocol investigation needs a separate scope decision and cannot silently replace ordinary-ride intent. No method, dataset, estimator or experiment is admitted; T06b and independent T07a remain separate. Source numerical results are centralized in the report, not new product accuracy thresholds. R05/physiological V07 and later live acceptance remain open.


## T07a executed independent audit — 2026-11-11

Owner authorized T07a following T06a; PR #33 merged during work and local main/branch updated. [G01–G08 report](../evidence/t07a-vo2max-method-audit/README.md) centralizes primary equations, protocol/population/reference and rights/access findings, input compatibility and conditional sensitivity. Recommendation: retain model_not_approved for ordinary-ride VO₂max on present evidence. VO₂max O1–O5 remain unresolved/blocked; no method, experiment, dataset or T07b implementation admitted. Any optional controlled-protocol direction requires a separate scope decision. FTP remains independent; R06/physiological V08 and deferred T02c/T03e/parent T04 live acceptance remain open. No application code, private FIT, dataset download, device action or framework.

## Owner direction: prioritize within-person change — 2026-11-11

Owner prioritizes useful trends over precise absolute laboratory agreement for R05/R06/R08. [Requirements](../product/requirements.md) record this intended use; [validation strategy](../algorithms/validation-strategy.md) separates change tracking from absolute agreement. T05b O2 is narrowed, with numeric criteria still open. Next specification may define an explicitly labeled exploratory fitness trend; no method/estimator is approved. Repeated physiological references remain necessary for physiological change claims; smoothing and cross-sectional agreement alone do not establish longitudinal validity.


## T08a1 specification proposal — 2026-11-11

PR #34 was verified merged (audited head bfaff35ba0725042dff2e3a7d45dfb532edcfe46, four successful checks); local main advanced to c1526d9 with no unrelated changes. Owner authorized preparing/publishing this specification, not its execution or method selection.

Propose [T08a1](tasks/t08a1-power-hr-trend.md) under existing T08a: synthetic-only comparison of fixed-HR-band power and local interpolation at a frozen HR anchor, raw session results and a fixed-baseline development report using existing replay/storage/authority. Recommend A as descriptive reference and B as comparator, subject to review; accept neither automatically. This refines the owner's trend priority without claiming VO₂max/FTP, stable bias or physiological validity. D07/trend-v0 numeric defaults are not adopted. T07/T07b, T08b/c and T02c/T03e/parent T04 remain separately gated. No new store, manifests, framework, private data or hardware requirement. H01–H07 execution acceptance is planned, not passed.


## T08a1 execution authorization — 2026-11-11

Owner explicitly approved execution after specification PR #35 merged. Scope is the [T08a1 H01–H07](tasks/t08a1-power-hr-trend.md) synthetic-only software experiment, independent oracles, persisted replay/reopen and development report. No production method/estimator, product chart, participant experiment or live gate is authorized. Local main advanced to c2f5a81 with a clean working tree.


## T08a1 executed software experiment — 2026-11-11

Owner approved [T08a1](tasks/t08a1-power-hr-trend.md) after PR #35 merged. [H01–H07 evidence](../evidence/t08a1-power-hr-trend/README.md) records the synthetic A/B experiment through actual committed replay, scalar-v1/reopen, newest authority, fixed-baseline/raw reports and fault/cohort/resource checks. Ten new core tests and ten API 32/34 preview executions pass; full core 117 passes/one private-FIT skip, debug 92/preview 116, build/lint/release isolation and final focused checks pass. No production method/estimator, chart, schema, store or manifest was added.

Both candidates reproduce injected observational changes but show confounder-driven false directions; neither is selected for physiological interpretation. Software H01–H07 does not close O1–O5, R05/R06/physiological V07/V08, T07/T07b, T08b/c or deferred T02c/T03e/parent T04 live gates. No participant data or hardware evidence. Smoothing and legacy trend-v0 numeric defaults remain unapproved for this route.


## T08a2 qualification and pilot-readiness proposal — 2026-11-11

[T08a2](tasks/t08a2-comparable-observations.md): Owner authorized specification/publication after T08a1, not implementation, method selection or participant research. PR #36 was verified merged at 31b43adaff60a0e68ceb163a3bc0149815f3a33f and local main fast-forwarded with a clean tree. Propose a documentation/evaluation-design package rather than another synthetic-only expansion or a forced A/B winner.

Specification/publication only is authorized; named execution awaits owner approval. N, windows, HR/drift thresholds, meaningful change, baseline horizon and smoothing remain open with resolution paths. No lawful dataset admitted; real-data/scientific pilot is NO-GO. T05b O1–O5, physiological R05/R06, T02c/T03e/parent T04 live gates and T08b/c remain open. No bike, Karoo or private FIT required.


## T08a2 executed qualification review — 2026-11-11

[Task/evidence](tasks/t08a2-comparable-observations.md): After owner merged PR #37 and explicitly approved T08a2, executed the documentation-only I01–I07 review. Decision: document-design deliverable ready for owner review, real-observation pilot NO-GO pending lawful source/context and separately authorized acquisition; frozen evaluation and physiological method/claims also NO-GO. No code, method selection or participant research follows automatically.

Real-data/scientific admission remains blocked; N, qualification thresholds, meaningful change, baseline horizon and smoothing remain unresolved without defaults. T05b O1–O5, T02c/T03e/parent T04 and T08b/c remain open. No new framework, storage, manifests or UI.


## Public-data discovery follow-up — 2026-11-11

[Search findings](../evidence/t08a2-comparable-observations/README.md): Owner authorized metadata/documentation search and requested assessment of age/sex/mass. Recommend Salford four-rider material for a later bounded structural audit, subject to a separate decision lifting the earlier participant-download restriction. No raw records, implementation, method selection, participant contact or publication performed.


## Authorized Salford structural review — continuation 2026-11-12

[Audit evidence](../evidence/t08a2-comparable-observations/README.md): Owner explicitly approved public Salford four-rider archive download and local structure/quality audit. Acquisition/inspection executed outside Git; no other archives or participant contact authorized. Decision: retain raw source, reconcile timing/date/alignment before proposing any bounded development analysis; current comparative and physiological gates remain NO-GO. No private rides or app changes. Owner subsequently authorized report-only PR publication; no merge or later analysis approval follows.


## 2026-11-12 — Salford timing hypothesis remains distinct from canonical time

Owner authorized concrete inspection and documentation on the retained named archive. [T08a2 evidence](../evidence/t08a2-comparable-observations/README.md#source-specific-timealignment-inspection--2026-11-12) now verifies that stored duration formulas multiply count by an interval. Ratio agreement is therefore not independent evidence for actual clocks. Same-date/equal-extent columns support only a conditional index-pair hypothesis (711 at 5 s, 7 at 1 s), not synchronization or observed ride boundaries.

Recommendation: next investigate source-index availability with disclosed nominal-time assumptions and all exclusions, retaining records/coordinates outside Git. This is existing T08a2 discovery; no application/importer/replay/A/B or new implementation ID needed for that report. Comparative pilot remains NO-GO; numeric qualification, baseline/smoothing and physiological gates remain unresolved. PR #39 was verified merged and local main updated; its merge grants no next-experiment/publication permission. No further PR merged or published here.


## 2026-11-12 — Execute authorized Salford availability summary

Owner approved the preceding report-only proposal. [Actual evidence](../evidence/t08a2-comparable-observations/README.md#executed-source-index-availability-report--2026-11-12) retains all source dispositions and the 718-column subset, split by nominal grid. Numeric material is abundant, but positive-HR availability and marginal distributions do not establish synchronization, independent visits, context, stable windows or physiological repeatability. Decision: preserve pilot NO-GO; seek contemporaneous source timing/export/artifact evidence before proposing stronger use. No repair, application/import/replay/A/B or publication authorized/performed in this continuation.


## 2026-11-12 — Bound Salford source-documentation conclusions

Owner approved the proposed documentation review. [Source matrix](../evidence/t08a2-comparable-observations/README.md#executed-source-recordingexport-semantics-review--2026-11-12) independently confirms the paper's nominal 5 s statement while retaining the workbook's 1 s evidence. Official SRM storage/stop/export descriptions are model/version-dependent, without an established Salford device/configuration/transformation chain; no sentinel or clock reconstruction becomes verified. Decision: stop archive-only comparable-pilot qualification pending source-linked timing/settings/row evidence. A deliberately assumption-limited future A/B experiment needs its own concrete named review/approval; none authorized or executed here. No source contact, other participant archive, code or publication. Useful within-person trend remains an unmeasured goal, with scientific/live/product gates unchanged.


## 2026-11-12 — Prepare T08a3 with a support-first numerical gate

Owner requested preparation of the proposed bounded Salford experiment package. [T08a3](tasks/t08a3-salford-index-ab.md) is checked/reserved as the next unused subdivision; no execution/publication approval inferred. Recommendation: approve named support discovery first, delivering per-column support/refusals and an evidence-backed numerical-plan proposal. Require an accepted complete freeze and explicit A/B execution scope before outputs, rather than transplanting synthetic parameters. All archive material is exploratory development; fixed primary workbook/stratum and no fallback prevent favorable-result selection. Reconstructed timing remains an assumption, not canonical or physiological acceptance. No numeric policy/model, new acquisition/contact, app implementation or T08b/c change authorized.


## 2026-11-12 — Complete approved T08a3 support discovery with numerical NO-GO

Owner approved the named support unit. [Evidence](../evidence/t08a2-comparable-observations/README.md#t08a3-executed-support-discovery--2026-11-12): all within-stratum column pairs share some observed HR, yet support overlap and whole-record distributions differ; fixed primary/no fallback retained. A support-only minimax geometry yields 115 bpm with 112–118 bpm neighborhood, but 2–729 rows per column and unresolved time/artifact/segment policy prevent a complete J04 freeze. Decision: record J01–J03/J08 complete, J04 NO-GO/not frozen, J05–J07 unperformed/unapproved. No invented A band/windows/fit defaults, no A/B or app changes. A simpler raw-row question would need a separately reviewed estimand/scope; current qualified/comparative/physiological gates remain open.


## 2026-11-12 — Authorize report PR publication

Owner explicitly requested a PR containing the completed T08a2 timing/availability/source reviews, T08a3 package and approved support-discovery results. Publish aggregate documentation only, preserving external source/artifact privacy and all numerical/scientific/live gates. No A/B execution, new data/contact, application implementation or merge authorized. Earlier local-only statements record prior phases and do not override this explicit publication request.


## 2026-11-12 — Propose a distinct finite stored-row estimand

OWNER-REQUESTED PLANNING, not execution approval. Reserve unused [T08a4](tasks/t08a4-salford-exact-hr-rows.md) after checking backlog/work packages. Recommend exact-HR conditional row means and complete same-level primary-column contrasts, retaining every recorded positive level instead of choosing the 115 bpm support proposal or inventing A/B windows/fit policies. No scalar across HR levels, outcome-selected subset, cleaning or temporal/physiological claim. Equal-index pairing, equal row weights and arithmetic means are explicit development assumptions. Named owner acceptance/execution must precede all HR-conditioned power calculations. T08a3 qualified-segment numerical freeze remains unchanged. No audit rerun, data processing, app change or publication performed.


T08a4 execution authorization (2026-11-12): owner explicitly accepted the complete `salford-exact-hr-rows-v1` proposal and approved its local numerical execution with K01–K06 checks. Development assumptions remain assumptions; no original A/B, application code, physiological admission or Git publication authorized.


## T08a4 executed stored-row description — 2026-11-12

Owner explicitly approved the complete T08a4 configuration and numerical execution. [Aggregate results and verification](../evidence/t08a2-comparable-observations/README.md#t08a4-executed-exact-hr-stored-row-description--2026-11-12): fixed-primary 197 columns, all 201 exact HR levels, 15,189 raw means (2,271 one-row) and 1,074,462 same-level differences (187,894 with a one-row side); every unavailable cell retained. Equal-index pairing remains assumed, weights are equal stored rows and artifacts remain uncleaned. No anchor, A/B, qualified segment, cross-HR scalar, trend or physiology. Independent source/rational checks and full final rerun provide report-only evidence; exact data/scripts/results retained outside Git. T08a3 J04–J07 and all live/scientific/product gates unchanged. No application code authorized. Subsequent report-publication authorization is recorded in the T08a4 task.


T08a4 publication authorization (2026-11-12): owner explicitly requested commit, push and PR for the nine scoped documentation files. Earlier local-only statements are historical snapshots. Publish aggregate evidence/specification only; detailed data/scripts/results stay outside Git. No merge, further analysis, application implementation or physiological gate approval.


## T08a5 approved 115 bpm stored-row descriptor — 2026-11-12

**Authorization/freeze snapshot; completed execution evidence follows below.**

Owner approved the described exact-at-115 / nearest-bracket linear interpolation variant, now reserved as [T08a5](tasks/t08a5-salford-anchor115.md) after checking the unused ID. Freeze the full rules and contributor endpoints before numerical execution. One output per fixed-primary column; direct/interpolated methods, counts, ranges and zero/quality flags stay explicit. Pairing and local linearity remain development assumptions, no A/B/trend/physiology or app implementation. L01–L06 define source/report arithmetic, complete denominators, independent checks, rerun/current-input/no-fallback/privacy evidence; pending execution. No new acquisition/contact or publication authorized; T08a3 and all live/scientific/product gates unchanged.


## T08a5 executed 115 bpm descriptor — 2026-11-12

[Executed results and verification](../evidence/t08a2-comparable-observations/README.md#t08a5-executed-115-bpm-stored-row-descriptor--2026-11-12): all 197 fixed-primary outputs available, 188 exact and nine interpolated, 206 HR nodes and 3,226 actual source-row contributors. Seventeen columns have a one-row used point; 132 include Power-zero in a used point, all retained. Complete independent source/rational checks, full byte-identical rerun and current/no-fallback/interruption checks PASS. Exact versus interpolated evidence remains explicit; local linearity, index pairing, artifact and context limits unchanged. L01–L06 report/source evidence only, no original A/B, chronological/physiological trend, app change or Git publication. Detailed scalars/contributors/scripts remain outside Git; all live/scientific/product gates stay open.


## T08a6 approved single-row influence diagnostic — 2026-11-12

**Authorization/freeze snapshot; executed evidence follows below.**

Owner approved the described [T08a6](tasks/t08a6-salford-row-influence.md) diagnostic before ID reservation. Freeze all used T08a5 rows/nodes/weights/methods, omit each used row once without altering source, record exact W changes or required-node-empty refusal and complete per-column envelopes. M01–M06 require independent recomputation, full unavailable/partial denominators, deterministic rerun/current-input/no-fallback/interruption and privacy checks; execution pending. This is deterministic sensitivity, without physiological uncertainty or arbitrary adequacy thresholds. Recommend ending the present fixed-table numerical sensitivity route here, then deciding a separately scoped timing/context evidence route. No publication or further automatic experiment sequence authorized.


## T08a6 executed single-row influence — 2026-11-12

[Actual results and verification](../evidence/t08a2-comparable-observations/README.md#t08a6-executed-single-row-influence-diagnostic--2026-11-12): all 3,226 deletions enumerated, 3,204 numeric and 22 required-node-empty refusals; all 197 envelopes accounted for (180 complete, one partial, 16 all-unavailable). Exact independent full-recomputation checks, byte-identical rerun and current-input/no-fallback/interruption checks PASS. Deterministic sensitivity is not calibrated uncertainty or physiological repeatability; no adequacy threshold, cleaning or ranking. M01–M06 source/report only. Recommend ending this fixed-table numerical sensitivity route and deciding a separately scoped timing/context evidence route. Detailed W/identities/scripts stay outside Git; earlier local T08a5 work and all scientific/live/product gates preserved. No publication authorized.


## T08a5/T08a6 publication authorization — 2026-11-12

Owner explicitly requested a PR for the completed T08a5 and T08a6 documentation. This authorizes commit, push and publication of the ten scoped Markdown files, including both task specifications, aggregate results, verification and synchronized references. Earlier no-publication statements describe their preceding execution stages. Detailed source/column/row/Power values, research scripts and complete result tables remain outside Git. No merge, new numerical experiment, source acquisition/contact, application implementation or physiological/product admission authorized.

Publication self-review covers the complete diff and both new tasks: fixed source/115-bpm anchor/method/endpoints, exact versus interpolated evidence, single-row and zero flags, complete 3,226-deletion/197-envelope denominators, unavailable versus zero and partial envelope labels, independent/rerun/current-input/no-fallback evidence, claim limits and privacy. Ten Markdown files only; no raw participant records, dates/notes, private contributor identifiers, local research tools/results, credentials or application code staged. Relative-link/anchor checks (314), requirement/validation and L01–L06/M01–M06 traceability, new-file whitespace and `git diff --check` PASS. No application/hardware tests rerun for documentation-only publication; actual external source/report checks remain the execution evidence. Verify remote PR head/base and CI separately after publication.


## 2026-11-12 — Update the original diagnostic to the current adapter

Owner connected Karoo by USB and asked about updating the installed version. [Read-only baseline and update evidence](tasks/t02b-karoo-probe.md#current-adapter-diagnostic-update--2026-11-12) confirms the original probe remained installed. Rebuilt existing cf12e69 code and linted it, matched signing certificates, installed with `adb install -r`, verified installed binary bytes and launch/host connection/Idle. No new application behavior implemented; this is existing T02a/T02b setup verification, not authorization or completion of T02c/T03e. Keep 0.2.0/2 label ambiguity explicit through hash/revision. Numeric channels, lifecycle/long-run acquisition and persistence require their own evidence. No ride start or data publication performed.


## 2026-11-12 — Preserve current-probe trainer evidence with bounded claims

After the owner's trainer session and USB reconnection, [T02b evidence](tasks/t02b-karoo-probe.md#current-adapter-owner-trainer-session-retained-log-tail--2026-11-12) records actual current-adapter power/HR/cadence presence and manual pause/Idle/FIT-cancellation in the retained log tail. Owner-reported riding time is about one hour; available logs span only 20 min 50.113 s and lack recording/binding start. Do not interpret log truncation as proof of an acquisition failure or retained status counts as complete callbacks. This improves partial V02/V11 evidence without passing full T02c/T03e, numeric/synchronization or persistence gates. No FIT/private ride access or physiological inference. Preserve private raw logs and aggregate evidence; no publication authorization inferred from USB reconnection.


## 2026-11-12 — Check one saved owner FIT through public USB storage

Owner asked the agent to check the saved file or request it if needed. [Single public-folder FIT check](tasks/t02b-karoo-probe.md#owner-authorized-saved-fit-check--2026-11-12) copied only the uniquely newest-modified file, verified CRC/length and inspected original file-time/timer/session/channel availability. Native file covers approximately the owner-reported hour, while diagnostic logs retain only the tail; these are distinct evidence sources. No SDK history API/private storage scraping, GPS/profile output, other ride contents, canonical replay, physiology or publication. Retain the private file/report/script/provenance outside Git, publish only aggregate source evidence after separate authorization. T02c/T03e/parent live T04 remain open.


## T02c1 standstill diagnostic increment approved — 2026-11-12

Owner asked for progress that does not require another full workout, deferring long-run verification. [T02c1](tasks/t02c1-standstill-diagnostics.md) implements the existing source-backed live screen and bounded private timing/status report, not live Collector/database integration. Numeric readings display only; no new source, schema, physiology or SDK pin. P01–P06 cover missing/zero, report durability/privacy/bounds/errors, UI/source ownership, existing software/isolation checks and optional short device smoke. Parent T02c/T03e/T04/scientific gates remain open; no publication authorized. This is an observability slice, not a relaxation of full acquisition acceptance.


## T02c1 implemented and checked on standstill Karoo — 2026-11-12

[Actual scope and P01–P06 evidence](tasks/t02c1-standstill-diagnostics.md#execution-evidence--2026-11-12): existing source-owned real-value screen, receipt ages/missing reasons, callback counts and bounded private timing/status report implemented. Values display only; report excludes readings/profile/GPS. Zero/missing, reopen, storage/error/limit, queued-plus-in-flight overflow and Activity tests PASS; full debug 106/preview 130 PASS, unchanged core check cached 117 passes/one skip, build/lint and isolation PASS. Installed 0.3.0/code 3 on k24/API 32 and inspected connected/Idle UI plus private report after HOME/reopen. No full workout or native recording, no complete lifecycle/resource/scientific gate. Earlier local T02b/FIT evidence preserved, no publication performed.


T02c1 owner feedback/publication (2026-11-12): owner confirmed the installed live screen displays actual sensor readings and requested a PR plus a new-session prompt. Commit/push/PR cover scoped code/tests and aggregate device/FIT documentation only; private inputs/reports/screenshots/APKs stay outside Git. This feedback does not close full T02c/T03e/T04 or numerical/scientific acceptance; no merge or additional implementation authorized.


## 2026-11-12 — Propose early T03e1 diagnostic canonical persistence

Owner requested a complete next-slice proposal without another full workout. [T03e1](tasks/t03e1-live-diagnostic-persistence.md) is reserved after an unused-ID search, **not approved for implementation**. Recommend a limited ADR 0003/0004 ordering exception: reuse existing adapter → bounded admission → lifecycle → InputRepository in the diagnostic before completing T02c. Full T03e/product reliability and parent T04 stay gated. This avoids treating T02c1's metadata report as canonical storage or creating a parallel Collector.

Concrete decision includes shared receipt/admission/timer gate plus one lifecycle/commit worker, new epoch per source run, five-second engineering silence, existing N01 admission limits, frozen idempotent retry at 1 s then 5 s, private versioned acquisition metadata, live-only 32 MiB main SQLite ceiling and honest journal/disk/unknown-tail limitations. E01–E09 specify deterministic software/real-SQLite checks; E10 is an optional short Idle persistence comparison. No full training required; no device/resource/scientific gate passed. Approve the named package before application edits; routine steps then need no repeated scope question.

Read-only Git/GitHub check: local tree initially clean, local/remote main 429495a; repository identity paulnroll; PR #43 merge/head/time and four SUCCESS checks confirmed. Main run 43237965107 completed SUCCESS at merge SHA. Installed 0.3.0 remains the precommit binary documented in T02c1, not a build from that merge. No private FIT/evidence opened, no code/device/commit/push/PR/merge action.


T03e1 owner authorization (2026-11-12): owner explicitly approved the specified diagnostic-only implementation, policies and ordering exception. Earlier proposal status is historical. Full T02c/T03e/product reliability, live T04 and science remain open; no installation/publication/merge approval inferred.


T03e1 local implementation (2026-11-12, owner-approved): [actual structure and behavioral evidence](tasks/t03e1-live-diagnostic-persistence.md#implemented-structure-and-policy-refinements--2026-11-12) wires the sole real adapter through existing admission/lifecycle/InputRepository. One stamp/admission gate and one worker preserve timer cuts, exact retry, shared N01 bounds and loss-only drain; new epochs/clock origins, private versioned provenance and live-only 32 MiB main SQLite cap are explicit. Readout distinguishes received/current-run inputs from acknowledged commits and shows pending/loss/restart/storage states. Synthetic preview and analysis authority remain isolated. App is 0.4.0/code 4 locally, not installed. See task for final verification results; E10 and full T02c/N02/T03e/live T04/science remain open. No publication/merge.


T03e1 final software verification: debug 138 PASS, preview 162 PASS; core check PASS with unchanged cached 117 passes/one private-FIT skip. Builds/lint and release/preview isolation PASS (4 min 40 s). E01–E09 software evidence is recorded in the task; E10 NOT RUN. Local 0.4.0/code 4 APK is not installed; existing 0.3.0 device provenance is unchanged. Full T02c/N02/T03e/live T04 and science remain open. Changes stay local/uncommitted/unpublished.


T03e1 E10 short hardware check (2026-11-12): owner authorized installation/check after software completion. [Actual evidence](tasks/t03e1-live-diagnostic-persistence.md#e10-authorized-installation-and-short-karoo-check--2026-11-12) confirms matching-signer in-place 0.4.0/code 4 update on k24/API 32, exact installed prepared-APK hash and Connected/Idle zero-power/cadence plus unavailable HR. Screen received 213 / committed 203 / pending 10 matches SQLite revision 20 exactly; revision 21 retains all 213 unique observations, one epoch, zero sessions/analyses. HOME/reopen keeps the process and one source-start marker; timing/status report stays separate. E10 limited PASS supersedes earlier not-run/not-installed status. Raw SQLite/profile/report/screenshots/identifiers/timestamps stay private outside Git. No native ride or FIT replay; full T02c/N02/T03e/live T04 and science remain open. No publication/merge.


T03e1 publication authorization (2026-11-12): owner requested commit/push/PR for the completed 29-file diagnostic slice and a next-session continuation prompt. Aggregate E10 evidence may be published; private artifacts/profile/identifiers/acquisition timestamps and APKs remain outside Git. Merge/release and further native recordings/new implementation slices are not authorized. Next recommended planning step is a minimal short standstill persisted recording/pause/resume/local-end verification package, with unused ID check and named device-scope approval before execution; full T02c/T03e/resource/science gates remain open.


## T03e2 short persisted lifecycle proposal — 2026-11-12

Read-back with repository GitHub identity paulnroll confirmed PR #44 MERGED, unchanged head ca5f7e0, merge 7e32e0f, four successful checks and no reviews/issue/inline comments. Initial working tree was clean; fetched origin and fast-forwarded main from 429495a, then created local docs/t03e2-standstill-lifecycle. No publication or merge action in this session.

Unused-ID search preceded reservation of [T03e2](tasks/t03e2-standstill-lifecycle.md). Recommendation: one owner-operated stationary native recording with manual pause/resume and observed Idle, using the existing T03e1 pipeline and installed 0.4.0 pre-commit binary. L01–L06 specify controls/session/segments, conditional silence/flush oracles, revision-matched counters and consistent private SQLite read-back. No data clear, reinstall, forced teardown, second source/storage system, FIT access or physiological work. Native recording and package execution await owner decision because earlier E10 approval covered Idle only. Planning is authorized and complete subject to documentation checks; hardware results remain NOT RUN. Broader hardware gates remain unchanged.


T03e2 owner authorization (2026-11-12): owner approved the specified single stationary lifecycle verification and private canonical evidence inspection. Execution may proceed within its bounded procedure; earlier pending-approval status is historical. No publication, reinstall, additional ride or broader acceptance follows.


T03e2 executed trial (2026-11-12): [actual results](tasks/t03e2-standstill-lifecycle.md#executed-stationary-trial--2026-11-12) are PARTIAL because native auto-pause changed the controlled manual procedure. Actual persisted Idle → Recording → Paused → Recording → Paused → Paused → Idle produces one OBSERVED_START/ENDED_LOCALLY session with segment indices 0/1, same epoch and no ambiguity/interruption; analyses remain zero. Final screen 2768 received / 2760 committed / 8 pending / zero loss/rejected matches revision 253 exactly; revision 257 retains all earlier screen receipts. Integrity/foreign-key/session-effect checks and unchanged source/process markers PASS. Hardware silence boundary is not exercised. Raw evidence remains owner-only outside Git; installed pre-commit APK provenance unchanged. No code, setting change, second recording or publication. Optional manual follow-up with temporarily disabled/restored native auto-pause is specified in the task and requires separate approval; broader gates remain open.


T03e2 manual follow-up authorization (2026-11-12): owner explicitly approved one additional stationary trial with temporarily disabled/restored native auto-pause, as specified in the existing T03e2 amendment. Prior partial evidence remains unchanged. No reinstall, code, FIT access, broader matrix or publication authorized.


T03e2 approved manual follow-up (2026-11-12): [actual extended-trace evidence](tasks/t03e2-standstill-lifecycle.md#executed-manual-follow-up--2026-11-12) verifies one additional observed-start/local-end session with manual-only pause logs, segment indices 0/1/2 and no ambiguity/interruption. Owner reported a double click and requested repeating the pause in the same recording; all controls remain retained. Original exact two-segment procedure stays PARTIAL; actual manual persistence/ordering/paused exclusion PASS. Receipt-monotonic hold lower bounds ≥15 s / ≥10 s / ≥15 s verified. Current-epoch screen 30 received = 30 committed, pending/loss/rejected zero, matches revision 313; lifetime 3524 rows are not run-local counts. Integrity/reopen and unchanged source/epoch markers PASS, analyses zero; hardware silence boundary not exercised. Owner confirmed auto-pause restored. Same installed pre-commit APK; private manual-follow-up evidence separate, no code/new build/FIT access/publication. No third trial proposed; broader device/scientific gates unchanged.


T03e2 publication authorization (2026-11-12): owner explicitly requested GitHub publication of the six scoped documentation files with aggregate trial results. Commit/push/PR authorized; earlier no-publication statements are historical. Private evidence/profile/identifiers/times/APKs stay outside Git. Merge/release and further native recordings/device scope remain separate.


## T02c2 proposal after merged PR #45 — 2026-11-12

PR #45 is confirmed merged at fb810cf (four successful checks, no review/comments); clean local main fast-forwarded safely. [T02c2](tasks/t02c2-short-background-check.md) is reserved after an unused-ID check: proposed verification-only visible 30 s → native page 45 s → verified display-off 45 s → visible 30 s during one stationary recording. Require a present already-paired channel, preferably HR; T03e2's missing-channel manual trial cannot establish present delivery in the background. B01–B06 cover phase evidence, committed receipt counts/gaps, same epoch/source/session, current-epoch counters and private SQLite consistency. Owner handles sensor wake, auto-pause disable/restore and native buttons. No new code, workout, source/repository or ordering exception. Named execution approval pending; no device action or publication in this planning step. USB/charging/ADB limits remain explicit; full T02c/T03e, residency/fault/resource/live T04 and science gates stay open.


## T02c2 deferred; diagnostic T04b3 proposal — 2026-11-12

Owner requested skipping T02c2 now and continuing development, with possible later return. Record the test as owner-deferred/NOT RUN; earlier device evidence retains its limited scope. [T04b3](tasks/t04b3-live-diagnostic-curve.md) proposes the next complete software slice: explicit latest-ended-session calculation using existing committed replay/engine/AnalysisRepository and a durable diagnostic nine-duration readout. Exact live policy support, distinct real provenance/cohort and codec compatibility, canonical-priority cooperative work on the same worker, cancellation/cap/newest-result safeguards and C01–C08 acceptance are specified. No second Collector/repository system, private FIT, physiology or smoothing. The limited diagnostic T04 ordering amendment and implementation await named approval; full T02c/T03e/product live T04, hidden/screen-off/resources and science are not accepted. No device action, application code or publication in this planning step.


T04b3 owner authorization (2026-11-12): owner approved the specified software implementation, including its limited diagnostic ordering amendment. T02c2 remains deferred, broader hardware/scientific gates open. No installation/private-data evaluation/publication inferred.


T04b3 local software completion (2026-11-12, owner-approved): [implementation/evidence](tasks/t04b3-live-diagnostic-curve.md#final-verification-and-disposition--2026-11-12) delivers explicit latest-ended diagnostic curve calculation/save/readout through the existing worker and repositories. Shared stepped replay, exact live policy and real-origin codec/slot, canonical priority/cancellation and cap/newest-result safeguards are verified with synthetic inputs only. Final full debug 170 PASS; full preview 192 PASS before the final cancellation cleanup, followed by 54 focused preview passes; core check/build 120 passes/one private-FIT skip cached, build/lint/format/isolation PASS. Version 0.5.0/code 5 built locally, not installed. No private data/FIT/device analysis or publication. T02c2 remains deferred; full acquisition/resources/product live T04 and physiology remain open.


T04b3 installation/publication authorization (2026-11-12): owner requested same-signer in-place 0.5.0 installation and commit/push/PR, with code review first. Review reproduced/fixed pending-control selection of the preceding session; 172 debug/196 full preview tests and relevant build/lint/isolation pass. Earlier no-install/publication statements are historical. No real Calculate/Retry action, native recording, FIT analysis, merge or broader device acceptance authorized. Private artifacts remain outside Git.


T04b3 reviewed installation/publication (2026-11-12): [actual install evidence](tasks/t04b3-live-diagnostic-curve.md#reviewed-050-installation--2026-11-12) supersedes earlier not-installed status. Pre-PR review fixed analysis selection before latest control acknowledgement; 172 debug/196 full preview and relevant checks PASS. Same-signer 0.5.0/code 5 installed with -r, exact reviewed APK hash read back, Connected/Idle/Ready and version footer observed. Binary provenance remains fb810cf plus reviewed pre-commit changes. No real Calculate/native recording/FIT analysis or controlled hidden/screen-off claim. Private artifacts outside Git; owner authorized PR publication, not merge.


## T04b3 merged; proposed one saved-session device check — 2026-11-12

Fresh repository-account GitHub read-back confirms PR #46 MERGED, head 79cb1cb, merge/current remote and local main e5ffc06, four successful CI checks and no submitted reviews; initial local tree clean. Software is reviewed/merged, while installed 0.5.0/code 5 remains the separately hash-verified fb810cf plus reviewed pre-commit implementation, not a PR/merge build. No fresh device state or real curve is inferred.

[The T04b3 evidence extension](tasks/t04b3-live-diagnostic-curve.md#merged-baseline-and-saved-session-device-proposal--2026-11-12) reserves previously unused task-local C09–C14, without a parallel task/system. **Proposed / NOT RUN, owner decision pending:** one Calculate on the latest already stored eligible session, private input-derived oracle, durable real-origin generation and HOME/reopen comparison with no new generation/source. Fresh acknowledged Idle/current-epoch control, healthy storage, no existing target run, frozen revision/hash/provenance, nine values or explicit unavailable, counter reconciliation and consistent private copies are required. One tap, no Retry; ten-minute window and bounded stop rules. The prior missing-only T03e2 session may correctly yield nine unavailable durations, but current inputs must be checked after approval. Requested permission includes app-only private canonical/result reads and calculation, not FIT replay or another recording. No device/private-data action, application change or publication in this planning step. T02c2 stays deferred/NOT RUN; broader lifecycle/resource/product live T04/scientific gates unchanged. Actual C09–C14 evidence remains pending and is not supplied by software tests or installation.


T04b3 continuation: owner approved C09–C14. [Actual preflight/read-back](tasks/t04b3-live-diagnostic-curve.md#executed-preflight-and-existing-result-read-back--continuation) found an existing AVAILABLE real result before any tap, so new Calculate/save was NOT RUN. Independent missing-only oracle, existing-result UI and HOME/reopen, stable generation/source, counter reconciliation and private SQLite integrity passed; no new recording or analysis. Owner then requested a longer workout; only two standstill sessions exist locally. One-time owner permission now covers C15 on the single previously identified T02b saved trainer FIT, using existing off-device replay/core engine and an independent integral oracle. No live DB write, synthetic relabelling, history picker, physiological model or publication. Detailed scope/evidence and partial R/V mappings stay in T04b3; broader gates unchanged.


[C15 one-time trainer FIT execution](tasks/t04b3-live-diagnostic-curve.md#c15-one-time-trainer-fit-execution) PASS after new explicit owner permission: one previously identified retained FIT, strict existing decoder/export, temporary off-device core harness and independent source-row Decimal integral oracle. All nine duration outcomes/winner boundaries agree and curves match at 1x/10x/unpaced; seven numeric durations, two unavailable because coverage breaks forbid long windows. FILE_RECORD virtual timing/private-owner origin and COLD_ATTACH/INTERRUPTED remain explicit, with no fabricated Idle or live-session qualification. No app/source/build change, device analysis request, live DB mutation or publication. Raw inputs/projection/numeric reports/harness stay outside Git; one-off staging removed, original input preserved. This does not complete the unexecuted new-generation Calculate/save check or full live T04; ordinary core checks and final documentation verification are recorded in the task.


## T04b4 proposed local session selection — 2026-11-13

Owner requested preparation of [T04b4](tasks/t04b4-local-session-selection.md), reserved after an unused-ID search. Implementation and its explicit older-target diagnostic ordering amendment await the concrete scope decision. Show up to 20 recently persisted local session snapshots (truncation explicit), no initial selection, UUID-based selection, truthful observed receipt span and unknown coverage until a saved curve exists. Selected-session Calculate and saved readout reuse the existing source-owned worker, bounded requests/replay, exact current-epoch control acknowledgement, sticky new-recording cancellation, real slot/provenance and capped repositories. Read-only selection/reopen creates no generation/source; new runtime starts unselected. S01–S08 specify synthetic-only software acceptance; no task tests/device/private-data work performed in this planning step. No general history/aggregate/chart, FIT import/reuse, new measurement path or physiology. No publication/installation/real analysis approval inferred; T02c2 remains deferred and wider acquisition/resource/scientific gates stay open. Existing T04b3/C15 local evidence is preserved separately.


T04b4 owner authorization — 2026-11-13: owner approved the concrete software package and its explicit older-target diagnostic ordering amendment. Earlier proposal status is historical. Existing source ownership, current-epoch control acknowledgement, cancellation, bounded list/analysis and provenance/storage safeguards remain required. Installation, private data/device calculation, publication and broader hardware/scientific acceptance remain separate.


T04b4 software complete — 2026-11-13: [S01–S08 evidence](tasks/t04b4-local-session-selection.md#software-verification-and-disposition--2026-11-13) records explicit UUID selection from ≤20 recent persisted local snapshots, older-target calculation, saved readout/recreation without another generation/source, unknown-coverage labels and current-epoch control/cancellation/newest/cap safeguards. Full debug 196 / preview 220 PASS, unchanged cached core 120 passes/one private-FIT skip; build/lint/format/release-preview isolation PASS. Strengthened list/writer interleaving fixture afterward passes full debug 196 / focused preview 2 without application-source changes. Local 0.6.0/code 6 is built, not installed; public USB metadata confirms matching signer with installed 0.5.0 without launch/private data reads. Earlier T04b3/C15 evidence is preserved. Installation, real selected-session Calculate, recording and publication remain separate; T02c2 stays deferred and full acquisition/resource/product/science gates open.


T04b4 installation authorization — 2026-11-13: owner explicitly approved same-signer in-place 0.6.0/code 6 installation and launch/UI readout after fresh Idle/storage checks, preserving app data. No Calculate/Retry, real input analysis, native recording, data clear or publication. Actual installation evidence is recorded in the T04b4 task; raw artifacts remain private outside Git.


T04b4 installed/read back — 2026-11-13: [actual 0.6.0 evidence](tasks/t04b4-local-session-selection.md#verified-060-in-place-installation-and-ui-readout--2026-11-13) supersedes the earlier software-only not-installed status. Owner-approved same-signer install-r succeeded, actual installed APK hash exactly matches reviewed 0.6.0/code 6, and launch/readout verified Connected/Idle, source running, canonical acknowledgement/no visible storage error, two retained local session rows and disabled Calculate with no selection. Footer is e5ffc06 plus reviewed local changes, not a future PR/commit/merge artifact. No data clear, session/Calculate/Retry tap, recording, canonical SQL/FIT analysis or publication. Private raw evidence stays outside Git; UI arithmetic is not SQL-prefix verification, and full acquisition/resource/scientific gates remain open with T02c2 deferred.


T04b4 older-session hardware trial authorized — 2026-11-13: owner approved one previously documented older local session, private input-derived oracle, one Calculate only if still not calculated, saved-result and HOME/reopen comparison. Recheck fresh Idle/control acknowledgement/storage and pin UUID; no Retry/recording/FIT/publication. Extend existing task evidence; prior installation approval alone did not cover this calculation.


T04b4 real older-session trial — 2026-11-13: [actual Calculate/save/reopen evidence](tasks/t04b4-local-session-selection.md#executed-older-session-calculate-save-and-reopen--2026-11-13) verifies one explicit older UUID, one new real-provenance v3 result, frozen input revision/hash, independent all-nine-duration oracle and exact winner boundaries, stable newest result/selection through HOME/reopen, current epoch/PID and revision-prefix counters; newer session/result unchanged. Functional checks PASS; planned 60-second terminal confirmation PARTIAL (pending early copy, available in later copy; true completion time not measured). Separate report reached its bounded limit, so capped report tail was not used as fresh continuity evidence; canonical/result storage continued. One numeric duration and eight unavailable, no missing-to-zero substitution. No Retry, second Calculate, recording, FIT or application change. Private artifacts stay outside Git; no publication. Limited device evidence completes this selected-session path, not the historical latest-only procedure or full acquisition/resource/scientific gates; T02c2 remains deferred.


T04b4 publication authorized — 2026-11-13: owner requested commit/push/PR of the completed 20-file software/documentation scope, with aggregate device/oracle evidence only. Raw/private/generated artifacts remain outside Git. No application change after successful software/device verification; installed binary remains e5ffc06 plus reviewed local implementation, not a future PR SHA. Merge/release, further Calculate/Retry/recordings/private data use remain separate.


## T04b4 merged; Calculate timing scope proposed — 2026-11-13

Fresh repository-account read-back confirms PR #47 MERGED at `61e26bd` (head `1b1d161`, four CI SUCCESS, reviews empty); clean local main fast-forwarded safely. Final review found no additional T04b4 defect requiring a patch. Installed 0.6.0 still derives from e5ffc06 plus reviewed pre-commit implementation; no fresh device state is inferred. Prior numerical/save/reopen evidence remains PASS and terminal observation PARTIAL.

[Existing task timing follow-up](tasks/t04b4-local-session-selection.md#proposed-calculate-timing-follow-up--decision-pending) extends T04b4 instead of reserving another task. Task-local S09–S13 were checked unused before reservation and remain NOT RUN. Source inspection identifies two whole-prefix paged passes, per-effect steps and requested worker waits; these are candidate costs, not a diagnosis. Propose a constant-size optional runtime summary separating hash, replay/page work, worker/canonical/wait/retry time and request/completion/read-back, with independent synthetic numerical/hash/accounting oracles and a bounded host-loop check. UI/ADB observation has a separate clock-aware protocol. Implementation/instrumentation await this concrete owner decision; no new app code, real Calculate/Retry/FIT/recording/private-data access, optimization or publication. T02c2 remains deferred; full acquisition/resources/product live T04 and physiological gates stay open.


T04b4 S09–S13 owner approval and implementation — 2026-11-13: owner approved the synthetic-only timing follow-up with “dawaj”. Existing Job/controller/runtime now account for exclusive hash/page/replay/transaction/control/canonical/wait/backoff work and residual, using one bounded optional runtime summary and independent execution clock. The page seam wraps the existing replay call; no InputRepository API/schema/codec/engine/report/UI change. Literal synthetic numerical/hash oracles, on/off/broken-clock identity, retries/cancellation/report-cap cases and actual SDK-fake runtime-loop accounting are verified in focused debug tests; final full checks are recorded in the task. Host history growth increases scans/steps/waits with unchanged selected result; this is not a diagnosis of prior Karoo timing. No optimization, device/private-data/FIT action or publication; earlier partial device observation and installed-binary provenance remain unchanged. Earlier pending-approval language is historical.


T04b4 timing follow-up complete — 2026-11-13: final S09–S12 software PASS / S13 protocol-only PASS after a reproduced/fixed refused-arm timing-state race. Full final debug 210 / preview 234 PASS; cached core 120 passes/one private-FIT skip, formatting/build/lint/release-preview isolation PASS in 4 min 55 s. Independent selected numerical/hash oracle is unchanged while added unrelated history increases scans/steps/actual waits on the host. Six Markdown files/318 links/anchors and traceability/privacy/whitespace PASS. Local feature branch, uncommitted/unpublished; no device/private input/FIT action or optimization. This completes the approved timing-accounting software scope, not device attribution or the earlier partial terminal-observation criterion.


## T04b4 bounded analysis pacing proposed — 2026-11-13

Owner requested continuing after completed local S09–S13. [Concrete S14–S17 scope](tasks/t04b4-local-session-selection.md#proposed-bounded-analysis-pacing--decision-pending), reserved after an unused task-local ID check, proposes fewer requested waits during actively progressing analysis: at most 16 one-step turns before the existing 1 ms waiter, with canonical/stop checks before every step. List-only pacing, retry deadlines, pages/whole-prefix scan, frozen hashes/numerics and source acquisition ordering remain unchanged. Runtime-only diagnostic-analysis-pacing-v1 configuration is explicit; deterministic wait-count oracle and matched synthetic/native-SQLite/SDK-fake checks cover unchanged numerical identity, canonical priority/cancellation and exact uncertain-write retries. No hard latency/CPU/battery or Karoo claim. Implementation awaits the concrete owner decision; no new pacing code/tests/execution, device/private input/FIT action or publication. Existing eleven uncommitted timing/planning files preserved on the local feature branch; S09–S13 210 debug/234 preview evidence remains its original scope. T02c2 stays deferred and broader gates open.


T04b4 S14–S17 owner approval and implementation — 2026-11-13: following its concrete decision request, owner replied “następne”; the presented software scope is authorized. Existing runtime now amortizes waits across at most 16 progressing analysis turns, retaining outer-loop canonical/stop checks before every single step. A small local pacing helper/controller eligibility signal is independent of optional timing; policy/quantum appear only in the runtime summary. No numerical/hash/SQL/codec/acquisition/UI change. Focused synthetic tests establish exact 43→2 and 2,091→130 waits, unchanged independent curves/hash and canonical/retry/cancellation behavior; final full checks are recorded in the task. Earlier pending language is historical. Host improvements are not Karoo latency/resource evidence. No device/private/FIT action, publication or additional optimization; previous local timing/evidence preserved.


T04b4 S14–S17 final software verification — 2026-11-13: COMPLETE. Full final debug 218 / preview 242 PASS; cached core 120 passes/one private-FIT skip, format/build/lint/release-preview isolation PASS in 4 min 58 s. Exact requested-wait reduction 43→2 and 2,091→130 matches the independent bounded-pacing oracle, with unchanged selected hash/curve/frozen prefix and canonical-first cancellation/retry behavior. Six Markdown files/322 links/anchors plus traceability/privacy/whitespace PASS. Local feature changes remain uncommitted/unpublished; no hardware/private/FIT action. This is verified software/host pacing, not a new Karoo timing/resource result; prior partial terminal observation and all wider gates retain their dispositions.


T04b4 S09–S17 publication authorized — 2026-11-13: owner explicitly requested the PR for the completed eleven-file timing/pacing software/documentation scope. Existing local evidence remains 218 debug / 242 preview PASS with full checks in the task; fresh origin/main is 61e26bd, repository account paulnroll, no existing PR for this head. Final diff/privacy/traceability review found no additional source defect; no application change or new device claim. Commit/push/PR publication is authorized, with remote read-back after execution. Merge/release and device/private-input actions remain separate.


T04b4 S09–S17 PR created — 2026-11-13: PR #48 (https://github.com/paulnroll/oxywatt/pull/48), OPEN, `perf(android): measure and pace diagnostic power curve analysis`, base main 61e26bd, source/publication commit 8a3cc44. Commit/push/creation and matching remote head/base/title read-back verified with the repository account. Initial CI snapshot was one SUCCESS/three running, reviews empty; final head/check state is read after this documentation follow-up. Existing 218 debug/242 preview and software-only evidence unchanged; no new device/private-data claim, merge or release.


## T04b4 merged pacing and proposed timing readout — 2026-11-13

Fresh repository-account read-back confirms PR #48 MERGED, head d3d6971, merge ccbd10f, four CI SUCCESS, submitted reviews empty. Fetch confirms local main = origin/main = ccbd10f; initial tree clean, no fast-forward needed. Earlier OPEN/unpublished statuses are historical; existing 218 debug/242 preview evidence remains software-only. Installed 0.6.0/code 6 remains e5ffc06 plus reviewed pre-commit implementation, not either later PR or current main; no device/private state was read.

[Concrete follow-up](tasks/t04b4-local-session-selection.md#merged-pacing-baseline-and-proposed-timing-readout--2026-11-13) reserves previously unused task-local S18–S22. **Decision pending:** S18–S20 synthetic-only software adds one bounded English resource-backed “Last runtime analysis attempt” section to the existing Activity render loop via DiagnosticRuntime.curveTiming(), plus 0.7.0/code 7 build identity. Existing immutable snapshot has no persisted/exported form; SQL/report/ADB cannot supply unexported phases. Label last-accounted-boundary/incomplete/outcome honestly, separate it from selected-session saved provenance, retain fixed buckets/counters/relative marks/policy, no new worker/report/database/SDK/core/SQL/engine optimization. Tests cover formatting, stale/absent snapshots, Activity recreation/read-only actions, clock/report failure isolation and independent numerical/hash identity. Expected ownership is existing Activity/resources/formatter/build version and tests, with final full software checks; no implementation has begun.

S21–S22 specify a **NOT RUN, separate authorization required** contingent install-r/private-oracle/one-Calculate/save/HOME-reopen procedure: fresh acknowledged Idle/storage before and after install, exact source/APK/signer, explicit older UUID and frozen-prefix equivalence, differing execution codeVersion to avoid a same-code readback, exactly one new authoritative generation, independent all-nine integral/hash oracle, bounded observations and no manual Retry/fallback. Device execution timing, receipt semantics, UI visibility and host ADB intervals remain separate; a single trial supplies no matched Karoo speedup/CPU/battery claim. The historical numerical/save/reopen PASS and terminal-observation PARTIAL remain unchanged; capped report tail is not fresh evidence. No app/test implementation, build, install, Calculate/Retry, recording, FIT/private-input read or publication in this planning step. AGENTS.md named-slice approval still governs software work; installation/device/private-input and publication need separate authorization. T02c2 stays deferred; broader hardware/product/scientific gates remain open.


T04b4 S18–S20 owner authorization — 2026-11-13: after confirmation of merged PR #49 (head 1a18e1c, merge bd9f436, four CI SUCCESS, clean main fast-forward), owner replied “rawaj” to the explicit next-step software scope. This approves the specified bounded last-runtime timing readout, 0.7.0/code 7 identity and synthetic-only verification. Earlier pending-software-decision language is historical. Preserve last-attempt versus selected-session distinction, existing immutable clock-free snapshot, canonical-first work, exact retry/newest authority and numerical/hash/provenance/preview isolation. S21–S22 installation/device/private-input execution, commit/push/PR publication, merge/release and further optimization remain separate; no hardware state is inferred.


T04b4 S18–S20 software complete — 2026-11-13: [final evidence](tasks/t04b4-local-session-selection.md#timing-readout-final-verification-and-disposition--2026-11-13) records the bounded resource-backed last-runtime-attempt readout through the existing Activity/immutable snapshot, with explicit absent/incomplete/outcome/pacing/phase semantics and no target association or persistent export. 0.7.0/code 7 built locally, not installed; source provenance bd9f436 plus reviewed uncommitted implementation. Meaningful S18 red precedes implementation. Final full debug 226 / preview 250 PASS, cached core 120 passes/one private-FIT skip, format/build/lint/release-preview isolation PASS in 5 min 17 s; six Markdown files/330 links/anchors and traceability/privacy/whitespace PASS. Host tests cover readout/recreation, stale selection/refresh/same-code readback without new generation, fresh runtime unavailability and independent numerical/hash/reopen identity under clock/report failures. No core/repository/engine/pacing/SDK/schema/codec/source-policy change. S21–S22 remain NOT RUN and require separate approval; no device/private/FIT/install/Calculate/Retry/recording or publication/merge/release. Historical terminal-observation PARTIAL and installed 0.6.0 provenance remain unchanged; T02c2 deferred and broader gates open.


T04b4 S18–S20 installation/publication authorization — 2026-11-13: after software completion and self-review, owner reported USB attachment and explicitly requested installation of the version and a PR. This authorizes same-signer in-place 0.7.0/code 7 install-r, normal launch and limited diagnostic UI/storage-status readout after fresh Idle/storage checks, retaining app data, plus commit/push/PR publication of the reviewed fourteen-file scope and aggregate installation evidence. No real Calculate/Retry, target selection for analysis, canonical SQL/input extraction/replay, private FIT, new recording, native/profile/pairing setting change, data clear/uninstall, merge or release. S21–S22 full one-attempt/private-oracle verification remains NOT RUN and requires separate approval. Build from a concrete committed reviewed source and verify exact APK/source/signer before and after installation; historical capped report tail cannot supply current state.


T04b4 0.7.0 build / installation preflight — 2026-11-13: reviewed fourteen-file implementation committed as 4d8502c; clean-commit forced debug rebuild PASS in 8 s (39 executed tasks), 0.7.0/code 7 with exact revision/dirty=false and matching verified signer. Fresh normal-launch/scroll-only device UI shows Connected/Idle/source running but canonical storage blocked/retry pending with SQLiteFullException; main-file metadata is near the existing 32 MiB cap with physical free space available. **Installation NOT RUN**, healthy-storage preflight failed; installed 0.6.0 remains its earlier verified artifact. No SQL/private-input/Calculate/Retry/recording/FIT, deletion, cap change or source restart. Raw evidence stays private under the task's 0.7.0 installation evidence root. Software PR publication remains authorized independently; full 226 debug/250 preview evidence unchanged. S21–S22 full analysis trial and retention/capacity remediation need a separate concrete scope. No hardware pacing/latency claim, merge or release.


T04b4 0.7.0 installed under explicit known-FULL exception — 2026-11-13: after the blocked preflight was reported, owner explicitly requested installation anyway, superseding the healthy-storage gate only for this update. Same-signer install-r succeeded with retained data; exact installed APK hash equals prepared clean 4d8502c build, package 0.7.0/code 7 and launch Status ok. Limited scroll-only readout shows the new last-runtime-attempt/unavailable section and clean 4d8502c footer; existing session cards/saved statuses remain visible. After initial source wait, later header is Connected/Idle/source running without manual restart. Storage remains blocked/retry pending with SQLiteFullException; this is not capacity remediation or healthy-acquisition evidence. No Calculate/Retry/row/Refresh, recording, private canonical/FIT read/replay, deletion/cap change or manual source restart. S21–S22 full analysis trial remains NOT RUN; raw evidence stays private. Earlier installation-NOT-RUN/installed-0.6.0 status is historical; PR #50 is updated with actual evidence. Software 226/250 evidence unchanged; merge/release and broader gates remain separate.


T03e1 bounded capacity recovery proposed — 2026-11-13: [concrete E11–E14 scope](tasks/t03e1-live-diagnostic-persistence.md#proposed-bounded-capacity-recovery--decision-pending--2026-11-13) reserves previously unused local IDs; **software approval pending, all NOT RUN**. Fresh 0.7.0 UI/metadata evidence shows SQLiteFullException near the configured 32 MiB cap with physical free space. Source explicitly retains Idle telemetry under approved diagnostics; actual row composition/rate is uninspected. Propose non-destructive storage-v2/64 MiB shared by metadata/input/result connections, strict continued v1/32 MiB and new v2/64 MiB live replay compatibility, unchanged historical data/hash/generation, 0.8.0/code 8 and native SQLite FULL/reopen/identity tests plus full existing verification. Extra capacity is bounded temporary headroom, not sustainable retention; no Idle filtering, deletion/cleanup, schema/SQL/engine/SDK/preview change or automatic tuning. E11–E14 mapping/files/dependencies/risks/Done are in the task; further installation/private-input/analysis/publication needs separate authorization. PR #50 merged at 450683d with four CI SUCCESS; later actual-install evidence d4d7c5c was not included, preserved here as db6000b. Installed 0.7.0 remains exact 4d8502c, storage unresolved; no new device/data/build/test action in this planning step. Broader gates unchanged.


## T08b1 saved-curve ride field design — 2026-11-13

Owner requested a polished widget and authorized the concrete scope/mockup preparation. [T08b1](tasks/t08b1-saved-curve-field.md) proposes a read-only graphical Karoo field over one explicitly bound saved session, nine-point curve and prominent selected-duration watts, with compact/Light/Dark/error states. [Interactive mockup](../design/t08b1-saved-curve-field.html) and [design board](../design/t08b1-saved-curve-field.svg) use invented examples only. Implementation is not yet approved. R04/R07/R08/R09/R10/R11/R12 apply; F01–F08 map software presentation and later hardware checks without closing broader acquisition/science gates.

The proposed small durable UUID/duration/appearance preference is separate from runtime-only diagnostic selection; the existing canonical-first worker validates exact-UUID/newest real result and publishes a bounded immutable projection. Field view attachment never starts analysis or collection, and missing/newest-failed data has no numeric/older-session fallback. No new schema, engine, SDK pin, permission or alternate database. This diagnostic presentation exception does not approve automatic live curves, general history/aggregates or full product T04/T08 acceptance. Concurrent storage remediation is explicitly outside ownership; no branch switch or storage-policy change. Device/private-input actions, publication/merge/release remain separate.


T03e1 E11–E14 owner authorization — 2026-11-13: owner replied “no to dawaj” to the concrete 0.8.0/code 8 storage-v2/64 MiB proposal. Software implementation and synthetic-only verification are authorized; earlier pending-software-decision wording is historical. Preserve committed data, strict historical/new provenance pairs, both live connection caps and all canonical/retry/newest safeguards. No Idle filtering/retention/deletion, private/device/FIT/real Calculate/Retry or recording, installation/publication/merge/release authorization is inferred. Preserve inherited db6000b installation evidence and local proposal changes.


T03e1 E11–E14 software complete — 2026-11-13: [final capacity-recovery evidence](tasks/t03e1-live-diagnostic-persistence.md#capacity-recovery-final-verification-and-disposition--2026-11-13) verifies shared storage-v2/64 MiB metadata and both live connections, strict retained v1/32 MiB plus new v2/64 MiB consumer compatibility and no historical data rewrite. Four meaningful native FULL/policy red failures precede the minimal fix. Full final debug 234 / preview 258 PASS; cached core 120 passes/one private-FIT skip, format/build/lint/release-preview isolation PASS in 5 min 21 s. Native tests preserve committed prefix/result through FULL and exact retry/reopen, prove bounded FULL at 64 MiB, independent old/new hash and exact numerical/window oracles, mixed-policy refusal and actual SDK-fake runtime opening >32 MiB data. Seven Markdown files/371 links/anchors and traceability/privacy/whitespace PASS. No schema/repository/engine/Coordinator/pacing/UI/SDK/dependency/retention/Idle-filter change. 0.8.0/code 8 built locally with reviewed db6000b+local provenance and matching retained 0.7.0 signer; not installed. Concrete next one-install/readout decision explicitly permits known FULL while preserving data; fresh device state remains uninspected, no Calculate/Retry/private input/recording/FIT or publication. Installed 0.7.0, full S21–S22/deferred T02c2 and wider gates unchanged. Added capacity can still fill again; no long-run/device claim.


T03e1 E11–E14 publication authorized — 2026-11-13: owner explicitly requested a PR for the completed 0.8.0 capacity-recovery package. This authorizes commit/push/PR of the thirteen reviewed tracked paths, including preserved db6000b post-merge 0.7.0 installation evidence and proposal/software verification. Fresh repository-account check confirms paulnroll, fetched base main 450683d, no existing PR for fix/t03e1-storage-capacity-recovery. Full self-review of current source/tests/policy/provenance and scope/privacy found no additional source defect; final 234 debug/258 preview evidence remains unchanged. Unrelated untracked docs/design and T08b1 work is excluded and untouched. Installation/device/private-input actions, merge/release and retention/Idle filtering remain separate. Prepared local APK remains db6000b plus reviewed local source, not the future publication commit; no rebuild or device action during publication. Remote head/base/title/check state is read after publication.


## T08b1 approved saved-curve field implementation — 2026-11-13

Owner answered “tak” to the concrete T08b1 software decision. Earlier design-pending language is historical. [Task and evidence](tasks/t08b1-saved-curve-field.md) define F01–F07 synthetic-only software and separately authorized F08 device checks. The owner then reported the storage fix merged; fetch verified main a23f074 (PR #51), and the isolated feature worktree was updated without changing the shared checkout. Inherited 0.8.0/code 8 and storage-v2/64 MiB are baseline, not widget policy changes.

REASONS: R04/R07/R08/R09/R10/R11/R12 apply. A version-1 UUID/duration/appearance preference binds one supported saved real curve independently of diagnostic selection. SavedFieldController performs exact-UUID/newest reads after canonical work on the existing worker, with coalesced commands/five-second subscribed stale checks; one immutable nine-duration projection feeds the SDK graphical DataTypeImpl and bounded RemoteViews bitmap. View attachment starts no analysis or source. Unknown settings, missing/failed newest results and read/provenance errors stay explicit, with no older-generation fallback or auto-retarget. Rejected binding reports a separate app configuration error and cannot relabel the existing session's date/result. Light/Dark, compact/tiny fallback, zero/missing/disconnected chart and accessible error text are presentation only. No engine/schema/SDK/permission/storage policy change or product live/physiology acceptance. Full final software verification is recorded in the task after execution; device/private input/installation/publication/merge/release remain separate.


T08b1 software complete — 2026-11-13: [final evidence](tasks/t08b1-saved-curve-field.md#final-software-verification-and-disposition--2026-11-13) records explicit durable UUID/duration/appearance binding, nine-duration read-only graphical Karoo field, compact/Light/Dark/error states and existing-worker newest-result projection. Final source on merged main a23f074 passes 262 debug / 286 preview, unchanged core 120 passes/one private-FIT skip, build/lint/format/release-preview isolation in 5 min 14 s. API32/34 native renders and SDK fake verify software only; F08 physical Karoo check remains NOT RUN. No core/schema/storage/version/SDK/permission change; 0.8.0/storage-v2/64 MiB are inherited from PR #51. Reviewed uncommitted implementation is isolated in `/private/tmp/oxywatt-t08b1`, branch `feat/t08b1-saved-curve-field`; shared application checkout preserved; only T08b1 documentation mirrored. No install/device/private input/Calculate/Retry/recording/FIT or commit/push/PR/merge/release.


T08b1 publication/installation authorized — 2026-11-13: owner explicitly requested a PR and installation of the completed widget. [Task scope](tasks/t08b1-saved-curve-field.md#t08b1-publication-and-installation-authorized--2026-11-13) authorizes commit/push/PR and one same-signer data-preserving 0.9.0/code 9 install/launch/limited UI/package readout from a concrete reviewed clean commit. Version identity is the only application change after the 262/286 verification; inherited main a23f074 storage-v2/64 MiB remains unchanged and covers the known old-cap FULL condition. Fresh Idle/signer/package/physical-space checks apply. No Calculate/Retry, real input/FIT/oracle, recording, session binding/clearing, native profile/field placement, deletion/uninstall, merge or release; full F08 hardware trial remains separate.


T08b1 installed / PR merged — 2026-11-13: [actual installation and read-back](tasks/t08b1-saved-curve-field.md#verified-090-installation-and-merged-pr--2026-11-13) verify same-signer data-preserving install-r of 0.9.0/code 9, exact prepared/installed clean 7b3fb08 APK equality, normal launch and new configuration/footer readout. Later Connected/Idle/source running and progressing canonical commits have no visible storage error; existing local session cards/saved statuses remain. No session binding/clearing, Calculate/Retry, new recording, private canonical/FIT/oracle or native profile/field-placement change. PR #52 is MERGED at da7f20a, head 7b3fb08, four CI SUCCESS. Full F08 ride-page placement/numeric/readability remains NOT RUN. This post-merge installation evidence is local documentation pending reconciliation/publication; no new code or merged-head push.


T08b1 F08 authorized presentation trial — 2026-11-13: [task evidence](tasks/t08b1-saved-curve-field.md#f08-authorized-presentation-trial--2026-11-13) records fresh 0.9.0/Connected/Idle/storage readout, older saved-session explicit 5 s binding, saved fractional-W app value → correctly rounded whole-W field value, matching date, physical native editor large/smaller Dark and smaller Light, and app HOME/reopen. New Road Data Page 5 contains OxyWatt plus a Speed layout companion; original pages preserved. F08 PARTIAL: recording-time display, process death, full tiny/error/no-data matrix and full-page Light untested. No Calculate/Retry, recording, FIT/private canonical extraction, installation or source changes. Installation evidence reconciled locally onto new main-based docs branch; unpublished. Owner clarified completed-training plugin timeline/trend as the product goal under R08; single-session T08b1 does not complete it. Next history/trend specification is required before implementation, with scientific gates unchanged.


## T08b2 completed-session power timeline proposal — 2026-11-13

Owner requested progression from completed trainings in the plugin. [T08b2](tasks/t08b2-power-history-timeline.md) is the concrete next software decision: app plus separate Power history ride field, raw saved observed-power points by receipt UTC, nine durations, explicit bounded 20 recently persisted snapshots (not necessarily latest workouts), structural eligibility/current-generation/provenance gates, missing/error rows and incremental canonical-first projection. No smoothing, physiology, automatic calculation, schema, storage or SDK change. P01–P08 synthetic-only implementation and narrow diagnostic ordering exception await named approval; P09/device/private input, installation, publication and full automatic/history acceptance remain separate. Existing T08b1 evidence preserved; no application code or device action in this preparation.


T08b2 software approval / documentation publication first — 2026-11-13: owner explicitly approved the concrete P01–P08 synthetic-only scope, including the 20-recently-persisted snapshot bound and diagnostic presentation ordering exception, and requested a PR for the documentation already prepared before implementation. This authorizes commit/push/PR of installation/F08 evidence, product clarification, T08b2 specification and approval synchronization. No implementation is included in this documentation PR. T08b2 application implementation follows PR publication; its later publication, installation/P09/device/private-input work, merge/release and broader history/automatic/scientific gates remain separate. Earlier pending-approval wording describes the proposal stage.


T08b2 approved software implementation in progress — 2026-11-13: [task evidence](tasks/t08b2-power-history-timeline.md#implemented-structure-and-verification-in-progress--2026-11-13) records merged specification PR #53/b79d8d4 and isolated synthetic-only implementation. Shared immutable raw-power timeline feeds app and separate graphical SDK field with bounded incremental canonical-first reads, strict newest/cohort/complete-search gates, receipt chronology, explicit unavailable/in-progress rows and durable duration/appearance only. Existing saved-field loader is factored intact; no source/engine/schema/storage/SDK change. Behavioral reds and focused software/native-render/fake-host checks are recorded; full P01–P08 verification runs next. P09/installation/private input/publication remain separate; installed 0.9.0 clean 7b3fb08 remains unchanged.


T08b2 software COMPLETE — 2026-11-13: [final evidence](tasks/t08b2-power-history-timeline.md#final-software-verification-and-disposition--2026-11-13) records P01–P08 synthetic-only implementation and verification: 294 debug / 318 preview PASS, core 120 passes/one private-FIT skip, full build/lint/format/isolation in 6 min 18 s. Final test-only canonical-progress strengthening passes four debug/four preview executions in 20 s; production source unchanged. App and second graphical field share bounded runtime-only raw historical power, with explicit missing/incomplete/incompatible/in-progress states, durable duration/appearance, nine durations and a truthful 20-recently-persisted-session limit. No core/schema/engine/hash/source/storage/SDK/permission/version change or physiology/smoothing claim. Source remains local/uncommitted at `/private/tmp/oxywatt-t08b2`, based on b79d8d4. P09/device/private input/installation and implementation publication/merge/release remain separate; installed 0.9.0 clean 7b3fb08 is unchanged.


## T08b2 publication authorized — 2026-11-13

After software completion the owner explicitly requested a PR. This authorizes commit/push/PR publication of the reviewed 24-path implementation/test/documentation scope. Fresh origin/main remains b79d8d4, repository account is paulnroll and no PR exists for this feature head. Final source/new-file/privacy review found no additional application defect or scope change; existing 294 debug/318 preview, core, build/lint/isolation and final focused 4/4 evidence remains unchanged. No device/private/FIT/Calculate/Retry/recording or installation action. P09, merge/release and broader history/automatic/scientific gates remain separate. Earlier uncommitted/unpublished status describes the pre-publication checkpoint; remote head/base/title/check status is verified after creation.


## T08b2 installation authorized — 2026-11-13

Owner explicitly requested installing the completed timeline on the connected Karoo. This authorizes one same-signer in-place update retaining data, normal launch and limited UI/package/storage readout after fresh Idle/storage checks. Routine installation identity is 0.10.0/code 10, distinct from installed 0.9.0/code 9. Only the package version changes after verified T08b2 software; build from a concrete clean committed source, compare signer before install and prepared/installed APK hashes afterwards. No Calculate/Retry, new recording, FIT/canonical database/oracle extraction, deletion/retention/cap change, native field/profile reconfiguration or full P09 acceptance is implied. Preserve existing bindings and profile pages. Software publication is already completed in PR #54, merged at 774f3d0 (head 0c750b7); final CI read-back is recorded after checks finish. The identity/install evidence follow-up is isolated on a new branch, not pushed to the merged feature head. No new publication or merge/release authorization follows from this installation request.


T08b2 0.10.0 actually installed — 2026-11-13: [verified installation](tasks/t08b2-power-history-timeline.md#verified-0100-installation-and-limited-readout--2026-11-13) records same-signer data-preserving install-r, exact prepared/installed APK equality, clean local 4e2c4ae/code 10 provenance and normal launch. Later Connected/Idle/source running and canonical writes have no visible storage reason; retained rows and new Power history graph/default-5-min missing-window states plus clean version footer are verified. Full P09 remains NOT RUN; no controls/configuration/native-field/Calculate/Retry/recording/private canonical/FIT action. PR #54 is merged at 774f3d0 with four CI SUCCESS. Version-only follow-up and evidence remain local on a new main-based branch, unpublished; installed-0.9.0/not-installed statuses are historical. No merge/release or additional publication authorization inferred.


## T08b2 read-only post-ride reconnaissance — 2026-11-15

[Task evidence](tasks/t08b2-power-history-timeline.md#read-only-post-ride-reconnaissance--2026-11-15): owner reports today's native gravel recording and supplies an approximate start; no matching OxyWatt session can be uniquely identified from the visible UI. Fresh 0.10.0/code 10 package and Connected/Idle/source-running readout show canonical storage blocked/retry pending with SQLiteFullException and zero current-run commits despite physical free space. Two older saved-session cards and their 5-minute No covered window history rows are visible; session refresh is disabled. This does not establish all-history absence, full-ride collection, native save, input coverage or a calculated result for today. No private ride times/IDs are included here.

Next decision: separately scope storage investigation/recovery, then obtain healthy Idle/list evidence and exact session qualification before requesting explicit authorization for one concrete analysis. No Calculate/Retry, recording, install, FIT, database/oracle extraction, deletion/cap or profile action. R03/R07/R08/R09/R10/R11 and P09 gates remain open. Raw observations are an incremental step toward completed-training history, not a verified physiological trend; FTP/VO2max remain unapproved. Fresh main 774f3d0 and all five unpublished installation documents are reconciled in a new isolated documentation branch, preserving both original dirty checkouts. No publication or merged-branch push is authorized/performed.


T08b2 native Rides follow-up (2026-11-15): owner requested native Rides inspection. The list confirms a saved activity dated today; detail confirms Gravel ride type and native activity summaries. Private metrics/maps remain outside Git. Native saved-activity UI evidence is now available independently of local Idle, but does not establish an OxyWatt session mapping, canonical coverage or analysis. Exact start/end remain unverified. Existing storage blocker and separately authorized recovery/analysis boundaries remain unchanged; no upload/export/edit or calculation occurred. See the task's native Rides UI follow-up.


T08b2 documentation publication authorization — 2026-11-15: owner requested a documentation PR after native Rides inspection. This authorizes publication of these five documentation files, including preserved installation evidence and limited post-ride/native-save findings. Version-only 4e2c4ae source changes are not included; installed artifact provenance remains unchanged. Earlier unpublished/no-publication statements describe prior checkpoints. No merge/release, device write, analysis, raw database/FIT extraction or storage-policy implementation is authorized by this PR.


## T03e1 recurrent FULL / Idle admission proposal — 2026-11-15

[Concrete scope](tasks/t03e1-live-diagnostic-persistence.md#recurrent-full-diagnosis-and-idle-metric-admission-proposal--2026-11-15): source admits Idle metric callbacks, current storage-v2 is 64 MiB, FULL freezes retry and disables session controls. Exact device file size and failure timing remain unknown. Proposed Stage D is Idle-only file-size metadata without rows/export/mutation; proposed Stage S E15–E19 is synthetic-only omission of metrics only in explicitly received Idle, with control/profile/UNKNOWN/PAUSED preservation, versioned strict acquisition provenance and separate bounded omission accounting. These require named approval; implementation NOT RUN. Filtering does not free a full store or recover today's ride. Recovery, retention/cap changes, installation/private-input/FIT/analysis, automatic post-ride execution and publication remain separate. Preserve current inputs and existing lifecycle/newest/queue/retry safeguards.


T03e1 E15–E19 and Stage D authorized — 2026-11-15: after the concrete scope request, owner instructed proceeding with the work and avoiding repeated routine approval requests. This authorizes metadata-only device diagnosis and synthetic-only Idle metric admission software as specified. Owner additionally requires removing personal home paths from published documentation. Recovery/cap/deletion, installation, private rows/FIT/oracle, real Calculate/Retry/recordings and software publication remain outside this slice. Existing session authorization is sufficient for routine choices within it.


T03e1 Stage D / E15–E19 complete — 2026-11-15: file-stat-only diagnosis supports near-64-MiB cap exhaustion with visible FULL; no private rows/export. Approved software omits metrics only in explicit received Idle, retains controls/profile/Unknown/Paused and separate saturating omission accounting with strict versioned provenance. Final full verification: **306 debug / 330 preview PASS**, core 120 passes/one private-FIT skip, build/lint/format/release-preview isolation PASS in 6 min 30 s. Exact boundary, frozen retry, loss/recovery and new-policy saved history tests pass. No cap/deletion/version/install/real analysis or software publication. Installed 0.10.0 remains storage-blocked; filtering does not free existing data or restore today's missing inputs. Home-path redaction is separately published in PR #56; original worktrees and private evidence are preserved. See the T03e1 final evidence.


T03e1 E20–E23 / 512 MiB owner authorization — 2026-11-15: owner explicitly requests increasing the plugin database cap to 512 MiB. Exact storage-v3/512 pair must be shared by live metadata/input/result openers, with strict historical v1/32 and v2/64 support and no data rewrite. Combine with E15–E19 Idle filtering; synthetic native FULL/reopen/hash/runtime/full-suite verification required. Existing data preserved; no installation/real analysis/private extraction/deletion/publication implied. Task specifies observable E20–E23 and bounds; previous cap-change-pending statements are historical for this now-approved software slice.


T03e1 E20–E23 software complete — 2026-11-15: owner-requested live cap is now **512 MiB**, storage-v3, shared by metadata/input/result openers; strict v1/32 and v2/64 compatibility retained without rewriting data. Completed E15–E19 Idle omission remains included. Native 32/64 MiB FULL recovery, exact frozen-write idempotency, independent old/new hash/numerical/history and >64 MiB SDK-fake runtime checks pass. Full **308 debug / 332 preview PASS**, core check/build (unchanged 120 passes/one private-FIT skip), both app builds/lints, formatting/isolation PASS in 6 min 7 s. Local software only, uncommitted/unpublished; installed clean 0.10.0/4e2c4ae remains at 64 MiB pending separate update. No device recovery, private-input analysis, deletion or recording claim. See the T03e1 E20–E23 final evidence.


T03e1 E15–E23 publication and 0.11.0 installation authorized — 2026-11-15: owner accepted the concrete next step of PR publication followed by a data-preserving update and post-update storage/session readout. Publish reviewed Idle-filtering + storage-v3/512 MiB software with routine identity **0.11.0/code 11** on a fresh main-based branch. Perform one same-signer install-r from a reviewed clean committed build after fresh Connected/Idle/package/signer/free-space checks; known 64 MiB FULL is explicitly the condition this update addresses, not a gate requiring prior recovery. After update verify exact installed/prepared APK hash, version/source, normal launch, fresh control acknowledgement/canonical commits and retained session/history UI; allowed Refresh sessions is read-only. If recording is active, do not stop it or install. If update/storage readout fails, preserve evidence and stop without cleanup/reinstall/raising the cap. No Calculate/Retry, new recording, FIT/private database/oracle extraction, deletion, native field/profile change, merge or release. Installation process replacement cannot recover the old uncommitted tail. Existing worktrees remain preserved.


T03e1 0.11.0 actually installed / limited recovery PASS — 2026-11-15: [task evidence](tasks/t03e1-live-diagnostic-persistence.md#verified-0110-installation-storage-recovery-and-rediscovery--2026-11-15) records clean db963a8/code 11, same signer, install-r Success and exact prepared/installed APK hash equality. Fresh Connected/Idle/source running, canonical commit acknowledged/no storage reason, empty pending queue and explicit Idle omissions support limited 512 MiB recovery. Enabled Refresh sessions succeeds but still lists only two older retained sessions; today's native saved ride remains without a visible matching OxyWatt session/result. No Calculate/Retry/FIT/private database/deletion/recording/profile action. Separate bounded report remains capped; canonical storage is recovered. PR #57 is published with four CI SUCCESS at read-back; merge/release/full P09 and later FIT/analysis/automatic-workout scopes remain separate. Installed provenance remains db963a8, not this later documentation head.


## T01f saved-FIT history recovery discovery — 2026-11-15

[Next-step sketch](tasks/t01f-fit-history-recovery.md): after #57 merged and 0.11.0 recovered storage, no matching session is visible for today's independently saved native ride. Source review confirms T01e is test-fixture/simulated replay, while production real curves/history admit only qualified live Karoo provenance. A FIT cannot honestly be inserted into that path by relabelling it. Proposed first execution is T01f-A, one explicitly authorized local FIT export/supply and strict private lifecycle/channel/time inspection, with no production writes/calculation. F01–F04 are NOT RUN. Only afterwards define a named synthetic-first real FIT admission/import scope, including identity/completion/original-file dates, bounded transactional writes and history compatibility. No FIT access, import implementation, device action or publication occurred in this preparation; original restrictions and estimator/automatic-live gates remain.


T01f-A owner-file inspection complete — 2026-11-15: owner supplied the intended FIT for private inspection. Existing pinned decoder passes integrity/order checks and repeat input/projection/manifest verification. The file matches the intended native ride, contains power/HR/cadence with explicit missing readings and paired manual/automatic pauses; file summaries and timer-derived recording duration differ, so import must preserve original file-time semantics and report that discrepancy. Exact values/times/identifiers and all original/derived ride files remain ignored/private. F01–F04 discovery PASS; no plugin database write or power calculation. T01f-B real FIT-to-history admission still needs a concrete approved implementation contract; simulator/live-only guards remain intact. No importer, publication or device action in this inspection.


T01f-B owner-requested execution — 2026-11-15: owner asks to put the inspected FIT into the plugin. The task now specifies bounded developer-assisted real FIT admission, explicit reconstructed file clock/completion and distinct history cohort, atomic canonical batches in existing repositories, one source-worker startup maintenance exception and 0.12.0 one-file installation/import. F05–F10 define synthetic and separate actual evidence. No live identity/timestamp fabrication, new recording/deletion/other analysis/publication or estimator. Existing data and original worktrees are preserved.


T01f-B software verified / authorized import resumed — 2026-11-19: owner resumed the one-file import and connected Karoo. Real FIT has separate provenance/codec/slot, original file dates and a separate history source selector; atomic bounded canonical writes retain earlier data and refuse silent duplicates. Twelve Python checks, initial full 330 debug/354 preview, then final all 334 debug/160 affected preview plus core/build/lint/format/isolation PASS. Native FULL and file-to-live identity regressions are covered. 0.12.0/code 12 is prepared for one same-signer update and import of the exact owner-supplied FIT, following fresh Idle/storage/signer checks. Actual installation/import remains pending at this preparation checkpoint; no publication or other analysis is implied. See T01f task evidence.


T01f-B handoff requested — 2026-11-19: owner stops work for a new session before staging/install/import. Source is local clean commit 65eda04; exact clean 0.12.0 APK/signature/private-asset checks PASS, but device remains last-observed 0.11.0 and actual F10 NOT RUN. Final capture was on native pre-ride UI, so fresh OxyWatt Idle/storage/package checks are required next. Private supplied input/archive/reference are durably retained under ignored fixtures/private/t01f-supplied-fit; do not request re-upload or publish them. Existing scopes authorize one private staging/update/import; no publication or other analysis. Task contains exact resumption checkpoint.


2026-11-19 — T01f-B authorized one-file execution completed on device: exact clean 0.12.0 update, one SAVED FIT import/AVAILABLE result, separate original-date history point and private independent-oracle agreement. Existing data and saved-field binding are unchanged; normal live initialization/storage acknowledgement follows. No retry, other analysis, recording, deletion or publication. Lengthy maintenance does not establish performance or ride-time continuity. See [actual F10 evidence](tasks/t01f-fit-history-recovery.md).


2026-11-20 — Owner authorized T01f-B final self-review, evidence commit and branch/PR publication. Merge/release remain separate. Code stays exactly 65eda04; final review checks scope, source separation, private-data exclusion and preserved verification/device evidence. See [T01f publication evidence](tasks/t01f-fit-history-recovery.md).

## Proposed shortcut to the last ride's power curve

The owner requested a review PR for the
[last ride power curve proposal](../../openspec/changes/last-ride-power-curve/proposal.md).
The proposed shortcut uses the existing bounded live session view and explicit
calculation worker. Candidate ordering uses the persisted local end receipt.
Named implementation approval and device verification are separate.

## Last ride power curve implementation

The owner approved local implementation of the scope merged in PR #62 and
synthetic verification of LR01–LR05. The implementation starts at main
`1c69a09`. The existing worker validates the displayed UUID and page revision
before arming, and opening the displayed saved result is read-only.
See the [implementation evidence](../../openspec/changes/last-ride-power-curve/evidence.md).

## Bounded live power curve replay scan

The owner approved filtering the frozen effect stream for live Calculate
after reviewing the synthetic baseline. Keep the original ordered session
membership, both replay passes, provenance and canonical write priority.
Use bounded revision-seeking windows and inspect effect membership before
full decoding. See [Scan-1 through Scan-4](../../openspec/changes/last-ride-power-curve/scan-investigation.md).

## Proposed automatic Last Ride curve calculation

The proposal ties one durable exact-UUID request to a qualifying committed local
end, reuses the curve worker and gives acquisition priority during the next ride.
Owner review is pending for eligibility, deferred resume and manual arbitration.
See the [OpenSpec design](../../openspec/changes/auto-calculate-last-ride-curve/design.md).

The owner approved software implementation and AC01–AC05 after PR #67 merged.
The storage schema advances to v3 with an empty automatic request table on
upgrade. Existing saved and pending analysis rows retain their identity.
The existing coordinator remains the authority for acknowledged Idle and
acquisition priority. See the [implementation evidence](../../openspec/changes/auto-calculate-last-ride-curve/tasks.md).

## Training response history proposal

The owner favors a line chart for comparable cycling responses and requested
a separate latest estimated VO₂max and recent average. The
[Training response change](../../openspec/changes/add-training-response-history/proposal.md)
proposes a manual FIT-only 150 W software slice, durable scalar results and
a saved-results chart. Numeric VO₂max awaits selection and review of an
independent cycling method.

## 2026-12-01 — Estimated VO₂max history research

The owner requested a dated latest cycling estimate and a recent comparable
ride average, with Apple Cardio Fitness as separate longitudinal context
and Training response retained in bpm at 150 W. The
[retrospective OpenSpec change](../../openspec/changes/evaluate-cycling-vo2max-history/proposal.md)
records the archive evidence, candidate refusal and proposed implementation.
Method admission and numeric implementation are pending.

### Follow-up after PR #71

Recommend deferring the Estimated VO₂max card. The published five-minute
cycling test had continuous power coverage in 11 of 11 Zwift rides and
full eligibility in 0 of 11. Dated rider mass and documented maximal-test
context are missing, as are repeated paired cycling references for a
change claim. The [OpenSpec follow-up](../../openspec/changes/evaluate-cycling-vo2max-history/evidence.md#five-minute-maximal-test-follow-up)
records the offline screen, and its design defines the evidence needed to
reopen the decision.
