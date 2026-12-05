# Build 17 widget forecast hour

Release 1.1.0 product source `9122cee872c25befacbb1d48262e492f27db5077` defines Android phone 17, Wear OS 1000017 and Apple build 17. The last internally delivered set was build 16. [Build 16 device evidence](release16-internal-delivery-2026-12-05.md)

On an iPhone 8 Plus running iOS 16.7.16, the forecast in both build 16 widgets advanced to the next hour at 20:32. The home widgets showed 10°C and AQI 48, while the app’s current weather for the same city and same fetch time showed 11°C and AQI 47. Its hourly readout placed the 10°C forecast at 21:00.

Build 17 uses the latest forecast timestamp at or before the observation time for its autonomous widget refresh. The chosen slot supplies temperature, weather code, precipitation and the hour used for air quality. If all available hours are in the future, the earliest one is used, subject to the existing distance validation. This matches how the host selects its current forecast.

The focused regression failed on the previous selector at 32 and 59 minutes into the hour. With the correction, all eight WidgetWeatherClient tests passed. The regression checks the instant before the forecast series, the beginning of the hour, the 32-minute observation, its final second and the exact next-hour boundary. Local evidence is in `build/widget-hour-parity/`. Protected signing, store delivery and distribution-device acceptance for build 17 require new evidence.

All three local CI modes passed. Core ran 373 repository tests plus Android unit tests, lint and release bundles. Android UI ran 26 tests on each of the API 24 phone, API 36 phone and API 36 tablet, and visual comparison passed. Apple ran the Kotlin simulator tests and 41 surface tests, then built the iOS app, widget and watch simulator Release products. The three Apple bundles embedded build 17 and product revision `9122cee872c25befacbb1d48262e492f27db5077`.
