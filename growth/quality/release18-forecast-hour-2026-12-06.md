# Build 18 forecast hour and spoken units

Release 1.1.0 product revision `f576036125913613f5ea53198cbdddcc5189cf6a` defines Android phone 18, Wear OS 1000018 and Apple build 18.

On December 5 at 20:59:57 UTC, build 17 on an iPhone simulator displayed 1°C, the current 01:00 Samarkand forecast and AQI 16. At 21:00:03 UTC, the temperature had advanced to 0°C while the earlier hour was still selected and the air quality card reported unavailable. The timestamp on the downloaded forecast stayed constant. The phone then displayed the 02:00 forecast and AQI 20 without user input. The English hourly accessibility text read “1 degrees”, and the Play-distributed Android build used “4 процентов” for a four-percent probability. [Build 17 device observations](release17-internal-delivery-2026-12-05.md)

Build 18 uses the repository’s observation time to select the current forecast, default hour and corresponding air quality. Local clock changes still drive freshness checks. The autonomous Apple widget rejects future and out-of-window AQI samples. Repeated identical surface forecasts skip publication when the observation time alone changes. The hourly accessibility text selects spoken temperature and precipitation units for the number and language. Focused Android tests passed with both forecast and screen clocks leading, English singular positive and negative temperatures, Russian plural forms and missing precipitation. All 42 Swift surface tests passed.

Build 17 remains the latest signed set available on Google Play Internal and internal TestFlight. Its distribution artifacts came from product source `9122cee872c25befacbb1d48262e492f27db5077`. The three SHA-256 hashes and signer identities are retained in the signing receipt. Build 18 passed protected distribution signing and independent byte verification. Store delivery and physical acceptance are pending. [Signing evidence](signed-candidate-run-47612374405.md) [Verified build 17 artifacts](signed-candidate-run-47553158137.md)

## Local candidate verification

The full local CI gate passed for product source `f576036125913613f5ea53198cbdddcc5189cf6a`. It ran 373 repository tests, shared tests, Android lint and release bundle builds. The API 24 phone, API 36 phone and API 36 tablet each passed all 29 instrumentation tests. The phone and tablet passed all 28 visual comparisons. The Apple gate passed the shared simulator suite, 42 surface tests and iOS and watchOS builds.

The build 18 iPhone simulator reopened Samarkand with the same 02:00 forecast, 0°C and AQI 20 in the app and its shared widget data. The iPad mini simulator retained Tashkent, displayed −1°C, 6% precipitation and AQI 83 in its home widget, and opened the saved city when tapped. Its native share preview contained the same temperature and probability. The English hourly label used “−1 degree”.

On a separate paired iPhone and Apple Watch simulator, changing Samarkand to Tashkent delivered all nine forecast fields through WatchConnectivity at 21:27 UTC on December 5. The watch displayed −1°C, a daily range of −4°C to 3°C, 6% precipitation and AQI 83. Returning to Samarkand updated the watch again. Both installed bundles identified the product revision above. The checks used local simulator builds. Signed distribution acceptance and public availability remain pending.
