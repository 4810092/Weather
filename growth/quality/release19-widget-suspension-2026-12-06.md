# Build 19 widget background refresh

Release 1.1.0 product revision `1b6763bfe05e51d7dfe3a390eabf25ccc39d90f0` defines Android phone 19, Wear OS 1000019 and Apple build 19.

The iPhone 8 Plus on iOS 16.7.16 recorded two background terminations of the build 16 widget. The symbolicated distribution stacks matched its archived dSYM. One callback was decoding an hourly forecast and the other was synchronizing the state file. Both held the store’s advisory file lock when iOS suspended the widget. Both terminations had code 0xdead10cc and were followed by a WidgetKit assertion in system code. The same locking implementation was present in build 18. [Apple’s explanation of 0xdead10cc](https://developer.apple.com/documentation/xcode/sigkill)

The host and widget now serialize read-modify-write transactions with NSFileCoordinator. Readers get a complete snapshot from the atomically replaced state file. Existing forecasts, city selections, refresh tickets and pending downloads use the same disk format. The widget records background session delivery and successful forecast commits without logging weather or location details. All 43 surface tests passed, including simultaneous claims and a newly covered unavailable legacy lock file. In an independent native test, eight writer processes completed 256 atomic increments with no lost updates. Natural background delivery and crash inspection on the distributed successor remain pending.

Build 19 passed protected distribution signing and independent byte verification. Store delivery and physical acceptance are pending. [Signing evidence](signed-candidate-run-47679595698.md) [Verified build 18 artifacts](signed-candidate-run-47612374405.md)
