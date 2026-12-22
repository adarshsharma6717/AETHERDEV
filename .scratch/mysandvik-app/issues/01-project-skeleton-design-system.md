# 01: Project skeleton and design system foundation

**What to build:** A Kotlin Multiplatform project (`MySandvik`, `com.sandvik.mysandvik`) with clean-architecture modules `:domain`, `:data-mock`, `:designsystem`, `:presentation` and `:composeApp`, wired with Koin so data sources are swapped by one binding (see ADR 0001). The design system carries the theme tokens (colors, typography, spacing, radii), icons and images extracted from the Figma, and the base components (tab bar, button, status pill, toggle). A bottom-navigation shell (Home, Shop, My fleet, More) with placeholder screens launches on Android, the iOS simulator and macOS Desktop in a fixed phone-sized window.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [x] Modules exist with the dependency direction `:domain` <- `:data-mock` / `:presentation` <- `:composeApp`, and `:domain` depends on nothing
- [ ] Theme tokens and icons match the Figma Components section and frames (spacing/radii tokens still inline in components; icons are Lucide stand-ins and toggle-off colour is a guess: re-check in ticket 12)
- [x] Tab bar, button, status pill and toggle match their Figma variants
- [x] Bottom navigation switches between the four placeholder tabs
- [ ] Builds and launches on Android emulator, iOS simulator (with `DEVELOPER_DIR` set to Xcode) and macOS Desktop (iOS simulator and desktop verified; Android APK builds but was not run on an emulator)
- [x] Test setup (kotlin-test, coroutine test utilities) runs with a trivial passing test
