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

## Figma comparison (Android, REST API renders)

Compared Welcome, Sign in, Face ID, Select account, Home, Shop, My fleet, More and Notifications against their frames.

- Match closely: Welcome, Sign in, Face ID, Select account, Home.
- Fixed: Android status bar icons were white on light screens (now dark on light screens, light on Splash and Welcome).
- Still differ (content and structure, not pixels):
  - Shop (P1): Figma has a search field, Kit finder/Templates/Quotations/Orders shortcuts, a 2x2 Categories grid with item counts, a Promotion banner and Recommended for your fleet. The app shows a plain category list.
  - My fleet hub (F1): Figma has three fleet donuts and an 8-row list (Machines, Electronic manuals, Downloaded manuals, Maintenance kit calendar, Fleet documents, Location, Machine orders, 3D models) plus Recently viewed. The app shows status chips and one Machines row.
  - More (M1): Figma has a profile card, Switch account, Language, Notifications, Orders, Quotations, Templates, Help & FAQ, Contact support, Sign out and a version footer. The app has a shorter list with a Settings offline toggle.
  - Notifications (N1): Figma has All/Unread tabs and Today/Yesterday/Earlier groups with typed icons and times, a footer link and the tab bar. The app shows a flat list with no tab bar.
  - Search (S1/S2): Figma has filter chips (All/Parts/Machines/Documents with counts), Recent searches, a Scan banner, Popular in your fleet, and results grouped into Parts, Machines and Documents with See all links. The app shows an empty prompt, then a flat result list.
  - Overlay screens such as Notifications hide the tab bar; Figma keeps it visible.
- Pattern: the app implements each flow's behaviour but with simplified layouts. Matching the frames needs extra domain data (category counts, promotions, recents, document results, notification types) as well as UI work. Treat it as separate tickets per section rather than a fidelity pass.
- Not compared: machine detail extras and offline variants beyond the Home banner.

## iOS simulator (iPhone 18 Pro, iOS 27.2)

Walked sign-in (Welcome, Face ID, Select account), Home, language and account sheets, Shop, product list, Cart, Review order, order placed, My fleet, Machines, machine detail, IPC, Manuals, More, My account and offline mode. Every flow runs and behaves as on Android; layouts are the same simplified ones. Further differences from Figma:

- Cart (C1): no Active/Saved tabs, no Quick add, no cart summary, no Request quote button.
- Checkout (C2): no delivery address, date, PO number or comment fields; Place order and Request a quote are separate buttons instead of tabs.
- Order placed (C3): no summary card and no Track order button.
- Machine detail (F2): no hero, Manuals/Documents/Maintenance kits/Location grid or service-due card.
- IPC (F6): a placeholder wrench replaces the drawing, and there is no breadcrumb or bottom sheet with quantity stepper.
- Manuals (F3/F4): no downloaded banner, filter chips, file sizes or download/Offline status.
- My account (M2): no avatar, phone, company, customer number or settings toggles; the name is shown as "Anna berg" (casing bug).
- Offline Home (O1): the banner is a one-line text with no Retry, and the quick tiles are not the offline variants.

## Fidelity pass status (commits ed93fdf to HEAD)

Rebuilt to match Figma and checked on the Android emulator: Cart, Checkout, Order placed, Shop, My fleet hub, Machines, Machine detail, Manuals, Electronic manuals, viewer, IPC, More, My account, Notifications, Search (S1), and the offline variants of Home, My fleet, More and Pending orders. The tab bar now stays visible under overlays, and selecting a tab closes them. The "Anna berg" casing bug is fixed.

Remaining differences:

- Inert controls: Quick add, Change address, Track order, Saved carts, Shop chips and promotion, hub rows other than Machines and Electronic manuals, machine tiles other than Manuals, viewer Contents/Search/Share, IPC zoom, More items that do not navigate, the Search scan card, offline Retry, Pending order Edit.
- UI-only state (not in the domain): PO number, delivery date and comment on the Cart, manual download state, Face ID and Push toggles, Recently viewed, Recommended, Recent searches.
- Cart summary lacks the date title and weight row; the IPC drawing is a placeholder; the search field lacks the blue border and scan icon.
- Offline variants not built: Home tile detail lines, Cart offline wording and "Save order" button, Order saved offline (O4), Electronic manuals "Offline" pills (O9), Machines cached-data line (O10), Machine detail service card (O11).
- Back from a Manual opened via Electronic manuals goes to the machine's Manuals list, not back to Electronic manuals.
- New strings are English only.
- Not compared against Figma images (image API rate-limited): S2, N1b and all offline frames. These were checked against the node text and layout only.
- iOS and macOS Desktop were not re-walked after this pass. Desktop tests pass.
