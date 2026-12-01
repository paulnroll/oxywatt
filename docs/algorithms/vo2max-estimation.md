# Cycling VO₂max estimation

Status: research-gated. No defensible production formula for passive ordinary rides selected in this discovery. R06 is retained, not considered complete.

Intended inputs: qualified power/HR segments, rider mass, explicit HRmax provenance and optional resting HR/calibration. Cadence may help qualification but is not guaranteed. No age-based HRmax fallback, fixed-efficiency truth, estimated FTP shortcut or fake laboratory precision.

Proposed research pipeline: identify stable, well-covered segments → evaluate HR lag/drift and model applicability → run a reviewed model → retain per-ride value or abstention with inputs/method/config → aggregate compatible accepted results. Segment duration, variance, lag and drift thresholds remain research parameters, not invented production constants.

Candidate family: regression/extrapolation of power versus HR with a published oxygen-cost relationship, or an explicitly calibrated model of individual response. Each requires justification for extrapolation, efficiency and HR response assumptions. A smooth regression and repeated rides do not eliminate systematic error. The [research ledger](../discovery/scientific-research.md) records why reviewed lab methods are not direct substitutes.

Before enabling: document every equation, unit, coefficient source, validation population/protocol, calibration requirements, sensitivity, abstention thresholds and supported use. Do not transplant ventilatory/gas-analysis inputs that our hardware does not measure. No universal default accuracy or confidence percentage is approved.

Results expose data coverage, applicability and validation status independently. Display mL/kg/min with restrained rounding determined by model evidence; preserve full computation internally for reproducibility. If an exploratory model is approved, visibly label it experimental. If no method qualifies, show unavailable and seek an explicit release-scope decision.

Trend: preserve per-ride accepted values and reasons for rejected rides. Separate indoor/outdoor and incompatible model/calibration cohorts until comparability is established. Smoothing specification is in the Canvas; it summarizes estimates and adds no physiological validity.


## T05b protocol proposal — 2026-11-11

[Canonical T05b specification](../spdd/tasks/t05b-evaluation-protocol.md). The proposed T05b protocol requires independently measured cycling CPET references, explicit VO₂max versus VO₂peak status, dated mass/normalization provenance and participant-level held-out evaluation. Sensitivity depends on actual T07 candidate inputs; no HR/mass/efficiency parameter is invented or universally required. No lawful paired dataset secured; experiment and product admission remain blocked.


## T05b executed protocol exercises — 2026-11-11

Owner approved T05b after merged PR #29. [B01–B08 report](../evidence/t05b-protocol-review/README.md) completes the bounded documentation exercise: separate FTP/VO₂max estimands, ten invented qualification cases, participant split/freeze rehearsal, reconciled coverage/refusal/error arithmetic, conditional sensitivity and explicit O1–O5 decisions. Self-reviewed evidence is ready for owner review; it is not a physiological study. Both experiment admissions remain NO-GO; no lawful matched dataset, justified scientific thresholds/sample plan or method selected. T06/T07 retain independent research/selection and later implementation; no automatic authorization follows. T05 protocol/reproducibility deliverables are now recorded, while parent scientific acceptance and deferred T02c/T03e/parent T04 live gates remain open.


## T07a executed independent audit — 2026-11-11

Owner authorized T07a following T06a; PR #33 merged during work and local main/branch updated. [G01–G08 report](../evidence/t07a-vo2max-method-audit/README.md) centralizes primary equations, protocol/population/reference and rights/access findings, input compatibility and conditional sensitivity. Recommendation: retain model_not_approved for ordinary-ride VO₂max on present evidence. VO₂max O1–O5 remain unresolved/blocked; no method, experiment, dataset or T07b implementation admitted. Any optional controlled-protocol direction requires a separate scope decision. FTP remains independent; R06/physiological V08 and deferred T02c/T03e/parent T04 live acceptance remain open. No application code, private FIT, dataset download, device action or framework.

## Owner intended use — 2026-11-11

Prioritize within-person change tracking over precise absolute agreement. Follow-up method review must evaluate longitudinal sensitivity, repeatability, confounders and coverage; smoothing alone cannot establish validity. Retain physiological units only with reviewed support for that claim, or separately specify an exploratory fitness proxy with honest labeling. No equation or implementation is selected.


## Separate observational experiment — proposed T08a1

