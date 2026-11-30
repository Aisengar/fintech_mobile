package com.example.fintech_app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fintech_app.R
import com.example.fintech_app.data.model.TransactionListItem
import com.example.fintech_app.formatter.formatPesos
import com.example.fintech_app.formatter.formatShortDate

@Composable
fun TransactionRow(item: TransactionListItem) {
    val sign = if (item.isIncoming) "+" else "-"
    val amountColor = if (item.isIncoming) {
        colorResource(id = R.color.transaction_incoming)
    } else {
        colorResource(id = R.color.transaction_outgoing)
    }
    val label = if (item.isIncoming) {
        stringResource(id = R.string.transaction_received)
    } else {
        stringResource(id = R.string.transaction_sent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = item.counterpartName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label + " · " + formatShortDate(item.createdAtMillis),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = sign + " " + formatPesos(item.amountInPesos),
            style = MaterialTheme.typography.titleMedium,
            color = amountColor
        )
    }
}
