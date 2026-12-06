package com.example.habits

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DailyReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val store = HabitStore.getInstance(context)
    store.refreshForToday()
    DailyReminderScheduler.showReminderNotificationNow(
      context = context,
      currentStreakDays = store.state.value.currentStreakDays,
      todayCompleted = store.state.value.todayCompleted,
      isTest = false,
    )
  }
}
