package com.traveo.app.feature.notifications.data.repository

import com.traveo.app.core.common.di.IoDispatcher
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.core.network.safeApiCall
import com.traveo.app.feature.notifications.data.remote.NotificationsApi
import com.traveo.app.feature.notifications.data.remote.dto.RegisterTokenRequest
import com.traveo.app.feature.notifications.data.remote.dto.SendTestNotificationRequest
import com.traveo.app.feature.notifications.data.remote.dto.toDomain
import com.traveo.app.feature.notifications.domain.model.NotificationFeed
import com.traveo.app.feature.notifications.domain.repository.NotificationsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class NotificationsRepositoryImpl @Inject constructor(
    private val notificationsApi: NotificationsApi,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : NotificationsRepository {

    override suspend fun getNotifications(): AppResult<NotificationFeed> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                notificationsApi.getNotifications().toDomain()
            }
        }

    override suspend fun registerToken(token: String): AppResult<Unit> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                notificationsApi.registerToken(RegisterTokenRequest(token = token))
                Unit
            }
        }

    override suspend fun markAsRead(id: String): AppResult<NotificationFeed> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                notificationsApi.markAsRead(id).toDomain()
            }
        }

    override suspend fun markAllAsRead(): AppResult<NotificationFeed> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                notificationsApi.markAllAsRead().toDomain()
            }
        }

    override suspend fun sendTestNotification(
        title: String?,
        body: String?
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            notificationsApi.sendTestNotification(
                SendTestNotificationRequest(title = title, body = body)
            ).message
        }
    }
}
