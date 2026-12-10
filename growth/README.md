# Nimbo growth operations

Candidate 19 uses source `1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0` for phone `1.1.0 (19)`, Wear OS `1.1.0 (1000019)`, and Apple `1.1.0 (19)`. The widget now coordinates shared forecast updates across the host app and extension. Protected signing and independent byte verification passed for all three artifacts. Build 19 is available in Google Play Internal and internal TestFlight. Apple and Google received the production review submissions on December 6. App Store Connect marked iOS 1.1.0 (19) Ready for Distribution on December 8 after manual release to 175 territories, including Uzbekistan. The Uzbekistan App Store lists version 1.1.0 for iPhone, iPad and Apple Watch. Automatic updates use the existing seven-day phased release. The Android phone, tablet and paired Wear OS runtime checks passed. For 1.1.0 the owner approved publishing both Google Play releases as soon as Google approves them. Check crash and ANR rates in Uzbekistan after rollout. [Signing evidence](quality/signed-candidate-run-47679595698.md) [Build 19 source](quality/release19-widget-suspension-2026-12-06.md) [Build 18 signing](quality/signed-candidate-run-47612374405.md)

The earlier signing, validation and delivery narrative below is historical; it does not establish authority for the new local source.

<!-- release-authority-current:start -->
<!-- source_revision:1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0 -->
<!-- artifact:android_phone;source_sync=verified-current;byte_verified=true;physical_qa_evidence=growth/quality/release19-widget-suspension-2026-12-06.md -->
<!-- artifact:wear_os;source_sync=verified-current;byte_verified=true;physical_qa_evidence=growth/quality/release19-widget-suspension-2026-12-06.md -->
<!-- artifact:apple;source_sync=verified-current;byte_verified=true;physical_qa_evidence=growth/quality/release19-widget-suspension-2026-12-06.md -->
<!-- physical_gate:android_physical_smoke=pass;reason_sha256=4083288dcf868f0d8bdae4d607626877e9d3bcd5e46ebbdaad635029b0f02149 -->
<!-- physical_gate:ios_physical_smoke=pass;reason_sha256=6240e7b2e2e25556a6c6a080b1ceb90420f230f7558d98e92abd2fad11fa5f84 -->
<!-- release-authority-current:end -->

The September 28 source `0faf1105cc5da072e4e9ee043c46e2e9de4f4ada` advanced the
coordinated candidate to phone 12, Wear 1000012, and Apple build 12 while
retaining the latest widget/background fixes. All canonical local CI modes
passed. Protected signing run `36361077488` passed;
current signed hashes are verified-current after independent trusted run
`36363527493`, while runtime evidence remains null and blocked.
Build 11 and earlier records below are historical. Build 9 remains runtime-failed.
See the [local validation record](quality/release12-local-validation-2026-09-28.md)
and [current QA matrix](../docs/QA_MATRIX.md).

Historical growth checkpoint (2026-08-31): **HOLD ACQUISITION**. The canonical 00:00 +05:00
snapshot places Nimbo at `#40` in Apple's official UZ Weather chart and `#88`
for Apple `weather`; all three fixed Google UZ category profiles remain outside
the first 30; `0/5` generic queries meet the separate diagnostic benchmark.
One auxiliary Apple `Toshkent ob-havo` result is incomplete, but all required
category surfaces are decisive and fail, so the verified Top-10 streak remains
`0/7`.

Historical source `ba824be` passed exact-source hosted CI, protected signing,
independent verification, and internal delivery for phone `1.1.0 (9)`, Wear
`1.1.0 (1000009)`, and Apple `1.1.0 (7)`. Google Play delivered vc9 to the
dedicated API-25 phone for a bounded branded-launcher/live/share/refresh/widget
pass. TestFlight delivered build 7 to the iPhone 14 Pro; cold/live/refresh and
the share sheet ran, but the copied share text contained `0%%`. Historical successor source
`8fc43b4` fixed that defect and advances all build identities. Protected CI has
signed, durably draft-materialized, and trusted-hosted byte-verified all three
successors; the manifest is atomically current while internal delivery remains
absent. No production submission, review, rollout, public availability, or rank
is claimed.

