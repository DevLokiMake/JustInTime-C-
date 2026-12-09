package com.justintime.app.system

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.justintime.app.R
import com.justintime.app.core.MessagePort

/**
 * Напоминание отправить сообщение. Приложение НЕ отправляет сообщение само: по нажатию на уведомление открывается
 * чат WhatsApp с готовым текстом, а отправляет его пользователь. Поэтому приложение не утверждает того, чего не знает.
 * Открывается ссылка wa.me: если WhatsApp не установлен, откроется браузер.
 */
class AndroidMessagePort(private val context: Context) : MessagePort {
    private val manager: NotificationManager = context.getSystemService(NotificationManager::class.java)

    init {
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.getString(R.string.notify_channel_messages), NotificationManager.IMPORTANCE_HIGH),
        )
    }

    override fun remind(taskId: String, title: String, recipient: String, text: String): Boolean {
        // Приложения, нацеленные на Android 12L и ниже (targetSdk 32), на Android 13 получают уведомления только после разрешения.
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }

        val link = Uri.parse("https://wa.me/$recipient?text=${Uri.encode(text)}")
        val open = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            Intent(Intent.ACTION_VIEW, link),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(context.getString(R.string.msg_tap_to_send))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()

        manager.notify(taskId.hashCode(), notification)
        return true
    }

    private companion object {
        const val CHANNEL_ID = "messages"
    }
}
