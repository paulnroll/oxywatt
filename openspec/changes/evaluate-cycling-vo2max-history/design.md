# Design

## Original retrospective experiment

Test the revised Ekblom–Bak 2016 two-stage candidate on the existing
indoor Zwift cohort. Freeze Table 3 and the published Methods before
looking at estimates. The candidate is reproducible and uses power and HR
recorded on a cycle ergometer. Its reference was treadmill gas testing.
Passing a replay gate would establish coverage for this cohort. Using its
output as a cycling VO₂max estimate requires evidence against cycling CPET.
[Björkman et al.](https://link.springer.com/article/10.1007/s00421-016-3412-0)

1. Use one deduplicated FIT per ride. Preserve recorded clocks, timer
   segments, paired power/HR and cadence, declared trainer/power/HR sources,
   calibration and conditions. Require explicit evidence of the test
   protocol and high-stage exertion, equation-compatible age and sex,
   dated body mass and applicability to the source population. Unknown
   HR-altering factors and unknown equipment transfer stay explicit.
2. First run a permissive exclusion screen. A ride needs a contiguous
   four-minute candidate near 30 W. Search all one-second starts for
   240 seconds with at least 216 paired records and mean paired power
   of 27–33 W. This screen can over-admit pauses, unstable blocks and
   cadence mismatch. Record failures separately. The tolerance and
   coverage are exploratory screening parameters.
3. For any surviving ride, require documented protocol fidelity and
   equipment applicability before emitting a research result: about 30 W
   at 60 rpm for four minutes followed directly by four minutes at the
   documented higher workload chosen for Borg RPE about 14. For a
   longitudinal comparison hold both workloads and equipment consistent.
   Use the four source HR samples at 3:15, 3:30, 3:45, and 4:00 of each stage.
   Refuse unsupported time or context, a pause/gap in either stage, absent
   or unstable stage evidence, missing HR samples/profile, nonpositive
   workload separation, or an input outside the documented protocol and
   equation domain. Freeze acceptable protocol deviations and minimum
   workload separation from protocol and equipment evidence before numeric
   execution. Use documented stage workloads and the T07a S1 coefficients
   for ln(L/min), exponentiate, and normalize by dated mass
   (1000 × L/min ÷ kg). Retain absolute and relative output so that a
   mass-driven change can be identified. Record eligibility and reasons
   for every ride and include all rides in the coverage denominator.
4. To assess change in one rider, use two distinct time epochs with repeated
   same-protocol visits within each epoch and independently repeated
   cycling CPET references temporally matched to them. Freeze matching
   windows and meaningful change thresholds before assessing direction.
   Use within-epoch repeats to estimate variation in both methods, then
   compare the signed and absolute between-epoch changes. Classify
   increase/decrease only when the change exceeds the predeclared
   repeatability and meaningful-change bounds. Count false directions,
   missed changes and indeterminate pairs along with coverage. Recheck
   conclusions leaving out one ride at a time and with measured HR,
   power and mass uncertainty. A single person's two epochs provide a
   case comparison. Without repeat visits and qualifying CPET, report
   descriptive observations and abstain from a detection claim.

## Descriptive comparison with Apple

Use the first qualifying 150 W block per ride and show the median- and
last-block sensitivity from the existing screen. Keep the two earliest
and two latest ride dates as fixed groups. For each group use the closed
date span of its rides in Europe/Warsaw. Use Apple Cardio Fitness samples
within those spans, one daily median per distinct local date and then
the median of those days, with at least two Apple dates in each span
for an early/late contrast. Report count, span and late-minus-early
difference separately in each series and its original units. Show sparse
or outside-span readings as dated context with no interpolation. Compare
directions descriptively and note activity/source changes. Apple Watch
derives estimates from outdoor walk, run and hike workouts. These samples
serve as context without entering candidate eligibility, fitting or the
cycling average. [Apple Cardio Fitness](https://support.apple.com/en-sg/108790)

## Conditions for reopening

For the five-minute candidate, require documented maximal-test intent
and start/end markers, the published preparation or a validated equivalent,
an uninterrupted power trace for the marked 300 seconds, dated measured
rider mass, and comparable calibrated power equipment. Keep warm-up HR
and cadence, measured HRmax provenance, recovery and exertion notes,
equipment/calibration, and context for cooling, prior load and fueling.
The validated applicability of any protocol or equipment deviation remains
an open research question. Historical notes and weights tied to the
specific rides could reopen a coverage check. Sufficient qualifying tests
and independent cycling references would reopen the scientific decision.

For a within-rider case study, use at least two visits on separate days in
each of two stable epochs, with familiarization and matched equipment,
warm-up, pacing instructions, recovery and conditions. Use more repeats
if needed to estimate day-to-day variation with useful precision. Pair
each epoch with repeated, independently measured cycling CPET of declared
maximality status within a predeclared time window. Record W, dated kg and
W/kg separately, and retain both absolute and mass-normalized CPET values.
Check whether any change is sensitive to mass, calibration or one visit.
An isolated change in W/kg can reflect mass, pacing, fatigue or changes in
anaerobic contribution as well as a change in aerobic capacity.

Before comparing epochs, predeclare a meaningful change threshold and
estimate within-epoch typical error for each method separately. Under
independent, comparable errors, a large-sample 95% noise bound for the
difference between two epoch means is
`1.96 × typical error × sqrt(1/n_early + 1/n_late)`. Account for small
samples, uncertainty in typical error and any systematic retest drift.
Require a difference that clears both the noise and meaningful-change
bounds, and agreement in direction with independently resolved CPET change.
Report discordant directions, missed changes and indeterminate pairs.
A case study can inform further research, with broader method admission
still subject to T05b O1–O5.
[Bland and Altman](https://www-users.york.ac.uk/~mb55/meas/ba.htm)

## Conditional card design

Once a method is admitted, propose a manual FIT-only synthetic-first
slice. A bounded Idle worker runs a pure core calculation for one
already imported ride, with canonical writes taking priority. Reuse
the saved scalar/generation authority per exact session UUID and model
cohort. Persist eligible output or a stable refusal with input revision,
model, parameters, profile, recorded time and cohort provenance. Open
the card from saved projections. Any finite read or calculation bound
must surface insufficient data or an explicit limit.

- **Latest estimate** is the newest eligible saved ride by FIT activity
  time, with its date and mL/kg/min. Show the newest workout's pending
  or unavailable reason when displaying an older estimate. Mark an
  estimate beyond the approved freshness horizon as historical.
- **Recent average** is an unweighted mean of the last five eligible unique
  rides in the latest eligible result's cohort, within a freshness horizon
  to be approved with the method. Require at least three. Show count and
  date span. Retain the contributor generations and exclude superseded,
  stale, or incompatible results. Match rider, protocol, environment,
  equipment, model, preprocessing and calibration configuration. Retain
  each dated input profile and apply method-specific comparability rules.
- Keep Training response in bpm at 150 W as defined by its own change.
  Until method admission the proposed VO₂max state is **Cycling estimate
  unavailable**.

Card rules are provisional. The scope covers synthetic acceptance for
eligibility/refusal, units, deterministic arithmetic, durable reopen,
supersession, freshness, no result, a single result and mixed cohorts.
It does not include Apple integration, automatic backfill, a native
field or hardware validation.
