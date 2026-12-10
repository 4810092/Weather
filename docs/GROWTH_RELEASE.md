# Nimbo Uzbekistan growth implementation

Candidate 19 uses source `1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0` for phone `1.1.0 (19)`, Wear OS `1.1.0 (1000019)`, and Apple `1.1.0 (19)`. The widget now coordinates shared forecast updates across the host app and extension. Protected signing and independent byte verification passed for all three artifacts. Build 19 is available in Google Play Internal and internal TestFlight. Apple and Google received the production review submissions on December 6. App Store Connect marked iOS 1.1.0 (19) Ready for Distribution on December 8 after manual release to 175 territories, including Uzbekistan. The Uzbekistan App Store lists version 1.1.0 for iPhone, iPad and Apple Watch. Automatic updates use the existing seven-day phased release. The Android phone, tablet and paired Wear OS runtime checks passed. For 1.1.0 the owner approved publishing both Google Play releases as soon as Google approves them. Check crash and ANR rates in Uzbekistan after rollout. [Signing evidence](../growth/quality/signed-candidate-run-47679595698.md) [Build 19 source](../growth/quality/release19-widget-suspension-2026-12-06.md) [Build 18 signing](../growth/quality/signed-candidate-run-47612374405.md)

The earlier signing, validation and delivery narrative below is historical; it does not establish authority for the new local source.

Release status date: September 28, 2026
Target checkpoint: February 28, 2027
Current decision: **HOLD ACQUISITION**

<!-- release-authority-current:start -->
<!-- source_revision:1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0 -->
<!-- artifact:android_phone;source_sync=verified-current;byte_verified=true;physical_qa_evidence=growth/quality/release19-widget-suspension-2026-12-06.md -->
<!-- artifact:wear_os;source_sync=verified-current;byte_verified=true;physical_qa_evidence=growth/quality/release19-widget-suspension-2026-12-06.md -->
<!-- artifact:apple;source_sync=verified-current;byte_verified=true;physical_qa_evidence=growth/quality/release19-widget-suspension-2026-12-06.md -->
<!-- physical_gate:android_physical_smoke=pass;reason_sha256=4083288dcf868f0d8bdae4d607626877e9d3bcd5e46ebbdaad635029b0f02149 -->
<!-- physical_gate:ios_physical_smoke=pass;reason_sha256=6240e7b2e2e25556a6c6a080b1ceb90420f230f7558d98e92abd2fad11fa5f84 -->
<!-- release-authority-current:end -->

The historical September 28 checkpoint bound source
`0faf1105cc5da072e4e9ee043c46e2e9de4f4ada` to phone 12, Wear 1000012, and
Apple build 12. All signed hashes are verified-current after protected signing,
materialization, and independent trusted run `36363527493`. Runtime-evidence
fields remain null; local CI passed for this source.
Build 11 and earlier signing, delivery, review, and runtime observations are
historical. Build 9 remains runtime-failed and must not be released. Current
release readiness is recorded in the [QA matrix](QA_MATRIX.md); the dated growth
and store observations below do not imply current-candidate readiness.

This document separates implementation readiness from device QA, store review,
and public-release readiness. The repository now contains the product changes,
store package, measurement system, public-site source, provider question, and
outreach drafts required by the six-month Uzbekistan growth programme. None of
those files proves a Top-10 result, closes the remaining quality gates, or
authorizes an external action.

## Live store checkpoint

The following values were rechecked read-only in App Store Connect and Play
Console on the dates stated in each row. They are console observations, not
attached raw exports, and their overview populations are not claimed to be
UZ-only.

