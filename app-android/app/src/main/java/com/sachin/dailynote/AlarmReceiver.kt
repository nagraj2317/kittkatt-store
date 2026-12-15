package com.sachin.dailynote

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(ctx: Context, intent: Intent) {
        val p = Prefs(ctx)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        // already written today, or user said stop today: no notification
        if (NoteDb(ctx).byDate(today) != null || p.stopDate == today) {
            AlarmScheduler.schedule(ctx)
            return
        }

        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val chId = "daily_note_alarm_v2"
        val sound = android.net.Uri.parse("android.resource://" + ctx.packageName + "/" + R.raw.note_chime)

        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(chId, "Daily note", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "Daily reminder to write your note"
            ch.lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            ch.setSound(sound, AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build())
            ch.enableVibration(true)
            nm.createNotificationChannel(ch)
        }

        val open = Intent(ctx, ReminderActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(ctx, 2001, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val snoozePi = PendingIntent.getBroadcast(ctx, 2002, Intent(ctx, SnoozeReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val stopPi = PendingIntent.getBroadcast(ctx, 2003, Intent(ctx, StopReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val n = NotificationCompat.Builder(ctx, chId)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle(T.s(p.lang, "q_main"))
            .setContentText(T.s(p.lang, "reminder_body"))
            .setStyle(NotificationCompat.BigTextStyle().bigText(T.s(p.lang, "reminder_body")))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(sound)
            .setAutoCancel(true)
            .setFullScreenIntent(openPi, true)
            .setContentIntent(openPi)
            .addAction(0, T.s(p.lang, "write_now"), openPi)
            .addAction(0, T.s(p.lang, "later_30"), snoozePi)
            .addAction(0, T.s(p.lang, "stop_today"), stopPi)
            .build()

        nm.notify(1001, n)

        // nag loop: 15, 30, 45, 60 minutes, up to 5 times a day
        val count = p.nagCount(today)
        if (count < 5) {
            AlarmScheduler.scheduleNag(ctx, 15 * (count + 1))
            p.setNag(today, count + 1)
        }
        AlarmScheduler.schedule(ctx)
    }
}
