package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AgreementEntity
import com.example.data.Formatters

object NotificationHelper {
    private const val CHANNEL_ID = "agreement_expiry_channel"
    private const val NOTIFICATION_ID = 1015

    fun hasPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    fun showExpiryReminderIfNeeded(context: Context, expiringSoon: List<AgreementEntity>) {
        if (expiringSoon.isEmpty() || !hasPermission(context)) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Agreement Expiry Reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Alerts for farmer agreements expiring in the next 15 days."
            }
            manager.createNotificationChannel(channel)
        }

        val first = expiringSoon.first()
        val days = Formatters.daysUntil(first.expiry) ?: 0
        val daysText = if (days == 0) "today" else "in $days days"
        val body = if (expiringSoon.size == 1) {
            "${first.name}'s agreement expires $daysText (${Formatters.formatDate(first.expiry)})."
        } else {
            "${expiringSoon.size} agreements expiring soon — next: ${first.name} ($daysText)."
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Coconut Traders – Agreement Reminders")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }
}
