package com.example.fintech_app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fintech_app.ui.ShowHome
import com.example.fintech_app.ui.ShowLogin
import com.example.fintech_app.ui.ShowRegister
import com.example.fintech_app.ui.ShowSendMoney
import com.example.fintech_app.ui.ShowTransactionHistory

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            ShowLogin(navController = navController)
        }

        composable("register") {
            ShowRegister(navController = navController)
        }

        composable("home") {
            ShowHome(navController = navController)
        }

        composable("sendmoney") {
            ShowSendMoney(navController = navController)
        }

        composable("history") {
            ShowTransactionHistory(navController = navController)
        }
    }
}