[T08a1](../spdd/tasks/t08a1-power-hr-trend.md) specifies candidate equations, joint coverage/lag/drift/context refusals and a synthetic comparative experiment. It belongs to T08a history policy and does not select a T07 physiological method or authorize T07b. Its W and baseline-relative observations must not use VO₂max or FTP labels. Longitudinal physiological change, stability of individual bias and real-world coverage require repeated independent references; neither synthetic recovery nor smoothing supplies them.


## T08a1 executed software experiment — 2026-11-11

Owner approved [T08a1](../spdd/tasks/t08a1-power-hr-trend.md) after PR #35 merged. [H01–H07 evidence](../evidence/t08a1-power-hr-trend/README.md) records the synthetic A/B experiment through actual committed replay, scalar-v1/reopen, newest authority, fixed-baseline/raw reports and fault/cohort/resource checks. Ten new core tests and ten API 32/34 preview executions pass; full core 117 passes/one private-FIT skip, debug 92/preview 116, build/lint/release isolation and final focused checks pass. No production method/estimator, chart, schema, store or manifest was added.

Both candidates reproduce injected observational changes but show confounder-driven false directions; neither is selected for physiological interpretation. Software H01–H07 does not close O1–O5, R05/R06/physiological V07/V08, T07/T07b, T08b/c or deferred T02c/T03e/parent T04 live gates. No participant data or hardware evidence. Smoothing and legacy trend-v0 numeric defaults remain unapproved for this route.


## T08a2 qualification and pilot-readiness proposal — 2026-11-11

[T08a2](../spdd/tasks/t08a2-comparable-observations.md): Neither A nor B is selected. A lawful observational repeatability pilot need not use CPET, but cannot validate VO₂max change. Repeated independent cycling gas references and O1–O5 remain required for that claim; source HRV reliability cannot establish power–HR reliability.

Specification/publication only is authorized; named execution awaits owner approval. N, windows, HR/drift thresholds, meaningful change, baseline horizon and smoothing remain open with resolution paths. No lawful dataset admitted; real-data/scientific pilot is NO-GO. T05b O1–O5, physiological R05/R06, T02c/T03e/parent T04 live gates and T08b/c remain open. No bike, Karoo or private FIT required.


## T08a2 executed qualification review — 2026-11-11

[Task/evidence](../evidence/t08a2-comparable-observations/README.md): The executed qualification review retains model_not_approved. Observation repeatability without CPET can evaluate a descriptive signal; VO₂max-change validity still requires independently repeated cycling gas references with target/maximum status, uncertainty and timing. Neither A nor B is selected.

Real-data/scientific admission remains blocked; N, qualification thresholds, meaningful change, baseline horizon and smoothing remain unresolved without defaults. T05b O1–O5, T02c/T03e/parent T04 and T08b/c remain open. No new framework, storage, manifests or UI.

## First pass on existing workouts

The first practical question is whether the same rider produces different
power at comparable heart rates across existing workouts. Use a single
rider and power source, with indoor and outdoor sessions in separate groups.
Use already recorded power and HR with known time alignment. Report whether
the input offers enough comparable sessions before estimating a trend.
Reuse the qualified-segment and common-support approach in
[T08a1](../spdd/tasks/t08a1-power-hr-trend.md).

1. Inventory session coverage for paired power and HR, timing, pauses and
   known context. Record which sessions can contribute and why others cannot.
2. Select comparable steady efforts using coverage, segment stability,
   HR lag, drift and common heart-rate support. Fix selection and the
   reference HR from support before inspecting the direction of power change.
   Keep the same rules across workouts and avoid HR extrapolation.
3. Produce one power observation in watts per qualifying ride at the
   common HR reference. Show dated observations, same-context repeat
   differences, and change versus earlier rides. Treat each ride as the
   unit of replication. Report support, refusals and whether conclusions
   depend on one ride or a narrow HR range.
4. Proceed from coverage to a descriptive comparison only if comparable
   rides have joint support. Record a coverage finding otherwise. Use
   repeated cycling CPET references for any later claim about measured
   VO₂max change.

This is an offline exploratory analysis. Raw workouts, identifiers and ride
dates stay outside Git. Execution requires an agreed existing ride source;
the Karoo trial preparation and its private read-back are separate.

### Existing Karoo snapshot screening

