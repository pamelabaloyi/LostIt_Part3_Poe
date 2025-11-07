package com.example.foundit.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.foundit.models.Claims

@Composable
fun ClaimRequestItem(
    claim: Claims,
    onApprove: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Description:", style = MaterialTheme.typography.titleMedium)
            Text(claim.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))

            Text("Contact:", style = MaterialTheme.typography.titleMedium)
            Text(claim.contactNumber, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))

            Text("Address:", style = MaterialTheme.typography.titleMedium)
            Text(claim.address, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(onClick = {
                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:${claim.contactNumber}")
                    }
                    context.startActivity(dialIntent)
                }) {
                    Text("Call")
                }

                Button(onClick = {
                    val mapUri = Uri.parse("geo:0,0?q=${Uri.encode(claim.address)}")
                    val mapIntent = Intent(Intent.ACTION_VIEW, mapUri).apply {
                        setPackage("com.google.android.apps.maps")
                    }
                    context.startActivity(mapIntent)
                }) {
                    Text("Map")
                }

                Spacer(Modifier.weight(1f))

                OutlinedButton(onClick = onDelete) {
                    Text("Delete")
                }

                Button(onClick = onApprove) {
                    Text("Approve")
                }
            }
        }
    }
}