# 10: More and My Account

**What to build:** The **User** opens More, with entries for account, language and settings (including the connectivity toggle used by offline mode), views their profile in My Account, and signs out.

**Blocked by:** 03

**Status:** ready-for-agent

- [ ] Screens M1 and M2 match the Figma
- [x] Sign out returns to the sign-in flow and clears the session
- [x] A connectivity toggle entry exists in More (wired up in ticket 11)
- [x] ViewModel tests cover profile display and sign out

**Caveats:** Figma was not readable, so M1 and M2 are built from design-system patterns; the Figma match is left unchecked for ticket 12. Sign out reuses `SignInViewModel`'s `SignOut` event (tested in `SignInViewModelTest`), which returns to the Welcome step.
