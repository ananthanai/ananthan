package com.example.myapp.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.myapp.MainActivity
import com.example.myapp.R
import com.example.myapp.data.HealthReport

object NotificationHelper {

    private const val CHANNEL_CRITICAL = "health_critical"
    private const val CHANNEL_CAUTION = "health_caution"
    private const val NOTIFICATION_ID_ALERT = 2001

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            NotificationChannel(
                CHANNEL_CRITICAL,
                "Critical Health Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent notifications for critical health values requiring immediate attention"
                enableVibration(true)
                manager.createNotificationChannel(this)
            }

            NotificationChannel(
                CHANNEL_CAUTION,
                "Health Cautions",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for health values that need monitoring"
                manager.createNotificationChannel(this)
            }
        }
    }

    fun notifyIfNeeded(context: Context, report: HealthReport) {
        val analysis = HealthAnalyzer.analyze(report)
        if (analysis.overallSeverity == HealthAnalyzer.Severity.NORMAL) return

        val isCritical = analysis.overallSeverity == HealthAnalyzer.Severity.CRITICAL
        val channel = if (isCritical) CHANNEL_CRITICAL else CHANNEL_CAUTION
        val title = if (isCritical) "⚠️ CRITICAL Health Alert!" else "⚕️ Health Values Need Attention"
        val body = analysis.alerts.take(3).joinToString("\n")

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (isCritical) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID_ALERT, notification)
    }
}
