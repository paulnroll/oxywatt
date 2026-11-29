# Design

## Context

Source review uses origin/main at 0635a9e. It includes the installed 0.12.0
implementation source 65eda04 and the later preview provenance fix. The
[T04b4 picker](../../../docs/spdd/tasks/t04b4-local-session-selection.md)
lists up to 20 recently persisted snapshots in row replacement order.
`DiagnosticRuntime` and `LiveCurveController` own selection, eligibility,
the explicit request, durable results and cancellation. The
[T08b2 timeline](../../../docs/spdd/tasks/t08b2-power-history-timeline.md)
reads saved results by cohort and [T01f](../../../docs/spdd/tasks/t01f-fit-history-recovery.md)
keeps imported FIT separate. Those workflows retain their existing authorities.
The new capability covers the post-ride shortcut.

## Goals / Non-Goals

**Goals:** Surface one committed live session, calculate through the existing
worker on rider action, and open that session's saved result.

**Non-Goals:** Automatic processing, an unbounded history lookup, changes to
the history chart or field binding, FIT import, new persistence, and device or
physiology verification.

## Decisions

- Filter the existing bounded snapshot page to locally ended Karoo live
  sessions. Order the candidates by persisted UTC end receipt and use UUID as a
  deterministic tie-break (greatest UUID in natural order). Snapshot row
  replacement order bounds the input page. The shortcut uses local clock order
  within that page. Use the existing
  controller's eligibility checks after resolving the candidate so an excluded
  or incompatible latest ride cannot silently send the rider to another ride.
- Keep the shortcut a distinct entry point from manual selection. Pass the
  displayed UUID and snapshot revision through the existing source-owned worker
  and revalidate against current state before arming. Avoid calling the existing
  separate select and request actions back-to-back because selection resolves
  asynchronously. Reuse the gate, idempotency, busy handling, cancellation and
  persistence policy. Refresh the bounded page on committed revision changes
  between enrichment passes. Keep the picker in its existing row order and
  preserve loaded card statuses when an automatic refresh finds identical rows.
- Show the existing saved-result detail for the matching live session and
  compatible analysis slot. Keep result access read-only and UI strings in
  resources. Preserve unavailable-duration reasons and the existing terminal
  status if a calculation fails. The worker caches the compatible result for
  the shortcut candidate during normal list enrichment. Opening the detail
  uses that read-only snapshot and does not select a session or enqueue work.

## Risks / Trade-offs

An older session may fall outside the bounded view. The shortcut reports the
scope instead of implying a search across all stored rides. A stale view or
concurrent ride transition can invalidate a tap. Revalidate the target and
existing gates, preserve active recording priority, and surface the result.
Synthetic verification can establish workflow behavior and data integrity.
Hardware behavior remains unverified for this feature.
