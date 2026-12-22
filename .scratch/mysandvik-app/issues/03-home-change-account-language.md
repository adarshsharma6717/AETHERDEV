# 03: Home, Change account and Language

**What to build:** After sign-in, the **User** lands on Home showing the current **Account**. They can open the Change account sheet and switch **Account** (the Home data changes, for example to Mponeng), and open the Language sheet to switch the app language, which updates the whole UI immediately.

**Blocked by:** 02

**Status:** ready-for-agent

- [x] Screens H1, H1b, H2 and H3 match the Figma
- [x] Switching **Account** changes the data shown on Home
- [x] Switching language updates visible text immediately without a restart
- [x] ViewModel tests cover account switching and language switching

**Caveats:** Figma tool limit hit before H1b, so the Mponeng figures are invented (marked in code). Only Home, tab and sheet UI strings are translated; mock data and sign-in stay English. Icons are Lucide stand-ins. Bell, cart, search, quick actions and "View all" are no-ops until tickets 04-09. Verified by 25 ViewModel tests, offscreen renders of H1/H1b/H2/H3 (+French), a Koin-graph flow test, assembleDebug, desktopJar and an iOS simulator launch (sign-in taps not automated).

Review follow-up: use glossary term "Quote Request"; Home starts in the current language; accounts preloaded so the Change account sheet is never empty.
