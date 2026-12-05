# Nimbo 1.1.0 build 15

Product revision `64b621eaa6c37d6eeebd123b833b3e50abf44381` defines Android phone and tablet version code 15, Wear OS version code 1000015 and Apple build 15.

During build 14 device testing, a launcher widget displayed a snow symbol alongside “Rain 94%”. Build 15 uses localized precipitation labels on widgets and watches and in the walking forecast. If the upstream probability is missing, the UI retains the other weather facts and omits the percentage. A reported zero still displays as 0%.

The [build 14 signing record](signed-candidate-run-47499128377.md) identifies the previous package. Build 15 requires its own signature, independent verification and distribution tests.
