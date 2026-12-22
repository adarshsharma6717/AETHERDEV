package com.sandvik.mysandvik.presentation.signin

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.auth.FakeBiometricAuth
import com.sandvik.mysandvik.data.mock.auth.InMemoryUserRepository
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun splashLeadsToWelcome() = runTest {
        val viewModel = signInViewModel()
        assertEquals(SignInStep.Splash, viewModel.state.value.step)

        advanceUntilIdle()

        assertEquals(SignInStep.Welcome, viewModel.state.value.step)
    }

    @Test
    fun signInWithValidCredentialsMovesOn() = runTest {
        val viewModel = signInViewModel()
        advanceUntilIdle()
        viewModel.onEvent(SignInEvent.SignInClicked)
        assertEquals(SignInStep.Credentials, viewModel.state.value.step)
        assertEquals("anna.berg@southdeep.co.za", viewModel.state.value.email)

        viewModel.onEvent(SignInEvent.SubmitCredentials)
        advanceUntilIdle()

        assertNull(viewModel.state.value.error)
        assertEquals(SignInStep.BiometricOffer, viewModel.state.value.step)
    }

    @Test
    fun cancellingSignInReturnsToWelcome() = runTest {
        val viewModel = signInViewModel()
        advanceUntilIdle()
        viewModel.onEvent(SignInEvent.SignInClicked)

        viewModel.onEvent(SignInEvent.CancelSignIn)

        assertEquals(SignInStep.Welcome, viewModel.state.value.step)
    }

    @Test
    fun cancellingMidSignInDiscardsTheResult() = runTest {
        val users = InMemoryUserRepository()
        val viewModel = signInViewModel(users = users)
        advanceUntilIdle()
        viewModel.onEvent(SignInEvent.SignInClicked)
        viewModel.onEvent(SignInEvent.SubmitCredentials)
        runCurrent()

        viewModel.onEvent(SignInEvent.CancelSignIn)
        advanceUntilIdle()

        assertEquals(SignInStep.Welcome, viewModel.state.value.step)
        assertEquals(false, viewModel.state.value.isLoading)
        assertEquals(null, users.currentUser.value)
    }

    @Test
    fun failedSignInShowsErrorAndCanBeRetried() = runTest {
        val viewModel = signInViewModel()
        advanceUntilIdle()
        viewModel.onEvent(SignInEvent.SignInClicked)
        viewModel.onEvent(SignInEvent.PasswordChanged("wrong"))

        viewModel.onEvent(SignInEvent.SubmitCredentials)
        advanceUntilIdle()

        assertEquals(SignInStep.Credentials, viewModel.state.value.step)
        assertEquals(SignInError.InvalidCredentials, viewModel.state.value.error)

        viewModel.onEvent(SignInEvent.PasswordChanged("password123"))
        assertNull(viewModel.state.value.error)
        viewModel.onEvent(SignInEvent.SubmitCredentials)
        advanceUntilIdle()

        assertEquals(SignInStep.BiometricOffer, viewModel.state.value.step)
    }

    private suspend fun kotlinx.coroutines.test.TestScope.atBiometricOffer(
        biometric: FakeBiometricAuth = FakeBiometricAuth(),
    ): SignInViewModel {
        val viewModel = signInViewModel(biometric)
        advanceUntilIdle()
        viewModel.onEvent(SignInEvent.SignInClicked)
        viewModel.onEvent(SignInEvent.SubmitCredentials)
        advanceUntilIdle()
        assertEquals(SignInStep.BiometricOffer, viewModel.state.value.step)
        return viewModel
    }

    @Test
    fun acceptingBiometricEnablesItAndMovesToAccountSelection() = runTest {
        val biometric = FakeBiometricAuth()
        val viewModel = atBiometricOffer(biometric)

        viewModel.onEvent(SignInEvent.EnableBiometric)
        advanceUntilIdle()

        assertTrue(biometric.isEnabled)
        assertEquals(SignInStep.AccountSelection, viewModel.state.value.step)
    }

    @Test
    fun decliningBiometricStillLetsTheUserIn() = runTest {
        val biometric = FakeBiometricAuth()
        val viewModel = atBiometricOffer(biometric)

        viewModel.onEvent(SignInEvent.DeclineBiometric)
        advanceUntilIdle()

        assertFalse(biometric.isEnabled)
        assertEquals(SignInStep.AccountSelection, viewModel.state.value.step)
    }

    @Test
    fun biometricThatCannotBeEnabledStillLetsTheUserIn() = runTest {
        val biometric = FakeBiometricAuth(enrolmentSucceeds = false)
        val viewModel = atBiometricOffer(biometric)

        viewModel.onEvent(SignInEvent.EnableBiometric)
        advanceUntilIdle()

        assertFalse(biometric.isEnabled)
        assertEquals(SignInStep.AccountSelection, viewModel.state.value.step)
    }

    private suspend fun kotlinx.coroutines.test.TestScope.atAccountSelection(
        accounts: InMemoryAccountRepository = InMemoryAccountRepository(),
        users: InMemoryUserRepository = InMemoryUserRepository(),
    ): SignInViewModel {
        val viewModel = signInViewModel(accounts = accounts, users = users)
        advanceUntilIdle()
        viewModel.onEvent(SignInEvent.SignInClicked)
        viewModel.onEvent(SignInEvent.SubmitCredentials)
        advanceUntilIdle()
        viewModel.onEvent(SignInEvent.DeclineBiometric)
        advanceUntilIdle()
        assertEquals(SignInStep.AccountSelection, viewModel.state.value.step)
        return viewModel
    }

    @Test
    fun accountSelectionListsTheUsersAccountsWithTheFirstSelected() = runTest {
        val viewModel = atAccountSelection()

        val state = viewModel.state.value
        assertEquals(listOf("South Deep Gold Mine", "Mponeng Operations"), state.visibleAccounts.map { it.name })
        assertEquals("South Deep Gold Mine", state.selectedAccount?.name)
        assertEquals("anna.berg@southdeep.co.za", state.signedInAs)
    }

    @Test
    fun selectingAnotherAccountChangesTheSelection() = runTest {
        val viewModel = atAccountSelection()
        val mponeng = viewModel.state.value.visibleAccounts.first { it.name == "Mponeng Operations" }

        viewModel.onEvent(SignInEvent.AccountSelected(mponeng.id))

        assertEquals("Mponeng Operations", viewModel.state.value.selectedAccount?.name)
    }

    @Test
    fun searchNarrowsTheAccountList() = runTest {
        val viewModel = atAccountSelection()

        viewModel.onEvent(SignInEvent.AccountQueryChanged("mpon"))

        assertEquals(listOf("Mponeng Operations"), viewModel.state.value.visibleAccounts.map { it.name })
    }

    @Test
    fun continuingActivatesTheSelectedAccountAndFinishesSignIn() = runTest {
        val accounts = InMemoryAccountRepository()
        val viewModel = atAccountSelection(accounts)
        val mponeng = viewModel.state.value.visibleAccounts.first { it.name == "Mponeng Operations" }
        viewModel.onEvent(SignInEvent.AccountSelected(mponeng.id))

        viewModel.onEvent(SignInEvent.ContinueWithAccount)
        advanceUntilIdle()

        assertEquals(SignInStep.Done, viewModel.state.value.step)
        assertEquals("Mponeng Operations", accounts.currentAccount.value?.name)
    }

    @Test
    fun signingOutReturnsToWelcomeAndForgetsTheUser() = runTest {
        val users = InMemoryUserRepository()
        val viewModel = atAccountSelection(users = users)
        assertEquals("anna.berg@southdeep.co.za", users.currentUser.value?.email)

        viewModel.onEvent(SignInEvent.SignOut)
        advanceUntilIdle()

        assertEquals(SignInStep.Welcome, viewModel.state.value.step)
        assertNull(users.currentUser.value)
    }
}