The owner authorized use of existing workouts. A read-only screen of the
integrity-checked local snapshot found seven locally ended Karoo sessions and
one interrupted FIT import. Six of seven Karoo sessions had both power and HR
receipts. One Karoo ride supplied all 11 passing windows. The FIT import
provided 37 jointly covered candidate windows, all excluded by the stability
screen. The other Karoo sessions provided one covered but unstable window in
total. There is only one contributing ride, so between-ride common support,
repeatability and change remain unestimated.

The exploratory screen used disjoint three-minute windows starting with the
first power bucket in each recording segment, local elapsed one-second buckets
with the last metric receipt per bucket, at least 90% simultaneous present
power and HR buckets, power coefficient of variation at most 18%, and at
most 5 bpm difference between the two HR sample halves. Missing values were
left absent. These screening choices are provisional. No HR lag correction,
context matching, sensitivity sweep or physiological estimate was run.
The local analysis script and ride-level report are retained with the
private evidence outside Git.

### Local FIT archive comparison

With owner permission, screened the existing activity export and local FIT
files using fitdecode 0.11.0. Byte-identical files were deduplicated after
decompression. From 20 cycling FIT records with simultaneous power and HR,
11 were classified as indoor by virtual ride or FIT subtype and nine as
outdoor by GPS. Another 27 cycling FIT files had no simultaneous power and
HR. Re-encoded duplicates and matching power meter, calibration and
environment across rides were not verified.

The exploratory screen reused the 90% joint coverage, 18% power CV and 5 bpm
drift rules, grouping FIT records by timestamp and splitting at timer stops
and gaps over five seconds. Tested disjoint 2-, 3- and 4-minute windows.
Within each cohort and duration, chose an integer HR reference by maximizing
the number of rides with support within 2 bpm, with ties favoring proximity
to window HR. Combined matching windows using the median power per ride,
then compared medians of the earliest and latest equal-sized ride groups.

The 3-minute indoor analysis retained 95 windows across ten rides and six
rides within 2 bpm of 139 bpm. The later minus earlier median difference
was -17.0 W, with an 18.0 W median absolute difference between consecutive
matching rides. At the same HR, the 2-minute result was -6.3 W across six
rides, and 4-minute support shrank to three rides. When selecting HR
separately by duration, the 2-minute comparison instead gave +14.4 W at
155 bpm. The outdoor three-minute comparison matched only two rides.
These results do not establish a stable direction of change. HR lag,
sensor calibration, environmental effects and repeated CPET references
were not assessed. Files and detailed results remain outside Git.

### Repeat-load comparison within the indoor FIT export

All 11 indoor FITs recorded Zwift device metadata. None identified a
physical trainer or power meter in a way that established its identity
across rides. The equipment-matched comparison therefore had zero
verified rides. This does not establish that the rider changed equipment.

For an additional descriptive check, scanned 3-minute windows at
30-second steps using the existing joint coverage, power CV and HR drift
rules. Required average power within 3 W of the target and the preceding
2 minutes to have 90% paired coverage and average power within 10 W of
the same target, with no timer stop across the five minutes. Used the
first qualifying window per ride. At 150 W, four rides qualified and
the difference between the lowest and highest mean HR was 8 bpm.
The corresponding spans were 31.1 bpm across three rides at 125 W and
28.7 bpm across six rides at 175 W. No ride qualified at 200 or 225 W
under this screen. These are descriptive ranges across historical rides
with unknown equipment and conditions. They do not establish measurement
error, a training trend, or a change in VO₂max. The 150 W blocks are the
closest match in this exploratory screen and provide a concrete candidate
for further comparison with confirmed equipment and context.

The owner confirmed that the Zwift rides used the same trainer and power
source. For the four 150 W rides, the later two had higher mean block HR
than the earlier two. The later-minus-earlier difference was 5.3 bpm using
the first qualifying block per ride, 7.3 bpm using the median of qualifying
blocks, and 6.4 bpm using the last block. Per-ride median block powers
spanned 148.5–149.6 W. Overlapping blocks are sensitivity observations,
with four rides as the units of comparison. The direction is consistent
across these block choices. Ride conditions and calibration were not
independently verified. The historical comparison establishes higher
observed HR at comparable power in this small series. It does not
identify a cause or quantify VO₂max change.