| Surface | Verified state |
| --- | --- |
| App Store | iOS/iPadOS 1.0.1 build 4 is `Ready for Distribution`; Apple Watch is included. The August 31 overview shows 300 impressions, 23 product-page views, 8 first downloads, 1 redownload, 3 updates, and 4.86% reported conversion; the available counts/window do not reproduce that console-reported rate. |
| iOS quality | A September 3 read-only Analytics refresh reports three consented crashes for public 1.0.1 in both the displayed 30-day and 90-day windows. The seven-day August 26–September 1 window contains two, on August 29 and August 30. No diagnostic, stack, incident/signature ID, crashed-process identity, binary UUID, or source-defined crash-free-session percentage is exposed, so the crash gate remains blocked. |
| Apple internal delivery | Historical `1.1.0 (8)` failed on iPad Share. Exact TestFlight build 9 is runtime-failed by two UUID-matched main-process crashes during OS-scheduled background refresh. Its App Store release was cancelled, its former submission ended as `Developer Rejected`, and no public release occurred. At 15:47 Asia/Tashkent on September 4, build 9 was detached from the editable version and exact build 10 was selected and saved instead. At 16:03 the owner explicitly directed review submission; App Store Connect confirmed submission `a16af9ec-1946-46be-9af4-7797a15b174d` contains exactly iOS `1.1.0 (10)` and is `Waiting for Review`. Manual release remains selected, so approval cannot publish automatically. Protected run `33852229166`, materialization run `33855931653`, and final trusted run `33859392482` establish exact corrected build-10 signed-byte identity. Build 10 is processed, attached to the two-person internal group, and installed on the connected iPhone and iPad; bounded physical smoke and the iPad widget render are clean, while a natural OS-scheduled refresh remains pending and the runtime gates stay blocked. |
| Google Play phone/tablet | Nimbo 1.0.2 (6) is active in Production in 177 countries. The version view reports 4 installations. |
| Google Play Wear OS | Nimbo Wear 1.0.2 (1000007) is active in Production in 177 countries, since August 27 at 19:43 Asia/Tashkent. |
| Google Play Internal | Exact phone `1.1.0 (11)` and Wear `1.1.0 (1000011)` are available only to Internal testers on their separate tracks as of September 3. Their exact AABs remain protected-signed and trusted-byte-verified, device support did not regress, and production remains `1.0.2`; conclusive post-delivery UZ Vitals are still unavailable. |
| Play overview | The August 29 rolling 28-day refresh showed 778 device impressions, 21 installs, 14 first opens, and 11 monthly active devices; D7 and numeric crash/ANR rates remained unavailable. The global rating is 1.000 from one star-only rating and there are zero text reviews. UZ custom listing `4834799756935529888` remains an unpublished draft, without review submission or production change. |
| Store policy | App Store Connect has no open review/compliance action and Google Play Policy status explicitly reports `No issues found`. Play separately warns that production phone 1.0.2 (6) contains deprecated Fragment 1.1.0. |

The versioned baseline, denominator caveats, public-rank snapshot, and gate
state live under [`growth/`](../growth/README.md). The canonical September 3
category-only hosted check places Nimbo below the first 100 entries in the
official Apple UZ Weather chart and outside the first 30 Google Weather
category results on all three fixed profiles. The auxiliary Apple `Toshkent
ob-havo` search remained diagnostically incomplete, but every required goal
surface was decisive. The verified streak therefore remains `0/7`. This
snapshot is immutable in `growth-observations`. A bounded absence means only
“below the captured slice”; it is never converted to a synthetic rank.

## Implemented, not published

- Uzbek-first first-run city selection with seven major Uzbekistan cities,
  optional current location, and ordinary city search without a permission
  requirement.
- One contextual saved-place/widget tip after the first successful forecast;
  no forced tutorial.
- Local review state requiring at least three successful foreground forecasts
  across two local days. Platform bookkeeping is fail-closed: Android records a
  version only after both Play request and launch tasks complete successfully,
  using a durable success write. iOS prefers `requestReview(in:)` with a
  foreground-active `UIWindowScene`; the app's legacy AppDelegate lifecycle can
  fall back to `requestReview()` only while the application is active and has a
  key window. Request failure or a missing active presentation surface remains
  retryable. Apple and Google still decide whether any review dialog is
  displayed; invocation is not claimed as display.
