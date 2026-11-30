# T02c2 hardware evidence

**2026-11-29 — one recording, controlled sequence aborted.** The owner authorized
one trial and local evidence inspection. Native Start occurred before B01 was
complete and while the native ride page was visible. There was no live
confirmation of the start transition. On owner confirmation of Start, the runbook
sequence was stopped and the owner ended the same recording. The probe observed
a manual pause and Idle. No second trial was started.

| Case | Result | Actual evidence / limitation |
|---|---|---|
| B01 | PARTIAL | Karoo k24, Android 12/API 32, attached via ADB and charging. Diagnostic 0.12.0/code 12 matches canonical build metadata for clean source 65eda04. The shared checkout was older. The installed APK digest was captured privately; a fresh comparison with the historical prepared APK was unavailable. The consistent baseline contained acknowledged Idle in the current epoch. The live DB was below the documented 512 MiB cap with physical space available. Only a completed maintenance entry was present. Power, cadence and HR callbacks supplied present readings. Fresh visible runtime/storage counters and the original Auto Pause setting were unconfirmed at Start. No setting change was performed by the agent; owner changes or restoration are unconfirmed. |
| B02 | PARTIAL | Observed a native ride page with OxyWatt out of focus and display awake during the recording. Field visibility and monotonic boundaries for the four timed holds were unverified. No verified screen-off interval. OxyWatt became visible on its history screen after the recording ended. |
| B03 | PARTIAL | Committed recording segment had 84 present power, 86 HR and 61 cadence receipts. Maximum successive receipt gaps were below five seconds for power and HR and at least five seconds for cadence. There were 17 further present receipts outside the recording segment, no missing metric rows and one recorded silence break. Counts apply to the recording segment as a whole. The four requested phase interiors have no verified counts or gap measurements. |
| B04 | PASS | One new live OBSERVED_START session, with committed controls RECORDING → PAUSED → IDLE and final ENDED_LOCALLY. Segment 0 was the sole recording segment; the pause had no segment and produced three coverage breaks. Same persisted source epoch throughout the trial, with the same app PID at the observed endpoints. Previous sessions and analysis runs, slots and aggregate members retained. Native save/discard was owner-operated and not independently verified. |
| B05 | PARTIAL | Committed batches were in the baseline epoch and carried no admission loss or terminal reason; new effects had no rejection. OxyWatt's history view did not expose the live counters after the recording. Unsaturated counter balance, displayed-revision prefix, admitted-tail reconciliation and runtime storage retry status remain unverified. |
| B06 | PASS | Baseline and final snapshots each had identical consecutive copies, no nonempty journal/WAL at the copy boundaries, and passed read-only SQLite integrity and foreign-key checks. The final checkpoint matches the latest batch revision and ended session. Its last receipt and each new effect's receipt resolve to committed rows. New observation stamps match their indexed epoch/sequence and batch epoch. |

Private copies, screenshots, exact receipt times, identifiers and APK digest were
retained in an owner-only directory outside Git. This attached, charging trial
does not establish delivery with the display off, uninterrupted hidden delivery
over a prescribed interval, unplugged operation, reconnect, process-death
recovery, native save, or full T02c/T03e/R09 acceptance. No installation, data
cleanup, Calculate/Retry, native FIT inspection or publication was performed.

## 2026-11-30 — extended trainer workout

