# My Sandvik Mobile

A Kotlin Multiplatform (Compose Multiplatform) app that extends the My Sandvik web portal to customers in the field: ordering, fleet and manuals, with offline use. It runs on Android, iOS and desktop (macOS) from a shared codebase and uses mock data, so no backend is needed.

See [GLOSSARY.md](GLOSSARY.md) for domain terms, [docs/adr](docs/adr) for decisions and [.scratch/mysandvik-app/spec.md](.scratch/mysandvik-app/spec.md) for the spec.

## Features

- **Sign in**: email/password, Face ID offer, account selection
- **Home**: account and language switching, notifications, search, fleet overview, recent orders
- **Shop**: categories, product lists, product detail, add to cart
- **Cart and checkout**: active and saved carts, order placement, request a quote
- **Fleet**: machines, machine detail, manuals, interactive parts catalogue (IPC)
- **More**: my account, settings, pending orders
- **Offline mode**: offline notices, cached data, orders queued and sent later

## Modules

| Module | Purpose |
| --- | --- |
| `domain` | Entities and use cases |
| `data-mock` | In-memory repositories and fake providers |
| `designsystem` | Theme and shared components |
| `presentation` | Screens and view models |
| `composeApp` | Android, iOS and desktop entry points |
| `iosApp` | iOS host app (Xcode project generated from `project.yml`) |

## Run

Android (device or emulator connected):

```sh
./gradlew :composeApp:installDebug
```

Desktop:

```sh
./gradlew :composeApp:run
```

