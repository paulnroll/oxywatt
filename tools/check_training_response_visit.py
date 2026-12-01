"""Offline screening from the repository's strict FIT projection."""
import argparse
import csv
import io
import json
from datetime import datetime
from itertools import groupby
from pathlib import Path
from statistics import mean, pstdev

import fitdecode
from export_fit_history import qualify, read_summaries
from export_fit_replay import decode

POWER = "POWER_W"
HR = "HEART_RATE_BPM"


def screen(projection, manifest, hold_start, hold_end):
    if manifest["projected_rows"] > 150000 or manifest["end_offset_nanos"] >= 21600 * 10**9:
        return {"outcome": "LIMIT"}
    origin = int(datetime.fromisoformat(manifest["file_origin"]).timestamp())
    if not 0 <= hold_start < hold_end <= manifest["end_offset_nanos"] // 10**9:
        raise ValueError("Invalid hold boundaries")
    if hold_end - hold_start < 420:
        return {"outcome": "SHORT_HOLD"}
    rows = csv.DictReader(io.StringIO(projection), delimiter="\t")
    active = False
    previous = None
    run_origin = None
    last_end = None
    pairs = {}
    covered = False
    for stamp, group in groupby(rows, key=lambda row: row["file_timestamp"]):
        second = int(datetime.fromisoformat(stamp).timestamp()) - origin
        entries = list(group)
        for row in entries:
            if row["kind"] == "STATE":
                active = row["value"] == "RECORDING"
                run_origin = None
        values = {row["kind"]: float(row["value"]) for row in entries
                  if row["kind"] in (POWER, HR) and row["value"] != "-"}
        if not active or not values:
            continue
        if run_origin is None or second - previous > 5:
            run_origin = second
            pairs.clear()
        previous = second
        if POWER in values and HR in values:
            pairs[second] = (values[POWER], values[HR])
        end = run_origin + ((second - run_origin + 1) // 30) * 30 - 1
        if end < run_origin + 299 or second - end >= 5 or end == last_end:
            continue
        last_end = end
        start = end - 299
        lead = [pairs[t][0] for t in range(start, start + 120) if t in pairs]
        block = [pairs[t] for t in range(start + 120, end + 1) if t in pairs]
        if len(lead) < 108 or len(block) < 162:
            continue
        covered = True
        watts, beats = zip(*block)
        power = mean(watts)
        if abs(mean(lead) - 150) > 10 or abs(power - 150) > 3 or pstdev(watts) / power > 0.18:
            continue
        middle = len(beats) // 2
        if abs(mean(beats[:middle]) - mean(beats[middle:])) > 5:
            continue
        if start < hold_start or end >= hold_end:
            return {"outcome": "FIRST_BLOCK_OUTSIDE_HOLD"}
        return {"outcome": "PASS_SIGNAL_ONLY", "bpm": mean(beats), "watts": power}
    return {"outcome": "STABILITY" if covered else "COVERAGE"}


def check_fit(data, hold_start, hold_end):
    if not 0 < len(data) <= 16 * 1024 * 1024:
        raise ValueError("FIT input outside supported size")
    projection, manifest = decode(data, "private-owner-input")
    manifest = qualify(manifest, *read_summaries(data))
    return screen(projection, manifest, hold_start, hold_end)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("fit", type=Path)
    parser.add_argument("hold_start", type=int, help="seconds from first FIT timer event")
    parser.add_argument("hold_end", type=int, help="seconds from first FIT timer event, exclusive")
    args = parser.parse_args()
    try:
        with args.fit.open("rb") as stream:
            data = stream.read(16 * 1024 * 1024 + 1)
        result = check_fit(data, args.hold_start, args.hold_end)
    except (OSError, ValueError, KeyError, fitdecode.FitError):
        raise SystemExit("FIT or hold boundaries rejected") from None
    print(json.dumps(result))


if __name__ == "__main__":
    main()
