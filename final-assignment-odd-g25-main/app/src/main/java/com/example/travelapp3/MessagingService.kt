package com.example.travelapp3

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.example.travelapp3.data.notifications
import com.example.travelapp3.model.Notification
import com.example.travelapp3.model.NotificationType
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.time.LocalDateTime
import kotlin.random.Random

class MessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("MessagingService", "Received message: $remoteMessage")
        sendNotification(remoteMessage)

        notifications.add(
            Notification(
                id = notifications.size,
                timestamp = LocalDateTime.now(),
                type = NotificationType.ReviewReceived, //FIXME
                message = remoteMessage.data["title"] ?: "Notifica",
                recipient = loggedUser!!,
                sender = null,
                relatedProposal = null,
                isRead = false,
                deepLink = remoteMessage.data["deeplink"] ?: ""
            )
        )
    }

    private fun sendNotification(message: RemoteMessage) {
        val deepLinkUrl = message.data["deeplink"]

        val intent = if (!deepLinkUrl.isNullOrEmpty()) {
            Intent(Intent.ACTION_VIEW, deepLinkUrl.toUri()).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        } else {
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            FLAG_IMMUTABLE
        )

        val channelId = "1" //FIXME

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setContentTitle(message.data["title"] ?: "Notifica")
            .setContentText(message.data["body"] ?: "Hai ricevuto una nuova notifica")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Prova Notifiche", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }

        manager.notify(Random.nextInt(), notificationBuilder.build())
    }
}