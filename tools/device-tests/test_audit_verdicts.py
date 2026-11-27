"""Regression tests for the read-only emulator verdict auditor.

Run: python3 -m unittest discover -s tools/device-tests -p 'test_audit_verdicts.py'
"""
import json
import tempfile
import unittest
from pathlib import Path

from audit_verdicts import REQUIRED_R0, audit, main


class AuditVerdictsTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.path = Path(self.temp.name) / "verdicts.json"

    def write(self, spikes):
        self.path.write_text(json.dumps({"api": 35, "spikes": spikes}), encoding="utf-8")

    def baseline(self):
        return {name: {"status": "DONE", "verdict": "PASS"} for name in REQUIRED_R0}

    def test_clean_verdicts(self):
        self.write(self.baseline())
        self.assertEqual([], audit(self.path))

    def test_missing_required_spike(self):
        spikes = self.baseline()
        del spikes["S2B"]
        self.write(spikes)
        self.assertIn(("S2B", "MISSING", "No verdict recorded"), audit(self.path))

    def test_error_status_even_when_verdict_says_recorded(self):
        spikes = self.baseline()
        spikes["S19"] = {"status": "ERROR", "verdict": "RECORDED (behaviour matrix)"}
        self.write(spikes)
        self.assertTrue(any(x[0] == "S19" and x[1] == "REVIEW" for x in audit(self.path)))

    def test_incomplete_powercut_even_without_mismatch(self):
        spikes = self.baseline()
        spikes["S2B"]["verdict"] = "INCOMPLETE: 50 power cuts, 0 downloads verified, 0 mismatches"
        self.write(spikes)
        self.assertTrue(any(x[0] == "S2B" for x in audit(self.path)))

    def test_failure_not_masked_by_done(self):
        spikes = self.baseline()
        spikes["S8"]["verdict"] = "FAIL or incomplete: see rows"
        self.write(spikes)
        self.assertTrue(any(x[0] == "S8" for x in audit(self.path)))

    def test_not_proven_network(self):
        spikes = self.baseline()
        spikes["S16"] = {"status": "DONE", "verdict": "NOT PROVEN: no TCP SYN"}
        self.write(spikes)
        self.assertTrue(any(x[0] == "S16" for x in audit(self.path)))

    def test_non_applicable_is_reported_not_passed(self):
        spikes = self.baseline()
        spikes["S6"] = {"status": "N/A", "verdict": "N/A: requires API 34"}
        self.write(spikes)
        self.assertTrue(any(x[0] == "S6" and x[1] == "NOT_APPLICABLE" for x in audit(self.path)))

    def test_checkpoint_overhead_above_five_percent(self):
        spikes = self.baseline()
        spikes["S2A"] = {
            "status": "time=DONE,time-or-bytes=DONE",
            "verdict": "PASS (emulator), zero byte differences",
            "details": {"perTrigger": {
                "time-or-bytes": {"checkpointCostFractionMax": "0.1182"}
            }},
        }
        self.write(spikes)
        self.assertTrue(any(x[0] == "S2A" and x[1] == "THRESHOLD" for x in audit(self.path)))

    def test_non_applicable_in_verdict_only(self):
        spikes = self.baseline()
        spikes["S6"] = {"status": "DONE", "verdict": "N/A on API 30"}
        self.write(spikes)
        self.assertTrue(any(x[0] == "S6" and x[1] == "NOT_APPLICABLE" for x in audit(self.path)))

    def test_invalid_spikes_schema(self):
        self.path.write_text('{"spikes": []}', encoding="utf-8")
        self.assertEqual(2, main(["audit_verdicts.py", str(self.path)]))

    def test_bad_json_returns_input_error(self):
        self.path.write_text("{broken", encoding="utf-8")
        self.assertEqual(2, main(["audit_verdicts.py", str(self.path)]))

    def test_missing_file_returns_input_error(self):
        self.assertEqual(2, main(["audit_verdicts.py", str(self.path)]))


if __name__ == "__main__":
    unittest.main()
