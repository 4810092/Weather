"""Read Nimbo 1.1.0 production states and separate UZ tester and public rates.

Only normalized observations leave the runner. An empty series or a missing
release is unknown. This probe never authorizes or triggers a rollout.
"""

from __future__ import annotations

import json
import math
import os
import sys
import urllib.error
import urllib.request
from datetime import date, datetime, timedelta
from zoneinfo import ZoneInfo


PACKAGE = "uz.ganikhodjaev.weather"
PUBLISHER = f"https://androidpublisher.googleapis.com/androidpublisher/v3/applications/{PACKAGE}"
REPORTING = f"https://playdeveloperreporting.googleapis.com/v1beta1/apps/{PACKAGE}"
TARGETS = {"production": (19, "PHONE"), "wear:production": (1000019, "WEAR")}
# Both Internal releases became available on December 6 Pacific time.
FIRST_FULL_DAY = date(2026, 12, 7)
# Play published both releases on December 10 at 22:33 Pacific time.
FIRST_FULL_PUBLIC_DAY = date(2026, 12, 11)
PACIFIC = ZoneInfo("America/Los_Angeles")
METRICS = {
    "crashRateMetricSet": "userPerceivedCrashRate",
    "anrRateMetricSet": "userPerceivedAnrRate",
}
STATES = {
    "DRAFT", "NOT_SENT_FOR_REVIEW", "IN_REVIEW", "APPROVED_NOT_PUBLISHED",
    "NOT_APPROVED", "PUBLISHED",
}


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def read_google(url: str, body: dict | None = None) -> dict:
    scope = os.environ["NIMBO_PLAY_STATUS_SCOPE"]
    if scope == "androidpublisher":
        allowed = body is None and url in {
            f"{PUBLISHER}/tracks/{track}/releases" for track in TARGETS
        }
    elif scope == "playdeveloperreporting":
        suffix = ":query" if body is not None else ""
        allowed = url in {f"{REPORTING}/{name}{suffix}" for name in METRICS}
    else:
        allowed = False
    if not allowed:
        raise ValueError("unexpected Google Play resource")
    request = urllib.request.Request(
        url,
        data=json.dumps(body).encode() if body is not None else None,
        headers={
            "Authorization": "Bearer " + os.environ["NIMBO_PLAY_STATUS_TOKEN"],
            "Content-Type": "application/json",
        },
    )
    with urllib.request.build_opener(NoRedirect).open(request, timeout=25) as response:
        raw = response.read(1_048_577)
        if response.status != 200 or len(raw) > 1_048_576:
            raise ValueError("invalid response")
    result = json.loads(raw)
    if not isinstance(result, dict):
        raise ValueError("invalid response")
    return result


def production_status() -> dict:
    result = {}
    for track, (code, _) in TARGETS.items():
        response = read_google(f"{PUBLISHER}/tracks/{track}/releases")
        matches = [
            release for release in response.get("releases", [])
            if release["track"] == track
            and any(a["versionCode"] == code for a in release.get("activeArtifacts", []))
        ]
        state = None
        if len(matches) == 1:
            raw = matches[0].get("releaseLifecycleState")
            state = next((s for s in STATES if raw == f"RELEASE_LIFECYCLE_STATE_{s}"), None)
        result[track] = {"versionCode": code, "state": state}
    return result


def boundary(day: date) -> dict:
    return {"year": day.year, "month": day.month, "day": day.day, "timeZone": {"id": PACIFIC.key}}


def read_day(value: dict) -> date:
    if value.get("timeZone", {"id": PACIFIC.key}) != {"id": PACIFIC.key} or "utcOffset" in value:
        raise ValueError("unexpected provider timezone")
    if any(value.get(key, 0) for key in ("hours", "minutes", "seconds", "nanos")):
        raise ValueError("unaligned provider day")
    return date(value["year"], value["month"], value["day"])


