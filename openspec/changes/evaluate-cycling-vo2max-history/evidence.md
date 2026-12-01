# Evidence

## Baseline and device evidence

PR #70 merged on 2026-12-01 at `f263e25`, the verified main head at
review time. OpenSpec validation, Formatting and JVM checks, and
Synthetic FIT decoder verification succeeded on the PR. The merge
commit CI also succeeded. Work is isolated from local edits.

The one-workout Karoo evidence in the
[Training response task](../add-training-response-history/tasks.md#karoo-one-workout-numeric-result-and-reopen)
records agreement with an independent FIT calculation and unchanged UUID
and authoritative generation after Activity reopen. That check established
numeric and persistence behavior for one 150 W observation.

## Retrospective screening

Replayed the existing local archive screen. Eleven deduplicated indoor FITs
had jointly observed power and HR. The owner previously confirmed same
trainer and power source. Four rides qualified for the earlier descriptive
150 W screen, with one first-block observation per ride. The later two
rides had median HR 5.3 bpm above the earlier two. Median- and last-block
selection gave +7.3 and +6.4 bpm respectively. The descriptive archive
screen and the one-workout Karoo check are separate evidence. Historical
conditions and calibration remain uncertain. This is a repeat-load HR
difference with no established physiological attribution.

Across the 11 indoor FITs, zero had even a permissive 30 W candidate
(27–33 W mean and at least 216 paired second bins in a four-minute window).
The screen examined every one-second start and allowed gaps and pauses
within the coverage allowance. This deliberately permissive test found
no candidate for the frozen input screen. The two-stage protocol therefore
has zero demonstrated eligible rides in this cohort. No research estimate
was calculated. Repeat cycling CPET references are absent.

## Apple Cardio Fitness context

The owner supplied monthly and weekly Apple Health charts. The weekly
views identify one plotted day in the early ride span and seven in the
late span. The other point in the first displayed week falls before the
early span. The charts end one day before the final qualifying ride.
Counts refer to plotted days. The owner confirmed that the Apple estimates
come from running. The charts do not expose exact sample values or identify
the individual workouts. The early span falls
short of the predeclared two-day minimum for an early/late contrast,
so no quantitative Apple contrast was computed. The charts support a
descriptive mid-month dip followed by a rise.

The Apple chart rises late in the month while the later indoor ride pair
has higher observed HR at comparable power. These observations cannot
establish change in cycling VO₂max. The screenshot and individual
readings stay outside Git.

## Five-minute maximal test follow-up

### Baseline and source review

On 2026-12-01, [PR #71](https://github.com/paulnroll/oxywatt/pull/71)
was verified merged at `07cf8127b08c6f4cff3254c99d56d96302bfc3cd`,
also the current remote main head. Both runs of OpenSpec validation,
Formatting and JVM checks, and Synthetic FIT decoder verification succeeded.
Follow-up edits use an isolated checkout of that commit.

The bounded follow-up to [T07a](../../../docs/evidence/t07a-vo2max-method-audit/README.md)
looked for published cycling equations based on maximal timed power that
might fit the existing power trace. T07a had found unmet gas or protocol
inputs and insufficient published details for passive wearable methods.
Sitko et al. studied 46 road cyclists from recreationally trained to
professional. Their 5MT model predicts cycling VO₂max in mL/kg/min as
`16.61 + 8.87 × (mean 300 s power in W / body mass in kg)`
(Table 3 and the worked example; the abstract rounds the intercept to
16.6). HR is used to reproduce the warm-up, while the regression uses only
test power and mass. In the source Methods, riders returned after 72 h
of rest following a graded cycling gas test. On a Tacx Neo Smart 2T,
the warm-up used 15 minutes at 75% of the prior test HRmax, three
fast-pedaling intervals at 100 rpm and 90% HRmax with easy recovery,
then three easy minutes before a paced maximal five-minute bout. The
reference used a VO₂ plateau or the study's alternative multi-criterion
maximality rule. The 5MT model's in-sample R² was 0.71 (95% credible
interval 0.61–0.77).
[Sitko et al.](https://pubmed.ncbi.nlm.nih.gov/34225254/)
[Article Methods and Table 3](https://www.scribd.com/document/730072796/sitkoInpressijspp)

Borszcz et al. tested the equation in 49 male cyclists with an exhaustive
graded cycling test and a separate stationary five-minute time trial.
Predicted minus measured VO₂max averaged −6.6 mL/kg/min, with 95% limits
of agreement −17.2 to +3.8 mL/kg/min. These are cross-sectional agreement
results. A constant offset would cancel in a difference, but the stability
of individual bias and sensitivity to actual physiological change still
require repeat data. Re-estimating the coefficients would leave the
archive's input and protocol gaps unresolved.
[Borszcz et al.](https://pubmed.ncbi.nlm.nih.gov/38569579/)

### Offline qualification

Reused the same 11 indoor Zwift FITs from the existing joint power/HR
cohort, without broadening to outdoor rides. Fitdecode 0.11.0 read the
existing cycling export and standalone FITs. Archive entries marked Ride
or Virtual Ride and standalone FITs identified as cycling were screened,
with byte deduplication by SHA-256 after decompression. Virtual Ride or
an indoor/virtual/spin FIT subtype identified the indoor cohort. The
existing paired power/HR filter was retained only to reproduce the
denominator. For the structural check, count consecutive recorded
timestamps one second apart with present power, resetting at any gap,
missing power or timer transition to/from a stopped state. Assume active
at the first sample if timer state is undeclared, for this permissive
check only. Both 300 recorded second bins and the stricter 301 records
spanning 300 elapsed seconds gave the same coverage. This check assesses
trace availability before any test boundary is asserted.

| Check | Rides | Evidence |
| --- | ---: | --- |
| Continuous power sufficient for a five-minute window | 11/11 | All pass even with 301 consecutive samples. |
| Documented maximal 5MT and matching preparation | 0/11 | All 11 lack verified 5MT intent, boundaries and preparation in the available FIT/workout and export metadata. One test label referred to FTP. An observed best power window does not establish a maximal test. |
| Dated rider mass linked to the ride | 0/11 | All 11 lack a qualified mass in the inspected records. Bike weight and weighted power fields supply no rider mass. |
| Overall eligibility for the published equation | 0/11 | The protocol and mass refusals overlap on all 11. No estimate computed. |

Same trainer and power source are owner-confirmed. Assessment of
calibration, rest and context, and transfer to the study protocol remains
open. There are no repeated matched cycling CPET references for these
rides. This is a bounded assessment of the available records. Archive
labels, file hashes, ride-level output and the offline script stay outside
Git. Apple running estimates remain contextual and Training response
remains the separate observed HR in bpm at 150 W.
