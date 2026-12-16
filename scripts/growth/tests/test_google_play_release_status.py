import contextlib
import io
import json
import os
import unittest
import urllib.error
from datetime import date
from unittest.mock import MagicMock, patch

from scripts import google_play_release_status as status


def release(track, version, state):
    return {
        "track": track,
        "releaseLifecycleState": "RELEASE_LIFECYCLE_STATE_" + state,
        "activeArtifacts": [{"versionCode": version}],
    }


def report_row():
    return {
        "aggregationPeriod": "DAILY",
        "startTime": status.boundary(date(2026, 12, 7)),
        "dimensions": [
            {"dimension": "deviceType", "stringValue": "PHONE"},
            {"dimension": "versionCode", "int64Value": "19"},
            {"dimension": "countryCode", "stringValue": "UZ"},
        ],
        "metrics": [{"metric": "userPerceivedCrashRate", "decimalValue": {"value": "0"}}],
    }


class GooglePlayReleaseStatusTest(unittest.TestCase):
    def setUp(self):
        self.fresh = {"freshnessInfo": {"freshnesses": [{
            "aggregationPeriod": "DAILY",
            "latestEndTime": status.boundary(date(2026, 12, 9)),
        }]}}

    def test_review_state_is_bound_to_track_and_active_artifact(self):
        previous = release("production", 13, "PUBLISHED")
        phone = release("production", 19, "APPROVED_NOT_PUBLISHED")
        watch = release("wear:production", 1000019, "IN_REVIEW")
        with patch.object(status, "read_google", side_effect=[
            {"releases": [previous, phone]}, {"releases": [watch]},
        ]) as read:
            result = status.production_status()
        self.assertEqual([call.args for call in read.call_args_list], [
            (status.PUBLISHER + "/tracks/production/releases",),
            (status.PUBLISHER + "/tracks/wear:production/releases",),
        ])
        self.assertEqual(result["production"]["state"], "APPROVED_NOT_PUBLISHED")
        self.assertEqual(result["wear:production"]["state"], "IN_REVIEW")
        with patch.object(status, "read_google", return_value={"releases": [phone, phone]}):
            self.assertTrue(all(item["state"] is None for item in status.production_status().values()))

    def test_zero_and_missing_coverage_are_distinct(self):
        old = report_row()
        old["dimensions"][1]["int64Value"] = "13"
        tablet = report_row()
        tablet["dimensions"][0]["stringValue"] = "TABLET"
        with patch.object(status, "read_google", side_effect=[
            self.fresh, {"rows": [old, report_row(), tablet]},
        ]) as read:
            result = status.tester_rates("crashRateMetricSet", date(2026, 12, 10))
        self.assertEqual(result["dailyPercent"], {"19": {"2026-12-07": 0.0}, "1000019": {}})
        self.assertEqual(read.call_count, 2)
        url, query = read.call_args.args
        self.assertEqual(url, status.REPORTING + "/crashRateMetricSet:query")
        self.assertEqual(query["userCohort"], "APP_TESTERS")
        self.assertEqual(query["metrics"], ["userPerceivedCrashRate"])
        self.assertEqual(query["dimensions"], ["countryCode", "versionCode", "deviceType"])
        self.assertEqual(query["filter"], 'countryCode = "UZ"')
        self.assertEqual(query["timelineSpec"]["startTime"], status.boundary(date(2026, 12, 7)))
        self.assertEqual(query["timelineSpec"]["endTime"], status.boundary(date(2026, 12, 9)))

    def test_wear_anr_is_attributed_only_to_its_own_series(self):
        watch = report_row()
        watch["dimensions"][0]["stringValue"] = "WEAR"
        watch["dimensions"][1]["int64Value"] = "1000019"
        watch["metrics"] = [{"metric": "userPerceivedAnrRate", "decimalValue": {"value": "0.42"}}]
        with patch.object(status, "read_google", side_effect=[self.fresh, {"rows": [watch]}]):
            result = status.tester_rates("anrRateMetricSet", date(2026, 12, 10))
        self.assertEqual(result["dailyPercent"], {"19": {}, "1000019": {"2026-12-07": 0.42}})

    def test_rejects_mixed_populations_and_partial_or_ambiguous_rows(self):
        foreign = report_row()
        foreign["dimensions"][-1]["stringValue"] = "TR"
        for response in (
            {"rows": [foreign]}, {"rows": [report_row(), report_row()]},
            {"nextPageToken": "remaining"}, {"rows": [{**report_row(), "metrics": []}]},
        ):
            with self.subTest(response=response), patch.object(
                status, "read_google", side_effect=[self.fresh, response],
            ), self.assertRaises(ValueError):
                status.tester_rates("crashRateMetricSet", date(2026, 12, 10))

    def test_no_partial_day_or_pre_delivery_data(self):
        with patch.object(status, "read_google", return_value=self.fresh) as read:
            result = status.tester_rates("anrRateMetricSet", date(2026, 12, 7))
        read.assert_called_once_with(status.REPORTING + "/anrRateMetricSet")
        self.assertEqual(result["dailyPercent"], {"19": {}, "1000019": {}})

    def test_public_series_starts_after_rollout_and_uses_only_complete_days(self):
        fresh = {"freshnessInfo": {"freshnesses": [{
            "aggregationPeriod": "DAILY",
            "latestEndTime": status.boundary(date(2026, 12, 15)),
        }]}}
        phone = report_row()
        phone["startTime"] = status.boundary(date(2026, 12, 11))
        with patch.object(status, "read_google", side_effect=[fresh, {"rows": [phone]}]) as read:
            rates = status.daily_rates("crashRateMetricSet", date(2026, 12, 16), cohort="OS_PUBLIC")
        query = read.call_args.args[1]
        self.assertEqual(query["userCohort"], "OS_PUBLIC")
        self.assertEqual(query["filter"], 'countryCode = "UZ"')
        self.assertEqual(query["timelineSpec"]["startTime"], phone["startTime"])
        self.assertEqual(query["timelineSpec"]["endTime"], status.boundary(date(2026, 12, 15)))
        self.assertEqual(rates["dailyPercent"], {"19": {"2026-12-11": 0.0}, "1000019": {}})
        with patch.object(status, "read_google", side_effect=[fresh, {"rows": [report_row()]}]):
            with self.assertRaisesRegex(ValueError, "unexpected or duplicate day"):
                status.daily_rates("crashRateMetricSet", date(2026, 12, 16), cohort="OS_PUBLIC")

    @patch.dict(os.environ, NIMBO_PLAY_STATUS_SCOPE="playdeveloperreporting")
    def test_status_output_keeps_public_metrics_separate_from_testers(self):
        def read_rates(resource, today, *, cohort):
            return {"cohort": cohort, "metric": status.METRICS[resource]}

        with patch.object(status, "daily_rates", side_effect=read_rates), \
                contextlib.redirect_stdout(io.StringIO()) as output:
            self.assertEqual(status.main(), 0)
        report = json.loads(output.getvalue())
        for metric in status.METRICS.values():
            self.assertEqual(report[metric], {"cohort": "APP_TESTERS", "metric": metric})
            self.assertEqual(report["OS_PUBLIC"][metric], {"cohort": "OS_PUBLIC", "metric": metric})

    @patch.dict(os.environ, NIMBO_PLAY_STATUS_SCOPE="androidpublisher", NIMBO_PLAY_STATUS_TOKEN="dummy")
    @patch("urllib.request.build_opener")
    def test_restricts_token_destinations_and_redacts_http_errors(self, opener):
        url = status.PUBLISHER + "/tracks/production/releases"
        for target, body in ((url, {}), (url + "?key=bad", None), ("https://example.org", None),
                             (status.REPORTING + "/anrRateMetricSet", None)):
            with self.assertRaises(ValueError):
                status.read_google(target, body)
        opener.assert_not_called()
        response = MagicMock(status=200)
        response.read.return_value = json.dumps({"releases": []}).encode()
        opener.return_value.open.return_value.__enter__.return_value = response
        self.assertEqual(status.read_google(url), {"releases": []})
        self.assertEqual(opener.return_value.open.call_args.args[0].get_method(), "GET")
        self.assertIsNone(opener.call_args.args[0]().redirect_request(None, None, 302, "", {}, url))
        opener.return_value.open.side_effect = urllib.error.HTTPError(url, 403, "dummy", {}, None)
        with contextlib.redirect_stderr(io.StringIO()) as error:
            self.assertEqual(status.main(), 1)
        self.assertEqual(error.getvalue(), "Google Play status unavailable: HTTP 403\n")
