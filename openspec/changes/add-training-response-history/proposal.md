# Training response history

## Why

Existing trainer rides contain comparable blocks at roughly 150 W. Show
how heart rate at that workload changes across rides, with access to the
recorded result and its context. This is an experimental training
observation in bpm. R06 physiological estimation remains research-gated.

## Scope

Propose a post-ride result card, a compact trend widget within that card,
and durable per-ride results for an explicitly comparable indoor cohort.
Reuse the existing result-generation authority and history read pattern.
The app widget is the first slice. A native Karoo ride field is a possible
follow-up using the same read model.

R02/R07/R08/R12 map to V02/V09/V10/V15/V16. See the
[offline observations](../../../docs/algorithms/vo2max-estimation.md#repeat-load-comparison-within-the-indoor-fit-export)
and [Power history precedent](../../../docs/spdd/tasks/t08b2-power-history-timeline.md).
The owner approved the manual FIT-only 150 W software slice and synthetic verification.

The owner requested a separate current estimated VO₂max readout and a
recent-ride average. The [design](design.md#vo₂max-card-proposal) records
the proposed presentation and aggregation policy for the later R06 slice.
