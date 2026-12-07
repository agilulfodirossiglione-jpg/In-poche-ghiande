package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.HabitQuickAccess
import com.example.ui.components.LocalHabitQuickAccess
import com.example.ui.screens.AppViewModelFactory
import com.example.ui.screens.EmporioScreen
import com.example.ui.screens.EmporioViewModel
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HabitsViewModel
import com.example.ui.screens.IndicatorsScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LessonViewModel
import com.example.ui.screens.QuizAndBadgesScreen
import com.example.ui.screens.QuizViewModel
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.SimulatorViewModel
import com.example.ui.screens.TrailScreen
import com.example.ui.screens.TrailViewModel
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ParchmentBorder

object AppRoutes {
  const val TRAIL = "trail"
  const val SIMULATOR = "simulator"
  const val INDICATORS = "indicators"
  const val QUIZ = "quiz"
  const val EMPORIO = "emporio"
  const val LESSON = "lesson/{lessonId}"
  const val HABITS = "habits"

  fun lessonRoute(lessonId: Int): String = "lesson/$lessonId"
}

private data class TopLevelTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topLevelTabs =
  listOf(
    TopLevelTab(
      route = AppRoutes.TRAIL,
      label = "Percorso",
      selectedIcon = Icons.Filled.Route,
      unselectedIcon = Icons.Outlined.Route,
      testTag = "nav_trail",
    ),
    TopLevelTab(
      route = AppRoutes.SIMULATOR,
      label = "Simulatore",
      selectedIcon = Icons.Filled.Timeline,
      unselectedIcon = Icons.Outlined.Timeline,
      testTag = "nav_simulator",
    ),
    TopLevelTab(
      route = AppRoutes.INDICATORS,
      label = "Indicatori",
      selectedIcon = Icons.Filled.Analytics,
      unselectedIcon = Icons.Outlined.Analytics,
      testTag = "nav_indicators",
    ),
    TopLevelTab(
      route = AppRoutes.QUIZ,
      label = "Sfida",
      selectedIcon = Icons.Filled.EmojiEvents,
      unselectedIcon = Icons.Outlined.EmojiEvents,
      testTag = "nav_quiz",
    ),
    TopLevelTab(
      route = AppRoutes.EMPORIO,
      label = "Emporio",
      selectedIcon = Icons.Filled.Storefront,
      unselectedIcon = Icons.Outlined.Storefront,
      testTag = "nav_emporio",
    ),
  )

