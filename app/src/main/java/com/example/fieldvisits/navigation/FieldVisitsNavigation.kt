package com.example.fieldvisits.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fieldvisits.ui.form.VisitFormPage
import com.example.fieldvisits.ui.today.TodayVisitsPage

sealed class VisitDestination(val route: String) {
    data object Today : VisitDestination("today")
    data object AddVisit : VisitDestination("add_visit")
}

@Composable
fun FieldVisitsNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = VisitDestination.Today.route) {
        composable(VisitDestination.Today.route) {
            TodayVisitsPage(
                onAddVisit = { navController.navigate(VisitDestination.AddVisit.route) }
            )
        }
        composable(VisitDestination.AddVisit.route) {
            VisitFormPage(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
