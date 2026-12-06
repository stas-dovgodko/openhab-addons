# Ukraine Svitlo changelog

## 0.2.0 (2026-12-06)

- Added support for openHAB 5.3 by switching provider requests from Jetty 9 to the Java 21 HTTP client. The same JAR was tested on openHAB 5.2.5 and 5.3.0.M6.
- Applied the configured HTTP timeout to the complete response, including the body.

## 0.1.1 (2026-12-06)

- Fixed DTEK JSON schedule downloads for Kyiv Oblast (`kyiv_region`), Dnipro (`dnipro`), and Odesa (`odesa`) by switching to the `uapowerguardkit/outage-data-ua` repository.
- Added the Kyiv city dataset as `kyiv` for the `dtek_json` provider.

Dataset URLs follow [ALERTua/ha-svitlo-yeah#85](https://github.com/ALERTua/ha-svitlo-yeah/commit/c46b8d2bb0f43c2710361dc8394630f26d80087e).
