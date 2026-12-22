Status: ready-for-agent

# My Sandvik mobile app (Kotlin Multiplatform)

## Problem Statement

Sandvik customers use the My Sandvik web portal for orders, fleet and support, but have no native app for use in the field, where connectivity is poor. A **User** working at a mine site needs to check their fleet, find manuals and parts, and place orders or quote requests from a phone, including when offline. A Figma prototype ("mining.sandvik", page "03 — Interactive Prototype") defines the experience, but no app exists, no design system exists, and no backend is connected yet.

## Solution

Build a Kotlin Multiplatform app for Android, iOS and macOS (Compose Desktop) that reproduces the Figma prototype exactly, using clean architecture. All servers and data are mocked in a separate module, so a real data source can be connected later by changing one binding. The app covers the 8 prototype flows: sign in, home, search, shop and cart, my fleet, more and my account, notifications, and offline mode.

## User Stories

Sign in
1. As a **User**, I want to see a splash screen and a welcome screen on launch, so that I know I'm in the My Sandvik app.
2. As a **User**, I want to sign in through Azure B2C, so that I use my existing portal credentials.
3. As a **User**, I want to be offered Face ID/biometric sign-in after my first login, so that later access is faster.
4. As a **User**, I want to decline biometric sign-in, so that I can still use the app with a password.
5. As a **User**, I want to select an **Account** after signing in, so that I work with the right company or site.
6. As a **User** with several **Accounts**, I want to switch **Account** from Home, so that I don't need to sign out.
7. As a **User**, I want a failed sign-in to show a clear error and let me retry, so that I am not stuck.

Home, language, notifications
8. As a **User**, I want a Home screen showing my current **Account**, so that I can reach key actions quickly.
9. As a **User**, I want the Home screen to reflect the selected **Account** (for example Mponeng), so that I see the right data.
10. As a **User**, I want to change the app language from a sheet, so that I can use the app in my own language.
11. As a **User**, I want the whole UI to switch language immediately, so that I do not need to restart.
12. As a **User**, I want a notifications list with unread and read states, so that I can tell what is new.
13. As a **User**, I want to mark notifications as read, so that my list stays clean.
14. As a **User**, I want a notification when **Pending Orders** have been sent, so that I know they went through.
15. As a **User**, I want bottom navigation for Home, Shop, My fleet and More, so that I can move between areas in one tap.

Search
16. As a **User**, I want to search across **Products**, **Parts**, **Machines** and **Manuals**, so that I can find things fast.
17. As a **User**, I want to see search results grouped by type, so that I can scan them easily.
18. As a **User**, I want to open a result directly, so that I get to the item without extra steps.
19. As a **User**, I want an empty-results state, so that I know the search worked but found nothing.

Shop and cart
20. As a **User**, I want to browse Shop categories, so that I can find **Products**.
21. As a **User**, I want a **Product** list, so that I can compare items.
22. As a **User**, I want a **Product** detail screen, so that I can check specifications before buying.
23. As a **User**, I want to add a **Product** to my **Cart**, so that I can order several items together.
24. As a **User**, I want to change quantities or remove items in the **Cart**, so that the order is correct.
25. As a **User**, I want an order review before placing an **Order**, so that I can check everything first.
26. As a **User**, I want an order confirmation after placing an **Order**, so that I know it was accepted.
27. As a **User**, I want to request a quote instead of ordering, so that I can get pricing first.
28. As a **User**, I want a confirmation after a **Quote Request**, so that I know it was submitted.
29. As a **User**, I want the **Cart** to belong to the selected **Account**, so that orders are not mixed up between sites.

My fleet
30. As a **User**, I want a My fleet hub, so that I can reach machines and manuals in one place.
31. As a **User**, I want a list of my **Machines**, so that I can see my fleet.
32. As a **User**, I want a **Machine** detail screen, so that I can see its information and status.
33. As a **User**, I want to see **Machine** status with status pills, so that problems stand out.
34. As a **User**, I want to list the electronic **Manuals** for a **Machine**, so that I find the right document.
35. As a **User**, I want to open a **Manual** in a viewer, so that I can read it on the device.
36. As a **User**, I want to view a **Machine**'s **IPC** with tappable hotspots, so that I can identify a **Part** visually.
37. As a **User**, I want to select a **Part** in the **IPC** and see its details, so that I order the right one.
38. As a **User**, I want to add a selected **Part** to the **Cart** from the **IPC**, so that ordering is quick.

More and my account
39. As a **User**, I want a More screen with account, language and settings entries, so that I find everything else.
40. As a **User**, I want a My Account screen showing my profile, so that I can check my details.
41. As a **User**, I want to sign out, so that I can protect my data on a shared device.

Offline mode
42. As a **User**, I want an offline banner when connectivity is lost, so that I understand why things are limited.
43. As a **User**, I want to still open Home, My fleet, **Manuals** and **Machines** offline, so that I can work at a remote site.
44. As a **User**, I want to place an **Order** offline and have it saved as a **Pending Order**, so that I don't lose work.
45. As a **User**, I want to see the list of **Pending Orders**, so that I know what hasn't been sent.
46. As a **User**, I want **Pending Orders** to be sent automatically when I'm back online, so that I don't have to remember.
47. As a **User**, I want to be told when they have been sent, so that I trust the result.
48. As a developer or demo presenter, I want a connectivity toggle in More, so that I can demonstrate offline mode without real network changes.

