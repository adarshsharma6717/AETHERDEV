# 02: Sign in and Account selection

**What to build:** A **User** launches the app, sees the splash and welcome screens, signs in through a fake Azure B2C provider (with a clear error and retry on failure), is offered biometric (Face ID) sign-in which they can accept or decline, and selects an **Account**, including the Mponeng variant. Everything comes from mock repositories and fakes in `:data-mock`.

**Blocked by:** 01

**Status:** ready-for-agent

- [x] Screens A1 to A5b match the Figma
- [x] Fake `AuthProvider` supports success and failure, and failure shows an error with retry
- [x] Fake `BiometricAuth` can be accepted or declined, and declining still lets the **User** in
- [x] **User** and **Account** entities and repositories live in `:domain` with mock implementations in `:data-mock`
- [x] ViewModel tests cover success, failure with retry, biometric accept and decline, and account selection

**Caveats:** Lucide icons and the drawn SANDVIK logo are stand-ins (fidelity pass in ticket 12); Android was built (`assembleDebug`) but not run on an emulator; the error state is not in Figma (red text added); Create account, Continue as guest, Forgot password, Sign up and Contact support are no-ops; SSO reuses the credential sign-in.
