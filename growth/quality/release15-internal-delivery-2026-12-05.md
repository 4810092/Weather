# Nimbo 1.1.0 internal delivery and device checks

The user approved Google Play Internal and internal TestFlight on December 5, 2026. The files came from protected signing run 47505549763, attempt 1, at product revision `64b621eaa6c37d6eeebd123b833b3e50abf44381`. Independent verification covered the signed files, embedded revisions, Android mapping and Apple archive, profiles and dSYMs. [Signing receipt](signed-candidate-run-47505549763.md)

| Destination | Version | Store evidence |
|---|---|---|
| Google Play Internal, phones and tablets | 1.1.0 (15) | Available to internal testers, December 5 at 13:20 Istanbul time. Existing device coverage retained. Play recommended native debug symbols. |
| Google Play Internal, Wear OS | 1.1.0 (1000015) | Available to internal testers at 13:24 Istanbul time. All 82 supported wearables retained. Play recommended a deobfuscation file. The Wear release build has minification disabled. |
| Internal TestFlight | 1.1.0 (15) | IPA verified. The local Transporter session requested the owner's Apple Account sign-in. Delivery, processing and assignment to the internal group remain pending. |

Both Google Play releases include notes in the listing’s 12 languages. The Wear release describes precipitation probability on the watch. The public rollout is a separate operation. [Google Play Console](https://play.google.com/console/u/0/developers/5513021445726079938/app/4975846491997599461/tracks/internal-testing)

## Android

Google Play updated the installed app on a physical Galaxy S22 Ultra from 12 to 15. Android retained its original install time, UID and the Tashkent forecast selected on 12. The installer was `com.android.vending` before and after the update. A refresh returned snow and a 90% probability of precipitation. In the migrated cache, a missing hourly probability produced a dash followed by “percent” in the accessibility description. The Play build cold-started in 261 ms and opened the correct Russian Sharesheet. Its One UI widget showed snow, 90% precipitation and AQI 57 and opened Tashkent. Controls had accessibility labels and the forecast remained usable at 200% text. The original font setting and launcher layout were restored. No Nimbo crash or ANR was recorded in 219 seconds. Network isolation, spoken TalkBack and the long background window on this phone remain unverified. Local evidence is in `build/release15-qa/samsung-play-upgrade/`.

API 36 phone and tablet emulators ran test-signed APKs derived from the verified phone AAB. The Android Sharesheet displayed Tashkent, 32°F, snow and 90% precipitation. The tablet launcher widget displayed the same probability with AQI 57 and opened Tashkent. On the Wear emulator, the unpaired screen prompted the user to open Nimbo on their phone. A separate controlled snow input displayed 0°C, 94% precipitation and AQI 55. No matched application crash or ANR appeared in those observation windows. Local captures and artifact identities are in `build/release15-qa/distribution-emulator/`.

The authenticated Play crash/ANR table returned no data for November 7 through December 5. Its latest refresh was 11:00 local time, before the internal releases. It supplies no post-delivery Uzbekistan crash or ANR rate.

The emulator phone had Play Services but lacked an installable watch companion and a functional Play Store. The preinstalled vending package was LicenseChecker. A phone APK and a Wear APK signed with the same temporary certificate each launched from their verified AAB. The phone displayed live Tashkent weather. The watch displayed its unpaired prompt. A real Android Data Layer transfer remains open. Local evidence is in `build/release15-qa/wear-pair/`.

## Apple

On an iPadOS 18.5 simulator, WidgetKit invoked the extension naturally at 10:15 UTC. The background URL session daemon rejected its client identity. The cached Tashkent forecast and its original timestamp were preserved. After rebuilding with Xcode-generated simulated app and widget entitlements, the real iPhone 18.5 home-screen widget refreshed without opening Nimbo at 10:34:37 UTC. Samarkand precipitation changed from 4% to 1%, with 1°C and AQI 22. WidgetKit logged a successful timeline, and the app consumed the pending download on its next launch without changing the snapshot timestamp. The iPad home-screen widget retried naturally at 11:16:36 UTC and downloaded Tashkent snow at 32°F, 79% and AQI 58. Upon host launch, the shared configuration switched to °C. The app discarded the pending Fahrenheit payload and displayed its older Celsius forecast. Same-configuration handoff was verified on iPhone. On iPad, only the background fetch, successful timeline and configuration change were verified. Follow-up observations are in `build/release15-qa/natural-widget/`. Physical TestFlight and crash-window checks remain open.

On a newly connected iPhone and Apple Watch simulator pair running 27.2, both installed companion binaries embedded build 15 and the exact product revision. The watch initially prompted the user to open Nimbo on the phone. Selecting Tashkent on the phone delivered 0°C, snow, 90% precipitation and AQI 57 through WatchConnectivity. Selecting Samarkand delivered 1°C, 0% and AQI 21. The watch’s stored timestamp and weather fields matched the live phone snapshot. Local screenshots and matched data are in `build/release15-qa/apple-watch/`.
