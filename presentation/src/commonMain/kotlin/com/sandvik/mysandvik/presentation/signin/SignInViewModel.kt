package com.sandvik.mysandvik.presentation.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.account.Account
import com.sandvik.mysandvik.domain.account.GetAccountsUseCase
import com.sandvik.mysandvik.domain.account.SelectAccountUseCase
import com.sandvik.mysandvik.domain.auth.AuthFailure
import com.sandvik.mysandvik.domain.auth.AuthResult
import com.sandvik.mysandvik.domain.auth.Credentials
import com.sandvik.mysandvik.domain.auth.EnableBiometricSignInUseCase
import com.sandvik.mysandvik.domain.auth.SignInUseCase
import com.sandvik.mysandvik.domain.auth.SignOutUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SignInStep { Splash, Welcome, Credentials, BiometricOffer, AccountSelection, Done }

enum class SignInError { InvalidCredentials, Unavailable }

data class SignInState(
    val step: SignInStep = SignInStep.Splash,
    val email: String = "anna.berg@southdeep.co.za",
    val password: String = "password123",
    val isLoading: Boolean = false,
    val error: SignInError? = null,
    val signedInAs: String = "",
    val accounts: List<Account> = emptyList(),
    val accountQuery: String = "",
    val selectedAccountId: String? = null,
) {
    val visibleAccounts: List<Account>
        get() = accounts.filter { it.name.contains(accountQuery.trim(), ignoreCase = true) }
    val selectedAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedAccountId }
}

sealed interface SignInEvent {
    data object SignInClicked : SignInEvent
    data class EmailChanged(val value: String) : SignInEvent
    data class PasswordChanged(val value: String) : SignInEvent
    data object CancelSignIn : SignInEvent
    data object SubmitCredentials : SignInEvent
    data object EnableBiometric : SignInEvent
    data object DeclineBiometric : SignInEvent
    data class AccountQueryChanged(val value: String) : SignInEvent
    data class AccountSelected(val id: String) : SignInEvent
    data object ContinueWithAccount : SignInEvent
    data object SignOut : SignInEvent
}

class SignInViewModel(
    private val signIn: SignInUseCase,
    private val enableBiometric: EnableBiometricSignInUseCase,
    private val getAccounts: GetAccountsUseCase,
    private val selectAccount: SelectAccountUseCase,
    private val signOut: SignOutUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()
    private var signInJob: Job? = null

    init {
        viewModelScope.launch {
            delay(SPLASH_MILLIS)
            _state.update { it.copy(step = SignInStep.Welcome) }
        }
    }

    fun onEvent(event: SignInEvent) {
        when (event) {
            SignInEvent.SignInClicked -> _state.update { it.copy(step = SignInStep.Credentials) }
            is SignInEvent.EmailChanged -> _state.update { it.copy(email = event.value, error = null) }
            is SignInEvent.PasswordChanged -> _state.update { it.copy(password = event.value, error = null) }
            SignInEvent.CancelSignIn -> {
                signInJob?.cancel()
                _state.update { it.copy(step = SignInStep.Welcome, isLoading = false, error = null) }
            }
            SignInEvent.SubmitCredentials -> submit()
            SignInEvent.EnableBiometric -> if (_state.value.step == SignInStep.BiometricOffer) {
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    enableBiometric()
                    toAccountSelection()
                }
            }
            SignInEvent.DeclineBiometric -> toAccountSelection()
            is SignInEvent.AccountQueryChanged -> _state.update { it.copy(accountQuery = event.value) }
            is SignInEvent.AccountSelected -> _state.update { it.copy(selectedAccountId = event.id) }
            SignInEvent.ContinueWithAccount -> continueWithAccount()
            SignInEvent.SignOut -> viewModelScope.launch {
                signOut()
                _state.update { SignInState(step = SignInStep.Welcome) }
            }
        }
    }

    private fun submit() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, error = null) }
        signInJob = viewModelScope.launch {
            val current = _state.value
            when (val result = signIn(Credentials(current.email, current.password))) {
                is AuthResult.Success ->
                    _state.update {
                        it.copy(isLoading = false, step = SignInStep.BiometricOffer, signedInAs = result.user.email)
                    }
                is AuthResult.Failure ->
                    _state.update { it.copy(isLoading = false, error = result.reason.toError()) }
            }
        }
    }

    private fun toAccountSelection() {
        viewModelScope.launch {
            val accounts = getAccounts()
            _state.update {
                it.copy(
                    step = SignInStep.AccountSelection,
                    isLoading = false,
                    accounts = accounts,
                    selectedAccountId = accounts.firstOrNull()?.id,
                )
            }
        }
    }

    private fun continueWithAccount() {
        val account = _state.value.selectedAccount ?: return
        viewModelScope.launch {
            selectAccount(account)
            _state.update { it.copy(step = SignInStep.Done) }
        }
    }

    private fun AuthFailure.toError() = when (this) {
        AuthFailure.InvalidCredentials -> SignInError.InvalidCredentials
        AuthFailure.Unavailable -> SignInError.Unavailable
    }

    private companion object {
        const val SPLASH_MILLIS = 1_500L
    }
}