@Composable
fun AppNavHost(factory: AppViewModelFactory) {
  val navController = rememberNavController()
  val trailVm: TrailViewModel = viewModel(factory = factory)
  val trailState by trailVm.uiState.collectAsStateWithLifecycle()
  val habitsVm: HabitsViewModel = viewModel(factory = factory)
  val habitState by habitsVm.uiState.collectAsStateWithLifecycle()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val showTopLevelChrome =
    topLevelTabs.any { tab -> currentDestination?.hierarchy?.any { it.route == tab.route } == true }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val quickAccess =
    if (showTopLevelChrome) {
      HabitQuickAccess(
        streakDays = habitState.currentStreakDays,
        todayCompleted = habitState.todayCompleted,
        claimableMissions = habitState.claimableMissionsCount,
        onOpenHabits = {
          navController.navigate(AppRoutes.HABITS) {
            launchSingleTop = true
          }
        },
      )
    } else {
      null
    }

  CompositionLocalProvider(LocalHabitQuickAccess provides quickAccess) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp

      Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        if (showTopLevelChrome && !useNavRail) {
          androidx.compose.foundation.layout.Column {
            HorizontalDivider(color = ParchmentBorder)
            NavigationBar(
              windowInsets = WindowInsets.navigationBars,
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 0.dp,
            ) {
              topLevelTabs.forEach { tab ->
                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopLevel(tab.route) },
                  icon = {
                    if (tab.route == AppRoutes.TRAIL) {
                      BadgedBox(
                        badge = {
                          Badge(
                            containerColor = ForestGreen,
                            contentColor = androidx.compose.ui.graphics.Color.White,
                          ) {
                            Text("${trailState.completedCount}/${trailState.totalLessons}")
                          }
                        }
                      ) {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = tab.label,
                        )
                      }
                    } else {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    }
                  },
                  label = { Text(tab.label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                  colors =
                    NavigationBarItemDefaults.colors(
                      selectedIconColor = ForestGreen,
                      selectedTextColor = ForestGreen,
                      indicatorColor = ForestGreenContainer,
                      unselectedIconColor = InkMuted,
                      unselectedTextColor = InkMuted,
                    ),
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (showTopLevelChrome && useNavRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            topLevelTabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(tab.route) },
                icon = {
                  if (tab.route == AppRoutes.TRAIL) {
                    BadgedBox(
                      badge = {
                        Badge(
                          containerColor = ForestGreen,
                          contentColor = androidx.compose.ui.graphics.Color.White,
                        ) {
                          Text("${trailState.completedCount}/${trailState.totalLessons}")
                        }
                      }
                    ) {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    }
                  } else {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  }
                },
                label = { Text(tab.label) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = ForestGreen,
                    selectedTextColor = ForestGreen,
                    indicatorColor = ForestGreenContainer,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted,
                  ),
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = AppRoutes.TRAIL,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(AppRoutes.TRAIL) {
            TrailScreen(
              viewModel = trailVm,
              onOpenLesson = { lessonId -> navController.navigate(AppRoutes.lessonRoute(lessonId)) },
              onOpenFinalQuiz = { navigateTopLevel(AppRoutes.QUIZ) },
              onOpenEmporio = { navigateTopLevel(AppRoutes.EMPORIO) },
            )
          }

          composable(AppRoutes.SIMULATOR) {
            val simVm: SimulatorViewModel = viewModel(factory = factory)
            SimulatorScreen(viewModel = simVm)
          }

          composable(AppRoutes.INDICATORS) {
            IndicatorsScreen()
          }

          composable(AppRoutes.QUIZ) {
            val quizVm: QuizViewModel = viewModel(factory = factory)
            QuizAndBadgesScreen(
              viewModel = quizVm,
              onNavigateToTrail = { navigateTopLevel(AppRoutes.TRAIL) },
            )
          }

          composable(AppRoutes.EMPORIO) {
            val emporioVm: EmporioViewModel = viewModel(factory = factory)
            EmporioScreen(
              viewModel = emporioVm,
              onNavigateToTrail = { navigateTopLevel(AppRoutes.TRAIL) },
              onNavigateToHabits = {
                navController.navigate(AppRoutes.HABITS) {
                  launchSingleTop = true
                }
              },
            )
          }

          composable(
            route = AppRoutes.LESSON,
            arguments = listOf(navArgument("lessonId") { type = NavType.IntType }),
          ) { entry ->
            val lessonId = entry.arguments?.getInt("lessonId") ?: 1
            val lessonVm: LessonViewModel = viewModel(factory = factory)
            LessonDetailScreen(
              lessonId = lessonId,
              viewModel = lessonVm,
              onNavigateBack = { navController.popBackStack() },
              onNavigateToLesson = { targetId ->
                navController.navigate(AppRoutes.lessonRoute(targetId)) {
                  popUpTo(AppRoutes.TRAIL)
                }
              },
              onNavigateToFinalQuiz = {
                navController.popBackStack(AppRoutes.TRAIL, inclusive = false)
                navigateTopLevel(AppRoutes.QUIZ)
              },
              onNavigateToEmporio = {
                navController.popBackStack(AppRoutes.TRAIL, inclusive = false)
                navigateTopLevel(AppRoutes.EMPORIO)
              },
            )
          }

          composable(AppRoutes.HABITS) {
            HabitsScreen(
              viewModel = habitsVm,
              onNavigateBack = { navController.popBackStack() },
              onOpenTrail = {
                navController.popBackStack(AppRoutes.TRAIL, inclusive = false)
                navigateTopLevel(AppRoutes.TRAIL)
              },
              onOpenQuiz = {
                navController.popBackStack(AppRoutes.TRAIL, inclusive = false)
                navigateTopLevel(AppRoutes.QUIZ)
              },
            )
          }
        }
      }
    }
  }
  }
}
