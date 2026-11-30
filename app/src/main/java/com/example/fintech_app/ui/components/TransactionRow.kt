package com.example.fintech_app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fintech_app.R
import com.example.fintech_app.data.model.TransactionListItem

@Composable
fun TransactionRow(item: TransactionListItem) {
    val sign = if (item.isIncoming) "+" else "-"
    val amountColor = if (item.isIncoming) Color(0xFF2E7D32) else Color(0xFFC62828)
    val label = if (item.isIncoming) {
        stringResource(id = R.string.transaction_received)
    } else {
        stringResource(id = R.string.transaction_sent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = item.counterpartName,
                fontSize = 16.sp
            )
            Text(
                text = label,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
        Text(
            text = sign + " \$" + item.amountInPesos.toLong(),
            fontSize = 16.sp,
            color = amountColor
        )
    }
}