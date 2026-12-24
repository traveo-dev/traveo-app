package com.traveo.app.feature.notifications.data.remote

import com.traveo.app.feature.auth.data.remote.dto.MessageResponse
import com.traveo.app.feature.notifications.data.remote.dto.NotificationsResponse
import com.traveo.app.feature.notifications.data.remote.dto.RegisterTokenRequest
import com.traveo.app.feature.notifications.data.remote.dto.SendTestNotificationRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface NotificationsApi {
    @GET("notifications")
    suspend fun getNotifications(): NotificationsResponse

    @POST("notifications/token")
    suspend fun registerToken(@Body request: RegisterTokenRequest): MessageResponse

    @PATCH("notifications/{id}/read")
    suspend fun markAsRead(@Path("id") id: String): NotificationsResponse

    @PATCH("notifications/read-all")
    suspend fun markAllAsRead(): NotificationsResponse

    @POST("notifications/test")
    suspend fun sendTestNotification(@Body request: SendTestNotificationRequest): MessageResponse
}
