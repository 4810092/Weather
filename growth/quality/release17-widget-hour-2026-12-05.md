# Build 17 widget forecast hour

Release 1.1.0 product source `9122cee872c25befacbb1d48262e492f27db5077` defines Android phone 17, Wear OS 1000017 and Apple build 17. The last internally delivered set was build 16. [Build 16 device evidence](release16-internal-delivery-2026-12-05.md)

On an iPhone 8 Plus running iOS 16.7.16, the forecast in both build 16 widgets advanced to the next hour at 20:32. The home widgets showed 10°C and AQI 48, while the app’s current weather for the same city and same fetch time showed 11°C and AQI 47. Its hourly readout placed the 10°C forecast at 21:00.

Build 17 uses the latest forecast timestamp at or before the observation time for its autonomous widget refresh. The chosen slot supplies temperature, weather code, precipitation and the hour used for air quality. If all available hours are in the future, the earliest one is used, subject to the existing distance validation. This matches how the host selects its current forecast.

The focused regression failed on the previous selector at 32 and 59 minutes into the hour. With the correction, all eight WidgetWeatherClient tests passed. The regression checks the instant before the forecast series, the beginning of the hour, the 32-minute observation, its final second and the exact next-hour boundary. Local evidence is in `build/widget-hour-parity/`. Build 17 passed protected distribution signing and independent byte verification. Store delivery and physical acceptance are pending. [Signing evidence](signed-candidate-run-47553158137.md)

All three local CI modes passed. Core ran 373 repository tests plus Android unit tests, lint and release bundles. Android UI ran 26 tests on each of the API 24 phone, API 36 phone and API 36 tablet, and visual comparison passed. Apple ran the Kotlin simulator tests and 41 surface tests, then built the iOS app, widget and watch simulator Release products. The three Apple bundles embedded build 17 and product revision `9122cee872c25befacbb1d48262e492f27db5077`.

The iOS 18.5 simulator received a real WidgetKit forecast at 20:48 while running build 16. After an in-place upgrade, build 17 imported the pending forecast on an ordinary launch. For the same Samarkand forecast and fetch time, the home widget showed AQI 18, 1°C and 0% precipitation. The previous widget showed AQI 16 from the following hour. Replaying the exact downloaded weather and air quality payloads through the build 17 widget store on iOS matched all nine app fields. The app database retained AQI 18 and 16 in their respective hourly rows. Evidence is in `build/widget-hour-parity/sim17-upgrade-parity.json`.

A separate iPhone and Apple Watch simulator pair upgraded to build 17. Changing the saved city from Samarkand to Tashkent delivered a fresh forecast over WatchConnectivity. The watch displayed Tashkent, 0°C, 5% precipitation and AQI 74. All nine phone and watch fields matched, including the fetch time. Switching back restored Samarkand on both. Evidence is in `build/widget-hour-parity/paired-fresh-transfer.json`.

## Android emulator verification

A phone, tablet and Wear OS emulator on API 36 launched APKs derived from the verified build 17 AABs with a temporary QA certificate. The installed APK hashes matched the generated files. The phone shared the Tashkent forecast with 31°F and a 0% chance of precipitation. On the tablet, the two-column forecast and the home-screen widget agreed on precipitation. The widget showed AQI 77, and tapping it opened Tashkent. The unpaired watch displayed its setup prompt and a controlled snow forecast with 94% precipitation and AQI 55. No Nimbo crash or ANR appeared during these runs. Readbacks are in `build/release17-qa/distribution-emulator/`.

On Android 7.0 (API 24), build 16 loaded a live Tashkent forecast. With airplane mode enabled in Android Settings and no active default network, installing build 17 over 16 preserved the application UID and first install time. On launch the city, temperature, conditions, precipitation, wind and current-hour accessibility text matched the cached forecast before the upgrade. Both APKs used the same temporary QA certificate. The result is in `build/release17-qa/upgrade-api24/result.json`.

Comparing the decompressed files within the signed build 16 and 17 AABs showed that 189 of 194 entries in each phone and Wear bundle were byte-identical. The other five entries contain signature metadata, the source revision and the manifest version code. All DEX files, resources, assets and packaged native libraries matched.
