package com.sachin.dailynote

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(ctx: Context, intent: Intent) {
        val p = Prefs(ctx)
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val chId = "daily_note_alarm_v2"

        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(chId, "Daily note", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "Daily reminder to write your note"
            ch.lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            ch.setSound(
                android.net.Uri.parse("android.resource://" + ctx.packageName + "/" + R.raw.note_chime),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            ch.enableVibration(true)
            nm.createNotificationChannel(ch)
        }

        val open = Intent(ctx, ReminderActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("from_alarm", true)
        }
        val openPi = PendingIntent.getActivity(
            ctx, 2001, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snooze = Intent(ctx, SnoozeReceiver::class.java)
        val snoozePi = PendingIntent.getBroadcast(
            ctx, 2002, snooze,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val n = NotificationCompat.Builder(ctx, chId)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setSound(android.net.Uri.parse("android.resource://" + ctx.packageName + "/" + R.raw.note_chime))
            .setContentTitle(T.s(p.lang, "q_main"))
            .setContentText(T.s(p.lang, "onboard_time"))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setOngoing(false)
            .setFullScreenIntent(openPi, true)
            .setContentIntent(openPi)
            .addAction(0, T.s(p.lang, "mic"), openPi)
            .addAction(0, "30 min", snoozePi)
            .build()

        nm.notify(1001, n)
        AlarmScheduler.schedule(ctx)
    }
}
