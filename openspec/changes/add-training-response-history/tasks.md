# Tasks

- [x] Agree on the first implementation slice, supported sources, analysis
  trigger and versioned 150 W qualification rules. Trace R02/R07 to V02/V09.
- [x] Verify numeric and unavailable scalar persistence and same-generation
  readback after reopen. Exercise supersession and changed configuration
  with synthetic fixtures. Trace R07/R12 to V09/V15/V16.
- [x] Verify card and widget for zero, one and several points, unavailable
  latest workout, chart gaps and incompatible cohorts. Verify bounded reads and yield to
  canonical writes. Trace R08/R12 to V10/V16.
- [x] Record app verification and defer native-field placement to a separately
  scoped hardware check if the field is selected.

Implementation approval covers the manual FIT-only 150 W slice
in the design, with synthetic fixtures for known HR, missing data, timer
pauses, a clock gap, unstable power, unsupported source, resource bounds,
same-generation reopen and chart gaps. Verification results are recorded below.

Owner approved the named FIT-only software slice and synthetic verification.

## Verification

- Core check passed: 123 executed tests, one opt-in private FIT test skipped.
  Training response fixtures cover a known result, absent HR, segment
  boundaries, time gaps, unstable power and elapsed-span exhaustion.
- All 376 Android debug tests passed. The training response cases run on
  API 32 and 34 with synthetic FIT, native SQLite and native canvas rendering.
  They verify Idle gating, exact-UUID saved readback, same generation after
  reopen, supersession, isolation by declared equipment group, explicit
  unavailable outcomes, empty/single series and a break in the chart line.
- Android lint, debug APK assembly, Spotless and strict OpenSpec validation
  passed. The build remains local. No device, private FIT or physiological
  acceptance is claimed. Native field placement is deferred.

## Karoo installation preflight

The local 0.13.0/code 13 debug APK was built from `e2c9148` plus the
Training response worktree changes. BuildConfig identifies local changes.
APK signature verification passed and its certificate matches the recorded
installed signer. Candidate SHA-256:
`2756ff9b994d499be56e1a0cba8b724e17bc60352dc628aaf76f5fec97b36250`.

Read-only USB checks found the earlier clean `e2c9148` APK still installed
with its previously verified digest. The current process log showed
Connected and its latest ride-state callback was Idle. The data volume had
47.6 GiB free and the database was about 250 MiB with a zero-length journal.
Fresh Idle confirmation remains part of the installation check. Candidate
installation and device behavior are **NOT RUN**.

### Karoo installation and card readout

The owner authorized the in-place USB update and card inspection. The
current process's latest ride callback was Idle before installation.
`adb install -r` succeeded and the installed APK SHA-256 exactly matched
the candidate above. The package still reports 0.13.0/code 13. The existing
canonical database file remained present. Normal launch and screen wake
showed Connected/Idle and source running. The app acknowledged a canonical
commit with no visible storage reason.

The Training response card rendered below Last Ride, showing the equipment
group input, saved-history action, imported workout selector, indoor
confirmation, calculate action and the no-saved-result state. Screenshots
remain private outside Git. No calculation, import or recording was
started. A numeric result, saved readback and line chart on Karoo remain
unverified.

### Karoo one-workout numeric result and reopen

The owner separately authorized one existing Zwift FIT import and calculation.
The current app process reported Idle and the private maintenance queue was
clear. The selected workout passed the existing strict FIT exporter and an
independent host calculation on original record clocks and timer segments.
Both transferred archive files matched the host digests. The single staged
import completed with SAVED after approximately nine and a half minutes,
including the existing FIT power-curve calculation. The app returned to
Connected/Idle before the Training response request.

On the authorized FIT and declared equipment group, one explicit Training
response request produced a numeric result at the 150 W target. The
unrounded stored heart rate and block mean watts matched the independent
calculation within 1e-8 absolute tolerance. The single-result plot rendered.
The FIT selector was driven by directional keys when ADB taps on the popup
did not change selection.

After HOME and recreation of the Activity in the same process, the group
history was visible. The selector defaulted to the latest file date. Selecting
the tested workout again displayed its saved result without calculation.
Two identical read-only main-file copies with inactive journal/WAL on each
side of reopening passed integrity and foreign-key verification. They
contained the same exact FIT UUID, authoritative generation and terminal
values, with one matching generation in total. The multi-point line and
gaps remain synthetic-only on this device test. No native recording or
physiological estimate was performed. Raw artifacts remain outside Git.
