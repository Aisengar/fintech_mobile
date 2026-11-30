package com.example.fintech_app.ui

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fintech_app.R
import com.example.fintech_app.formatter.formatPesos
import com.example.fintech_app.ui.components.BrandCard
import com.example.fintech_app.ui.components.BrandScreen
import com.example.fintech_app.ui.components.TransactionRow
import com.example.fintech_app.ui.theme.Fintech_appTheme
import com.example.fintech_app.ui.theme.OnHeaderMuted
import com.example.fintech_app.viewmodel.HomeViewModel

@Composable
fun ShowHome(
    viewModel: HomeViewModel,
    onAddMoney: () -> Unit,
    onSendMoney: () -> Unit,
    onOpenHistory: () -> Unit,
    onSessionExpired: () -> Unit,
    onSignOut: () -> Unit
) {
    val userFullName = viewModel.userFullName.value
    val balanceInPesos = viewModel.balanceInPesos.value
    val recentTransactions = viewModel.recentTransactions.value
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    BrandScreen(
        headerHeight = 250.dp,
        header = {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(id = R.string.home_greeting, userFullName),
                style = MaterialTheme.typography.bodyLarge,
                color = OnHeaderMuted
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(id = R.string.home_balance_label),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatPesos(balanceInPesos),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (isLoading) {
                    Spacer(modifier = Modifier.width(12.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                }
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onAddMoney,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.home_add_money),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Button(
                onClick = onSendMoney,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.home_send_money),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onOpenHistory,
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = stringResource(id = R.string.home_view_history),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        BrandCard {
            Text(
                text = stringResource(id = R.string.home_recent_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (errorMessage != null) {
                Text(
                    text = stringResource(id = errorMessage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
                TextButton(onClick = { viewModel.loadHome(onSessionExpired = onSessionExpired) }) {
                    Text(text = stringResource(id = R.string.retry_button))
                }
            } else if (recentTransactions.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.transactions_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                // Sin divisor después de la última fila
                val lastIndex = recentTransactions.size - 1
                recentTransactions.forEachIndexed { index, item ->
                    TransactionRow(item = item)
                    if (index < lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = { viewModel.signOut(onSignOut = onSignOut) },
            enabled = !isLoading,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(text = stringResource(id = R.string.home_sign_out))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() {
    Fintech_appTheme {
        ShowHome(
            viewModel = HomeViewModel(),
            onAddMoney = {},
            onSendMoney = {},
            onOpenHistory = {},
            onSessionExpired = {},
            onSignOut = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeDarkPreview() {
    Fintech_appTheme {
        ShowHome(
            viewModel = HomeViewModel(),
            onAddMoney = {},
            onSendMoney = {},
            onOpenHistory = {},
            onSessionExpired = {},
            onSignOut = {}
        )
    }
}
