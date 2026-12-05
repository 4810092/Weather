# Nimbo 1.1.0 build 16 internal delivery

The owner authorized release to the two Google Play internal tracks and internal TestFlight on December 5, 2026. All three files came from protected run 47535534862, attempt 1, for product revision `7682ea5c8e1baf70b7ade74260ec041415f1151d`. Each file matched its independently verified SHA-256 immediately before upload. Times below are in Istanbul. [Signing and verification record](signed-candidate-run-47535534862.md)

| Destination | Version | Availability on December 5 |
| --- | --- | --- |
| Google Play Internal, phones and tablets | 1.1.0 (16) | At 18:57 Play Console reported availability to internal testers. All 12,703 phones and 6,951 tablets previously supported remained covered. [Play release](https://play.google.com/console/u/0/developers/5513021445726079938/app/4975846491997599461/tracks/4700083514281298386/releases/9/details) |
| Google Play Internal, Wear OS | 1.1.0 (1000016) | At 18:58 Play Console reported availability to internal testers. Coverage remained at 82 wearable models. [Wear release](https://play.google.com/console/u/0/developers/5513021445726079938/app/4975846491997599461/tracks/4699242452771231163/releases/9/details) |
| Internal TestFlight | 1.1.0 (16) | Transporter delivered the IPA at 18:59. Processing finished, and at 19:01:38 Apple notified the existing tester that the build was available for iOS and watchOS. The notification establishes access for that recipient. |

Google Play accepted release notes in all 12 configured languages for both tracks. It recommended native debug symbols for the phone AAB and a deobfuscation file for the watch AAB if its code is obfuscated. Apple accepted the iOS 26.5 SDK build with warning ITMS-90725 about the iOS 27 SDK requirement for uploads from April 2027. No public review submission or rollout was performed.

## Public releases observed on December 5

At 19:32 Istanbul, Google Play Console showed phone/tablet 13 and Wear OS 1000013, both 1.1.0, available in their production tracks after a full rollout to 178 markets on December 4. Managed publishing was enabled. The publishing overview showed an empty list of approved changes ready for publication. [Play publishing overview](https://play.google.com/console/u/0/developers/5513021445726079938/app/4975846491997599461/publishing)

Apple’s Uzbekistan storefront listed version 1.0.1. Transporter showed 1.1.0 (12) pending developer release and 1.1.0 (16) ready for internal testing. Releasing the currently approved build would publish 12. To submit 16 for this same version, the operator must first remove the existing version from the review and release process, choose build 16 and submit it for a new review. That external change requires separate owner approval. [Uzbekistan storefront lookup](https://itunes.apple.com/lookup?id=6799886897&country=uz) · [Apple’s submission instructions](https://developer.apple.com/help/app-store-connect/manage-submissions-to-app-review/remove-a-submission-from-review/)

## Galaxy S22 Ultra

The existing Play installation updated from 15 to 16 and retained its UID, original install time and selected city, Tashkent. PackageManager reported `com.android.vending` as installer. The installed base APK embedded the exact product revision above. Its SHA-256 was `a5c78218788e002afda7b69a264f3d3cd0a53e4ce15c57db70745594147082ff`. The source phone AAB had SHA-256 `afdee0578535658115cd87482b889a385fbefb7947b7000fa44191f2ed711f86`.

The 3×2 widget from the Play installation showed 0°C, cloudy skies, 14% precipitation, AQI 71 and the update time. All visible fields stayed at least 62 pixels from the card edge. A tap opened Tashkent. Removing the test widget restored the original launcher widgets and all nine icon positions.

A cold launch took 147 ms. The Russian share preview included Tashkent, 0°C, cloudy skies and 14% precipitation. With no active network, a cold launch retained the city and hourly forecast. Refresh displayed the saved-weather notice. Reconnecting and refreshing updated the forecast, and the phone’s original network settings and foreground task were restored. At 200% system font size the city, temperature and hourly forecast remained visible. With Samsung TalkBack enabled, keyboard focus advanced from the 19:00 forecast to 20:00. Samsung TTS reported 13 successful speech events during keyboard navigation. The original font scale and accessibility settings were restored. Device evidence and the widget-only image are in `build/release16-qa/samsung-play/`.

At 19:29:30 the scheduled weather worker completed successfully on the Play installation. Android delivered its data-change broadcast to Nimbo’s widget provider. The same widget stayed bound throughout the observation and displayed the 19:05 forecast before and after the callback. This is the expected result for a forecast less than one hour old. The app was never opened during this check. All original home-screen icons, widget IDs and the foreground task were restored afterward.

The device crash buffer and the Android crash and ANR event tags contained no matching Nimbo entries in the 30 minutes after the Play update (18:59:51–19:29:53). In Play Console, the app-wide Android Vitals overview displayed “Данные недоступны” for user-perceived crashes and ANRs over the previous 28 days. A version-specific rate is unavailable.

## Apple devices

The iPhone 8 Plus running iOS 16.7.16 updated from TestFlight 15 to 1.1.0 (16). The installed app reported the expected revision `7682ea5c8e1baf70b7ade74260ec041415f1151d`. The Apple IPA has SHA-256 `ab98776dd29896bcf4aca37d101d74267d000f57f638a4a01584a8e9112d8f0b`.

Both home-screen widgets showed Konyaaltı, 11°C, a partly cloudy symbol, a high of 17°, a low of 9° and an update time of 19:32. The medium card also showed 0% precipitation and AQI 47. In build 15 the rounded corners clipped the city name and timestamp. At 20:15 Istanbul, the first and last letters and the full time were visible on both build 16 cards. Foreground margins in native screenshot pixels, estimated to within 2 px, were as follows.

| Widget | Width × height | Left | Top | Right | Bottom |
| --- | --- | ---: | ---: | ---: | ---: |
| Small | 471 × 471 | 45 | 45 | 66 | 39 |
| Medium | 1044 × 471 | 54 | 48 | 54 | 43 |

At 20:32 both widgets updated automatically while Nimbo remained in the background. The update time advanced from 19:32 to 20:32, the temperature fell from 11°C to 10°C, and medium-widget AQI rose from 47 to 48. After returning to the app, its current forecast showed 11°C and AQI 47 with the same 20:32 source time. Its hourly forecast showed 11°C at 20:00 and 10°C at 21:00. A cold launch retained the same city, readings and source time. Accessibility exposed both hourly temperatures, feels-like values and zero precipitation. The app scheduled an ordinary background refresh at 20:35 and again at 20:36. The 20:36:49 device inspection found no Nimbo-named crash report. The successful widget refresh and background scheduling do not prove execution of the main app’s background callback.

The autonomous widget selected the nearest hourly timestamp, counting 21:00 as current after 20:30. The app used the most recent hour already started. This mismatch also changed which hourly AQI the widget displayed. The fix and its failing-then-passing regression test are recorded for [build 17](release17-widget-hour-2026-12-05.md).

The last available crash inspection at 20:36:49 found zero Nimbo reports. The phone scheduled a main-app background refresh at 20:36:38, eligible from 21:36:38. The USB connection ended at 21:19:55. The phone stayed unavailable over USB and paired Wi-Fi through 21:50, leaving the callback and post-callback crash check unverified. The passive observation result is in `build/release16-qa/iphone8-plus/passive-bg-result.json`. Cropped images and native-pixel measurements are in `build/release16-qa/iphone8-plus/`. The physical iPad check remains open.

The physical iPhone 14 Pro reported TestFlight 1.1.0 (16) and the same embedded product revision. The owner also installed Nimbo on Apple Watch Series 5. Xcode could launch Nimbo on the iPhone. Direct inspection of the physical watch from the Mac timed out.

On a separate iOS 27.2 and watchOS 27.2 simulator pair, both build 16 binaries reported the signed product’s revision. WatchConnectivity delivered a new Samarkand forecast with fog, 1°C, precipitation 0%, and AQI 18 at 20:18. The prior watch forecast had cloudy skies and AQI 21. All nine weather fields including the source timestamp matched between the phone and watch, and the watch UI rendered the new values. Evidence is in `build/release16-qa/paired-simulator/`.

## Wear OS

The Wear AAB has SHA-256 `af95dafc271a6133f19e55557199383e1cde5d87a2fd7f71a25ff91d207de2b3`. The watch emulator exercised the unpaired state and a controlled forecast derived from that AAB. A physical watch install and paired data transfer remain open. [Emulator and widget checks](release16-widget-source-2026-12-05.md)
