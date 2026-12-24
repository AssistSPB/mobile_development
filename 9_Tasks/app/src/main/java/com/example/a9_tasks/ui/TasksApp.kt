package com.example.a9_tasks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.time.LocalDate

private const val HOME_ROUTE = "home"
private const val DETAILS_ROUTE = "task/{taskId}"
private const val EDIT_ROUTE = "edit/{taskId}"

@Composable
fun TasksApp(
    navController: NavHostController = rememberNavController(),
    viewModel: TasksViewModel = viewModel(factory = TasksViewModel.provideFactory())
) {
    val uiState by viewModel.tasksUiState.collectAsState()
    val selectedDate = (uiState as? TasksUiState.Success)?.selectedDate
        ?: LocalDate.now().toString()

    NavHost(
        navController = navController,
        startDestination = HOME_ROUTE
    ) {
        composable(HOME_ROUTE) {
            HomeScreen(
                viewModel = viewModel,
                onAddTask = { navController.navigate("edit/0") },
                onTaskClicked = { id -> navController.navigate("task/$id") }
            )
        }
        composable(DETAILS_ROUTE) { entry ->
            val taskId = entry.arguments?.getString("taskId")?.toIntOrNull() ?: 0
            TaskDetailsScreen(
                taskId = taskId,
                viewModel = viewModel,
                onBackClicked = { navController.navigateUp() },
                onEditClicked = { id -> navController.navigate("edit/$id") }
            )
        }
        composable(EDIT_ROUTE) { entry ->
            val taskId = entry.arguments?.getString("taskId")?.toIntOrNull() ?: 0
            TaskEditScreen(
                taskId = taskId,
                defaultDate = selectedDate,
                viewModel = viewModel,
                onBackClicked = { navController.navigateUp() }
            )
        }
    }
}
