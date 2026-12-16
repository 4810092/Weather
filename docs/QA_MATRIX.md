# Release QA matrix

Candidate 20 uses source `f4227ff6aa757434dc9b5a6c8a33ca83f95d24f4` for phone `1.2.0 (20)`, Wear OS `1.2.0 (1000020)`, and Apple `1.2.0 (20)`. Only Apple is planned for store delivery. Build 20 awaits signing and distribution checks. [Build 20 source](../growth/quality/release20-iphone-duo-2026-12-16.md) [Build 19 signing](../growth/quality/signed-candidate-run-47679595698.md)

Nimbo 1.1.0 shipped from revision `1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0`. Apple released build 19 on December 8, 2026 in 175 territories for iPhone, iPad and Apple Watch. Google Play published Android 19 and Wear OS 1000019 on December 11. On December 16 both Google releases showed 100% rollout in all 178 configured countries and regions, including Uzbekistan. The Uzbekistan storefronts listed Nimbo in both stores. [Signing evidence](../growth/quality/signed-candidate-run-47679595698.md) [Build 19 source](../growth/quality/release19-widget-suspension-2026-12-06.md) [Build 18 signing](../growth/quality/signed-candidate-run-47612374405.md)

Local acceptance on October 7 passed the complete local gate: 75 UI tests, 28 exact visual comparisons, and shared/platform/surface tests. Two state-restoration defects were fixed and checked in running apps. [TESTING.md](TESTING.md#independent-acceptance--october-7-2026) records source identity, live simulator recovery/accessibility checks, foreground Watch delivery, physical-device blockers and the uncompleted speech/widget/background paths. [PERFORMANCE.md](PERFORMANCE.md) records current emulator baselines without transferring historical physical or release proof.

Release status verified on December 16, 2026. [Store release details](RELEASE.md#release-process)

<!-- release-authority-current:start -->
<!-- source_revision:f4227ff6aa757434dc9b5a6c8a33ca83f95d24f4 -->
<!-- artifact:android_phone;source_sync=blocked;byte_verified=false;physical_qa_evidence=none -->
<!-- artifact:wear_os;source_sync=blocked;byte_verified=false;physical_qa_evidence=none -->
<!-- artifact:apple;source_sync=blocked;byte_verified=false;physical_qa_evidence=none -->
<!-- physical_gate:android_physical_smoke=blocked;reason_sha256=4fd390936abc05e677d320775e50e4f5a68c37c6afee730ee2eab5c618878bd1 -->
<!-- physical_gate:ios_physical_smoke=blocked;reason_sha256=bf1adca8ceff8c285b6774527dd2ab7259b8269a32bf6b1c02f8126da6e25dad -->
<!-- release-authority-current:end -->

This document separates the exact `1.2.0` release candidate from historical
store and device evidence. The current block below is checked against
[`store/upload-manifest-1.2.0.json`](../store/upload-manifest-1.2.0.json),
[`growth/quality/gates.json`](../growth/quality/gates.json), and the platform
build files by `python3 scripts/check_release_qa_matrix.py`. A historical pass
must never satisfy a current artifact, signing, physical-device, store-review,
or public-availability gate. The same validator checks the hidden current-
authority block in this file, `growth/README.md`, `docs/GROWTH_RELEASE.md`, and
`docs/RELEASE.md`: full source revision, per-artifact source/physical-evidence
state from the upload manifest, and physical-gate status plus reason digest must
remain exact.

## Exact-current 1.2.0 candidate

<!-- release-qa-current:start -->
| Surface | Exact candidate | Manifest source sync | Manifest entry reverified/current | Release/source gate | Required runtime QA (legacy gate ID) | Fail-closed status |
| --- | --- | --- | --- | --- | --- | --- |
| Android phone/tablet | `1.2.0 (20)` | `blocked` | `false` | `release_artifact_source_sync: blocked` | `android_physical_smoke: blocked` | **BLOCKED** |
| Wear OS | `1.2.0 (1000020)` | `blocked` | `false` | `release_artifact_source_sync: blocked` | `android_physical_smoke: blocked` | **BLOCKED** |
| Apple app/widget/watch | `1.2.0 (20)` | `blocked` | `false` | `release_artifact_source_sync: blocked` | `ios_physical_smoke: blocked` | **BLOCKED** |
<!-- release-qa-current:end -->

`READY` is permitted only when the corresponding artifact is
`verified-current`, the shared release/source gate is `pass`, and the required
runtime gate is `pass`. The legacy gate and manifest field names remain stable
for schema compatibility; the 2026-09-03 owner policy permits source-bound
emulator/simulator evidence. In that state the validator must reopen the external
AAB/IPA, recompute its SHA-256, and verify package/bundle identity, version,
signature, pinned signer, and source revision. Signing and runtime-QA evidence
must both contain that recomputed digest. The artifact directory is supplied at
action time through `NIMBO_RELEASE_ARTIFACT_ROOT`; Android verification also
requires the pinned Bundletool JAR through `NIMBO_BUNDLETOOL_JAR`. Missing bytes,
tools, or an unrecognized state fail closed. A successful build, an editable
JSON/Markdown receipt, or an older artifact cannot establish readiness. Apple
also requires `NimboSourceRevision` in the signed app, widget, and watch
Info.plists, a matching retained archive app plus UUID-matching archive dSYMs,
and the exact App Store Connect `ExportOptions.plist`. Historical build 10 had an externally retained distribution archive and IPA
that passed trusted verification and bounded TestFlight smoke. That evidence
applies only to build 10. Historical build 9 remains byte-verifiable but is
runtime-failed by two exact TestFlight background-refresh crash reports.
The protected staged hosted chain is mandatory before every later use. The
single staged directory layout and action-time command are documented in
[`store/README.md`](../store/README.md). The verifier
and its explicit external-build provenance boundary are recorded in
[`growth/quality/release-artifact-byte-verifier-2026-08-30.md`](../growth/quality/release-artifact-byte-verifier-2026-08-30.md).

### Current evidence boundary

The historical build 15 matrix below records the previous device observations. The [source record](../growth/quality/release15-source-2026-12-05.md) identifies the revision used for local tests. Both Google Play Internal tracks received build 15. [Internal delivery and runtime results](../growth/quality/release15-internal-delivery-2026-12-05.md)

### Earlier evidence retained for investigation

- Historical source `0faf1105cc5da072e4e9ee043c46e2e9de4f4ada` retains the
  actor-isolation and autonomous widget-refresh fixes and advances all three
  artifact identities. Core, Apple, and Android UI CI passed locally. iPhone
  and iPad simulator forecast/Share/App Group smoke passed. Protected signing and
  independent byte verification have passed; distribution-candidate runtime
  coverage, natural widget refresh, and fresh crash inspection remain pending.
- Historical source `fcffe13b` produced phone 11, Wear 1000011, and Apple build
  11 through signing run `34047427535`, materialization `34048604324`, and
  trusted verification `34048714127`. Those hashes remain in their dated receipts as
  historical-superseded only. Earlier Apple build 10 corrected actor isolation;
  its TestFlight and iPad widget observations cannot validate build 12.
- Historical source `052d12c7` produced the protected-signed, materialized, and
  trusted-byte-verified vc11/vc1000011/build-9 set. Its Android artifacts remain
  available only to Internal testers. Its Apple build 9 is failed after two
  UUID-matched TestFlight background-refresh crashes; none of those bytes or
  observations is exact-current evidence for build 12.
- Historical source `ba824be` passed hosted CI, protected signing, independent
  byte verification, and internal delivery for vc9, vc1000009, and build 7.
  Play-delivered vc9 has a bounded API-25 phone/widget pass. TestFlight build 7
  has a bounded iPhone cold/live/refresh/share-sheet pass, but the copied share
  payload contains `0%%`; those exact bytes are production-ineligible and
  cannot transfer to the successor authority.
- Android phone and Wear bundles compiled from predecessor commit `9c2dce4` and
  embed that full revision, but both exact outputs have zero signature entries.
  The exact debug phone APK passed fresh-install physical API 25 Russian
  onboarding, Tashkent without location, live forecast, truthful late-day Best
  Time, durable first-tip acknowledgement/cold-start suppression, cached offline
  fallback, recovery, and the product-scoped fatal/ANR/TLS filter. A separate
  exact-product, no-snapshot API 24 debug rerun passed clean live weather, tip
  persistence, offline cache, recovery, and the TLS/fatal/ANR filter. Both are
  unsigned/debug regression evidence, not upload-candidate evidence. The
  byte-identical debug APK also passed predecessor API 36 tablet layout,
  Uzbek live forecast, Best Time, durable-tip, home-screen widget render/tap,
  large-text, rotation, and process-health checks on an emulator. It is not a
  physical-tablet result. Exact `2cdd438` now also has an API 37 round-Wear
  debug-emulator pass: EN/RU/UZ render the honestly stale cached Mountain View
  Data Layer item and the restored-English cold loop passes `10/10` with no
  PID-scoped fatal match. No fresh paired-phone refresh occurred; current
  physical tablet and paired Wear OS coverage is absent. The Play-delivered
  phone now passes natural background-network and widget render/update/open,
  but its API-25 legacy launcher icon is the Android template.
- Exact `2cdd438` Apple app/widget Release Simulator bytes embed the full source
  revision. On iPhone 16 Pro Max / iOS 18.1, EN/RU/UZ each passed the real
  Tashkent quick-city and live-provider flow, twelve localized states were
  inspected, and `40/40` cold launches produced no product-scoped fatal match
  or new Nimbo crash report. The exact-current unsigned watchOS build 6 also
  rendered EN/RU/UZ and passed `30/30` cold launches, but it used an explicitly
  stale retained `UserDefaults` snapshot matching the preview-like fixture, not
  a live provider response or fresh phone transfer. Exact build 6 now has a
  verified App Store distribution archive/IPA and completed App Store Connect
  processing as `VALID` and `APP_STORE_ELIGIBLE`, but TestFlight beta-group
  distribution/install remains unverified and there is no iOS 15/16 runtime
  widget render, physical iPhone/iPad/watch result, or fresh paired-watch
  evidence.
- Unit, host, simulator, repository, localization, migration, R8, and unsigned
  release-build checks are useful regression evidence. They are not signing,
  install-over-production, TestFlight/Play delivery, physical-device, review,
  rollout, or end-user-availability proof.
- Build 12 gate decisions were recorded in
  [`growth/quality/release-artifact-source-sync-2026-09-04-fc4b6de.md`](../growth/quality/release-artifact-source-sync-2026-09-04-fc4b6de.md),
  with its draft locator in
  [`growth/quality/release-materialization-2026-09-04-run-33855931653.md`](../growth/quality/release-materialization-2026-09-04-run-33855931653.md).
  The bounded then-current iPhone/watchOS Simulator and Wear OS emulator
  evidence is recorded in
  [`growth/quality/apple-wear-current-product-simulator-smoke-2026-08-30-2cdd438.md`](../growth/quality/apple-wear-current-product-simulator-smoke-2026-08-30-2cdd438.md).
  The exact product-commit Android emulator matrix and Apple simulator/test
  boundary are recorded separately in
  [`growth/quality/surface-freshness-2026-08-29.md`](../growth/quality/surface-freshness-2026-08-29.md).
  The predecessor debug tablet/widget emulator boundary is recorded in
  [`growth/quality/android-current-product-tablet-widget-smoke-2026-08-29.md`](../growth/quality/android-current-product-tablet-widget-smoke-2026-08-29.md).
  Earlier iOS 15 compatibility investigation remains in
  [`growth/quality/ios-widget-compatibility-2026-08-29.md`](../growth/quality/ios-widget-compatibility-2026-08-29.md)
  and is not exact-current runtime proof.

### Current runtime acceptance

| Surface | Build 20 acceptance | Status |
| --- | --- | --- |
| Android phone and tablet | Forecast, notifications, widgets, sharing and background health | Pending. No Play delivery planned. |
| Wear OS | Distribution install and forecast transfer | Pending. No Play delivery planned. |
| iPhone and iPad | Duo posture changes and selection, notifications, sharing, widgets and background crash inspection | Awaiting source-bound acceptance. |
| Apple Watch | Companion install and forecast transfer | Awaiting source-bound acceptance. |

## Historical evidence — non-transferable

### Build 19 runtime matrix

Phone and Apple `1.1.0 (19)` and Wear OS `1.1.0 (1000019)` used source `1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0`. [Build 19 runtime evidence](../growth/quality/release19-widget-suspension-2026-12-06.md)

| Surface | Build 19 acceptance | Status |
| --- | --- | --- |
| Android phone and tablet | Upgrade, current forecast and AQI at the hour change, spoken units, widget, sharing and background health | The offline API 24 upgrade retained Tashkent and its cached forecast. The Google-signed APK advanced its forecast and AQI together at Tashkent midnight. API 36 emulators also passed share, tablet layout, widget and tap checks. Google Play updated the Galaxy S22 Ultra from 17. The native share preview and widget tap passed. No Nimbo crash or ANR appeared during the 30-minute observation. The scheduled worker succeeded at 00:00 Istanbul. The watch received its forecast before the next phone launch. On December 16 Google provided insufficient data for regional crash and ANR rates. |
| Wear OS | Distribution install and fresh forecast transfer over a paired Data Layer | A watch emulator launched the signed-bundle APK with its own test certificate and rendered the unpaired prompt and precipitation fixture. The Play-signed watch emulator received two subsequent live updates from the physical Samsung on Play 19. City, temperature, precipitation, AQI and update time matched. The 30-minute crash and ANR check passed. |
| iPhone and iPad | Hour transition in the app, home widget, sharing, natural main-app refresh and crash inspection | Both simulator upgrades retained their cities. The iPhone forecast and AQI advanced together at midnight, and the home widget refreshed naturally. The iPad share preview, widget and tap matched the saved forecast. Both physical iPhones have the exact TestFlight 19 build. The iPhone 8 Plus small and medium widgets matched on city, temperature, daily range and timestamp, with clear margins on all sides. Both iPhone 8 Plus widget families updated naturally from 21:22 to 22:22. A subsequent device inspection found zero build-19 reports. On December 7 at 07:34 Istanbul, iOS ran the Nimbo host’s background task on the physical iPhone 8 Plus. The follow-up inspection at 07:37 found four historical build-16 reports and zero build-19 reports. |
| Apple Watch | Companion install and fresh paired forecast handoff | On the paired simulators the watch initially received Tashkent without AQI. An ordinary refresh delivered all nine fields including AQI 113 within 11 seconds. The return to Samarkand transferred all fields. On the physical Series 5 the city and 22:04 update read by the owner matched the paired iPhone database to the minute. The owner confirmed the watch build; Xcode timed out when querying the package. |

### Build 18 runtime matrix

Phone and Apple `1.1.0 (18)` and Wear OS `1.1.0 (1000018)` used source `f576036125913613f5ea53198cbdddcc5189cf6a`. [Build 18 source and runtime evidence](../growth/quality/release18-forecast-hour-2026-12-06.md)

| Surface | Build 18 acceptance | Status |
| --- | --- | --- |
| Android phone and tablet | Upgrade, current forecast and AQI at the hour change, spoken units, widget, sharing and background health | Awaiting signed artifacts and candidate runtime observations. |
| Wear OS | Distribution install and fresh forecast transfer over a paired Data Layer | Awaiting the signed candidate and paired transfer. |
| iPhone and iPad | Hour transition in the app, home widget, sharing, natural main-app refresh and crash inspection | Awaiting the signed candidate and distribution follow-up. |
| Apple Watch | Companion install and fresh paired forecast handoff | Awaiting the signed candidate and paired transfer. |

### Build 17 internal runtime matrix

Phone and Apple `1.1.0 (17)` and Wear OS `1.1.0 (1000017)` used source `9122cee872c25befacbb1d48262e492f27db5077`. At the hour boundary the app briefly displayed the new temperature alongside the previous hour and unavailable air quality. [Build 17 device observations](../growth/quality/release17-internal-delivery-2026-12-05.md)

| Surface | Build 17 acceptance | Status |
| --- | --- | --- |
| Android phone and tablet | Play distribution install, forecast, widget, accessibility and background health | Play installed 17 over 16 on the Galaxy S22 Ultra. The forecast, widget tap, share preview and scheduled worker passed. The 30-minute device log contained no Nimbo crashes or ANRs. On an API 36 tablet emulator the verified AAB supplied the two-column forecast and working launcher widget. |
| Wear OS | Distribution install and paired forecast transfer | Play made 1000017 available to internal testers on 82 supported models. The watch emulator rendered a controlled forecast. A paired phone-to-watch transfer remains open. |
| iPhone and iPad | Home widget and app select the same hour after half past and at the hour boundary, plus background refresh and crash inspection | The build 17 widget autonomously fetched the current hour after half past on an iPhone simulator. All nine fields matched the app. The iPad simulator passed share preview, widget render and tap. A natural distribution-build main-app callback and crash check remain open. |
| Apple Watch | Companion install and paired forecast transfer | TestFlight confirmed that the build 17 companion is ready to install on watchOS. A paired simulator displayed the changed city and matched all nine forecast fields. Handoff on the owner’s physical watch still awaits observation. |

### Build 16 internal device matrix

| Surface | Required current checks | Build 16 status |
| --- | --- | --- |
| Android phone | Play upgrade, current and cached forecast, widget, accessibility, background and crash inspection | **Passed on the Galaxy S22 Ultra.** The Play upgrade, live widget, share, cold launch, offline cache and online recovery passed. The scheduled worker completed and the bound widget received the cached forecast. At 200% text the forecast remained visible, and TalkBack focused consecutive hours. Device logs contained zero Nimbo crashes or ANRs during the 30-minute inspection. Play Vitals has no reportable rate yet. |
| Android tablet and widget | Responsive layouts, resize, refresh, recovery and accessibility | **Blocked** pending distribution-device checks. |
| Wear OS | Distribution install, launch and real paired data transfer | **Partial.** Version 1000016 is available to Play internal testers. A physical watch and paired transfer remain open. |
| Apple app and widget | TestFlight small and medium widgets, physical legacy insets, share, background, crash and accessibility | **Partial.** Two physical iPhones reported the exact TestFlight build 16. The iPhone 8 Plus rendered both widget sizes with complete labels and measured corner clearance. Physical iPad acceptance and main-app background crash inspection remain open. |
| Apple Watch | Distribution companion install, forecast and paired handoff | **Partial.** The owner installed the companion on Apple Watch Series 5. A connected simulator pair received a fresh forecast through WatchConnectivity. Physical handoff verification is pending. |


### Build 15 internal device matrix

| Surface | Required current checks | Current result |
| --- | --- | --- |
| Android phone | Source-synced upload-signed install/update, cold start, live and cached forecast, denied location/search, share, review policy, large text, TalkBack, background retry, and crash/ANR inspection on the required API range | **Blocked**. On a physical Galaxy S22 Ultra (API 36), the locally signed optimized QA app retained Tashkent when upgraded from 14 to 15. Cold launch took 172 ms. Hourly selection, return to now, daily detail, settings, refresh and the Russian Android Sharesheet passed. The sheet displayed snow, 0°C and 94% precipitation. Google Play then updated the production package from 12 to 15 on the same device, preserving Tashkent and the original install time. The Play build cold-started in 261 ms, passed RU share, One UI widget/open and 200% text, with no crash or ANR in 219 seconds. On API 24, the signed-AAB derivative loaded Tashkent without requesting location, retained the forecast through a cold offline start, and refreshed after LTE returned. On an API 36 emulator, the exact Play APKs passed cold offline/recovery and English spoken TalkBack hourly navigation and activation using eSpeak NG. Android completed two naturally scheduled workers on the Samsung. The first displayed the cached source time. A physical offline cold start showed Tashkent and the timestamp from the minute of the second worker. Refresh kept the saved forecast while offline, then cleared the warning and advanced the timestamp after reconnection. Physical Samsung TalkBack focused the 16:00 and 17:00 hours with keyboard navigation, and the system recorded successful Russian speech playback for each. |
| Android tablet and widget | Phone/tablet layouts, widget population/open path, refresh, offline cache, rotation, large text, and TalkBack on the source-synced signed candidate | **Blocked**. Build 15 debug on an API 36 tablet emulator loaded the two-column forecast for Tashkent. Its system launcher widget showed snow, “Precip. 94%” and AQI 55. Tapping it opened the same city. An APK derived from the signed phone AAB also showed live snow at 90% and AQI 57 on the launcher and opened the correct city. Scheduled refresh and distribution accessibility checks are pending. |
| Wear OS | Play-compatible signed install, cold start, black launch surface, forecast render, phone handoff, and paired-device behavior | **Blocked**. Build 1000015 debug on an API 36 Wear emulator displayed “Precip. 94%” for a controlled snow forecast. With probability missing it retained AQI 55 and omitted the percentage. A reported zero displayed “Precip. 0%”. Google Play Internal now distributes 1000015. An APK derived from the signed AAB passed the unpaired launch and controlled snow scenario. Physical paired-watch transfer remains pending. |
| Apple app and widget | Distribution-signed build 15 on iPhone and iPad, cold/live/cache/search/share/background/widget paths, Dynamic Type, RTL, VoiceOver, and bounded crash inspection | **Blocked**. Build 15 Release on iOS 18.5 simulators preserved the cities and displayed the exact forecast in both share menus. iPhone showed Samarkand, 1°C, fog and 4% in Russian. iPad showed Tashkent, 32°F, snow and 94% in English. Its medium home-screen widget showed “Precip. 94%” and AQI 55. Tapping it opened Tashkent and the walking card showed “Precipitation possible · Cold”. The iPhone home-screen widget refreshed naturally at 10:34 UTC with the app closed, downloaded forecast and air quality and handed the data to the app on next open. At 11:16 UTC the iPad medium widget retried naturally and updated to 32°F, 79% and AQI 58. The change from the test’s US region to the default region invalidated the Fahrenheit payload. With the default region throughout, the iPad refreshed at 12:17 UTC (0°C, snow, 69%, AQI 60) and the next normal app launch retained the identical timestamp and snapshot. Apple accepted and processed the signed IPA. On the physical iPhone 8 Plus (iOS 16.7.16), the installed TestFlight build matched the signed product revision. It opened the Russian city picker and exposed all seven city buttons to the accessibility inspector. The phone loaded Tashkent, 0°C, snow, 54% hourly precipitation and AQI 63. It retained the source timestamp across background return and cold relaunch. The device logged background refresh scheduling. The physical Russian Share preview matched Tashkent, 0°C, snow and 54%. Arabic RTL and accessibility XXXL rendered on the phone. A ten-minute scan found zero new Nimbo-named crash reports. Physical widget and scheduled callback evidence remain open. |
| Apple Watch | Build-15 signed companion install, launch, current forecast, localization, and paired handoff | **Blocked**. The build-15 Release companion on a paired iOS/watchOS 27.2 simulator showed its empty state and then received two live forecasts. Tashkent showed snow, 90% and AQI 57. Samarkand showed 0% and AQI 21. Exact snapshot timestamps matched on both devices. Physical distribution-device acceptance remains open. |


Build 14 phone and Apple `1.1.0 (14)` and Wear OS `1.1.0 (1000014)` came from `474cf59159f04bb344bb584235ae0bbb8ae42001`. The tablet launcher widget showed “Rain” during snow. [Build 14 signing record](../growth/quality/signed-candidate-run-47499128377.md)

Build 13 phone and Apple `1.1.0 (13)` and Wear OS `1.1.0 (1000013)` were signed from `44d3f7862b61ef95bf2b686820cfba3fc05a7b25`. That evidence cannot satisfy build 15 QA. [Build 13 signing evidence](../growth/quality/signed-candidate-run-37322319203.md)

Build 12 phone/Apple `1.1.0 (12)` and Wear `1.1.0 (1000012)` remain prior signed/store-delivered candidates.

The rows below are retained as regression and compatibility evidence only. They
cannot be promoted to the exact-current section, even when the marketing version
or Wear version code happens to match.

| Surface | Historical candidate | Evidence retained | Non-transferable boundary |
| --- | --- | --- | --- |
| Android phone/tablet | `1.1.0 (11)` | Independently verified AAB, Play Internal delivery, and bounded runtime QA | Built from superseded source `052d12c7`; it cannot validate the current atomic source set |
| Wear OS | `1.1.0 (1000011)` | Independently verified AAB and Play Internal delivery | Built from superseded source `052d12c7`; it cannot validate the current atomic source set |
| Apple app/widget/watch | `1.1.0 (9)` | Independently verified IPA, TestFlight delivery, and App Review submission | Two exact device reports prove the main app crashes during background-refresh completion; these bytes cannot validate build 10 |
| Android phone/tablet | `1.1.0 (10)` | Independently verified AAB, Play Internal delivery, and bounded physical phone QA | Superseded by source `052d12c7` and cannot validate current vc11 |
| Wear OS | `1.1.0 (1000010)` | Independently verified AAB on the Wear Internal track | Superseded by source `052d12c7`; no physical paired-watch pass exists and it cannot validate vc1000011 |
| Apple app/widget/watch | `1.1.0 (8)` | Independently verified IPA, TestFlight delivery, iPhone QA, and iPad runtime evidence | The iPad Share path crashes in `UIPopoverPresentationController`; these bytes cannot validate build 9 |
| Android phone/tablet | `1.1.0 (9)` | Independently verified AAB, active Internal release, and Play-delivered API-25 branded-launcher/live/share/widget evidence | Source predates the share fix and cannot validate current vc10 |
| Wear OS | `1.1.0 (1000009)` | Independently verified AAB active on the Wear Internal track | Source predates the share fix and there is no physical paired-watch pass; it cannot validate vc1000010 |
| Apple app/widget/watch | `1.1.0 (7)` | Independently verified IPA, internal TestFlight Testing status, and bounded iPhone cold/live/refresh/share-sheet evidence | The copied share payload contains `0%%`; build 7 is production-ineligible and cannot validate build 8 |
| Android phone/tablet | `1.1.0 (8)` | Independently verified Play-delivered package plus API-25 functional, accessibility, offline, background, and widget evidence | The launcher icon is the Android template; these bytes cannot validate replacement vc9 |
| Wear OS | `1.1.0 (1000008)` | Independently verified AAB accepted on the active Internal track | The artifact embeds the predecessor revision and has no physical paired-watch pass; it cannot validate vc1000009 |
| Apple app/widget/watch | `1.1.0 (6)` | Independently verified IPA delivered through Transporter and processed as `VALID` / `APP_STORE_ELIGIBLE` | The artifact embeds the predecessor revision and has no TestFlight physical pass; it cannot validate build 7 |
| Android phone/tablet | `1.1.0 (7)` | Upload-signed artifact and a broad physical API 25 matrix covering onboarding, search, live/cached forecast, share, large text, TalkBack, recovery, and review-prompt behavior | Version code and source predate current phone `1.1.0 (9)`; this historical artifact closes neither the current manifest nor the physical gate |
| Wear OS | `1.1.0 (1000008)` at revision `4d9492a` | Signed AAB and emulator build/policy evidence | Embedded revision is not the exact product commit and there is no physical paired-watch pass |
| Apple app/widget/watch | `1.1.0 (5)` | Distribution-signed archive/IPA and matching dSYMs | Build 5 predates current build 7; its iPad launch was not completed and it cannot satisfy current Apple QA |
| Apple public release | `1.0.1 (4)` | Bounded physical iPad app/cache/widget-process evidence and the public App Store build | Older public bytes cannot diagnose the suppressed production crash or validate build 7 |
| Google Play public release | Phone `1.0.2 (6)`; Wear `1.0.2 (1000007)` | Public production availability and historical Play delivery evidence | Public availability does not validate the unpublished `1.1.0` source or its listing/release changes |

## Operating rule

Run the validator whenever release identity, artifact state, device evidence, or
gate status changes:

```sh
python3 scripts/check_release_qa_matrix.py
```

After a real gate changes, update the authoritative JSON first and then update
this document to the exact block expected by the validator. Store console state
and public availability must still be recorded from direct dated evidence; this
matrix cannot infer either one.
