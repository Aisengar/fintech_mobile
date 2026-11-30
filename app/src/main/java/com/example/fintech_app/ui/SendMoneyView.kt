package com.example.fintech_app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fintech_app.R
import com.example.fintech_app.ui.components.BrandCard
import com.example.fintech_app.ui.components.BrandScreen
import com.example.fintech_app.ui.theme.Fintech_appTheme
import com.example.fintech_app.viewmodel.SendMoneyViewModel

@Composable
fun ShowSendMoney(
    viewModel: SendMoneyViewModel,
    onSendSuccess: () -> Unit,
    onSessionExpired: () -> Unit,
    onBack: () -> Unit
) {
    val recipientPhoneNumber = viewModel.recipientPhoneNumber.value
    val recipientFullName = viewModel.recipientFullName.value
    val amountText = viewModel.amountText.value
    val message = viewModel.message.value
    val isSearchingRecipient = viewModel.isSearchingRecipient.value
    val isSendingMoney = viewModel.isSendingMoney.value
    val errorMessage = viewModel.errorMessage.value

    val isBusy = isSearchingRecipient || isSendingMoney

    BrandScreen(
        headerHeight = 170.dp,
        header = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    enabled = !isBusy,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text(text = stringResource(id = R.string.back_button))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.send_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
            }
        }
    ) {
        // Paso 1: buscar a quién se le envía
        BrandCard {
            Column {
                Text(
                    text = stringResource(id = R.string.send_step_search),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = recipientPhoneNumber,
                    onValueChange = { newPhoneNumber -> viewModel.changeRecipientPhoneNumber(newPhoneNumber) },
                    label = { Text(text = stringResource(id = R.string.send_phone_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    enabled = !isBusy,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.searchRecipient(onSessionExpired = onSessionExpired) },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isSearchingRecipient) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.send_search_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Paso 2: solo aparece cuando ya se encontró al destinatario
        if (recipientFullName != null) {
            Spacer(modifier = Modifier.height(16.dp))

            BrandCard {
                Column {
                    Text(
                        text = stringResource(id = R.string.send_step_amount),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(id = R.string.send_recipient_found, recipientFullName),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { newAmount -> viewModel.changeAmount(newAmount) },
                        label = { Text(text = stringResource(id = R.string.send_amount_label)) },
                        prefix = { Text(text = "\$ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        enabled = !isBusy,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = message,
                        onValueChange = { newMessage -> viewModel.changeMessage(newMessage) },
                        label = { Text(text = stringResource(id = R.string.send_message_label)) },
                        enabled = !isBusy,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.confirmSend(
                                onSendSuccess = onSendSuccess,
                                onSessionExpired = onSessionExpired
                            )
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isSendingMoney) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = stringResource(id = R.string.send_confirm_button),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = errorMessage),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun SendMoneyPreview() {
    Fintech_appTheme {
        ShowSendMoney(
            viewModel = SendMoneyViewModel(),
            onSendSuccess = {},
            onSessionExpired = {},
            onBack = {}
        )
    }
}