Platform and developer
49. As a **User**, I want the same screens and behavior on Android, iOS and Mac, so that I can use any device.
50. As a **User** on Mac, I want a phone-proportioned fixed-size window, so that the app looks as designed.
51. As a developer, I want all data to come from mock repositories in a separate module, so that I can replace them with a real source later.
52. As a developer, I want device capabilities (biometrics, Azure B2C, barcode scanner, location, connectivity) hidden behind domain interfaces with fakes, so that real implementations can be added per platform.
53. As a developer, I want a design system module extracted from the Figma, so that screens share colors, typography, icons and components.

## Implementation Decisions

- **UI**: Compose Multiplatform on Android, iOS and Desktop (JVM) for macOS. Phone-sized fixed window on Mac; no desktop-adaptive layouts.
- **Modules (clean architecture)**:
  - `:domain`: entities (**User**, **Account**, **Machine**, **Manual**, **IPC**, **Part**, **Product**, **Cart**, **Order**, **Quote Request**, **Pending Order**, notification), use cases, repository and capability interfaces. No dependencies on other modules.
  - `:data-mock`: in-memory repository implementations with seed data and simulated latency, plus fakes for `BiometricAuth`, `AuthProvider` (Azure B2C), `BarcodeScanner`, `LocationProvider` and `ConnectivityMonitor`. Behavior must be realistic enough to cover failure and offline paths. See ADR 0001.
  - `:designsystem`: theme tokens (colors, typography, spacing, radii) and components (tab bar, button, status pill, toggle, IPC hotspot, add-to-cart) extracted from the Figma Components section, plus icons and images exported from Figma.
  - `:presentation`: screens and ViewModels using MVI-style `UiState` and events.
  - `:composeApp`: Android, iOS and Desktop entry points and Koin wiring. Switching to a real data source means changing a single binding.
- **Libraries**: Koin, Compose Multiplatform Navigation, multiplatform ViewModel, coroutines and Flow, Compose resources, kotlin-test. No Ktor or SQLDelight for now.
- **Offline**: simulated. A toggleable `ConnectivityMonitor` fake and an in-memory pending-orders queue that flushes on reconnect. No real persistence.
- **Device capabilities**: only interfaces and fakes for now. Real `expect/actual` implementations are future work.
- **Fidelity**: screens match the Figma frames (393×852) exactly; the screens and states come from the 8 prototype sections, including variants such as "Mponeng" account, read notifications and part-selected states.
- **Project identity**: name `MySandvik`, package and app ID `com.sandvik.mysandvik`. Android minSdk 26 and targetSdk 35 or the newest installed, iOS 16+, JDK 17. Latest stable Kotlin and Compose Multiplatform.
- **Toolchain**: Xcode 27.3 is at `/Applications/Xcode.app` but `xcode-select` points at the command line tools, so iOS builds need `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer`. Android SDK is at `~/Library/Android/sdk`.
- **Domain language**: follow `GLOSSARY.md`. In particular, a **Quote Request** is distinct from an **Order**, and **Account** is a customer company or site, not a user profile.

## Testing Decisions

- A good test sends user events to a screen ViewModel and asserts the resulting `UiState`, with no reference to implementation details.
- One seam: the screen ViewModel, using the real `:domain` use cases and the real `:data-mock` repositories and fakes, with virtual time for simulated latency. Use kotlin-test and coroutine test utilities.
- Behaviors to cover: sign-in and account selection (including failure and retry), account switching changing the data, cart add/update/remove, placing an **Order**, creating a **Quote Request**, placing an **Order** offline creating a **Pending Order** that is sent on reconnect with a notification, search grouping and empty results, language switching, and marking notifications read.
- UI and Figma fidelity are verified by building and running each target (Android emulator, iOS simulator, macOS Desktop), not by automated tests.
- No prior art exists, since the repo is empty.

## Out of Scope

- Real servers, real Azure B2C, real biometrics, camera and barcode scanning, real geolocation, real persistence and real offline sync.
- The "Open Questions" wishlist: kit finder, templates, promotions, quotations conversion, warranty claims, admin, remote expertise, support and chat, knowledge base and FAQ, news, account deletion, registration approval, exports and PDF generation.
- Guest mode.
- Desktop-adaptive layouts.
- User access roles.

## Further Notes

- Source design: https://www.figma.com/design/5vgkVGdWLvYrBnMAWG9ZEX/mining.sandvik?node-id=5-51. The file has no existing design system, so tokens must be derived from the frames.
- Prototype flows: 1 Sign in (A1–A5b), 2 Home, Language, Notifications (H1–H3, H1b, N1, N1b), 3 Search (S1–S2), 4 Shop and Cart (P1–P3, C1–C4), 5 My fleet (F1–F6), 6 More and My Account (M1–M2), 7 Offline (O1–O11).
- Related: `GLOSSARY.md`, `docs/adr/0001-mock-data-module-seam.md`.
