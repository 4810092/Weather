# Nimbo 1.1.0 build 17 internal delivery

On December 5, 2026, the owner authorized the phone, watch and Apple uploads to the existing internal test tracks. Each file matched its independently verified SHA-256 before upload. Protected signing run 47553158137, attempt 1, produced all three files from product revision `9122cee872c25befacbb1d48262e492f27db5077`. Times are in Istanbul. [Signing record](signed-candidate-run-47553158137.md)

| Destination | Build | SHA-256 | Provider result |
| --- | --- | --- | --- |
| Google Play Internal, phones and tablets | 17 | `921d400cf5a76577d1c8118ca3a7f9c7e540c234c9f498a53ca2c2d4f67f91ce` | Available to internal testers at 23:10. The release supports 12,703 phones and 6,951 tablets. [Play release](https://play.google.com/console/u/0/developers/5513021445726079938/app/4975846491997599461/tracks/4700083514281298386/releases/10/details) |
| Google Play Internal, Wear OS | 1000017 | `de6e85018cf1654ad389115e58fbce620f61fd39ea4e9d7890b259c8e8bf9cf8` | Available to internal testers at 23:12, covering 82 wearables. [Wear release](https://play.google.com/console/u/0/developers/5513021445726079938/app/4975846491997599461/tracks/4699242452771231163/releases/10/details) |
| Internal TestFlight | 17 | `7e72b05ff2a84a6e82794eb45cce488f27b733e55606a8126096371444c61cc4` | Transporter delivered Nimbo Weather 1.1.0 (17) at 23:14. At 23:25:06 Apple confirmed the existing tester could install this build on iOS and watchOS. [TestFlight builds](https://appstoreconnect.apple.com/apps/6799886897/testflight/ios) |

Google Play accepted release notes in the 12 configured locales on each track. The existing notes still apply to the phone and Wear builds, which contain the same compiled code and resources as build 16. Play recommended native debug symbols for the phone and a mapping file for the watch if its code is obfuscated. Apple accepted the build with warning ITMS-90725 about the iOS 27 SDK requirement from April 2027. It was built with iOS 26.5 SDK. [Package comparison and Apple regression tests](release17-widget-hour-2026-12-05.md)

## Galaxy S22 Ultra

Google Play updated 16 to 17 at 23:12:24. The installed app reported the expected product revision. The UID, original install time, selected city and current hourly forecast survived the upgrade. The 3×2 One UI widget displayed Tashkent, −1°C, 4% precipitation and AQI 81 with at least 62 native pixels of clearance. Tapping the card opened the same city's forecast. A subsequent cold launch took 140 ms and retained the same forecast. The Android share preview showed Tashkent, −1°C, clouds and 4% precipitation. The preview was closed without choosing a recipient. The original launcher icons and widgets were restored. The hourly accessibility text used the Russian form “4 процентов” for the correct value of 4%. Evidence is in `build/release17-qa/samsung-play/`.

At 23:36:52, WorkManager recorded success for an ordinary scheduled weather refresh. On a later foreground refresh the forecast timestamp advanced to 01:38 in Tashkent and survived a cold launch. The two observations do not establish which refresh supplied those values. During the 30 minutes following the Play update (23:12:24–23:42:25), 39 successful device-log reads returned no Nimbo crash or ANR entries.

After delivery, Play Console showed no reportable 28-day user-perceived crash or ANR rates. A build-specific population rate is unavailable. The API 36 tablet emulator rendered the two-column forecast and home widget and opened the app from the widget. The owner permits source-matched simulator results for runtime checks. The Wear OS emulator rendered the unpaired prompt and a controlled forecast from an APK generated from the verified watch AAB. Fresh Data Layer transfer still requires a paired phone and watch. [Runtime QA policy](emulator-runtime-qa-2026-09-03.md) · [Android runtime checks](release17-widget-hour-2026-12-05.md#android-emulator-verification)

## Apple distribution devices

The connected iPhone 14 Pro still reported 1.1.0 (16) just before Apple delivered 17. The iPhone 8 Plus widget and the paired Apple Watch require a build 17 check. The simulator results below cover the same-hour selection, iPad sharing and paired forecast transfer. The distribution build still needs a natural main-app background callback and a subsequent crash inspection.

The delivery covered internal testing. Apple’s last recorded public review state for version 1.1.0 was build 12 pending developer release. Replacing it with build 17 requires a new review. [Public store readback](release16-internal-delivery-2026-12-05.md#public-releases-observed-on-december-5)

## Source-matched Apple simulator checks

On an iOS 18.5 iPhone simulator already running the build 17 app and widget, WidgetKit fetched a new Samarkand forecast on boot at 23:48:37. An app-process check found no active Nimbo host. The home widget showed 1°C, 0% precipitation and AQI 16. The following hour had 0°C and AQI 20. Tapping the widget opened the app, which consumed the pending download and agreed on all nine fields, including the fetch time. Replaying the same inputs through the production Swift store selected 1°C and AQI 16 in the last second of the hour, then 0°C and AQI 20 exactly on the next hour. The two hourly rows imported into the app database confirmed both values. Evidence is in `build/release17-qa/ios-widget-live/result.json`.

During the actual change of hour at midnight in Istanbul on December 6, the running app moved from 1°C and AQI 16 to 0°C and AQI 20. Three seconds into the hour the title already showed 0°C while the accessibility tree still marked the preceding hour as current and showed air quality unavailable. Within 47 seconds the app and its shared widget snapshot both showed 0°C and AQI 20 for the new hour without user input. Refreshing at 00:01 then produced a new fetch timestamp, and the visible home widget showed the same values. See `build/release17-qa/ios-widget-live/wall-clock.json`.

The iPad mini simulator upgraded in place to the same build 17 revision. The native share popover preview showed Tashkent, −1°C, clouds and 4% precipitation, and UIKit confirmed that the sheet appeared. Tapping the home widget reopened Tashkent. A fresh forecast at 23:54 showed −1°C, 4% precipitation and AQI 81 in the widget. The simulator reported that main-app background scheduling was unavailable. Evidence is in `build/release17-qa/ipad/result.json`. A separate paired iPhone and Apple Watch simulator transferred a changed city and all nine forecast fields. [Build 17 paired-watch result](release17-widget-hour-2026-12-05.md)

## Wear OS pairing

The project phone image has Play services and lacks the phone companion. A stock API 37 phone emulator opened the official Pixel Watch listing in Google Play, which requested sign-in. The watch image has Play services. The phone and watch were never paired in this check. A signed-in QA phone with the official companion or a previously paired QA device can complete the transfer test. Local package checks are in `build/release17-qa/wear-pair/result.json`. [Android pairing instructions](https://developer.android.com/training/wearables/get-started/connect-phone)
