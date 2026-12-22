package com.sandvik.mysandvik.data.mock

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.auth.FakeAuthProvider
import com.sandvik.mysandvik.data.mock.auth.FakeBiometricAuth
import com.sandvik.mysandvik.data.mock.auth.InMemoryUserRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryCartRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryOrderRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryPendingOrderRepository
import com.sandvik.mysandvik.data.mock.connectivity.FakeConnectivityMonitor
import com.sandvik.mysandvik.data.mock.cart.InMemoryQuoteRequestRepository
import com.sandvik.mysandvik.data.mock.device.FakeBarcodeScanner
import com.sandvik.mysandvik.data.mock.device.FakeLocationProvider
import com.sandvik.mysandvik.data.mock.fleet.InMemoryFleetRepository
import com.sandvik.mysandvik.data.mock.home.InMemoryHomeRepository
import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.data.mock.shop.InMemoryShopRepository
import com.sandvik.mysandvik.data.mock.notifications.InMemoryNotificationRepository
import com.sandvik.mysandvik.domain.account.AccountRepository
import com.sandvik.mysandvik.domain.auth.AuthProvider
import com.sandvik.mysandvik.domain.auth.BiometricAuth
import com.sandvik.mysandvik.domain.auth.UserRepository
import com.sandvik.mysandvik.domain.cart.CartRepository
import com.sandvik.mysandvik.domain.cart.OrderRepository
import com.sandvik.mysandvik.domain.cart.PendingOrderRepository
import com.sandvik.mysandvik.domain.cart.QuoteRequestRepository
import com.sandvik.mysandvik.domain.connectivity.ConnectivityMonitor
import com.sandvik.mysandvik.domain.connectivity.ConnectivitySimulator
import com.sandvik.mysandvik.domain.device.BarcodeScanner
import com.sandvik.mysandvik.domain.device.LocationProvider
import com.sandvik.mysandvik.domain.fleet.FleetRepository
import com.sandvik.mysandvik.domain.home.HomeRepository
import com.sandvik.mysandvik.domain.language.LanguageRepository
import com.sandvik.mysandvik.domain.notifications.NotificationPublisher
import com.sandvik.mysandvik.domain.notifications.NotificationRepository
import com.sandvik.mysandvik.domain.shop.ShopRepository
import org.koin.dsl.module

/** Binds mock implementations of the domain repositories. Swap this module to connect a real data source. */
val mockDataModule = module {
    single<AuthProvider> { FakeAuthProvider() }
    single<BiometricAuth> { FakeBiometricAuth() }
    single<BarcodeScanner> { FakeBarcodeScanner() }
    single<LocationProvider> { FakeLocationProvider() }
    single<UserRepository> { InMemoryUserRepository() }
    single<AccountRepository> { InMemoryAccountRepository() }
    single<HomeRepository> { InMemoryHomeRepository() }
    single<LanguageRepository> { InMemoryLanguageRepository() }
    single<ShopRepository> { InMemoryShopRepository() }
    single<FleetRepository> { InMemoryFleetRepository() }
    single<CartRepository> { InMemoryCartRepository() }
    single<OrderRepository> { InMemoryOrderRepository() }
    single<PendingOrderRepository> { InMemoryPendingOrderRepository() }
    single { FakeConnectivityMonitor() }
    single<ConnectivityMonitor> { get<FakeConnectivityMonitor>() }
    single<ConnectivitySimulator> { get<FakeConnectivityMonitor>() }
    single<QuoteRequestRepository> { InMemoryQuoteRequestRepository() }
    single { InMemoryNotificationRepository() }
    single<NotificationRepository> { get<InMemoryNotificationRepository>() }
    single<NotificationPublisher> { get<InMemoryNotificationRepository>() }
}
