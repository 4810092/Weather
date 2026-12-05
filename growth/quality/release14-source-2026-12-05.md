# Build 14 source for Nimbo 1.1.0

The December 5 candidate uses product commit `474cf59159f04bb344bb584235ae0bbb8ae42001` for Android phone/tablet `1.1.0 (14)`, Wear OS `1.1.0 (1000014)`, and iOS/iPadOS with its widget and watch app `1.1.0 (14)`.

The forecast now selects the most recent available AQI reading at or before the displayed time. When hourly data has a gap, the timeline opens on the latest available past hour, or the earliest available future hour if all hours are ahead. The forecast also localizes precipitation labels, measurement units, and measurement values.

Shared forecasts include the temperature unit and describe the chance of precipitation for conditions such as rain or snow. On iPad the Share action presents an anchored popover. On iPhone it opens the system share sheet.

All three artifacts subsequently passed protected signing and independent byte verification. [Build 14 signing record](signed-candidate-run-47499128377.md) Runtime QA must identify the signed candidate. The Apple publication gates also require naturally scheduled widget/background completion and inspection of a fresh crash window.

Build 13 signing and store-submission evidence belongs to source `44d3f7862b61ef95bf2b686820cfba3fc05a7b25`. [Signing record](signed-candidate-run-37322319203.md) · [Store submission record](release13-store-submission-2026-10-05.md)
