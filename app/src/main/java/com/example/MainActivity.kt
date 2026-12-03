package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.WellnessRoutes
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ParticipantHistoryScreen
import com.example.ui.screens.ReferenceTableScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.ResultPassportScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.theme.SlsuWellnessTheme
import com.example.ui.viewmodel.WellnessViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SlsuWellnessTheme {
        SlsuWellnessApp()
      }
    }
  }
}

@Composable
fun SlsuWellnessApp(wellnessViewModel: WellnessViewModel = viewModel()) {
  val navController = rememberNavController()

  val participants by wellnessViewModel.participants.collectAsStateWithLifecycle()
  val maxParticipants by wellnessViewModel.maxParticipants.collectAsStateWithLifecycle()
  val filteredParticipants by wellnessViewModel.filteredParticipants.collectAsStateWithLifecycle()
  val formState by wellnessViewModel.formState.collectAsStateWithLifecycle()
  val selectedParticipant by wellnessViewModel.selectedParticipant.collectAsStateWithLifecycle()
  val filterState by wellnessViewModel.filterState.collectAsStateWithLifecycle()
  val statistics by wellnessViewModel.statistics.collectAsStateWithLifecycle()
  val bannerMessage by wellnessViewModel.bannerMessage.collectAsStateWithLifecycle()

  NavHost(
    navController = navController,
    startDestination = WellnessRoutes.DASHBOARD,
  ) {
    composable(WellnessRoutes.DASHBOARD) {
      DashboardScreen(
        participants = participants,
        maxParticipants = maxParticipants,
        bannerMessage = bannerMessage,
        onDismissBanner = wellnessViewModel::dismissBannerMessage,
        onNavigateToRegister = { navController.navigate(WellnessRoutes.REGISTER) },
        onNavigateToReference = { navController.navigate(WellnessRoutes.REFERENCE) },
        onNavigateToHistory = { navController.navigate(WellnessRoutes.HISTORY) },
        onNavigateToStatistics = { navController.navigate(WellnessRoutes.STATISTICS) },
        onLoadDemoData = wellnessViewModel::loadDemoData,
        onUpdateParticipantLimit = wellnessViewModel::updateParticipantLimit,
        onClearAll = wellnessViewModel::clearAllParticipants,
      )
    }

    composable(WellnessRoutes.REGISTER) {
      RegisterScreen(
        formState = formState,
        currentCount = participants.size,
        maxParticipants = maxParticipants,
        onUpdateName = wellnessViewModel::updateFullName,
        onUpdateAge = wellnessViewModel::updateAge,
        onUpdateSex = wellnessViewModel::updateSex,
        onUpdateWeight = wellnessViewModel::updateWeight,
        onUpdateHeight = wellnessViewModel::updateHeight,
        onSubmit = {
          wellnessViewModel.submitRegistration {
            navController.navigate(WellnessRoutes.RESULT) {
              popUpTo(WellnessRoutes.REGISTER) { inclusive = true }
            }
          }
        },
        onNavigateBack = { navController.popBackStack() },
      )
    }

    composable(WellnessRoutes.RESULT) {
      ResultPassportScreen(
        participant = selectedParticipant,
        onBackToHome = {
          navController.popBackStack(WellnessRoutes.DASHBOARD, inclusive = false)
        },
        onNavigateBack = { navController.popBackStack() },
      )
    }

    composable(WellnessRoutes.REFERENCE) {
      ReferenceTableScreen(onNavigateBack = { navController.popBackStack() })
    }

    composable(WellnessRoutes.HISTORY) {
      ParticipantHistoryScreen(
        totalCount = participants.size,
        maxParticipants = maxParticipants,
        filteredParticipants = filteredParticipants,
        filterState = filterState,
        onSearchChange = wellnessViewModel::updateSearchQuery,
        onAgeGroupFilterChange = wellnessViewModel::updateAgeGroupFilter,
        onSexFilterChange = wellnessViewModel::updateSexFilter,
        onDeleteParticipant = wellnessViewModel::deleteParticipant,
        onOpenParticipantReport = { participant ->
          wellnessViewModel.selectParticipantForReport(participant)
          navController.navigate(WellnessRoutes.RESULT)
        },
        onLoadDemoData = wellnessViewModel::loadDemoData,
        onNavigateBack = { navController.popBackStack() },
      )
    }

    composable(WellnessRoutes.STATISTICS) {
      StatisticsScreen(
        stats = statistics,
        onLoadDemoData = wellnessViewModel::loadDemoData,
        onNavigateBack = { navController.popBackStack() },
      )
    }
  }
}
