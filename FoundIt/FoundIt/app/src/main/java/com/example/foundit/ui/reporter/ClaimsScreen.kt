package com.example.foundit.ui.reporter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.foundit.ui.components.ClaimRequestItem
import com.example.foundit.viewmodel.ClaimsViewModel
import com.example.foundit.data.repositories.ClaimsRepository
import com.example.foundit.controller.CaseController
import com.example.foundit.data.repositories.CaseRepository
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimsScreen(navController: NavController, caseId: String) {
    val vm: ClaimsViewModel = viewModel(factory = ClaimsViewModel.Factory(caseId))
    val claims by vm.claims.collectAsState()
    val isLoading by vm.isLoading.collectAsState()

    val scope = rememberCoroutineScope()
    val claimsRepo = remember { ClaimsRepository() }
    val caseController = remember { CaseController(CaseRepository()) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Claim Requests") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (claims.isEmpty()) {
                Text(
                    text = "No claim requests yet.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = claims,
                        key = { it.id }
                    ) { claim ->
                        ClaimRequestItem(
                            claim = claim,
                            onApprove = {
                                scope.launch {
                                    caseController.claim(caseId, claim.userId)
                                    claimsRepo.deleteAllClaimsForCase(caseId)
                                    navController.popBackStack()
                                }
                            },
                            onDelete = {
                                scope.launch {
                                    claimsRepo.deleteClaim(claim.id)
                                    vm.loadClaims() // refresh list
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}