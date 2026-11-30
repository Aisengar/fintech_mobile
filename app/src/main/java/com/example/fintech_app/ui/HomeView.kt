package com.example.fintech_app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.fintech_app.R
import com.example.fintech_app.ui.components.TransactionRow
import com.example.fintech_app.viewmodel.HomeViewModel

@Composable
fun ShowHome(
    viewModel: HomeViewModel = viewModel(),
    navController: NavController
) {
    val userFullName = viewModel.userFullName.value
    val balanceInPesos = viewModel.balanceInPesos.value
    val recentTransactions = viewModel.recentTransactions.value
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    // Carga los datos cada vez que se abre la pantalla
    LaunchedEffect(Unit) {
        viewModel.loadHome(onSessionExpired = { navController.navigate("login") })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(id = R.string.home_greeting) + " " + userFullName,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.home_balance_label),
            color = Color.Gray
        )
        Text(
            text = "\$" + balanceInPesos.toLong(),
            fontSize = 40.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("sendmoney") },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(id = R.string.home_send_money))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { navController.navigate("history") },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(id = R.string.home_view_history))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(id = R.string.home_recent_title),
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Text(text = stringResource(id = R.string.loading_text))
        } else if (errorMessage != null) {
            Text(
                text = stringResource(id = errorMessage),
                color = Color.Red
            )
            Button(onClick = { viewModel.loadHome(onSessionExpired = { navController.navigate("login") }) }) {
                Text(text = stringResource(id = R.string.retry_button))
            }
        } else if (recentTransactions.isEmpty()) {
            Text(
                text = stringResource(id = R.string.transactions_empty),
                color = Color.Gray
            )
        } else {
            for (item in recentTransactions) {
                TransactionRow(item = item)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.signOut(onSignOut = { navController.navigate("login") }) },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(id = R.string.home_sign_out))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() {
    val navController = rememberNavController()
    ShowHome(navController = navController)
}
