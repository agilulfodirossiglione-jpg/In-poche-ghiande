package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.AppDatabase
import com.example.data.ProgressRepository
import com.example.habits.DailyReminderScheduler
import com.example.habits.HabitStore
import com.example.ui.navigation.AppNavHost
import com.example.ui.screens.AppViewModelFactory
import com.example.ui.theme.InPocheGhiandeTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
    )
    val habitStore = HabitStore.getInstance(applicationContext)
    habitStore.refreshForToday()
    DailyReminderScheduler.createNotificationChannel(applicationContext)

    val database = AppDatabase.getInstance(applicationContext)
    val repository = ProgressRepository(database.progressDao(), habitStore)
    val factory = AppViewModelFactory(repository, habitStore, applicationContext)

    setContent {
      InPocheGhiandeTheme {
        AppNavHost(factory = factory)
      }
    }
  }
}
