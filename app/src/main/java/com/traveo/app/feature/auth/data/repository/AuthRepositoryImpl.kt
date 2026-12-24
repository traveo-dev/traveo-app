package com.traveo.app.feature.auth.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.traveo.app.core.common.di.IoDispatcher
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.core.common.result.onSuccess
import com.traveo.app.core.datastore.SessionManager
import com.traveo.app.core.datastore.UserSession
import com.traveo.app.core.network.safeApiCall
import com.traveo.app.feature.auth.data.remote.AuthApi
import com.traveo.app.feature.auth.data.remote.dto.GoogleSignInRequest
import com.traveo.app.feature.auth.data.remote.dto.RequestOtpRequest
import com.traveo.app.feature.auth.data.remote.dto.VerifyOtpRequest
import com.traveo.app.feature.auth.data.remote.dto.toDomain
import com.traveo.app.feature.auth.domain.model.AuthSession
import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.model.OtpChannel
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AuthRepository {

    override val isLoggedIn: Flow<Boolean> = sessionManager.isLoggedIn

    override suspend fun requestPhoneOtp(
        dialCode: String,
        phoneNumber: String
    ): AppResult<OtpChallenge> = withContext(ioDispatcher) {
        val destination = "$dialCode $phoneNumber".trim()
        safeApiCall(json) {
            authApi.requestOtp(
                RequestOtpRequest(
                    identifier = destination,
                    type = "phone"
                )
            ).toDomain(OtpChannel.PHONE, destination)
        }
    }

    override suspend fun requestEmailOtp(email: String): AppResult<OtpChallenge> =
        withContext(ioDispatcher) {
            val trimmedEmail = email.trim()
            safeApiCall(json) {
                authApi.requestOtp(
                    RequestOtpRequest(
                        identifier = trimmedEmail,
                        type = "email"
                    )
                ).toDomain(OtpChannel.EMAIL, trimmedEmail)
            }
        }

    override suspend fun verifyOtp(
        challengeId: String,
        channel: OtpChannel,
        destination: String,
        code: String
    ): AppResult<AuthSession> = withContext(ioDispatcher) {
        safeApiCall(json) {
            authApi.verifyOtp(
                VerifyOtpRequest(
                    identifier = destination.trim(),
                    code = code.trim()
                )
            ).toDomain()
        }.onSuccess { persistSession(it) }
    }

    override suspend fun signInWithGoogle(idToken: String): AppResult<AuthSession> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                authApi.signInWithGoogle(GoogleSignInRequest(idToken = idToken)).toDomain()
            }.onSuccess { persistSession(it) }
        }

    override suspend fun signOut() {
        withContext(ioDispatcher) {
            runCatching { authApi.logout() }
            runCatching { FirebaseAuth.getInstance().signOut() }
            sessionManager.clearSession()
        }
    }

    private suspend fun persistSession(session: AuthSession) {
        sessionManager.saveSession(
            UserSession(
                accessToken = session.accessToken,
                userId = session.user.id,
                displayName = session.user.displayName,
                email = session.user.email,
                phoneNumber = session.user.phoneNumber
            )
        )
    }
}