OpenMeteo GmbH has confirmed the exact unpaid, non-monetized organic-promotion
scope for the non-commercial API. Two public iOS `1.0.1 (4)` crashes remain
without diagnostic or symbolication, exact weekly retention and vitals remain
insufficient, and acquisition stays held. A signed candidate, Pages deployment,
or historical device result does not close those independent gates.

## Evidence model

| Evidence | Path | Meaning |
| --- | --- | --- |
| Reported baseline | [baseline/2026-08-28.md](baseline/2026-08-28.md) | User-provided console values, preserved with missing definitions and breakdowns |
| Public rank/search | [data/public-rank](data/public-rank) | Fixed, unauthenticated daily observations with response hashes and bounded absences |
| Console aggregates | [data/weekly](data/weekly) | Validated long-format weekly imports from named App Store Connect / Play Console paths |
| KPI contract | [kpi-framework.json](kpi-framework.json) | Targets, guardrails, seven-day goal, and fail-closed 90-day rules |
| Metric contract | [metric-definitions.md](metric-definitions.md) | Denominators, populations, source caveats, and current official references |
| Operational gates | [quality/gates.json](quality/gates.json) | Provider, crash, device-smoke, and policy state; unknown is not pass |
| Historical protected build-10 candidate | [quality/signed-candidate-run-33852229166.md](quality/signed-candidate-run-33852229166.md) and [receipt](quality/receipts/signed-candidate-33852229166.json) | Exact source/run/artifact/package/tree and three candidate byte identities; signing and candidate-byte verification only |
| Historical durable build-10 materialization | [quality/release-materialization-2026-09-04-run-33855931653.md](quality/release-materialization-2026-09-04-run-33855931653.md) | Exact unpublished draft `382592451`, fixed asset IDs/sizes/hashes, no-tag boundary, and mandatory trusted recheck before every later use |
| Historical build-10 trusted byte verification | [quality/release-artifact-full-verification-2026-09-04-build10-hosted.md](quality/release-artifact-full-verification-2026-09-04-build10-hosted.md) and [final receipt](quality/receipts/trusted-release-verification-33859392482.json) | Final manual-only run `33859392482` independently verified exact 3/3 signed bytes on the upload authority; no runtime QA, review, publication, or Pages deployment |
| Historical build-10 TestFlight delivery | [quality/testflight-ios-build10-delivery-2026-09-04.md](quality/testflight-ios-build10-delivery-2026-09-04.md) | Exact IPA delivered and processed, internal group attached, and initial iPhone/iPad install state; runtime/crash gates remain blocked |
| Internal store delivery | [quality/internal-store-delivery-2026-08-31.md](quality/internal-store-delivery-2026-08-31.md) | Exact Apple Transporter delivery and completed App Store Connect processing plus phone/Wear Play Internal track, tester, and no-install states; production unchanged |
| Play-delivered Android follow-up | [quality/play-delivered-android-smoke-2026-09-01.md](quality/play-delivered-android-smoke-2026-09-01.md) | Phone Internal opt-in, Google Play signing/split/install evidence, bounded API 25 cold/live/share, `font_scale=1.3`, system-UI-proven offline/cache/recovery, active system-TalkBack, natural background-network, and physical widget render/update/open smoke; active Wear tester track; remaining icon/tablet/Wear/vitals boundaries |
| Android legacy launcher icon | [quality/android-legacy-launcher-icon-2026-09-01.md](quality/android-legacy-launcher-icon-2026-09-01.md) | Physical API-25 template-icon failure, exact legacy resource identity, and replacement-version boundary |
| Store release recheck | [quality/store-release-recheck-2026-09-01.md](quality/store-release-recheck-2026-09-01.md) | Current Play review/public-propagation boundary plus Apple build-6 API validity, unavailable TestFlight detail, and locked-device boundary |
| Hosted rank idempotency | [quality/hosted-rank-idempotency-2026-09-01.md](quality/hosted-rank-idempotency-2026-09-01.md) | Existing September 1 snapshot preserved byte-for-byte after a duplicate schedule; manual hosted run `33450138115` proves capture success with capture/evaluation/upload/persist skipped and unchanged observation parent |
| Google Play September 1 checkpoint | [quality/google-play-console-2026-09-01.md](quality/google-play-console-2026-09-01.md) | Pending UZ Custom Store Listing review, unchanged rolling dashboard aggregates, fail-closed unavailable Android Vitals rates, and old-production technical recommendations reconciled against the accepted 1.1.0 source |
| Signed artifact byte gate | [quality/release-artifact-full-verification-2026-08-31-local.md](quality/release-artifact-full-verification-2026-08-31-local.md) | Fresh local macOS full-byte pass and atomic 3/3 manifest promotion; protected staged hosted verification is mandatory before later artifact use |
| Trusted hosted artifact recheck | [quality/release-artifact-full-verification-2026-08-31-hosted.md](quality/release-artifact-full-verification-2026-08-31-hosted.md) | Protected run `33405849102` revalidated the mutable draft and all exact bytes; every later use must repeat the same check |
| Historical Android phone vc11 physical smoke | [quality/android-phone-vc11-physical-smoke-2026-09-02.md](quality/android-phone-vc11-physical-smoke-2026-09-02.md) | Exact vc11 AAB-derived upload-key-signed APK passed clean API 25 install/live/share/refresh/widget/open/process/cleanup; it is not Play delivery or the full Android/Wear matrix |
| Historical Android phone physical smoke | [quality/android-phone-vc8-physical-smoke-2026-08-31.md](quality/android-phone-vc8-physical-smoke-2026-08-31.md) | Historical vc8 AAB-derived upload-key-signed APK passed clean API 25 install/live/cache/share/recovery; it cannot transfer to vc11 |
| Successful signed candidate | [quality/signed-candidate-run-33381050098.md](quality/signed-candidate-run-33381050098.md) and [receipt](quality/receipts/signed-candidate-33381050098.json) | Protected run, exact artifact/package/tree hashes, Apple profile bindings, independent verification, durable private retention, and no-upload/no-physical boundary |
| Durable hosted draft materialization | [quality/release-materialization-2026-08-31-run-33392732428.md](quality/release-materialization-2026-08-31-run-33392732428.md) | Exact draft release/asset locator, API sizes and hashes, archive/receipt binding checks, mutable-draft boundary, and mandatory recheck before every later use |
| GitHub-hosted signed-candidate readiness | [quality/github-hosted-signed-candidate-readiness-2026-08-30.md](quality/github-hosted-signed-candidate-readiness-2026-08-30.md) | Dated pre-execution design snapshot: two isolated manual master-only hosted jobs, closed-tree verification, the then-current 4/8-secret blocker, and the no-store-upload boundary; the successful run outcome is recorded separately above |
| GitHub release-signing environment | [quality/github-release-signing-environment-2026-08-30.md](quality/github-release-signing-environment-2026-08-30.md) | Dated environment-creation snapshot with the then-current 4/8-secret inventory and no-run/no-signing boundary; current protected-run evidence is recorded by the successful signed-candidate entry above |
| Historical build-8 release source authority | [quality/release-artifact-source-sync-2026-09-01-8fc43b4.md](quality/release-artifact-source-sync-2026-09-01-8fc43b4.md) | Exact `8fc43b4` vc10/vc1000010/build-8 identity and atomic 3/3 trusted-hosted byte authority; superseded by later source revisions |
| Historical build-8 trusted hosted artifact recheck | [quality/release-artifact-full-verification-2026-09-01-build8-hosted.md](quality/release-artifact-full-verification-2026-09-01-build8-hosted.md) | Trusted run `33508130379`, exact mutable draft/assets, full byte identities, and mandatory later-reuse boundary for that superseded set |
| Historical build-8 protected signed candidate | [quality/signed-candidate-run-33493356066.md](quality/signed-candidate-run-33493356066.md) and [receipt](quality/receipts/signed-candidate-33493356066.json) | Exact run/artifact/package/tree and three superseded byte identities |
| Historical build-8 durable draft materialization | [quality/release-materialization-2026-09-01-run-33498085260.md](quality/release-materialization-2026-09-01-run-33498085260.md) | Exact unpublished draft/release/asset IDs and hashes for the superseded build-8 set |
| Historical build-8 internal store delivery | [quality/internal-store-delivery-2026-09-01-8fc43b4.md](quality/internal-store-delivery-2026-09-01-8fc43b4.md) | Exact vc10/vc1000010/build-8 Play Internal and TestFlight delivery; production stayed unchanged |
| Historical build-8 Play-delivered phone QA | [quality/play-delivered-android-vc10-smoke-2026-09-01.md](quality/play-delivered-android-vc10-smoke-2026-09-01.md) | Exact vc10 Play update on the API-25 General Mobile and bounded runtime pass; not transferable to current source |
| Historical build-8 TestFlight iPhone QA | [quality/testflight-ios-build8-smoke-2026-09-01.md](quality/testflight-ios-build8-smoke-2026-09-01.md) | Exact build-8 TestFlight runtime pass; not transferable to current build 10 |
| Historical build-9 iPad widget render | [quality/ios-build9-ipad-widget-2026-09-02.md](quality/ios-build9-ipad-widget-2026-09-02.md) | Physical iPadOS 26.6.1 medium-widget render for runtime-failed build 9; not transferable to build 10 |
| Historical build-7 internal delivery | [quality/internal-store-delivery-2026-09-01-ba824be.md](quality/internal-store-delivery-2026-09-01-ba824be.md) | Exact vc9/vc1000009/build-7 internal delivery plus explicit non-production boundary |
| Historical build-7 TestFlight QA | [quality/testflight-ios-build7-smoke-2026-09-01.md](quality/testflight-ios-build7-smoke-2026-09-01.md) | Exact iPhone TestFlight install and bounded runtime pass that found the duplicate-percent share defect |
| Review inbox | [reviews/README.md](reviews/README.md) and [reviews/review-inbox.csv](reviews/review-inbox.csv) | Daily non-PII aggregate ratings/review check, 48-hour substantive-response policy, notification boundary, and machine-validated action/SLA state |
| Provider clarification | [legal/open-meteo-clarification-email.md](legal/open-meteo-clarification-email.md) | Exact written Free/non-commercial API permission scope and the material-change boundary |
| Seasonal content backlog | [content/articles.json](content/articles.json) and [content/calendar.csv](content/calendar.csv) | Two source-backed UZ/RU/EN draft articles per month from September through November 2026; every route remains draft-blocked until all publication gates pass |
| Provider capacity | [legal/open-meteo-capacity-contingency-2026-08-29.md](legal/open-meteo-capacity-contingency-2026-08-29.md) | Source-derived request model, implemented cache gate, official limits, and the no-key-in-client boundary |
| Android emulator QA | [quality/android-emulator-smoke-2026-08-28.md](quality/android-emulator-smoke-2026-08-28.md) | API 24/36 live, denied-location, search, offline/error, recovery, and cold-start evidence |
| Android exact-product API 24 QA | [quality/android-api24-current-product-smoke-2026-08-29.md](quality/android-api24-current-product-smoke-2026-08-29.md) | Exact `9c2dce4` no-snapshot API 24 live, activation-tip, cold-start, cached-offline, recovery, byte-identity, and explicit unsigned/emulator boundary |
| Android exact-product physical QA | [quality/android-current-product-physical-smoke-2026-08-29.md](quality/android-current-product-physical-smoke-2026-08-29.md) | Exact `9c2dce4` debug-certificate API 25 onboarding/live/late-day Best Time/tip/offline/recovery/process-health pass; explicitly not upload-signed, tablet/widget, or Wear evidence |
| Android current-authority physical QA | [quality/android-current-product-physical-smoke-2026-08-30-2cdd438.md](quality/android-current-product-physical-smoke-2026-08-30-2cdd438.md) | Exact `2cdd438` debug-certificate physical API 25 denied-location/search/live/cache/recovery/widget/process-health pass; explicitly not upload-signed, physical-tablet, or Wear evidence |
| Historical Apple/Wear simulator/emulator QA | [quality/apple-wear-current-product-simulator-smoke-2026-08-30-2cdd438.md](quality/apple-wear-current-product-simulator-smoke-2026-08-30-2cdd438.md) | Exact `2cdd438` iPhone live-provider EN/RU/UZ plus 40-loop evidence, watchOS retained preview-like stale fixture plus 30-loop evidence, and Wear OS cached stale Data Layer plus 10-loop evidence; explicitly unsigned/debug, unpaired, and non-physical |
| Android exact-product tablet/widget QA | [quality/android-current-product-tablet-widget-smoke-2026-08-29.md](quality/android-current-product-tablet-widget-smoke-2026-08-29.md) | Byte-identical exact `9c2dce4` debug APK on an API 36 tablet emulator: Uzbek layout, live forecast, Best Time, durable tip, widget render/tap, large text, rotation, process health, and explicit non-physical/non-upload boundary |
| Historical signed Android physical QA | [quality/android-physical-smoke-2026-08-28.md](quality/android-physical-smoke-2026-08-28.md) | Historical phone vc7 clean API 25 live/search/cold-start evidence and uninstall boundary |
| Trust and feedback QA | [quality/android-trust-feedback-smoke-2026-08-29.md](quality/android-trust-feedback-smoke-2026-08-29.md) | Exact-commit API 25 fresh-install plus API 36 preserved-data update, support/rate destinations, byte identity, and cleanup boundary |
| Public ASO deployment gap | [quality/public-store-deployment-gap-2026-08-29.md](quality/public-store-deployment-gap-2026-08-29.md) | Dated public-store proof plus the authenticated unpublished Google UZ draft boundary |
| Google UZ public-claims parity | [quality/google-play-uz-public-claims-parity-2026-08-30.md](quality/google-play-uz-public-claims-parity-2026-08-30.md) | Exact preserved phone vc6 and Wear 1000007 AAB-derived runtime/structure audit, candidate-only exclusions, creative provenance boundary, and fail-closed listing/assets drift guard; claim parity passes while Console submission remains held by independent gates |
| Google UZ title opportunity | [reports/google-play-uz-title-opportunity-2026-08-30.md](reports/google-play-uz-title-opportunity-2026-08-30.md) | Bounded current rank evidence for replacing the unpublished Uzbek fallback title with `Nimbo Weather: Ob-havo`; no rank guarantee and no Console mutation |
| Apple UZ metadata opportunity | [reports/apple-uz-subtitle-opportunity-2026-08-30.md](reports/apple-uz-subtitle-opportunity-2026-08-30.md) | Explicit `en-GB` routing for Apple's documented UZ default plus the unpublished English subtitle `Best time to go outside`; conversion hypothesis only, with no App Store Connect mutation |
| UZ competitor ASO audit | [reports/aso-competitor-audit-2026-08-29.md](reports/aso-competitor-audit-2026-08-29.md) | Bounded official-store term evidence and the resulting truthful Apple/Google metadata revisions |
| Provider-throttle physical QA | [quality/android-provider-throttle-smoke-2026-08-29.md](quality/android-provider-throttle-smoke-2026-08-29.md) | Pinned source `2004e4f` API 25 fresh-cache skip, manual bypass, recovery, and cleanup evidence |
| Apple runtime QA | [quality/apple-runtime-smoke-2026-08-28.md](quality/apple-runtime-smoke-2026-08-28.md) | Simulator and bounded iPad proof plus the explicit iPhone DDI blocker |
| Apple screenshot provenance | [quality/apple-localized-current-product-capture-2026-08-30.md](quality/apple-localized-current-product-capture-2026-08-30.md) | Twelve source-bound `9c2dce4` build-6 simulator EN/RU/UZ iPhone phone sources across four real states per locale; predecessor evidence for current `2cdd438`, with explicit non-signing/non-physical scope |
| iOS 15 widget compatibility | [quality/ios-widget-compatibility-2026-08-29.md](quality/ios-widget-compatibility-2026-08-29.md) | Pinned implementation source `fc07dd1` minOS/UUID/hash proof plus available-runtime host integration and the explicit missing iOS 15/16 runtime boundary |

