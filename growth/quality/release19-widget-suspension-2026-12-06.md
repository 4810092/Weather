# Build 19 widget background refresh

Release 1.1.0 product revision `1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0` defines Android phone 19, Wear OS 1000019 and Apple build 19.

The iPhone 8 Plus on iOS 16.7.16 recorded two background terminations of the build 16 widget. The symbolicated distribution stacks matched its archived dSYM. One callback was decoding an hourly forecast and the other was synchronizing the state file. Both held the store’s advisory file lock when iOS suspended the widget. Both terminations had code 0xdead10cc and were followed by a WidgetKit assertion in system code. The same locking implementation was present in build 18. [Apple’s explanation of 0xdead10cc](https://developer.apple.com/documentation/xcode/sigkill)

The host and widget now serialize read-modify-write transactions with NSFileCoordinator. Readers get a complete snapshot from the atomically replaced state file. Existing forecasts, city selections, refresh tickets and pending downloads use the same disk format. The widget records background session delivery and successful forecast commits without logging weather or location details. All 43 surface tests passed, including simultaneous claims and a newly covered unavailable legacy lock file. In an independent native test, eight writer processes completed 256 atomic increments with no lost updates. Natural background delivery and crash inspection on the distributed successor remain pending.

Build 19 passed protected distribution signing and independent byte verification. Apple Transporter delivered the IPA at 21:08 Istanbul on December 6. App Store Connect began processing the upload. Distribution-device acceptance remains open. [Signing evidence](signed-candidate-run-47679595698.md) [Verified build 18 artifacts](signed-candidate-run-47612374405.md)

## Build 19 runtime checks

The API 24 Android emulator upgraded from 18 to 19 offline and retained its package UID, original installation time, Tashkent and the cached forecast. Both temporary APKs used the same emulator certificate. The earlier APK came from the independently verified 18 bundle. The 19 APK came from the local CI bundle after comparing its inputs with the signed product revision.

Separate API 36 phone, tablet and Wear emulators used APKs generated from the independently verified build 19 AABs. The phone share preview reported Tashkent, 33°F, clouds and 0% precipitation. The tablet widget showed the same temperature and probability, AQI 114, and opened the city forecast on tap. The wearable showed its empty state and rendered a snow fixture with 94% precipitation and AQI 55. No Nimbo crash or ANR appeared during the measured sessions.

The release iPhone and iPad simulators upgraded in place. On iPad, the widget showed Tashkent, 1°C, 0% precipitation and AQI 113. Opening it returned to the saved city, and the system share preview matched the app. On a separate paired simulator the watch initially received Tashkent without its AQI. A normal phone refresh then delivered the complete nine-field forecast to the watch within 11 seconds. Switching back to Samarkand transferred the full forecast with AQI 59. The simulator results and timestamps are in `build/release19-qa/`.