- Localized share CTA with a canonical platform store link and no coordinates,
  identifiers, or analytics parameters.
- A user-initiated Help and feedback path opens the canonical Nimbo support
  page, and a separate neutral Rate Nimbo action opens the platform store
  listing/review surface. Both are localized across all 13 app languages and
  contain no tracking parameters, incentives, sentiment gating, or change to
  the contextual automatic review policy.
- Android background retry for transient failures, with permanent and no-work
  outcomes kept distinct. A durable retry-pending state preserves WorkManager
  backoff without making another provider call before the one-hour cooldown.
- Automatic provider refreshes are cache-gated to one hour per location across
  foreground activation, foreground checks, Android/iOS background work, and
  failed attempts. Cooldown/retry state survives cold starts; cross-path
  requests coalesce per process; manual refresh and a first uncached location
  remain immediate.
- Current coordinated source identities are phone/tablet `1.1.0 (12)`, Wear
  `1.1.0 (1000012)`, and Apple app/widget/watch `1.1.0 (12)` from source
  `0faf1105cc5da072e4e9ee043c46e2e9de4f4ada`. They retain the iPad Share,
  actor-isolation, and autonomous WidgetKit refresh fixes. The manifest is
  draft-blocked: signed-byte identity passed, while current runtime evidence
  remains pending. Store delivery, review, rollout, and public availability are separate.
