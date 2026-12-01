# Evaluate cycling VO₂max history

## Why

Evaluate whether existing indoor rides can support a reproducible cycling
estimate and what they can already show about within-rider change. The
owner asked for a separate Estimated VO₂max card with a dated latest
estimate and a recent comparable-ride average.

## Scope

This research and planning change uses `skip_specs: true`. R06 and the
[T07a audit](../../../docs/spdd/tasks/t07a-vo2max-method-audit.md) remain the
authority for method admission. The [existing Training response change](../add-training-response-history/design.md)
defines the separate 150 W observation. See the [experiment](design.md)
and [executed evidence](evidence.md).

Current work covers existing-file screening, descriptive Apple context
when samples are supplied, and an implementation proposal. R02/R06/R07/
R08/R10/R12 map to V02/V08/V09/V10/V12/V15/V16. Numeric estimation and the
card require a reviewed method and named implementation approval. The
current work uses existing records and local research artifacts.

## Recommendation after PR #71

Defer the Estimated VO₂max card and stop retrospective estimation on this
cohort. The published five-minute maximal cycling test has reproducible
arithmetic and a cycling reference. The offline screen found 0 of 11 rides
with the documented protocol and dated rider mass needed to use it.
See the [eligibility report](evidence.md#five-minute-maximal-test-follow-up)
and the [conditions for reopening](design.md#conditions-for-reopening).
The prior card design remains a conditional proposal.
