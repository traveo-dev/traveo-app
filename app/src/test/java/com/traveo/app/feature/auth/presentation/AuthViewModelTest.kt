package com.traveo.app.feature.auth.presentation

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.auth.domain.model.AuthSession
import com.traveo.app.feature.auth.domain.model.AuthUser
import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.model.OtpChannel
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import com.traveo.app.feature.auth.domain.usecase.RequestEmailOtpUseCase
import com.traveo.app.feature.auth.domain.usecase.RequestPhoneOtpUseCase
import com.traveo.app.feature.auth.domain.usecase.SignInWithGoogleUseCase
import com.traveo.app.feature.auth.domain.usecase.SignOutUseCase
import com.traveo.app.feature.auth.domain.usecase.VerifyOtpUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeAuthRepository()
        viewModel = AuthViewModel(
            requestPhoneOtpUseCase = RequestPhoneOtpUseCase(fakeRepository),
            requestEmailOtpUseCase = RequestEmailOtpUseCase(fakeRepository),
            verifyOtpUseCase = VerifyOtpUseCase(fakeRepository),
            signInWithGoogleUseCase = SignInWithGoogleUseCase(fakeRepository),
            signOutUseCase = SignOutUseCase(fakeRepository),
            authRepository = fakeRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `requestPhoneOtp with invalid phone sets error message`() = runTest {
        viewModel.requestPhoneOtp("+1", "123")
        advanceUntilIdle()

        assertEquals("Please enter a valid phone number.", viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.pendingChallenge)
    }

    @Test
    fun `requestPhoneOtp with valid phone stores challenge and navigates to OTP`() = runTest {
        viewModel.requestPhoneOtp("+1", "5551234567")
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertNotNull(viewModel.uiState.value.pendingChallenge)
        assertEquals(AuthUiEvent.NavigateToOtp(OtpChannel.PHONE), viewModel.events.first())
    }

    @Test
    fun `requestEmailOtp with invalid email sets error message`() = runTest {
        viewModel.requestEmailOtp("not-an-email")
        advanceUntilIdle()

        assertEquals("Please enter a valid email address.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `verifyOtp with valid challenge and code navigates to home`() = runTest {
        viewModel.requestEmailOtp("alex@traveo.com")
        advanceUntilIdle()
        assertEquals(AuthUiEvent.NavigateToOtp(OtpChannel.EMAIL), viewModel.events.first())

        viewModel.verifyOtp("123456")
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.pendingChallenge)
        assertEquals(AuthUiEvent.NavigateToHome, viewModel.events.first())
    }

    @Test
    fun `verifyOtp with repository error surfaces error message`() = runTest {
        fakeRepository.verifyError = AppResult.Error("Invalid verification code.", code = 400)
        viewModel.requestEmailOtp("alex@traveo.com")
        advanceUntilIdle()
        viewModel.events.first()

        viewModel.verifyOtp("000000")
        advanceUntilIdle()

        assertEquals("Invalid verification code.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `signInWithGoogle navigates to home on success`() = runTest {
        viewModel.signInWithGoogle()
        advanceUntilIdle()

        assertEquals(AuthUiEvent.NavigateToHome, viewModel.events.first())
    }

    private class FakeAuthRepository : AuthRepository {
        override val isLoggedIn: Flow<Boolean> = flowOf(false)
        var verifyError: AppResult.Error? = null

        override suspend fun requestPhoneOtp(
            dialCode: String,
            phoneNumber: String
        ): AppResult<OtpChallenge> = AppResult.Success(
            OtpChallenge(
                challengeId = "chl_phone",
                destination = "$dialCode $phoneNumber",
                channel = OtpChannel.PHONE,
                resendCooldownSeconds = 39
            )
        )

        override suspend fun requestEmailOtp(email: String): AppResult<OtpChallenge> =
            AppResult.Success(
                OtpChallenge(
                    challengeId = "chl_email",
                    destination = email,
                    channel = OtpChannel.EMAIL,
                    resendCooldownSeconds = 39
                )
            )

        override suspend fun verifyOtp(
            challengeId: String,
            channel: OtpChannel,
            destination: String,
            code: String
        ): AppResult<AuthSession> {
            verifyError?.let { return it }
            return AppResult.Success(
                AuthSession(
                    accessToken = "token_123",
                    user = AuthUser(id = "usr_1", displayName = "Alex", email = destination)
                )
            )
        }

        override suspend fun signInWithGoogle(idToken: String): AppResult<AuthSession> =
            AppResult.Success(
                AuthSession(
                    accessToken = "google_token",
                    user = AuthUser(id = "usr_g", displayName = "Alex")
                )
            )

        override suspend fun signOut() = Unit
    }
}
