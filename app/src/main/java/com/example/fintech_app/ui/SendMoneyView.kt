package com.example.fintech_app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.fintech_app.R
import com.example.fintech_app.viewmodel.SendMoneyViewModel

@Composable
fun ShowSendMoney(
    viewModel: SendMoneyViewModel = viewModel(),
    navController: NavController
) {
    val recipientPhoneNumber = viewModel.recipientPhoneNumber.value
    val recipientFullName = viewModel.recipientFullName.value
    val amountText = viewModel.amountText.value
    val message = viewModel.message.value
    val isSearchingRecipient = viewModel.isSearchingRecipient.value
    val isSendingMoney = viewModel.isSendingMoney.value
    val errorMessage = viewModel.errorMessage.value

    val isBusy = isSearchingRecipient || isSendingMoney

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Button(
            onClick = { navController.popBackStack() },
            enabled = !isBusy
        ) {
            Text(text = stringResource(id = R.string.back_button))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.send_title),
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Paso 1: buscar a quién se le envía
        OutlinedTextField(
            value = recipientPhoneNumber,
            onValueChange = { newPhoneNumber -> viewModel.changeRecipientPhoneNumber(newPhoneNumber) },
            label = { Text(text = stringResource(id = R.string.send_phone_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.searchRecipient(onSessionExpired = { navController.navigate("login") }) },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isSearchingRecipient) {
                Text(text = stringResource(id = R.string.loading_text))
            } else {
                Text(text = stringResource(id = R.string.send_search_button))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Paso 2: solo aparece cuando ya se encontró al destinatario
        if (recipientFullName != null) {
            Text(
                text = stringResource(id = R.string.send_recipient_found) + " " + recipientFullName,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { newAmount -> viewModel.changeAmount(newAmount) },
                label = { Text(text = stringResource(id = R.string.send_amount_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = message,
                onValueChange = { newMessage -> viewModel.changeMessage(newMessage) },
                label = { Text(text = stringResource(id = R.string.send_message_label)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.confirmSend(
                        onSendSuccess = { navController.popBackStack() },
                        onSessionExpired = { navController.navigate("login") }
                    )
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSendingMoney) {
                    Text(text = stringResource(id = R.string.loading_text))
                } else {
                    Text(text = stringResource(id = R.string.send_confirm_button))
                }
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = errorMessage),
                color = Color.Red
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SendMoneyPreview() {
    val navController = rememberNavController()
    ShowSendMoney(navController = navController)
}