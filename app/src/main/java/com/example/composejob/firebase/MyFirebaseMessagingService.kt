package com.example.composejob.firebase

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.composejob.MainActivity
import com.example.composejob.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        const val TAG = "MyFirebaseMessagingService"
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "onMessageReceived: Data: ${remoteMessage.data}")

        val title = remoteMessage.data["title"]
        val body = remoteMessage.data["body"]
        val type = remoteMessage.data["type"]

        if (title != null && body != null && type != null) {
            Log.d(TAG, "Notification type: $type")
            when (type) {
                "chat" -> {
                    val chatId = remoteMessage.data["chatId"]
                    sendNotification(title, body, MainActivity::class.java, chatId)
                }
                "request" -> {
                    val requestId = remoteMessage.data["requestId"]
                    sendNotification(title, body, MainActivity::class.java, requestId)
                }
                else -> {
                    Log.w(TAG, "onMessageReceived: Missing notification data")
                    sendNotification(title, body, MainActivity::class.java, null)
                }
            }
        }
    }

    private fun sendNotification(title: String?, message: String?, activityClass: Class<*>, id: String?) {
        Log.d(TAG, "sendNotification: title: $title, message: $message, activityClass: ${activityClass.simpleName}, id: $id")
        val intent = Intent(this, activityClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            id?.let { putExtra("id", it) }
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)

        val channelId = "default_channel"  // Create a notification channel
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        val channel = NotificationChannel(
            channelId,
            "Default Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(channel)

        notificationManager.notify(0, notificationBuilder.build())
    }
}