The public monitor does not log in, use cookies, bypass access controls, or claim to reproduce personalized store UI. Google results remain sensitive to IP, compatibility, experiments, and server behavior. An absent target is recorded only as `> observed_count`.

## Daily public monitor

The canonical unattended capture is
[`.github/workflows/uz-rank-monitor.yml`](../.github/workflows/uz-rank-monitor.yml).
GitHub schedules it at `19:05 UTC`, which is `00:05` in fixed-offset
`Asia/Tashkent`, and it also supports a bounded manual dispatch from `master`.
The capture job is read-only. A separate job receives `contents: write` only
after a hash-bound snapshot/evaluation bundle has been built, and can push only
the reviewed three-file state transition to the dedicated
`growth-observations` branch.
If the local calendar day is already present in the validated authoritative
history, a repeated schedule or manual dispatch is a success no-op: capture,
artifact upload, and persistence are all skipped. This never relaxes the
append-only boundary—missing or divergent default/observation state still
fails before the write-capable job can start.

For a deliberate local diagnostic run:

```sh
python3 scripts/growth/monitor_public_rank.py
python3 scripts/growth/evaluate_growth.py --replace
```

The first command writes `growth/data/public-rank/YYYY-MM-DD.json`. It returns
zero when the required goal evidence is decisive, whether the result is pass or
fail, and non-zero only when that result remains unknown. Auxiliary diagnostic
incompleteness does not fail a decisive goal snapshot. It refuses to silently
overwrite a day unless `--replace` is provided. The second command writes the
current decision record in `growth/reports/`.

