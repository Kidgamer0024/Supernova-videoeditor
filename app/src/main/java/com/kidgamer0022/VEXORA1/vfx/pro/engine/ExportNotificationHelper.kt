package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kidgamer0022.VEXORA1.vfx.pro.R

object ExportNotificationHelper {
    private const val TAG = "ExportNotification"
    const val CHANNEL_ID = "vexora_project_export"
    private const val NOTIFICATION_BASE_ID = 7400

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.export_notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.export_notification_channel_desc)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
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

    @SuppressLint("MissingPermission")
    fun showProjectExportedNotification(
        context: Context,
        projectTitle: String,
        displayLocation: String,
        shareUri: Uri? = null
    ): Boolean {
        val appContext = context.applicationContext
        ensureChannel(appContext)
        if (!hasNotificationPermission(appContext)) {
            Log.d(TAG, "POST_NOTIFICATIONS not granted; skipping system export notification.")
            return false
        }

        val notificationManager = NotificationManagerCompat.from(appContext)
        val launchIntent = if (shareUri != null) {
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(shareUri, "video/mp4")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
                ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP) }
        }
        val contentIntent = launchIntent?.let { intent ->
            PendingIntent.getActivity(
                appContext,
                projectTitle.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val title = appContext.getString(R.string.export_notification_title)
        val cleanProjectName = projectTitle.ifBlank { "Untitled Project" }
        val body = appContext.getString(
            R.string.export_notification_body,
            cleanProjectName,
            displayLocation.ifBlank { "Movies/VEXORA" }
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_export_done)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .apply {
                if (contentIntent != null) {
                    setContentIntent(contentIntent)
                }
            }
            .build()

        return runCatching {
            val id = NOTIFICATION_BASE_ID + ((projectTitle.hashCode() and 0x7FFF) % 500)
            notificationManager.notify(id, notification)
            true
        }.onFailure { err ->
            Log.w(TAG, "Failed to post export notification: ${err.message}")
        }.getOrDefault(false)
    }
}
