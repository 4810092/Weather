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

After delivery, Play Console showed no reportable 28-day user-perceived crash or ANR rates. A build-specific population rate is unavailable. Physical Android tablet and paired Wear transfer checks remain open.

## Apple distribution devices

The connected iPhone 14 Pro still reported 1.1.0 (16) just before Apple delivered 17. The iPhone 8 Plus widget and the paired Apple Watch require a build 17 check. The simulator results cover the same-hour selection and paired forecast transfer. [Build 17 widget and watch checks](release17-widget-hour-2026-12-05.md)

The delivery covered internal testing. Apple’s last recorded public review state for version 1.1.0 was build 12 pending developer release. Replacing it with build 17 requires a new review. [Public store readback](release16-internal-delivery-2026-12-05.md#public-releases-observed-on-december-5)
