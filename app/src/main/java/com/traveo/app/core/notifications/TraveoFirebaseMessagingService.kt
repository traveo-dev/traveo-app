package com.traveo.app.core.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.traveo.app.core.datastore.SessionManager
import com.traveo.app.feature.notifications.domain.repository.NotificationsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TraveoFirebaseMessagingService : FirebaseMessagingService() {

    @Inject lateinit var notificationsRepository: NotificationsRepository
    @Inject lateinit var sessionManager: SessionManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            if (!sessionManager.getAccessToken().isNullOrBlank()) {
                notificationsRepository.registerToken(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "Traveo"
        val body = message.notification?.body ?: message.data["body"] ?: return
        NotificationHelper.showNotification(applicationContext, title, body)
    }
}