def daily_rates(resource: str, today: date, *, cohort: str) -> dict:
    first_day = {"APP_TESTERS": FIRST_FULL_DAY, "OS_PUBLIC": FIRST_FULL_PUBLIC_DAY}[cohort]
    metric = METRICS[resource]
    url = f"{REPORTING}/{resource}"
    metadata = read_google(url)
    (daily,) = [
        item for item in metadata["freshnessInfo"]["freshnesses"]
        if item["aggregationPeriod"] == "DAILY"
    ]
    end = min(today, read_day(daily["latestEndTime"]))
    start = max(first_day, end - timedelta(days=7))
    devices = {str(code): device for code, device in TARGETS.values()}
    series = {code: {} for code in devices}
    result = {
        "startInclusive": min(start, end).isoformat(),
        "endExclusive": end.isoformat(),
        "dailyPercent": series,
    }
    if end <= start:
        return result

    # Use the same country equality as the weekly export. The two other
    # dimensions identify the exact release and form factor on each row.
    query = {
        "timelineSpec": {
            "aggregationPeriod": "DAILY",
            "startTime": boundary(start),
            "endTime": boundary(end),
        },
        "userCohort": cohort,
        "dimensions": ["countryCode", "versionCode", "deviceType"],
        "filter": 'countryCode = "UZ"',
        "metrics": [metric],
    }
    response = read_google(url + ":query", query)
    if response.get("nextPageToken"):
        raise ValueError("incomplete daily response")
    for row in response.get("rows", []):
        dimensions = {
            item["dimension"]: item.get("stringValue", item.get("int64Value"))
            for item in row["dimensions"]
        }
        if len(row["dimensions"]) != 3 or set(dimensions) != set(query["dimensions"]):
            raise ValueError("missing or duplicate dimension")
        if dimensions["countryCode"] != "UZ":
            raise ValueError("unexpected country")
        code = dimensions["versionCode"]
        if code not in devices or dimensions["deviceType"] != devices[code]:
            continue
        day = read_day(row["startTime"])
        if row["aggregationPeriod"] != "DAILY" or not start <= day < end or day.isoformat() in series[code]:
            raise ValueError("unexpected or duplicate day")
        (observation,) = row["metrics"]
        raw = observation["decimalValue"]["value"]
        if not isinstance(raw, str):
            raise ValueError("invalid provider decimal")
        value = float(raw)
        if observation["metric"] != metric or not math.isfinite(value) or not 0 <= value <= 100:
            raise ValueError("invalid metric")
        series[code][day.isoformat()] = value
    return result


def tester_rates(resource: str, today: date) -> dict:
    return daily_rates(resource, today, cohort="APP_TESTERS")


def main() -> int:
    try:
        if os.environ["NIMBO_PLAY_STATUS_SCOPE"] == "androidpublisher":
            report = production_status()
        elif os.environ["NIMBO_PLAY_STATUS_SCOPE"] == "playdeveloperreporting":
            today = datetime.now(PACIFIC).date()
            # Preserve the existing tester series for consumers of older artifacts.
            report = {metric: tester_rates(key, today) for key, metric in METRICS.items()}
            report["OS_PUBLIC"] = {
                metric: daily_rates(key, today, cohort="OS_PUBLIC")
                for key, metric in METRICS.items()
            }
        else:
            raise ValueError("unknown status scope")
    except urllib.error.HTTPError as error:
        detail = ""
        if error.code == 400:
            # Only emit field names from our own allowlist, never response text.
            message = error.read(8192).lower()
            fields = ("filter", "versionCode", "deviceType", "countryCode", "dimensions",
                      "userCohort", "APP_TESTERS", "OS_PUBLIC", "metrics", "aggregationPeriod", "timelineSpec")
            hints = [key for key in fields if key.lower().encode() in message]
            if hints:
                detail = " (" + ", ".join(hints) + ")"
        print(f"Google Play status unavailable: HTTP {error.code}{detail}", file=sys.stderr)
        return 1
    except (OSError, ValueError, TypeError, KeyError, AttributeError, OverflowError):
        print("Google Play status unavailable: invalid or incomplete response", file=sys.stderr)
        return 1
    print(json.dumps(report, sort_keys=True, allow_nan=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
