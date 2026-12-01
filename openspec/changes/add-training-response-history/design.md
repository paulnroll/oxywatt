# Design

## Post-ride card

Use a separate **Training response** card near **Last Ride**. Example
with invented values:

```text
Training response
142 bpm at 150 W
Indoor · 4 comparable rides

bpm
150 ┤           ╭╮
140 ┤     ╭─────╯╰──●
130 ┤─────╯
    └────────────────
     Nov 6      Nov 30

View history
```

Show the current result first. A detail view lists observed mean block
power, target power, qualified block count, workout date, and cohort.
Display a plain reason when the latest workout is pending, lacks paired
power and HR, or has no qualifying block. Preserve dated history without
implying it is a result for the latest ride. Show a compact line chart with calendar dates on the x-axis and bpm on
the y-axis. Connect consecutive comparable rides with straight segments,
emphasize the latest saved result, and leave the other markers hidden by
default. Break the line at workouts with unavailable outcomes. Use sparse
gridlines and reserve room for full axis labels. With one result show its
marker and value. With zero show an empty state. The line remains a guide
between observations. Omit interpolated readings, smoothing and directional scores
in v1.

## Result and provenance

Use the existing scalar-v1 analysis result and newest-generation slot
per exact session UUID, metric and cohort. Store bpm, a terminal outcome
with stable reason when unavailable, and provenance covering algorithm,
block-selection parameters, workload, input revision, time basis, equipment
and context declarations. Verify whether existing provenance and scalar
metadata can carry the block summary and time provenance before deciding
on schema changes. Keep raw receipts in the existing input store. Distinguish
local receipt chronology from recorded FIT activity time. Choose one
compatible time basis per series.

Treat indoor context, power source, target power and algorithm configuration
as series boundaries. On a method change, retain prior runs for reproducibility
and give the new configuration its own series. Build the widget from
authoritative saved results and keep contributor generation IDs with the
projection. The widget uses bounded saved-result reads on the existing worker
and yields to canonical writes. Opening UI only projects saved results.
The approved v1 trigger is the explicit request described below. Historical backfill remains a follow-up.

Use the historical 150 W screen as a candidate configuration. Freeze its
eligibility rules, timing basis, supported sources, resource bounds and
behavior on ambiguous or incompatible input before implementation. Validate
the post-ride app card first, then decide separately on a native ride field
and any automatic backfill.

## External comparison for method research

If the owner supplies dated Apple Health Cardio Fitness observations, retain
their source, date and mL/kg/min unit in the offline analysis. Apple documents
that Apple Watch estimates Cardio Fitness from outdoor walking, running or
hiking. Compare the direction of change across overlapping date ranges as
a separate series. A single external point provides context only. Using the
external estimates as cycling calibration or criterion validation would need
separate evidence. The first app slice continues to show the cycling metric
in bpm at the selected watts.

Source: [Apple Cardio Fitness](https://support.apple.com/en-sg/108790).

## VO₂max card proposal

Show a separate **Estimated VO₂max** card once a cycling estimation method
is approved. Use mL/kg/min for both values and retain the existing
**Training response** chart in bpm.

- **Latest estimate** shows the newest eligible saved ride estimate and its
  ride date. If the newest workout has no estimate, explain why and date
  any earlier estimate that is still shown.
- **Recent average** proposes the arithmetic mean of the last five
  qualifying rides in the same model, preprocessing and calibration cohort.
  Each ride contributes once via its authoritative generation. Show the
  contributor count and ride-date range. With fewer than three qualifying
  rides, show **Not enough comparable rides**. Three to five is a proposed
  display policy, pending review for the chosen method.
- Persist the per-ride estimate or unavailable reason with model and
  input provenance. Derive the average from saved estimates and retain
  the contributor generation IDs with the readout. Exclude stale,
  superseded and incompatible results using the approved freshness rule.
  Until a cycling method is approved, use **Cycling estimate unavailable**.

A dated Apple Health estimate can provide external context in the method
review as defined above. Its source and units travel with the observation.
Generating numeric cycling estimates and activating the card are separate
from the first Training response implementation decision.

## Approved first implementation slice

Use explicit **Calculate training response** for a selected, already
imported FIT cycling session. The owner confirms indoor context and selects
an equipment group before the request. Treat manual equipment grouping as
declared provenance. Require the existing FIT import provenance and readable
recording segments. A FIT import's synthetic lifecycle end uses
`SOURCE_STOPPED`; apply the established FIT session checks to it rather
than live-session end rules. Never admit an interrupted live session via
this exception. Use the FIT activity time basis throughout this series.

Freeze the first descriptive configuration at 150 W. Within each recording
segment, bucket paired source records into one-second bins using the last
metric per bin. Starting at the first power bin, scan every 30 seconds for
120 seconds of lead-in and a 180-second analysis block. Require 90% joint
coverage in each part, no crossing segment or gap greater than five seconds,
lead-in mean within 10 W of 150 W, analysis mean within 3 W, power
coefficient of variation at most 18%, and at most 5 bpm difference between
the two analysis halves. Use the first eligible block and its mean HR.
Preserve legitimate zero power and omit missing values. Report unsupported
input, insufficient coverage, no stable block, or resource limit as distinct
outcomes. These thresholds describe the first exploratory version.

Run the calculation as bounded work during Idle with canonical writes taking
priority. Read one workout through existing paged input reads. Cap the first
version at 6 hours of activity span and 150,000 observation rows, stopping
with an explicit unavailable outcome at either limit. Use the existing
durable analysis generation and scalar representation. Keep the saved
line chart to at most 20 recent eligible workouts plus their unavailable
states within the same bounded history read. Dates and provenance must
match the actual stored source. Real FIT execution, Karoo installation,
automatic analysis, a native field and numeric VO₂max are separate from
the approved synthetic-first software verification.


The implementation uses the existing 20 most recently persisted session
snapshots, filters those to supported FIT sessions, and orders the visible
results by reconstructed file date. This is a bounded recent view. The
group is saved as a local preference; the selected workout defaults to
the latest visible FIT on initial load. The card reports the selected
workout and the actual mean power of the first qualifying block.
The scalar terminal stores the measured block watts in versioned quality
metadata. Slot identity, source hash, input revision, parameter version and
declared equipment group survive reopen without a database migration.