- Historical coordinated checkpoint identities were Android phone/tablet
  `1.1.0 (8)`, Wear OS `1.1.0 (1000008)`, and Apple app/widget/watch
  `1.1.0 (6)`. Every number is newer than the corresponding live store build.
  Historical product/build source `2cdd438` inherited fail-closed
  `NimboSourceRevision` plumbing, distinct Apple profiles, the pinned dependency
  graph, deterministic Compose UI tests, API 24 desugaring, and standard hosted
  API 24/API 36 phone/tablet jobs. It adds tolerant optional Open-Meteo decoding
  while keeping required weather/time inputs fail-closed. Exact-source ordinary
  hosted CI
  [run #117](https://github.com/4810092/Weather/actions/runs/33300967788)
  passed all five jobs. Protected signing
  [run `33381050098`](https://github.com/4810092/Weather/actions/runs/33381050098)
  then passed with all 8/8 signing inputs and produced retained,
  independently byte-verified phone, Wear, and Apple candidates. The exact
  hashes and schema-v3 receipt are recorded in the
  [signed-candidate evidence](../growth/quality/signed-candidate-run-33381050098.md).
  Hosted materialization run
  [`33392732428`](https://github.com/4810092/Weather/actions/runs/33392732428)
  then stored the exact package and receipt as hash-bound assets in unpublished
  draft release `379745439` and rechecked their API sizes and digests. A fresh
  local macOS full-verifier run then downloaded those exact assets, safely
  extracted the closed tree, checked pinned Bundletool 1.18.3, and returned
  `byte_verified=true` for the exact phone, Wear, and Apple outputs. The
  manifest at that checkpoint promoted the set atomically to `3/3 verified-current` while its
  top-level status remains `draft-blocked`. Because the draft is mutable, every
  successful matching-`master` CI run had to pass the protected no-checkout
  staging job and separate read-only hosted macOS verifier before Pages or
  later artifact use. Exact
  source `2cdd438` now also has a bounded exact-AAB-derived physical phone pass.
  Pinned Bundletool produced an upload-key-signed universal APK directly from
  phone AAB `d4a90676…`; its installed bytes matched SHA-256 `e970352d…` and
  passed clean API 25 onboarding, Tashkent live forecast, share chooser,
  proven-offline cache/fallback, online recovery, and PID-scoped health checks.
  The exact phone and Wear AABs are now accepted on their separate Play
  Internal tracks. Google Play delivered phone vc8 to the dedicated API 25
  target and the bounded cold/live/share/process-health, large-text, and
  system-UI-proven offline/cache/recovery paths succeed. Active system-TalkBack
  focus/TTS traversal also reaches the forecast and all three primary controls;
  the original incompatible TalkBack update was restored byte-for-byte. The
  natural hourly background-network run and physical phone widget render/update/
  open path now pass. The Wear License testers group is attached and that track
  is active, but physical tablet and paired Wear results remain absent. The
  API-25 launcher still exposes the Android template legacy icon, so vc8 cannot
  be promoted. Exact Apple build 6 also completed App Store Connect
  processing as `VALID` and `APP_STORE_ELIGIBLE`, but TestFlight beta-group and
  runtime coverage remain unverified. The iOS crash diagnosis remains blocked.
  See the
  [exact phone physical record](../growth/quality/android-phone-vc8-physical-smoke-2026-08-31.md),
  the earlier [debug regression record](../growth/quality/android-current-product-physical-smoke-2026-08-30-2cdd438.md),
  and [historical source-sync record](../growth/quality/release-artifact-source-sync-2026-08-31-2cdd438.md).
  Predecessor source `9c2dce4` has a bounded
  physical API 25 debug pass for
  Russian onboarding, Tashkent without location, live forecast, the truthful
  late-day Best Time boundary, first-tip persistence, cached offline fallback,
  recovery, and product-scoped process health. It also has a fresh no-snapshot
  API 24 emulator pass for live, cold-start, cached-offline, and recovery
  behavior, plus a byte-identical API 36 tablet emulator pass for Uzbek layout,
  live forecast, Best Time, durable-tip persistence, home-screen widget
  render/tap, large text, rotation, and process health. The physical APK uses
  the debug certificate, and the tablet/widget pass is emulator-only. A then-current
  upload-key-signed phone AAB is retained and `verified-current`, but there is
  still no upload-derived, release-certificate physical matrix. Exact source
  `2cdd438` now has bounded simulator evidence on
  all three remaining watch/phone surfaces: the unsigned iPhone Release
  Simulator passed live-provider EN/RU/UZ capture and `40/40` cold launches;
  unsigned watchOS build 6 rendered an explicitly stale retained preview-like
  `UserDefaults` fixture in EN/RU/UZ and passed `30/30`; and the Wear OS API 37
  debug emulator rendered a stale cached Mountain View Data Layer item in
  EN/RU/UZ and passed the additional `10/10` restored-English loop. Neither
  watch result is a fresh paired transfer. The
  [historical simulator/emulator record](../growth/quality/apple-wear-current-product-simulator-smoke-2026-08-30-2cdd438.md)
  is unsigned/debug and non-physical; none of it is an uploadable artifact or a
  gate closure.
- The 1.1.0 Android candidates pin `androidx.fragment:fragment:1.9.0`
  across phone, shared Android, and Wear OS. Release dependency manifests no
  longer contain Fragment 1.1.0 as the selected version.
- A historical retained upload-signed Wear `1.1.0 (1000008)` artifact embeds revision
  `4d9492a`, so it is historical rather than source-current. The predecessor
  Wear output embeds revision `9c2dce4` but is unsigned. The signed phone
  `1.1.0 (7)` universal APK is likewise a preserved
  historical candidate; it passed physical API 25 clean install, live and
  cold-start forecasts, denied-location/manual-search flow, share sheet, 150%
  text, TalkBack, cached-network fallback/recovery, and contextual review-prompt
  dismissal/no immediate repeat. Those results do not transfer to current
  phone vc10; [source-sync evidence](../growth/quality/release-artifact-source-sync-2026-08-30-2cdd438.md)
  records the boundary.
- Historical Apple `1.1.0 (5)` is archived and exported as a distribution-signed IPA with
  matching app/widget/watch dSYMs. The [Apple artifact evidence](../growth/quality/apple-release-artifacts-2026-08-28.md)
  remains scoped to build 5. Historical Apple build 6 has a retained,
  formerly verified distribution archive and IPA. That exact IPA completed
  Transporter delivery and App Store Connect processing as build 6, `VALID` and
  `APP_STORE_ELIGIBLE`, but no TestFlight beta distribution or physical runtime
  result exists. The exact `2cdd438` unsigned Simulator evidence is historical
  regression proof only. The checked-in
  [localized screenshot provenance](../growth/quality/apple-localized-current-product-capture-2026-08-30.md)
  remains predecessor `9c2dce4` creative evidence; it does not prove TestFlight
  distribution or runtime installation.
- Phone/tablet support lowered from API 26 to the planned API 24 floor; Wear OS
  remains API 30. Predecessor product source `9c2dce4` passes a clean, no-snapshot API
  24 debug run covering no-permission quick-city, live weather, first-forecast
  tip acknowledgement, online cold start, cached-offline refresh, recovery, and
  process health; built and pulled-installed bytes match. The
  [predecessor API 24 evidence](../growth/quality/android-api24-current-product-smoke-2026-08-29.md)
  remains explicitly unsigned and emulator-only. The byte-identical predecessor
  debug APK also passes the bounded API 36 tablet/widget emulator scope in
  [predecessor tablet/widget evidence](../growth/quality/android-current-product-tablet-widget-smoke-2026-08-29.md).
  This closes the stale-product tablet-layout/widget emulator gap only; it is
  not a physical-tablet or upload-signed result. Earlier candidates
  passed API 36 Arabic RTL quick-city/live and English denied-location/search/
  cold-start. The exact
  historical signed phone vc7 passes the expanded physical API 25 matrix listed above;
  the exact post-throttle source `2004e4f` debug APK separately passes API 25 live,
  provider-blocked fresh-cache cold start, manual bypass, recovery, and cleanup.
  Exact `df5f824` debug bytes additionally pass fresh API 25 no-location
  onboarding, live weather, and support/Play destination smoke plus a
  same-certificate preserved-data update on physical API 36; pulled bytes match
  on both. Physical tablet and paired Wear OS coverage remains required, and
  the API-25 legacy launcher icon requires a replacement phone version code
  before production.
- Metadata schema v2, an Uzbek Google custom listing persisted as unpublished
  Console draft `4834799756935529888`, separate Russian copy, an
  Uzbek-oriented Apple Custom Product Page draft, 36 deterministic EN/RU/UZ
  creatives, and localized EN/RU/UZ Play feature graphics. Real EN/RU/UZ
  Android captures prove Best Time, 10-day/AQI, and offline claims. The twelve
  checked-in EN/RU/UZ iPhone phone sources from predecessor `9c2dce4`
  build-6 simulator app cover overview, recent comparison, selected timeline,
  and details states per locale. They prove localized live product pixels for
  the phone creative pack, not signing, physical QA, TestFlight, or store state.
  The attempted Apple offline transition was not captured and is not claimed.
  A separate private exact `2cdd438` set proves the same bounded iPhone states
  against the live provider, but does not silently replace checked-in assets.
  The checked-in watch story still uses locale-matched historical
  simulator/emulator captures. Separate historical watchOS evidence renders
  a stale retained preview-like fixture, while historical Wear evidence
  renders a stale cached Mountain View Data Layer item; neither is a fresh
  paired transfer or physical-watch QA. The draft was not submitted for review
  or published.
  The uncaptured home-screen widget story remains excluded.
- Uzbek/Russian/English landing, press kit, privacy, support, store links, and a
  source-backed growth dashboard. GitHub Pages is deployed and configured for
  `nimbo.uz`. Source changes no longer deploy automatically under the
  local-first CI policy. The former publication chain is dormant; restoring a
  manual hosted deployment path requires separate authorization.
  Public Cloudflare delegation, DNS, Let's Encrypt TLS, redirects, canonicals,
  and the localized production routes have passed the dated launch gate.
- Daily public rank capture, weekly console import, KPI/guardrail evaluation,
  crash/provider gates, a provider clarification draft, and outreach materials.
  Scripts do not log in, publish, send, purchase, or alter provider endpoints.
- An active Codex heartbeat runs daily at 01:10 Asia/Tashkent while provider,
  crash, signing, and release-access blockers remain unresolved. It validates
  the hosted `category-only-v2` snapshot, receipt, evaluation, and public UZ
  versions without becoming a second canonical writer. The hosted GitHub
  workflow remains the only canonical writer, and the local writer stays
  paused so there is no duplicate scheduler.

These changes are the versioned `1.1.0` source candidate. Direct evidence now
records current Apple build-9 delivery/processing, the historical Play Internal
assignments, and the separate exact-vc11 upload-signed phone smoke. Repository
versioning and historical or locally built artifacts still do not imply tester
access, installation, review, approval, production rollout, or public
availability; each external state must be recorded separately.

## Gates before public acquisition or production rollout

1. Obtain the iOS 1.0.1 crash report from Xcode Organizer/App Store Connect,
   symbolicate it against the retained build-4 archive and dSYM, reproduce where
   possible, fix it, and demonstrate the crash-free-session guardrail. Absence of
   a downloadable report is not a pass.
2. Preserve the 2026-08-29 OpenMeteo GmbH written clearance for the exact free,
   non-monetized and unpaid-organic scope. Reopen the provider decision before
   any monetization, paid promotion, attribution removal, or material usage
   change. A paid/customer credential must never be embedded in a mobile client.
3. Protected-sign and independently byte-verify the atomic source
   `fc4b6de9` set before any artifact is called current. Exercise the delivered
   corrected Apple build 10 through the OS-scheduled background/widget path on
   iPhone and iPad. Preserve existing Play Internal state; decide separately
   whether new Android codes/builds are needed before another Play delivery.
   Historical build-9 and earlier results remain regression evidence only.
4. Recheck metadata, privacy/data-safety answers, artwork, accessibility
   declarations, policy status, signing, install/upgrade paths, and the public
   build after propagation.

Current vc11, vc1000011, and build 10 are protected-signed,
candidate-byte-verified, and durably materialized by runs `33852229166` and
`33855931653`; final trusted run `33859392482` independently verified all three
signed artifacts on the upload authority. Historical
vc11/vc1000011 are available only to Play Internal. Historical build 9 is
runtime-failed; its release was cancelled into `Developer Rejected`, and it was
detached from the editable version at 15:47 Asia/Tashkent on September 4. Exact
build 10 was submitted for App Review at 16:03 as the only item in submission
`a16af9ec-1946-46be-9af4-7797a15b174d`; it is `Waiting for Review` with manual
release preserved. The owner directed review submission as a separate stage;
the natural background gate and public release remain blocked. Build 9 must not
be reattached or released, and no public release occurred.
The [historical build-7 delivery record](../growth/quality/internal-store-delivery-2026-09-01-ba824be.md)
and its physical evidence document what happened, but cannot close successor
trusted verification, delivery, or runtime gates. Play Internal and TestFlight remain bounded
QA channels for exact source-current candidates.
Production rollout and public acquisition remain fail-closed until the crash,
provider, physical-device, and console guardrails pass.

## Operating cadence

- Daily: capture Apple UZ Weather plus Apple and three logged-out Google UZ
  category/search profiles, then recompute the consecutive Top-10 streak.
- Weekly: import seven complete UZ console days with country/source/device/version
  definitions and review the generated decision record.
- Every 4–6 weeks: ship only a verified product improvement or fix; never create
  a version solely to influence rank.
- After 500 weekly store visitors: change one creative element at a time and
  accept only a platform-confirmed winner.
- On November 26, 2026: apply the fail-closed 90-day rule in
  [`growth/kpi-framework.json`](../growth/kpi-framework.json). Continue bounded
  organic iteration; paid acquisition is outside the approved program.

The success condition remains seven consecutive complete days with Top-10 in
Apple's UZ Weather chart and in Google Play's UZ Weather category across all
three fixed language profiles. Generic Google queries remain ASO diagnostics
and do not advance or break the category streak. Algorithms cannot guarantee
the outcome.