For hourly visibility after the canonical daily file already exists, use
`--check-current` for a compact non-writing JSON result or
`--append-intraday` for an append-only local observation. Intraday files are
explicitly ineligible for streak calculation and are ignored by Git; they do
not replace or supplement the one canonical daily result. `--stdout` emits the
full current capture without writing a file. See
[data/public-rank/README.md](data/public-rank/README.md) for the exact contract.

The hosted branch is the unattended rank authority; the workflow never pushes
to protected `master`, publishes Pages, changes store state, sends outreach, or
imports authenticated console data. A reviewed merge may promote its exact
snapshot and evaluation bytes to `master`, after which the existing dashboard
and Pages checks run normally. Until that merge, the public dashboard is
honestly older than the hosted observation branch. The optional macOS launchd
template in [automation](automation) remains uninstalled and must not run in
parallel with the hosted canonical capture. Review-inbox and weekly authenticated
console operations remain separate because they require signed-in evidence and
are not rank-monitor responsibilities.

## Weekly console import

The manual `google-play-vitals-readonly.yml` workflow can produce the Android
vitals portion without browser transcription. It accepts an inclusive complete
`week_end`, obtains a 10-minute OIDC token scoped only to the Play Developer
Reporting API, verifies crash and ANR freshness, and exports `OS_PUBLIC`, `UZ`,
provider-weighted seven-day summary plus concrete phone and Wear model rows. The
provider's daily boundary is necessarily `America/Los_Angeles`; the artifact
records that boundary and must not be relabelled as `Asia/Tashkent`. Missing,
privacy-suppressed, non-UZ, stale, incomplete phone/Wear pairs, or an existing
output path fail closed. Dispatching the workflow is an authenticated external
operation and still requires action-time authorization.

