package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.NotificationSeverity
import com.example.data.SafetyNotification

object SafetyAlertNotifier {
    private const val CHANNEL_ID = "k3_qmgp_realtime_alerts"
    private const val CHANNEL_NAME = "Peringatan Real-Time K3 QM-GP"
    private const val CHANNEL_DESC = "Notifikasi langsung sumber bahaya dan kondisi karyawan PT. TTRI"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postAlert(context: Context, notification: SafetyNotification) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val priority = when (notification.severityEnum) {
            NotificationSeverity.KRITIS -> NotificationCompat.PRIORITY_MAX
            NotificationSeverity.PERINGATAN -> NotificationCompat.PRIORITY_HIGH
            NotificationSeverity.INFO -> NotificationCompat.PRIORITY_DEFAULT
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_k3)
            .setContentTitle(notification.title)
            .setContentText(notification.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.message))
            .setPriority(priority)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(
                notification.id.hashCode(),
                builder.build()
            )
        } catch (_: SecurityException) {
            // Permission revoked concurrently; ignore safely.
        }
    }
}
