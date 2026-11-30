package com.example.fintech_app

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fintech_app.ui.ShowDeposit
import com.example.fintech_app.ui.ShowHome
import com.example.fintech_app.ui.ShowLogin
import com.example.fintech_app.ui.ShowRegister
import com.example.fintech_app.ui.ShowSendMoney
import com.example.fintech_app.ui.ShowTransactionHistory
import com.example.fintech_app.viewmodel.DepositViewModel
import com.example.fintech_app.viewmodel.HomeViewModel
import com.example.fintech_app.viewmodel.LoginViewModel
import com.example.fintech_app.viewmodel.RegisterViewModel
import com.example.fintech_app.viewmodel.SendMoneyViewModel
import com.example.fintech_app.viewmodel.TransactionHistoryViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val loginViewModel: LoginViewModel = viewModel()
    val registerViewModel: RegisterViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val historyViewModel: TransactionHistoryViewModel = viewModel()
    val sendMoneyViewModel: SendMoneyViewModel = viewModel()
    val depositViewModel: DepositViewModel = viewModel()

    val goToLogin = {
        navController.navigate("login") {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    val goToHome = {
        navController.navigate("home") {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            ShowLogin(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    homeViewModel.loadHome(onSessionExpired = { goToLogin() })
                    goToHome()
                },
                onCreateAccount = { navController.navigate("register") }
            )
        }

        composable("register") {
            ShowRegister(
                viewModel = registerViewModel,
                onRegisterSuccess = {
                    homeViewModel.loadHome(onSessionExpired = { goToLogin() })
                    goToHome()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("home") {
            ShowHome(
                viewModel = homeViewModel,
                onAddMoney = { navController.navigate("deposit") },
                onSendMoney = { navController.navigate("sendmoney") },
                onOpenHistory = {
                    historyViewModel.loadTransactions(onSessionExpired = { goToLogin() })
                    navController.navigate("history")
                },
                onSessionExpired = { goToLogin() },
                onSignOut = { goToLogin() }
            )
        }

        composable("sendmoney") {
            ShowSendMoney(
                viewModel = sendMoneyViewModel,
                onSendSuccess = {
                    homeViewModel.loadHome(onSessionExpired = { goToLogin() })
                    navController.popBackStack()
                },
                onSessionExpired = { goToLogin() },
                onBack = { navController.popBackStack() }
            )
        }

        composable("deposit") {
            ShowDeposit(
                viewModel = depositViewModel,
                onDepositSuccess = {
                    homeViewModel.loadHome(onSessionExpired = { goToLogin() })
                    navController.popBackStack()
                },
                onSessionExpired = { goToLogin() },
                onBack = { navController.popBackStack() }
            )
        }

        composable("history") {
            ShowTransactionHistory(
                viewModel = historyViewModel,
                onBack = { navController.popBackStack() },
                onSessionExpired = { goToLogin() }
            )
        }
    }
}