iOS: generate the project with [XcodeGen](https://github.com/yonaskolb/XcodeGen), then run `iosApp` from Xcode.

```sh
cd iosApp && xcodegen generate
```

Tests:

```sh
./gradlew allTests
```

## Screenshots

### Android

#### Getting started

<p>
  <img src="docs/screenshots/android/01-welcome.png" alt="Welcome" width="180" />
  <img src="docs/screenshots/android/02-sign-in.png" alt="Sign in" width="180" />
  <img src="docs/screenshots/android/03-biometric.png" alt="Biometric" width="180" />
  <img src="docs/screenshots/android/04-select-account.png" alt="Select account" width="180" />
</p>

#### Home

<p>
  <img src="docs/screenshots/android/05-home.png" alt="Home" width="180" />
  <img src="docs/screenshots/android/06-account-switcher.png" alt="Account switcher" width="180" />
  <img src="docs/screenshots/android/07-language.png" alt="Language" width="180" />
  <img src="docs/screenshots/android/08-notifications.png" alt="Notifications" width="180" />
  <img src="docs/screenshots/android/09-search.png" alt="Search" width="180" />
</p>

#### Shop

<p>
  <img src="docs/screenshots/android/10-shop.png" alt="Shop" width="180" />
  <img src="docs/screenshots/android/11-shop-category.png" alt="Shop category" width="180" />
  <img src="docs/screenshots/android/12-product-detail.png" alt="Product detail" width="180" />
  <img src="docs/screenshots/android/13-product-added.png" alt="Product added" width="180" />
</p>

#### Cart and checkout

<p>
  <img src="docs/screenshots/android/14-cart.png" alt="Cart" width="180" />
  <img src="docs/screenshots/android/15-saved-carts.png" alt="Saved carts" width="180" />
  <img src="docs/screenshots/android/16-checkout.png" alt="Checkout" width="180" />
  <img src="docs/screenshots/android/17-order-placed.png" alt="Order placed" width="180" />
</p>

#### Fleet and manuals

<p>
  <img src="docs/screenshots/android/18-fleet-hub.png" alt="Fleet hub" width="180" />
  <img src="docs/screenshots/android/19-machines.png" alt="Machines" width="180" />
  <img src="docs/screenshots/android/20-machine-detail.png" alt="Machine detail" width="180" />
  <img src="docs/screenshots/android/21-machine-manuals.png" alt="Machine manuals" width="180" />
  <img src="docs/screenshots/android/22-manual-viewer.png" alt="Manual viewer" width="180" />
  <img src="docs/screenshots/android/23-parts-catalogue.png" alt="Parts catalogue" width="180" />
  <img src="docs/screenshots/android/24-ipc-part.png" alt="IPC part" width="180" />
  <img src="docs/screenshots/android/25-electronic-manuals.png" alt="Electronic manuals" width="180" />
</p>

#### More

<p>
  <img src="docs/screenshots/android/26-more.png" alt="More" width="180" />
  <img src="docs/screenshots/android/27-my-account.png" alt="My account" width="180" />
  <img src="docs/screenshots/android/28-orders.png" alt="Pending orders (empty)" width="180" />
</p>

#### Offline mode

<p>
  <img src="docs/screenshots/android/29-offline-mode.png" alt="Offline mode" width="180" />
  <img src="docs/screenshots/android/30-offline-cart.png" alt="Offline cart" width="180" />
  <img src="docs/screenshots/android/31-order-queued.png" alt="Order saved offline" width="180" />
  <img src="docs/screenshots/android/32-pending-orders.png" alt="Pending orders" width="180" />
</p>

### iOS


#### Getting started

<p>
  <img src="docs/screenshots/ios/01-welcome.png" alt="Welcome" width="180" />
  <img src="docs/screenshots/ios/02-sign-in.png" alt="Sign in" width="180" />
  <img src="docs/screenshots/ios/03-biometric.png" alt="Biometric" width="180" />
  <img src="docs/screenshots/ios/04-select-account.png" alt="Select account" width="180" />
</p>

#### Home

<p>
  <img src="docs/screenshots/ios/05-home.png" alt="Home" width="180" />
  <img src="docs/screenshots/ios/06-account-switcher.png" alt="Account switcher" width="180" />
  <img src="docs/screenshots/ios/07-language.png" alt="Language" width="180" />
  <img src="docs/screenshots/ios/08-notifications.png" alt="Notifications" width="180" />
  <img src="docs/screenshots/ios/09-search.png" alt="Search" width="180" />
</p>

#### Shop

<p>
  <img src="docs/screenshots/ios/10-shop.png" alt="Shop" width="180" />
  <img src="docs/screenshots/ios/11-shop-category.png" alt="Shop category" width="180" />
  <img src="docs/screenshots/ios/12-product-detail.png" alt="Product detail" width="180" />
  <img src="docs/screenshots/ios/13-product-added.png" alt="Product added" width="180" />
</p>

#### Cart and checkout

<p>
  <img src="docs/screenshots/ios/14-cart.png" alt="Cart" width="180" />
  <img src="docs/screenshots/ios/15-saved-carts.png" alt="Saved carts" width="180" />
  <img src="docs/screenshots/ios/16-checkout.png" alt="Checkout" width="180" />
  <img src="docs/screenshots/ios/17-order-placed.png" alt="Order placed" width="180" />
</p>

#### Fleet and manuals

<p>
  <img src="docs/screenshots/ios/18-fleet-hub.png" alt="Fleet hub" width="180" />
  <img src="docs/screenshots/ios/19-machines.png" alt="Machines" width="180" />
  <img src="docs/screenshots/ios/20-machine-detail.png" alt="Machine detail" width="180" />
  <img src="docs/screenshots/ios/21-machine-manuals.png" alt="Machine manuals" width="180" />
  <img src="docs/screenshots/ios/22-manual-viewer.png" alt="Manual viewer" width="180" />
  <img src="docs/screenshots/ios/23-parts-catalogue.png" alt="Parts catalogue" width="180" />
  <img src="docs/screenshots/ios/24-ipc-part.png" alt="IPC part" width="180" />
  <img src="docs/screenshots/ios/25-electronic-manuals.png" alt="Electronic manuals" width="180" />
</p>

#### More

<p>
  <img src="docs/screenshots/ios/26-more.png" alt="More" width="180" />
  <img src="docs/screenshots/ios/27-my-account.png" alt="My account" width="180" />
  <img src="docs/screenshots/ios/28-orders.png" alt="Pending orders (empty)" width="180" />
</p>

#### Offline mode

<p>
  <img src="docs/screenshots/ios/29-offline-mode.png" alt="Offline mode" width="180" />
  <img src="docs/screenshots/ios/30-offline-cart.png" alt="Offline cart" width="180" />
  <img src="docs/screenshots/ios/31-order-queued.png" alt="Order saved offline" width="180" />
  <img src="docs/screenshots/ios/32-pending-orders.png" alt="Pending orders" width="180" />
</p>

### macOS

The desktop (macOS) build renders the same UI in a phone-sized window.


#### Getting started

<p>
  <img src="docs/screenshots/mac/01-welcome.png" alt="Welcome" width="180" />
  <img src="docs/screenshots/mac/02-sign-in.png" alt="Sign in" width="180" />
  <img src="docs/screenshots/mac/03-biometric.png" alt="Biometric" width="180" />
  <img src="docs/screenshots/mac/04-select-account.png" alt="Select account" width="180" />
</p>

#### Home

<p>
  <img src="docs/screenshots/mac/05-home.png" alt="Home" width="180" />
  <img src="docs/screenshots/mac/06-account-switcher.png" alt="Account switcher" width="180" />
  <img src="docs/screenshots/mac/07-language.png" alt="Language" width="180" />
  <img src="docs/screenshots/mac/08-notifications.png" alt="Notifications" width="180" />
  <img src="docs/screenshots/mac/09-search.png" alt="Search" width="180" />
</p>

#### Shop

<p>
  <img src="docs/screenshots/mac/10-shop.png" alt="Shop" width="180" />
  <img src="docs/screenshots/mac/11-shop-category.png" alt="Shop category" width="180" />
  <img src="docs/screenshots/mac/12-product-detail.png" alt="Product detail" width="180" />
  <img src="docs/screenshots/mac/13-product-added.png" alt="Product added" width="180" />
</p>

#### Cart and checkout

<p>
  <img src="docs/screenshots/mac/14-cart.png" alt="Cart" width="180" />
  <img src="docs/screenshots/mac/15-saved-carts.png" alt="Saved carts" width="180" />
  <img src="docs/screenshots/mac/16-checkout.png" alt="Checkout" width="180" />
  <img src="docs/screenshots/mac/17-order-placed.png" alt="Order placed" width="180" />
</p>

#### Fleet and manuals

<p>
  <img src="docs/screenshots/mac/18-fleet-hub.png" alt="Fleet hub" width="180" />
  <img src="docs/screenshots/mac/19-machines.png" alt="Machines" width="180" />
  <img src="docs/screenshots/mac/20-machine-detail.png" alt="Machine detail" width="180" />
  <img src="docs/screenshots/mac/21-machine-manuals.png" alt="Machine manuals" width="180" />
  <img src="docs/screenshots/mac/22-manual-viewer.png" alt="Manual viewer" width="180" />
  <img src="docs/screenshots/mac/23-parts-catalogue.png" alt="Parts catalogue" width="180" />
  <img src="docs/screenshots/mac/24-ipc-part.png" alt="IPC part" width="180" />
  <img src="docs/screenshots/mac/25-electronic-manuals.png" alt="Electronic manuals" width="180" />
</p>

#### More

<p>
  <img src="docs/screenshots/mac/26-more.png" alt="More" width="180" />
  <img src="docs/screenshots/mac/27-my-account.png" alt="My account" width="180" />
  <img src="docs/screenshots/mac/28-orders.png" alt="Pending orders (empty)" width="180" />
</p>

#### Offline mode

<p>
  <img src="docs/screenshots/mac/29-offline-mode.png" alt="Offline mode" width="180" />
  <img src="docs/screenshots/mac/30-offline-cart.png" alt="Offline cart" width="180" />
  <img src="docs/screenshots/mac/31-order-queued.png" alt="Order saved offline" width="180" />
  <img src="docs/screenshots/mac/32-pending-orders.png" alt="Pending orders" width="180" />
</p>
