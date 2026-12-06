package com.example.habits

import android.Manifest
import android.app.AlarmManager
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
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object DailyReminderScheduler {
  const val CHANNEL_ID = "woodland_daily_reminder"
  private const val NOTIFICATION_ID = 4102
  private const val REQUEST_CODE = 4103

  fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            "Promemoria di studio",
            NotificationManager.IMPORTANCE_DEFAULT,
          )
          .apply {
            description = "Ricorda la tua ghianda quotidiana di economia per mantenere la serie."
          }
      val manager = context.getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun scheduleDailyReminder(context: Context, hour: Int, minute: Int) {
    createNotificationChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = buildReceiverPendingIntent(context)

    val trigger =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        set(Calendar.MINUTE, minute.coerceIn(0, 59))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }

    alarmManager.setInexactRepeating(
      AlarmManager.RTC_WAKEUP,
      trigger.timeInMillis,
      AlarmManager.INTERVAL_DAY,
      pendingIntent,
    )
  }

  fun cancelDailyReminder(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    alarmManager.cancel(buildReceiverPendingIntent(context))
  }

  fun showReminderNotificationNow(
    context: Context,
    currentStreakDays: Int,
    todayCompleted: Boolean,
    isTest: Boolean = false,
  ): Boolean {
    if (!hasNotificationPermission(context)) return false
    createNotificationChannel(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        4104,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val title =
      when {
        isTest -> "Promemoria attivo!"
        todayCompleted -> "Ottimo lavoro oggi!"
        else -> "È l'ora della tua ghianda quotidiana"
      }
    val body =
      when {
        isTest ->
          "Riceverai il promemoria offline ogni giorno all'orario scelto. Serie attuale: $currentStreakDays giorni."
        todayCompleted ->
          "Serie attuale a $currentStreakDays giorni. Se vuoi, puoi completare un'altra missione del bosco!"
        currentStreakDays > 0 ->
          "Ti aspetta un modulo o un podcast di 4 minuti per portare la tua serie a ${currentStreakDays + 1} giorni."
        else ->
          "Bastano 4 minuti di podcast o un laboratorio per iniziare la tua serie nel bosco."
      }

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_acorn)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(contentPendingIntent)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    return true
  }

  private fun buildReceiverPendingIntent(context: Context): PendingIntent {
    val intent = Intent(context, DailyReminderReceiver::class.java)
    return PendingIntent.getBroadcast(
      context,
      REQUEST_CODE,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