1. In App Store Connect, select the same seven complete days, territory `UZ`, and the needed source/device/version cuts. Capture acquisition, downloads, usage/retention, ratings, crashes, and current policy state. Preserve unique versus total labels.
2. In Play Console, select the same seven days and `UZ`. Capture store-listing visitors/install clicks, installations/first launches, retention, active users, ratings, Android vitals (including worst relevant device models), user loss, and policy state.
3. Copy [imports/templates/weekly_metrics.csv](imports/templates/weekly_metrics.csv). Add one row per metric and dimension. Use `source_scope=summary`, `device=all`, and `app_version=all` only for an actual all-up UZ summary; keep breakdown rows separate.
   The two app-global policy-state metrics are the exception: import them with
   `storefront=ALL`, and require both Apple and Google before the combined
   policy guardrail can pass.
4. Remove unavailable metrics rather than entering zero. Every row needs a human-readable console path in `source_ref`, an evidence date, and the catalogue's exact unit.
5. Validate and normalize:

```sh
python3 scripts/growth/import_weekly.py /path/to/weekly_metrics.csv
python3 scripts/growth/evaluate_growth.py --replace
python3 scripts/growth/generate_weekly_report.py \
  growth/reports/evaluation-YYYY-MM-DD.json
```

The importer rejects unknown metrics, wrong units, negative/non-finite values, duplicate scopes, non-seven-day windows, and stale `source_as_of` dates. Derived rates are calculated only inside an identical platform/storefront/source/device/version scope. The report generator writes `growth/reports/weekly-YYYY-MM-DD.md`, accepts only a schema-valid same-date public-rank snapshot and the exact seven-day weekly period referenced by the evaluation, and cross-checks current ranks, derived ratios, KPI actuals, ratings, and quality guardrails before displaying a result. Missing, rejected, or conflicting linked evidence is rendered as `UNKNOWN` or `CONFLICT`, never as a pass. It is deterministic, offline, and uses an atomic no-clobber write unless `--replace` is explicitly supplied. Raw exports/screenshots should stay in approved private storage; this repository needs only aggregate, non-PII evidence.

