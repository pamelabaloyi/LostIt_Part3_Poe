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
import com.example.foundit.models.Case
import com.example.foundit.ui.components.ReporterCaseItem
import com.example.foundit.viewmodel.ReporterHomeViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporterHomeScreen(navController: NavController) {
    val vm: ReporterHomeViewModel = viewModel()
    val cases by vm.myCases.collectAsState(initial = emptyList())
    val isLoading by vm.isLoading.collectAsState(initial = false)

    LaunchedEffect(Unit) {
        vm.loadMyCases()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Reported Items") },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("create_case") }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Report New Item")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (cases.isEmpty()) {
                Text(
                    text = "No items reported yet.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn {
                    items(
                        items = cases,
                        key = { it.id }
                    ) { case ->
                        ReporterCaseItem(
                            case = case,
                            onUpdate = { navController.navigate("update_case/${case.id}") },
                            onSeeClaims = { navController.navigate("claims/${case.id}") }
                        )
                    }
                }
            }
        }
    }
}