# Design

## Context

The source baseline is `origin/main` at `ed01ade`, the merge of PR #66.
The [acquisition evidence](../verify-live-background-acquisition/evidence.md)
records one committed observed-start local end in the controlled display-off
follow-up. The [Last Ride evidence](../last-ride-power-curve/evidence.md)
records one manual Calculate, one pending generation becoming available and
same-UUID readback across HOME. Four durations were available and five lacked
coverage. The attached 0.13.0 trial used a build preceding the PR #65 replay
optimization. The roughly nine-minute first saved readback includes navigation
and supplies no completion deadline. Automatic dispatch, restart recovery,
unplugged behavior and independent numerical validity were outside that trial.

The completed Last Ride change still carries its contract under its change
directory. Use it as the predecessor. Synchronize its accepted delta to
`openspec/specs/last-ride-power-curve/` before applying this successor delta
to maintained specs. Preserve LR01–LR05 and the evidence.

## Goals / Non-Goals

Prepare and expose the observed curve for the exact qualifying UUID using the
source-owned Android worker. Keep the Activity and field read-only on open.
The scope excludes a new scheduler, native ride reconciliation, estimator
changes, backfill, and device validation.

## Decisions

1. **Commit is the trigger.** At the transaction that first commits the
   transition to `ENDED_LOCALLY`, record a compact intent keyed by UUID and
   the existing compatible live analysis slot. Store the committed end receipt
   and input revision. Require `OBSERVED_START`, no ambiguity group, and the
   existing compatible Karoo adapter, normalization and lifecycle policies.
   A pause followed by the committed Idle end can qualify. Initial or repeated
   Idle, interrupted recovery, cold attach, FIT and pre-feature ended rows
   create no intent. Power coverage is evaluated by replay after qualification.
2. **Reuse work by durable identity.** Extend the canonical transaction and
   existing analysis persistence. Give each automatic intent a stable request
   ID and durably associate the generation in the transaction that allocates
   it. Keep the pinned revision and replay provenance stable across restart.
   Resume a matching pending generation by rebuilding computation from the
   pinned inputs. A committed terminal outcome closes the intent atomically.
   An uncertain acknowledgement is resolved by durable readback before any
   retry. An already compatible saved result satisfies the intent without a new
   generation. A legacy pending run without provable matching identity is
   surfaced as requiring explicit recovery, with no automatic replacement.
   An upgrade initializes empty intent metadata and preserves legacy rows.
3. **Arbitrate on the existing worker.** Keep one analysis in flight. Drain
   canonical writes first and require the current source epoch's committed
   Idle, healthy storage and existing analysis gate at arm time and through
   processing. Read durable candidates in bounded pages, oldest end revision
   first with UUID tie-break. Yield to ingestion between existing bounded
   steps. On Recording, Paused, Unknown or source loss, stop replay and defer
   the automatic intent for the next eligible worker opportunity. Preserve its
   request and generation. Rebuild volatile replay state as needed. A terminal
   write already committed remains authoritative. Never wait for analysis
   before accepting or saving new ride input.
4. **Coordinate with Calculate.** Both manual entry points capture an exact
   UUID. A valid same-UUID Calculate joins the durable request or opens the
   existing compatible saved result through the existing read-only action.
   Same-target work shares one generation even if the tap races with dispatch.
   A valid different-UUID manual request can run before queued automatic work
   when the worker is free. While busy, show busy and require a new tap for that
   different UUID. Preserve stale-tap validation, manual picker access and
   manual-only cancellation behavior. After a definitive terminal failure,
   a permitted explicit retry may allocate a new generation as a distinct
   rider request. Automatic recovery never does so.
5. **Project the displayed UUID.** Keep Last Ride’s bounded candidate order
   and select only locally ended live sessions per its predecessor contract.
   Starting a ride leaves the prior ended ride displayed with a waiting
   status for its unfinished automatic request. Once a newer end wins the
   projection, all Last Ride status and results follow that UUID. Old work
   remains addressable by its original UUID. For replay with no qualifying
   window show insufficient continuous power coverage. With partial coverage
   show the saved curve and reasons per unavailable duration. For canonical
   end write failure show storage blocked on the last committed projection
   without introducing an uncommitted ride card. For an analysis write block,
   show storage blocked for the affected UUID and keep the exact durable
   intent pending. Expose a saved result only from committed compatible
   readback. Retry temporary storage failures using existing backoff while
   gates allow. No cap changes, deletion or fast retry loop.
6. **Keep the existing scientific contract.** Use the compatible live slot,
   frozen input hash, same source and method versions, valid zero readings and
   existing confirmed intervals. Gaps, missing readings, pauses and recovery
   discontinuities break coverage. The computation can report available
   windows within valid intervals and cannot bridge a break. Keep existing
   history and field projection rules for newly saved results.

## Risks / Trade-offs

Rapid follow-on rides can defer analysis indefinitely. Persist one compact
intent per qualifying retained session with its lifecycle tied to that session
and existing storage limits. Page outstanding intents and avoid preloading
curves or an in-memory queue sized to history. Re-running interrupted replay can
cost additional CPU. Preserve the existing work budgets and bounded effect
pages, and verify acquisition priority on synthetic interleavings. Worker
residency and scheduling depend on Karoo runtime availability.

Owner review should confirm the observed-start eligibility rule, deferred
resume after the next Idle, shared manual/automatic arbitration, and explicit
retry after definitive failure. The transactional intent and generation
association require a compatible local schema migration.
