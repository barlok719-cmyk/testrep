package icq.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import icq.MainActivity

/**
 * Local notifications (no push server). Works when the process is alive but UI is not visible.
 * Full RuStore Push requires project_id in RuStore Console + pushclient SDK.
 */
class AndroidMessageNotifier(
    context: Context,
) : MessageNotifier {

    private val app = context.applicationContext
    private val channelId = "zombiq_messages"

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = app.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                channelId,
                "Сообщения ZombiQ",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Входящие сообщения"
                enableVibration(true)
            }
            mgr?.createNotificationChannel(channel)
        }
    }

    override fun notifyIncoming(contactId: String, contactName: String, text: String) {
        if (AppForeground.isForeground) return
        if (Build.VERSION.SDK_INT >= 33) {
            val ok = ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!ok) return
        }
        val open = Intent(app, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_CONTACT_ID, contactId)
        }
        val pi = PendingIntent.getActivity(
            app,
            contactId.hashCode(),
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val preview = text.trim().let { if (it.length > 120) it.take(117) + "…" else it }
        val notification = NotificationCompat.Builder(app, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle(contactName.ifBlank { contactId })
            .setContentText(preview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(preview))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setOnlyAlertOnce(false)
            .build()
        try {
            NotificationManagerCompat.from(app).notify(NOTIF_BASE + contactId.hashCode().and(0xffff), notification)
        } catch (_: SecurityException) {
            // permission revoked at runtime
        }
    }

    override fun cancelAll() {
        NotificationManagerCompat.from(app).cancelAll()
    }

    companion object {
        const val EXTRA_CONTACT_ID = "zombiq_contact_id"
        private const val NOTIF_BASE = 41000
    }
}
