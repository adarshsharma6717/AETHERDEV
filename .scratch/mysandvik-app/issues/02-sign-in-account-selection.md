# 02: Sign in and Account selection

**What to build:** A **User** launches the app, sees the splash and welcome screens, signs in through a fake Azure B2C provider (with a clear error and retry on failure), is offered biometric (Face ID) sign-in which they can accept or decline, and selects an **Account**, including the Mponeng variant. Everything comes from mock repositories and fakes in `:data-mock`.

**Blocked by:** 01

**Status:** ready-for-agent

- [ ] Screens A1 to A5b match the Figma
- [ ] Fake `AuthProvider` supports success and failure, and failure shows an error with retry
- [ ] Fake `BiometricAuth` can be accepted or declined, and declining still lets the **User** in
- [ ] **User** and **Account** entities and repositories live in `:domain` with mock implementations in `:data-mock`
- [ ] ViewModel tests cover success, failure with retry, biometric accept and decline, and account selection
