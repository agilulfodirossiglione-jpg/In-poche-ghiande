package com.example.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ProgressRepository
import com.example.habits.HabitStore

class AppViewModelFactory(
  private val repository: ProgressRepository,
  private val habitStore: HabitStore? = null,
  private val appContext: Context? = null,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
      modelClass.isAssignableFrom(TrailViewModel::class.java) -> TrailViewModel(repository, habitStore) as T
      modelClass.isAssignableFrom(LessonViewModel::class.java) -> LessonViewModel(repository, habitStore) as T
      modelClass.isAssignableFrom(SimulatorViewModel::class.java) -> SimulatorViewModel() as T
      modelClass.isAssignableFrom(QuizViewModel::class.java) -> QuizViewModel(repository, habitStore) as T
      modelClass.isAssignableFrom(EmporioViewModel::class.java) -> {
        val ctx =
          requireNotNull(appContext) { "Context required for EmporioViewModel" }
            .applicationContext
        val store = habitStore ?: HabitStore.getInstance(ctx)
        EmporioViewModel(repository, store) as T
      }
      modelClass.isAssignableFrom(HabitsViewModel::class.java) -> {
        val ctx =
          requireNotNull(appContext) { "Context required for HabitsViewModel" }
            .applicationContext
        val store = habitStore ?: HabitStore.getInstance(ctx)
        HabitsViewModel(store, ctx) as T
      }
      else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