The owner authorized one extended workout and private read-only evidence before
and after it. The monitored session lasted 67 min 10 s on Karoo k24, Android 12,
with USB/ADB attached. The installed 0.13.0/code 13 APK matched the digest in
[the installation record](https://github.com/paulnroll/oxywatt/blob/c5e4a94/openspec/changes/last-ride-power-curve/evidence.md).
The short protocol's four prescribed phases were only partially observed.

| Case | Result | Observation and limits |
|---|---|---|
| B01 | PARTIAL | The baseline contained current-epoch Idle. The database was about 195 MiB against the 512 MiB cap, with physical headroom and no pending maintenance import. App callbacks confirmed present power and HR before the workout. The initial visible storage counters and original Auto Pause setting were unconfirmed. The owner confirmed leaving Auto Pause unchanged. |
| B02 | PARTIAL | All 18 device boundary reads succeeded and showed the native ride Activity in focus, the display ON and the same OxyWatt process. The long native interval also had a matching midpoint read. The owner reported using the display sleep button during the previous trial. OxyWatt field visibility on the native page, the visible OxyWatt holds and display-off delivery remain unverified for this workout. |
| B03 | PARTIAL | The verified 25.8 s interior of the short native-page phase contained 26 present power and 25 HR receipts. The 52 min 7 s long native interval contained 3,030 power, 3,054 HR and 2,381 cadence receipts between the sampled boundaries. In the complete recording segment, 3,905 power, 3,930 HR and 3,076 cadence receipts were present. Longest successive receipt gaps were 4.55 s, 1.23 s and 8.39 s, respectively. Nine cadence silence breaks were recorded. No explicit missing metric rows occurred in the recording segment. The display-off and visible phases lacked verified interiors. |
| B04 | PASS for the monitored workout | The logged Recording transition matched one new `OBSERVED_START` session with one recording segment. Manual Pause then Idle committed `ENDED_LOCALLY` in the same source epoch, with no ambiguity or interruption. The database delta also contained a separate short session which ended before the monitored start. It was excluded from workout counts and kept distinct. Analysis runs, slots and aggregate member counts stayed the same. The owner confirmed saving in Karoo. |
| B05 | PARTIAL | Batch revisions were contiguous. No new batch had a loss or terminal marker and no effect had a rejection. The same-epoch UI counters, displayed-revision prefix and runtime retry status were unverified. |
| B06 | PASS | Both snapshots were accepted from identical consecutive copies with no nonempty rollback journal or WAL at the copy boundaries. Both passed read-only SQLite integrity and foreign-key checks. Indexed observation stamps and batch epochs agreed. The latest persisted effect matched the collector checkpoint and its last receipt resolved to a committed row. |

Raw snapshots, exact times, identifiers and logs stayed in a private local
directory outside Git. The observations support collection with OxyWatt out of
focus on the native ride page in this attached session. They leave display-off,
unplugged operation and full T02c/T03e/R09 acceptance open.

## 2026-11-30 — controlled display-off follow-up

The owner authorized one short recording and its private read-back. The 4 min
47 s session ran on the same USB-attached Karoo and OxyWatt 0.13.0/code 13. A
fresh on-device SHA-256 and journal checks established that the starting database
matched the previously verified double-copy snapshot. The final snapshot used
two fresh identical copies.

| Verified phase interior | Duration | Power | Heart rate | Cadence |
|---|---:|---:|---:|---:|
| Native ride page | 47.4 s | 47 | 47 | 29 |
| Display OFF | 69.0 s | 68 | 67 | 47 |
| Visible OxyWatt after wake | 21.9 s | 22 | 22 | 13 |

Counts are committed present receipts. In the display-off interval the longest
successive receipt gaps were 1.63 s for power, 1.05 s for heart rate and 4.26 s
for cadence. The display state was OFF and wakefulness was Dozing at both
boundaries, with no intermediate ADB state reads. The owner used the power
button for sleep and wake. After the owner woke Karoo, the agent opened the
OxyWatt Activity over USB and verified its visible return during Recording.

| Case | Result | Observation and limits |
|---|---|---|
| B01 | PARTIAL | Connected/Idle/source running on the visible OxyWatt screen, present power, heart rate and cadence, healthy storage headroom, previous completed maintenance only, and consistent current-epoch Idle baseline. Original Auto Pause setting was unrecorded. |
| B02 | PARTIAL | Native-page, display-off and return boundaries were observed. The initial visible hold during Recording and field visibility were unverified. The same process was seen at the observed boundaries. |
| B03 | PARTIAL overall; display-off PASS | All three measured interiors had distinct present committed receipts on all three observed channels. The initial visible Recording hold had no verified interior. |
| B04 | PASS | Exactly one new `OBSERVED_START` session ended locally in the same epoch. The actual controls were Recording → manual Pause → Recording → manual Pause → Idle. The session had two recording segments and no ambiguity or interruption. Analysis runs, slots and aggregate member counts stayed the same. |
| B05 | PASS for end-of-ride accounting | Two same-screen current-epoch readouts balanced received events against committed events plus intentionally omitted Idle metrics. Both showed zero pending, admission loss and rejected events, with no storage reason. The database prefix at the displayed revision had exactly the displayed 11,834 committed events. Batch revisions were contiguous. No pending tail was observed in the final readouts. |
| B06 | PASS | The baseline passed SQLite quick and foreign-key checks and matched the previous integrity-checked snapshot. The final matching copies had no active journal or WAL at the copy boundaries and passed read-only integrity and foreign-key checks. Indexed observation stamps, batch epochs, the latest effect, the checkpoint and its final receipt agreed. |

The screen-off result applies to this attached session and does not establish
unplugged operation, process recovery or full T02c/T03e/R09 acceptance. Raw
snapshots, logs and exact identifiers stayed in a private local directory
outside Git.