The generated report follows [reports/weekly-template.md](reports/weekly-template.md) for the operating review. Do not average store percentages across breakdowns or interpret privacy-thresholded missing rows as zeros.

## 90-day rule and action boundary

The checkpoint is 2026-11-26. The evaluator applies rules in this order:

1. Any critical gate/guardrail failed or unknown → hold acquisition and fix the gate.
2. Sufficient conversion or retention data below target → iterate product and listing.
3. Quality passes and at least one exact comparable primary surface improves by 20+ positions → continue organic work.
4. Quality passes and comparable improvement is below 20 → iterate one bounded organic lever at a time.
5. Non-comparable or insufficient evidence → continue measurement; no paid decision.

No script publishes store changes, sends email/outreach, buys ads, changes the Open-Meteo endpoint, or authorizes spend. Those remain explicit human approvals.

The local [UZ query-headline experiment](experiments/growth-2026-09-uz-query-headline.json)
is a separate `draft-blocked` planning artifact, not a registered or running
store experiment. It changes only the title in each platform/locale unit,
preserves hashes for every non-title field, discloses that Apple localization
is not UZ-only, and requires all publication gates, public-release proof, a
fresh storefront recheck, at least 500 weekly visitors, and separate
action-time authorization before activation. Its validator rejects extra copy
variables, unapproved query tokens, gate omission, inferred readiness, paid or
incentivized traffic, and metadata drift.

## Verification

All parser and metric tests use local fixtures and do not require network access:

```sh
python3 -m unittest discover -s scripts/growth/tests -v
python3 -m compileall -q scripts/growth
```
