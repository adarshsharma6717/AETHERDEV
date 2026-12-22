# 12: Cross-platform verification and fidelity pass

**What to build:** Verify that the whole app works and matches the Figma on all three targets, and fix whatever differs. Confirm that the barcode scanner and location capabilities exist as domain interfaces with fakes, ready for real implementations.

**Blocked by:** 08, 09, 11

**Status:** ready-for-agent

- [ ] All 8 flows run on Android emulator, iOS simulator (with `DEVELOPER_DIR` set to Xcode) and macOS Desktop
- [ ] Every screen is compared against its Figma frame and visible discrepancies are fixed
- [ ] `BarcodeScanner` and `LocationProvider` interfaces and fakes exist and are bound through Koin
- [ ] The full ViewModel test suite passes
- [ ] Swapping the mock for another data source requires only a Koin binding change, with no `:domain` or `:presentation` changes
