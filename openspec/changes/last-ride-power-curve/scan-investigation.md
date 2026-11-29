# Last ride power curve scan investigation

Scope approved on 2026-11-29 covers source analysis, the synthetic benchmark,
and a proposal. Production implementation requires a named approval.
[PR #64](https://github.com/paulnroll/oxywatt/pull/64) merged at
`c5e4a9489ce1615d7a430f6ce069fb9ba6ac33d6`, the fetched `origin/main`
used for the isolated benchmark. [Karoo evidence](evidence.md#existing-last-ride-on-karoo)
records save and same-session reopen after HOME. The first inspection
observed calculation already in progress. The reported 53,311 scanned and
167 selected effects describe the first pass, with no full tap-to-save time.

## Source findings

- The shortcut calls the same live calculation as manual selection after
  revalidating the displayed target. `PowerCurveCalculation.Job` reads the
  committed revision `R` once. Its hash cursor reads from the start through
  `R`, then the job requests a generation with the computed provenance.
  The replay cursor starts at the beginning again and uses the same `R`.
- `InputRepository.replay` joins batches to effects, orders by
  `(revision, item)` and returns at most 256 effects per call. It decodes
  the update and batch metadata for every returned effect. Each effect with
  an envelope also queries the canonical observation by epoch, ingest
  sequence and batch, then checks the payload, session and recording segment.
  The timing buckets for pages include this work.
- Both passes apply `relevant` only after the repository returns the full
  page. An effect is relevant if its envelope, any session change, or any
  coverage break references the target UUID. Keep the union in original
  order with one occurrence per effect. Timer-driven silence, pause, end,
  interruption and recovery can carry essential facts without a target
  power observation. An effect can even mention several sessions. A
  checkpoint naming the target by itself does not make the effect relevant.
- Preserve the full selected effect and batch metadata. The hash uses
  target-filtered envelopes, changes and breaks, plus the selected document's
  checkpoint schema, profile, conditional receipt horizon, policy and
  applicable loss and terminal metadata. Selected live effects also supply
  acquisition provenance. Replay takes selected updates and their loss
  metadata, respects the session epoch and advances or breaks coverage at
  persisted boundaries. Earlier profile state can matter through the
  profile embedded in a selected checkpoint. Effects failing all three
  membership tests provide no hash or replay input, though decoding and
  envelope checks currently validate them incidentally.
- The observations session index cannot recover the full effect set.
  The current sessions table is a projection with replacement semantics,
  so its latest row is insufficient to replay a frozen prefix.
- Each fetched effect costs one Job step in each pass, including effects
  discarded by the selector. For `N` effects there are `2N + 3` steps
  and a separate completion/publication turn. [T04b4 S09–S20](../../../docs/spdd/tasks/t04b4-local-session-selection.md)
  records the exclusive timing buckets, the 16-turn pacing and the bounded
  readout. The runtime checks stop and pumps canonical work before each
  analysis turn. Waiting after groups of 16 reduces wait calls while leaving
  the full-prefix reads and per-effect turns in place.

## Synthetic measurement

The benchmark uses the existing controller's last-ride request, a native SQLite
database under Robolectric, the existing counters, and canonical-first turns
with the standard quantum of 16. `Thread.sleep(1)` stands in for the runtime
waiter. The same locally ended synthetic ride has 165 one-second samples at
100 W and two relevant recording transitions. The large fixture adds 53,141
Idle profile observations in the coordinator's next epoch, committed in
groups of up to 128 before calculation. Those history effects have no associated
envelope. Fixture creation and card loading precede the measured attempt.

The [benchmark source](../../../app/src/test/kotlin/com/oxywatt/diagnostic/persistence/LivePowerCurveTest.kt)
is a local test-only diff in the investigation worktree. Run it with JDK 25
and a local Android SDK.

```sh
env -u OXYWATT_PRIVATE_FIT_REPLAY_DIR ANDROID_HOME="$HOME/Library/Android/sdk" \
  ./gradlew -PkarooDiagnostic=true -PkarooSdkJitpack=true --offline --console=plain \
  :app:testDebugUnitTest --tests '*LivePowerCurveTest.benchmark*'
```

The focused run passed on simulated Android API 32 and 34 (two tests, zero
failures, errors or skips). Small then large ran once per API. Counts were
identical across APIs. Page counts include the final empty fetch.

| Existing counter | Small | Large |
| --- | ---: | ---: |
| Hash scanned / selected | 170 / 167 | 53,311 / 167 |
| Replay scanned / selected | 170 / 167 | 53,311 / 167 |
| Hash / replay page calls | 2 / 2 | 210 / 210 |
| Completed Job steps | 343 | 106,625 |
| Wait calls | 21 | 6,664 |
| Storage retries | 0 | 0 |
| Frozen revision | 3 | 419 |

Time ranges span the two runs of each fixture, in milliseconds. Buckets
are exclusive. The page buckets include the SQLite calls, cursor traversal,
JSON decoding and validation. The counters do not isolate SQL execution.

| Existing timing bucket | Small (ms) | Large (ms) |
| --- | ---: | ---: |
| Hash page | 28.77–42.65 | 3,261.78–3,394.58 |
| Hash excluding pages | 24.52–35.28 | 46.39–52.67 |
| Replay page | 24.33–29.86 | 3,324.61–3,377.18 |
| Replay excluding pages | 5.69–8.55 | 27.70–28.04 |
| Wait | 26.76–26.87 | 8,386.23–8,452.11 |
| Attempt elapsed | 119.68–156.05 | 15,119.54–15,380.27 |

Both fixtures saved the same typed curve, including its input hash, nine
outcomes, exact window boundaries, acquisition and contributing revisions.
The higher frozen revision in the large fixture reflects its additional
commits. The benchmark compared these outputs across fixtures using the same
implementation. The independent numerical and hash oracles are prior T04b4
evidence and remain required for a future optimized reader.

On the large fixture, page work and actual host waits accounted for about
99% of measured elapsed time. The profile-only history isolates the effect
of unrelated effects, and omits the per-envelope observation queries
that would occur for other rides. The harness measures from worker-side
attempt timing and omits waiter notifications, other runtime subscribers,
and Karoo storage and scheduling. These observations do not estimate
tap-to-save time on Karoo.

## Approved implementation

The owner approved this live Calculate follow-up after reviewing the baseline.
The shortcut and the manual live session picker use the same route. Preview
and FIT calculations continue to use the existing full replay reader.

The repository seeks by batch revision and resumes at the last raw
`(revision, item)` key. Each query returns up to 256 raw effects. For live
queries, the repository parses their JSON and checks the three persisted
membership fields before constructing effect objects or validating observation
links. An empty selection yields to the canonical-first outer worker and
retains the raw continuation. Both passes stop at the same frozen revision.
The timing snapshot keeps the historical scan counters for raw rows and adds
internal decoded-effect counters. Page counts still include the final empty
fetch.

The initial SQLite JSON filter prototype materialized all effects on the
tested native SQLite builds. The implementation uses platform JSON parsing to
classify membership without a SQLite JSON feature dependency. Unknown effect
versions and ambiguous membership pass through the existing full decoder.
Malformed JSON syntax still fails parsing. For classified unrelated effects,
full body and linked observation validation are no longer performed during
this calculation. Selected effects retain their existing validation. The
schema, stored result and hash formats, and analysis pacing are unchanged.

SQLite still visits the frozen prefix. The revision-range seek avoids
repeated prefix rescans. A local SQLite query-plan check shows a range search
on the unique revision index and an effects lookup on the batch/item primary
key. SQLite may sort the item order within a revision. A persisted session
index would be a separate change.

## Proposed acceptance for T04b4 follow-up

| ID | Evidence required |
| --- | --- |
| Scan-1 (R03/R04, V06/V15) | Compare ordered selected `(revision, item)` sequences against the current reader at the same `R`. Exercise envelope-only, change-only and break-only membership, mixed-session effects, checkpoint-only references, equal-revision pages and sparse windows including empty windows between matches. Include valid historical storage and provenance versions. Verify unsupported or unclassifiable inputs take the defined compatibility path. |
| Scan-2 (R04/R07/R12, V06/V09/V16) | Compare all nine durations, exact watts and start/end boundaries, coverage gaps and exact unavailable reasons. Use known window oracles for missing, silence, pause, loss and end boundaries. Compare input and profile hashes, target identity, acquisition manifest and metadata, frozen and contributing revisions, effect and interval counts, algorithm/policy versions, and saved cohort/slot. Pin the code version or account for its expected change, and compare creation timestamps as execution metadata. Verify one saved generation and exact same-session readback after reopen. |
| Scan-3 (R03/R11/R12, V04/V13/V15/V17) | Interleave canonical writes above `R` during both passes, including in empty windows. Assert canonical-first and stop checks before another window or effect, identical fixed-prefix results, no starvation, and existing cancellation/retry behavior when recording starts or storage blocks. Keep at most one bounded window and no long read transaction across turns. |
| Scan-4 (R11, V13/V17) | Run the matched short-ride pair and a similarly sized history with other rides and linked observations. Report raw candidates visited separately from the effects materialized and used, page calls including empty/terminal pages, steps, waits and all timing buckets. On the matched large fixture require 167 materialized effects per pass and at most 760 Job steps total (two passes of 167 effects and at most 210 window-advancement turns plus phase transitions). Inspect the actual seek plan for repeated prefix rescans. Compare host time with fixture creation excluded and report any regression in page time. |

The measurement above describes the original reader. The implementation results
are recorded below.

## Implementation results

The original and optimized host runs each use a small fixture and a fixture
with 53,311 raw effects on simulated API 32 and 34. The new run also repeats
the pair with one other stored ride and its linked canonical observations.
The second pair has 338 effects in the small fixture and replaces 168 Idle
effects with effects of the other ride in the large fixture. Within each
pair, timing starts after fixture writes. Time ranges cover the two API
executions of the debug test and are rounded.

| Fixture | Raw / decoded / selected per pass | Pages per pass | Steps / waits | Elapsed |
| --- | ---: | ---: | ---: | ---: |
| Original small | 170 / 170 / 167 | 2 | 343 / 21 | 120–156 ms |
| Optimized small | 170 / 167 / 167 | 2 | 337 / 21 | 76–135 ms |
| Original large | 53,311 / 53,311 / 167 | 210 | 106,625 / 6,664 | 15.12–15.38 s |
| Optimized large | 53,311 / 167 / 167 | 210 | 753 / 47 | 2.26–2.54 s |
| Optimized small with other ride | 338 / 167 / 167 | 3 | 337 / 21 | 80–91 ms |
| Optimized large with other ride | 53,311 / 167 / 167 | 210 | 751 / 46 | 2.24–2.29 s |

| Exclusive bucket (ms) | Optimized large | Optimized large with other ride |
| --- | ---: | ---: |
| Hash page | 1,104.18–1,247.85 | 1,086.81–1,098.63 |
| Hash excluding pages | 21.57–27.01 | 16.76–18.07 |
| Replay page | 1,067.41–1,182.28 | 1,076.77–1,103.43 |
| Replay excluding pages | 1.44–2.60 | 1.35–1.62 |
| Wait | 58.84–60.89 | 57.40–58.26 |

- **Scan-1:** Native SQLite tests compare the ordered decoded effects with
  the original reader across a same-revision page boundary, an empty
  window, envelope-only membership, change-only membership and a mixed
  session effect containing a target coverage break. Checkpoint-only
  references are skipped. An unknown effect version fails through the
  existing decoder, and records committed beyond the frozen revision
  stay outside the windows.
- **Scan-2:** The matched pairs compare the exact typed saved curve and
  persisted provenance after excluding the request timestamp. Result
  generation, slot and reopen are checked. The existing independent
  T04b4 hash and window oracle still runs, together with the existing
  core coverage and live storage-version regressions.
- **Scan-3:** The matched pacing regression injects canonical writes above
  the frozen revision before analysis turns, including in the sparse
  windows. The existing cancellation, retry and storage failure regressions
  cover the live gates and terminal handling.
- **Scan-4:** Both large matched fixtures materialize 167 effects per pass
  and finish below the 760-step bound. The repository query plan uses a
  revision range and an indexed effects lookup. The page-time improvement
  includes reduced decoding and validation, rather than isolated SQL time.

Source review covered the repository and calculation diff at base `c5e4a94`.
Selected effects retain envelope-to-observation consistency checks. There
are no new data outputs, production logs, permissions, or schema writes.
Only synthetic data was used. Karoo latency remains unmeasured.

Final offline verification on JDK 25 passed Spotless, core check (120
passed, one opt-in private FIT test skipped), Android debug
(346 passed) and preview (370 passed), and both Android lint
variants. Strict OpenSpec validation, relative Markdown links and
`git diff --check` passed.
