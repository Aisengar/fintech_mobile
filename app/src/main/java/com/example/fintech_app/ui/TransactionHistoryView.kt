package com.example.fintech_app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fintech_app.R
import com.example.fintech_app.ui.components.BrandCard
import com.example.fintech_app.ui.components.BrandScreen
import com.example.fintech_app.ui.components.TransactionRow
import com.example.fintech_app.ui.theme.Fintech_appTheme
import com.example.fintech_app.viewmodel.TransactionHistoryViewModel

@Composable
fun ShowTransactionHistory(
    viewModel: TransactionHistoryViewModel,
    onBack: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val transactions = viewModel.transactions.value
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    BrandScreen(
        headerHeight = 170.dp,
        scrollable = false,
        header = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text(text = stringResource(id = R.string.back_button))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.history_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
            }
        }
    ) {
        // La tarjeta ocupa el resto de la pantalla y la lista hace su propio scroll
        BrandCard(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 16.dp)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (errorMessage != null) {
                Text(
                    text = stringResource(id = errorMessage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.loadTransactions(onSessionExpired = onSessionExpired) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.retry_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else if (transactions.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.transactions_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val lastIndex = transactions.size - 1
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    itemsIndexed(transactions) { index, item ->
                        TransactionRow(item = item)
                        if (index < lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionHistoryPreview() {
    Fintech_appTheme {
        ShowTransactionHistory(
            viewModel = TransactionHistoryViewModel(),
            onBack = {},
            onSessionExpired = {}
        )
    }
}
