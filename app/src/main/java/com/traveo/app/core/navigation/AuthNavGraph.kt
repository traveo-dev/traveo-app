package com.traveo.app.core.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.traveo.app.feature.auth.presentation.AuthUiState
import com.traveo.app.feature.auth.presentation.AuthViewModel
import com.traveo.app.feature.auth.presentation.login.EmailLoginScreen
import com.traveo.app.feature.auth.presentation.login.LoginScreen
import com.traveo.app.feature.auth.presentation.otp.OtpScreen
import com.traveo.app.feature.auth.presentation.otp.OtpType
import com.traveo.app.feature.auth.presentation.welcome.WelcomeScreen

@Composable
fun AuthRouteContent(
    destination: TraveoDestination,
    navigator: TraveoNavigator,
    authViewModel: AuthViewModel,
    authUiState: AuthUiState,
    onPopBack: () -> Unit
) {
    val context = LocalContext.current

    fun openInfoUrl() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://traveo.com"))
        context.startActivity(intent)
    }

    when (destination) {
        TraveoDestination.Welcome -> {
            WelcomeScreen(
                isLoading = authUiState.isLoading,
                onSignInClick = {
                    authViewModel.clearError()
                    navigator.navigateTo(TraveoDestination.LoginPhone)
                },
                onEmailSignInClick = {
                    authViewModel.clearError()
                    navigator.navigateTo(TraveoDestination.LoginEmail)
                },
                onGoogleSignInClick = { authViewModel.signInWithGoogle() },
                onGoogleTokenReceived = { idToken ->
                    authViewModel.signInWithGoogle(idToken)
                }
            )
        }
        TraveoDestination.LoginPhone -> {
            LoginScreen(
                isLoading = authUiState.isLoading,
                errorMessage = authUiState.errorMessage,
                onBackClick = onPopBack,
                onInfoClick = ::openInfoUrl,
                onContinueClick = { dialCode, phoneNumber ->
                    authViewModel.requestPhoneOtp(dialCode, phoneNumber)
                },
                onGoogleSignInClick = { authViewModel.signInWithGoogle() },
                onGoogleTokenReceived = { idToken ->
                    authViewModel.signInWithGoogle(idToken)
                },
                onEmailSignInClick = {
                    authViewModel.clearError()
                    navigator.navigateTo(TraveoDestination.LoginEmail)
                }
            )
        }
        TraveoDestination.LoginEmail -> {
            EmailLoginScreen(
                isLoading = authUiState.isLoading,
                errorMessage = authUiState.errorMessage,
                onBackClick = onPopBack,
                onInfoClick = ::openInfoUrl,
                onContinueClick = { email ->
                    authViewModel.requestEmailOtp(email)
                },
                onGoogleSignInClick = { authViewModel.signInWithGoogle() },
                onGoogleTokenReceived = { idToken ->
                    authViewModel.signInWithGoogle(idToken)
                },
                onPhoneSignInClick = {
                    authViewModel.clearError()
                    navigator.navigateTo(TraveoDestination.LoginPhone)
                }
            )
        }
        TraveoDestination.OtpPhone -> {
            OtpScreen(
                otpType = OtpType.PHONE,
                destination = authUiState.pendingChallenge?.destination,
                isLoading = authUiState.isLoading,
                errorMessage = authUiState.errorMessage,
                onBackClick = onPopBack,
                onInfoClick = ::openInfoUrl,
                onResendClick = { authViewModel.resendOtp() },
                onContinueClick = { otpCode ->
                    authViewModel.verifyOtp(otpCode)
                }
            )
        }
        TraveoDestination.OtpEmail -> {
            OtpScreen(
                otpType = OtpType.EMAIL,
                destination = authUiState.pendingChallenge?.destination,
                isLoading = authUiState.isLoading,
                errorMessage = authUiState.errorMessage,
                onBackClick = onPopBack,
                onInfoClick = ::openInfoUrl,
                onResendClick = { authViewModel.resendOtp() },
                onContinueClick = { otpCode ->
                    authViewModel.verifyOtp(otpCode)
                }
            )
        }
        else -> Unit
    }
}
