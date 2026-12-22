# Mock data lives in its own module behind domain repository interfaces

The app follows clean architecture. `:domain` holds entities, use cases and repository interfaces and depends on nothing. All data is mocked for now, so the in-memory repositories, seed data and fakes for device capabilities (biometrics, Azure B2C, scanner, location, connectivity) live in `:data-mock`. A real `:data-remote` module can replace it later by changing a single Koin binding, with no changes to `:domain` or `:presentation`.

## Considered Options

- **Single module with mock repositories alongside real code**: rejected because mock and real data sources would be hard to separate, and mock code could leak into production.
