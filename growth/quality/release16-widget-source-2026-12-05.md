# Nimbo 1.1.0 build 16 home widgets

Product revision `7682ea5c8e1baf70b7ade74260ec041415f1151d` defines phone and tablet version code 16, Wear OS version code 1000016 and Apple build 16. The source includes the correction for missing hourly precipitation in screen-reader descriptions.

On a physical iPhone 8 Plus running iOS 16.7.16, TestFlight build 15 placed the city and timestamp against the rounded corners in both home widget sizes. The medium widget displayed Tashkent, 54% precipitation, AQI 63 and 16:24. Build 16 adds content insets on iOS 15 and 16 and uses WidgetKit’s native margins on later versions. The medium layout separates secondary metrics from the temperature. Both sizes use native weather symbols and preserve a full update timestamp for accessibility. A compact saved forecast from a different day shows the date and saved status together.

The native iOS 18.5 simulator rendered the new small widget and iPadOS 18.5 rendered the medium widget in light and dark appearances. A controlled long-city, −28°C saved forecast with a missing precipitation value exercised both sizes. On the small widget, the previous day and saved status remained visible with the largest accessibility text setting. Local images are in `build/widget-polish/`.

On Android API 36, the same bound widget resized from 180×110 to 360×150 and 338×309 dp, then returned to its original size. The forecast and its accessibility description persisted. The system launcher showed live Tashkent weather and tapping the card opened Nimbo. Additional UI checks exercised dark mode, Arabic right-to-left layout, empty and stale states, and larger text. The debug build, Android unit tests, lint and localized resources passed.

Build 15 remains available in Google Play Internal and internal TestFlight. Its signing and physical checks are historical for the new source. Build 16 requires its own distribution signing, byte verification, store delivery and physical acceptance. [Build 15 evidence](release15-internal-delivery-2026-12-05.md)
