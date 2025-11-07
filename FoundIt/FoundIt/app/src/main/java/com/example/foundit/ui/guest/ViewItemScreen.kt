package com.example.foundit.ui.guest

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.foundit.models.Claims
import com.example.foundit.viewmodel.ViewItemViewModel
import com.example.foundit.data.repositories.ClaimsRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewItemScreen(navController: NavController, caseId: String) {
    val vm: ViewItemViewModel = viewModel(factory = ViewItemViewModel.Factory(caseId))
    val case by vm.case.collectAsState()
    val isLoading by vm.isLoading.collectAsState()

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    // Only allow logged-in users to claim
    if (currentUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Please log in as an owner to claim this item.")
        }
        return
    }

    var description by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf(currentUser.phoneNumber ?: "") }
    var address by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val claimsRepo = ClaimsRepository()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Item Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (case == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Item not found.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = "gs://your-project.appspot.com/images/${case!!.image}",
                    contentDescription = "Item image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(case!!.name, style = MaterialTheme.typography.titleLarge)
                Text("Type: ${case!!.type}", style = MaterialTheme.typography.bodyLarge)
                Text("Found at: ${case!!.address}", style = MaterialTheme.typography.bodyLarge)
                Text("Reported by: ${case!!.reporter}", style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(24.dp))

                if (case!!.isClaimed) {
                    Text(
                        "This item has already been claimed.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Column {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Describe why this is yours") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = contact,
                            onValueChange = { contact = it },
                            label = { Text("Your Contact Number") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Your Address") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    claimsRepo.createClaim(
                                        Claims(
                                            caseId = caseId,
                                            userId = currentUser.uid,  // Safe: currentUser is not null
                                            description = description,
                                            contactNumber = contact,
                                            address = address
                                        )
                                    )
                                    navController.popBackStack()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = description.isNotBlank() && contact.isNotBlank() && address.isNotBlank()
                        ) {
                            Text("Submit Claim")
                        }
                    }
                }
            }
        }
    }
}