# 12: Cross-platform verification and fidelity pass

**What to build:** Verify that the whole app works and matches the Figma on all three targets, and fix whatever differs. Confirm that the barcode scanner and location capabilities exist as domain interfaces with fakes, ready for real implementations.

**Blocked by:** 08, 09, 11

**Status:** ready-for-agent

- [ ] All 8 flows run on Android emulator (done), iOS simulator (launch only) and macOS Desktop (not walked)
- [ ] Every screen is compared against its Figma frame and visible discrepancies are fixed
- [x] `BarcodeScanner` and `LocationProvider` interfaces and fakes exist and are bound through Koin
- [x] The full ViewModel test suite passes
- [x] Swapping the mock for another data source requires only a Koin binding change, with no `:domain` or `:presentation` changes

**Caveats:** Verified on the Android emulator (API 37) by walking sign-in, Home, search, shop, fleet, manuals, IPC, notifications, language sheet, cart, offline mode with a queued order that flushed on reconnect, and sign-out. That found and fixed: Android crashing on SVG resources (icons are now Android vector XML), a dead Home cart button, search not autofocusing, duplicate parts in search, Android Back exiting the app from overlays, the offline banner hiding under overlays and doubling the top gap (it now overlays every screen), the Home cart badge using seed data (it now follows the real cart), and Quote Requests submitting offline (they are refused offline, the Cart is kept and a hint replaces the button, rather than queued). The iOS app builds, installs and launches in the simulator, but only the welcome screen was checked because `simctl` cannot tap. Desktop compiles and its tests pass, but the app window was not walked. The Figma comparison was not done (Figma was unreadable in earlier tickets).
