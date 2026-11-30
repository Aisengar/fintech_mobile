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
import com.example.fintech_app.viewmodel.TransactionHistoryViewModel

@Composable
fun ShowTransactionHistory(
    viewModel: TransactionHistoryViewModel = viewModel(),
    navController: NavController
) {
    val transactions = viewModel.transactions.value
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    // Carga los movimientos cada vez que se abre la pantalla
    LaunchedEffect(Unit) {
        viewModel.loadTransactions(onSessionExpired = { navController.navigate("login") })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Button(onClick = { navController.popBackStack() }) {
            Text(text = stringResource(id = R.string.back_button))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.history_title),
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Text(text = stringResource(id = R.string.loading_text))
        } else if (errorMessage != null) {
            Text(
                text = stringResource(id = errorMessage),
                color = Color.Red
            )
            Button(
                onClick = { viewModel.loadTransactions(onSessionExpired = { navController.navigate("login") }) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.retry_button))
            }
        } else if (transactions.isEmpty()) {
            Text(
                text = stringResource(id = R.string.transactions_empty),
                color = Color.Gray
            )
        } else {
            for (item in transactions) {
                TransactionRow(item = item)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionHistoryPreview() {
    val navController = rememberNavController()
    ShowTransactionHistory(navController = navController)
}
