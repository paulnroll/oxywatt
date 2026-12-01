import struct
import unittest

import fitdecode

from check_training_response_visit import check_fit
from verify_fit_replay import crc16, definition


def synthetic_visit(warmup_watts=100, hold_watts=150, heart_rate=142, pause=False):
    start = 1_136_073_600
    duration = 1020
    body = definition(0, 21, [(253, 4, 0x86), (0, 1, 0), (1, 1, 0)])
    body += definition(1, 20, [(253, 4, 0x86), (7, 2, 0x84), (3, 1, 2)])
    body += struct.pack("<BIBB", 0, start, 0, 0)
    for offset in range(duration):
        if pause and offset == 800:
            body += struct.pack("<BIBB", 0, start + offset, 0, 1)
        if pause and offset == 810:
            body += struct.pack("<BIBB", 0, start + offset, 0, 0)
        if not pause or not 800 <= offset < 810:
            power = warmup_watts if offset < 600 else hold_watts
            body += struct.pack("<BIHB", 1, start + offset, power, heart_rate)
    end = start + duration
    body += struct.pack("<BIBB", 0, end, 0, 1)
    body += definition(2, 18, [(253, 4, 0x86), (2, 4, 0x86), (5, 1, 0)])
    body += struct.pack("<BIIB", 2, end, start, 2)
    body += definition(3, 34, [(253, 4, 0x86), (3, 1, 0), (4, 1, 0)])
    body += struct.pack("<BIBB", 3, end, 26, 1)
    header = struct.pack("<BBHI4s", 12, 0x10, 2171, len(body), b".FIT")
    return header + body + struct.pack("<H", crc16(header + body))


class TrainingResponseVisitTest(unittest.TestCase):
    def test_synthetic_fit_with_marked_hold(self):
        self.assertEqual(
            {"outcome": "PASS_SIGNAL_ONLY", "bpm": 142, "watts": 150},
            check_fit(synthetic_visit(), 600, 1020),
        )

    def test_refusals(self):
        cases = [
            (synthetic_visit(warmup_watts=150), 1020, "FIRST_BLOCK_OUTSIDE_HOLD"),
            (synthetic_visit(heart_rate=0xFF), 1020, "COVERAGE"),
            (synthetic_visit(hold_watts=130), 1020, "STABILITY"),
            (synthetic_visit(), 1019, "SHORT_HOLD"),
            (synthetic_visit(pause=True), 1020, "STABILITY"),
        ]
        for data, end, outcome in cases:
            with self.subTest(outcome=outcome, end=end):
                self.assertEqual({"outcome": outcome}, check_fit(data, 600, end))

    def test_crc_and_boundaries(self):
        data = synthetic_visit()
        with self.assertRaises(fitdecode.FitCRCError):
            check_fit(data[:-1] + bytes([data[-1] ^ 1]), 600, 1020)
        with self.assertRaises(ValueError):
            check_fit(data, 600, 1021)
