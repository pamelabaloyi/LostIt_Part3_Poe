package com.example.foundit.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.foundit.models.Case

@Composable
fun GuestCaseItem(case: Case, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            AsyncImage(
                model = "gs://your-project.appspot.com/images/${case.image}",
                contentDescription = case.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = case.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = case.type,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (case.isClaimed) "UNAVAILABLE" else "AVAILABLE",
                    color = if (case.isClaimed) Color.Red else Color.Green
                )
                Text(
                    text = case.address,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}