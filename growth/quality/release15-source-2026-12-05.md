# Nimbo 1.1.0 build 15

Product revision `64b621eaa6c37d6eeebd123b833b3e50abf44381` defines Android phone and tablet version code 15, Wear OS version code 1000015 and Apple build 15.

During build 14 device testing, a launcher widget displayed a snow symbol alongside “Rain 94%”. Build 15 uses localized precipitation labels on widgets and watches and in the walking forecast. If the upstream probability is missing, the UI retains the other weather facts and omits the percentage. A reported zero still displays as 0%.

On the physical Galaxy S22 Ultra, the optimized QA package retained Tashkent when upgraded in place. Its Russian share preview matched the current forecast of snow, 0°C and 94% precipitation. The cold start took 172 ms. During 120.5 seconds of scripted scrolling, 13,772 valid frames had a p95 of 12.58 ms and 2.74% missed their frame deadlines.

On an API 36 tablet emulator the live Tashkent launcher widget showed snow, “Precip. 94%” and AQI 55. Tapping the widget opened Tashkent. On a Wear emulator, controlled snow inputs produced 94%, an omitted percentage or 0% as appropriate while retaining the city, temperature and air quality.

The [build 14 signing record](signed-candidate-run-47499128377.md) identifies the previous package. Build 15 has its own [signing and independent verification record](signed-candidate-run-47505549763.md). Its distribution tests are tracked in the release matrix.
