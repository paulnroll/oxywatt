# Design

## Visits and controls

Use six scheduled visits on relative days 1, 3, 5, 8, 10 and 12,
starting on the rider's first available day. Use an optional familiarization
before day 1 and exclude it from the six. Six visits are a feasibility
target with limited statistical precision. Report missed and refused
visits in the original denominator. Allow up to two replacements on
separate days within seven days after day 12 and report the supplemental
attempts separately. Decide replacements from attendance and qualification
alone, before looking at between-visit differences.

Before day 1, privately record the reference time of day, room temperature,
fan setting, seated position and comfortable cadence target. Use the same
rider, bike, trainer, power and HR sources, indoor setup and FIT recording
mode. Record power calibration or zero-offset status according to the
equipment procedure. Keep visit start within one hour of the reference,
room temperature within 2 °C and average hold cadence within 5 rpm of the
target. Use the same fan setting and seated position and avoid hard
training in the previous 24 hours. Keep usual pre-ride hydration and
caffeine timing comparable and record deviations. These are pilot
controls. Record context before opening the HR result. Defer a visit if
unwell or unable to meet the scheduled controls.

Use the same 10-minute warm-up below 130 W, followed by seven continuous
minutes at 150 W. Mark the hold start and end using FIT laps or a private
timestamp aligned with the recording clock. The extra hold time allows
for the existing 30-second scan grid. Use the existing first-eligible-block
calculation on the full FIT. Require its lead-in and analysis block to
fall within the marked hold. If they fall outside it, refuse the visit.
Follow the existing gap, joint coverage, stability and resource limits.

Count missed visits separately from completed visits refused for
protocol/context, missing inputs or calculation eligibility. Include a
visit in the primary summary only if the required context is recorded
and within the pilot controls and the first block qualifies. Tabulate
all applicable refusal reasons and report their overlap. With fewer
than four eligible visits, report coverage and descriptive results
without interpreting the variation estimate. Four is a reporting
floor for this pilot, with precision still assessed at six.

## Offline readout and decision

For each scheduled visit retain source provenance, qualification,
protocol deviations and a single unrounded first-block bpm and mean
watts when eligible. Keep raw FITs, timestamps, visit-level data and
identifiers outside Git. Report accepted/attempted, refusal counts,
mean HR, between-day sample SD, adjacent differences and watts range.
Use that sample SD as a preliminary within-rider error estimate only
if the baseline looks stable. Report the uncertainty with so few visits
and show how dropping each visit changes the estimate. Treat drift and
marked sensitivity as reasons to collect a better baseline. Multiple
blocks from one ride count as one visit.

Compare the historical +5.3 bpm descriptively with the scale of that
variation. The historical rides have separate context and cannot
retrospectively establish a training effect. For a future matched
two-period comparison, freeze a practically meaningful bpm threshold
before looking at the contrast. With adequate replication and stable,
independent visit errors, the noise scale for a difference between two
means is the within-period SD times sqrt(1/n_early + 1/n_late). Use an
interval that accounts for small-sample uncertainty. Report inconclusive
when coverage, comparability or precision is insufficient. A resolved
difference is a change in observed HR at 150 W. Attribution would require
further evidence. See [repeatability and agreement](https://www-users.york.ac.uk/~mb55/meas/ba.htm).

### Offline FIT checker

With fitdecode 0.11.0 available, run the checker from the repository root.
Pass the marked hold start and exclusive end as whole seconds from the
first FIT timer event. For example, a hold beginning 10 minutes after
timer start and lasting seven minutes uses `600 1020`.

```sh
python tools/check_training_response_visit.py /path/to/private.fit 600 1020
```

The checker reads a completed cycling FIT through the same strict
decoder and completion checks as the offline FIT history exporter.
It emits one local JSON result without writing archived observations.
`PASS_SIGNAL_ONLY` means the first eligible block and its lead-in fit
inside the marked hold. Verify the visit context and protocol separately
before including it in the pilot. Treat the output as an independent
offline check. Exact agreement with the saved app result on a pilot FIT
remains to be verified.
