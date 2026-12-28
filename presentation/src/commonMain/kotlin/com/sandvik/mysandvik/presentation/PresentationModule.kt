package com.sandvik.mysandvik.presentation

import com.sandvik.mysandvik.domain.account.GetAccountsUseCase
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.account.SelectAccountUseCase
import com.sandvik.mysandvik.domain.auth.EnableBiometricSignInUseCase
import com.sandvik.mysandvik.domain.auth.SignInUseCase
import com.sandvik.mysandvik.domain.auth.SignOutUseCase
import com.sandvik.mysandvik.domain.cart.AddPartToCartUseCase
import com.sandvik.mysandvik.domain.cart.AddToCartUseCase
import com.sandvik.mysandvik.domain.cart.ObserveCartUseCase
import com.sandvik.mysandvik.domain.cart.DeletePendingOrderUseCase
import com.sandvik.mysandvik.domain.cart.ObservePendingOrdersUseCase
import com.sandvik.mysandvik.domain.cart.PlaceOrderUseCase
import com.sandvik.mysandvik.domain.cart.SendPendingOrdersUseCase
import com.sandvik.mysandvik.domain.auth.ObserveCurrentUserUseCase
import com.sandvik.mysandvik.domain.connectivity.ObserveConnectivityUseCase
import com.sandvik.mysandvik.domain.connectivity.SetConnectivityUseCase
import com.sandvik.mysandvik.domain.search.SearchUseCase
import com.sandvik.mysandvik.presentation.more.MoreViewModel
import com.sandvik.mysandvik.presentation.search.SearchViewModel
import com.sandvik.mysandvik.domain.cart.RemoveFromCartUseCase
import com.sandvik.mysandvik.domain.cart.SubmitQuoteRequestUseCase
import com.sandvik.mysandvik.domain.cart.ChangeCartQuantityUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachineUseCase
import com.sandvik.mysandvik.domain.fleet.GetFleetSummaryUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachinesUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualContentUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualsUseCase
import com.sandvik.mysandvik.domain.fleet.GetPartsUseCase
import com.sandvik.mysandvik.domain.home.GetHomeSummaryUseCase
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.language.SetLanguageUseCase
import com.sandvik.mysandvik.domain.notifications.MarkAllNotificationsReadUseCase
import com.sandvik.mysandvik.domain.notifications.MarkNotificationReadUseCase
import com.sandvik.mysandvik.domain.notifications.ObserveNotificationsUseCase
import com.sandvik.mysandvik.domain.notifications.PublishNotificationUseCase
import com.sandvik.mysandvik.domain.shop.GetProductCategoriesUseCase
import com.sandvik.mysandvik.domain.shop.GetProductUseCase
import com.sandvik.mysandvik.domain.shop.GetProductsUseCase
import com.sandvik.mysandvik.presentation.cart.CartViewModel
import com.sandvik.mysandvik.presentation.fleet.FleetViewModel
import com.sandvik.mysandvik.presentation.home.HomeViewModel
import com.sandvik.mysandvik.presentation.shop.ShopViewModel
import com.sandvik.mysandvik.presentation.notifications.NotificationsViewModel
import com.sandvik.mysandvik.presentation.shell.ShellViewModel
import com.sandvik.mysandvik.presentation.signin.SignInViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    factoryOf(::SignInUseCase)
    factoryOf(::EnableBiometricSignInUseCase)
    factoryOf(::GetAccountsUseCase)
    factoryOf(::SelectAccountUseCase)
    factoryOf(::SignOutUseCase)
    factoryOf(::ObserveCurrentAccountUseCase)
    factoryOf(::GetHomeSummaryUseCase)
    factoryOf(::ObserveLanguageUseCase)
    factoryOf(::SetLanguageUseCase)
    factoryOf(::ObserveNotificationsUseCase)
    factoryOf(::MarkNotificationReadUseCase)
    factoryOf(::MarkAllNotificationsReadUseCase)
    factoryOf(::PublishNotificationUseCase)
    factoryOf(::GetProductCategoriesUseCase)
    factoryOf(::GetProductsUseCase)
    factoryOf(::GetProductUseCase)
    factoryOf(::ObserveCartUseCase)
    factoryOf(::AddToCartUseCase)
    factoryOf(::ChangeCartQuantityUseCase)
    factoryOf(::RemoveFromCartUseCase)
    factoryOf(::PlaceOrderUseCase)
    factoryOf(::SubmitQuoteRequestUseCase)
    viewModelOf(::CartViewModel)
    factoryOf(::GetMachinesUseCase)
    factoryOf(::GetFleetSummaryUseCase)
    factoryOf(::GetMachineUseCase)
    factoryOf(::GetManualsUseCase)
    factoryOf(::GetManualContentUseCase)
    factoryOf(::GetPartsUseCase)
    factoryOf(::AddPartToCartUseCase)
    viewModelOf(::FleetViewModel)
    factoryOf(::ObserveCurrentUserUseCase)
    factoryOf(::ObserveConnectivityUseCase)
    factoryOf(::SetConnectivityUseCase)
    factoryOf(::ObservePendingOrdersUseCase)
    factoryOf(::DeletePendingOrderUseCase)
    // One instance, so sending Pending Orders is serialised.
    singleOf(::SendPendingOrdersUseCase)
    factoryOf(::SearchUseCase)
    viewModelOf(::SearchViewModel)
    viewModelOf(::MoreViewModel)
    viewModelOf(::ShellViewModel)
    viewModelOf(::ShopViewModel)
    viewModelOf(::NotificationsViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SignInViewModel)
}
