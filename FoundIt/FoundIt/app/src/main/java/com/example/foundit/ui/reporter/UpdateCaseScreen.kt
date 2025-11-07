package com.example.foundit.ui.reporter

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.foundit.R
import com.example.foundit.controller.CaseController
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import com.example.foundit.viewmodel.UpdateCaseViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateCaseScreen(navController: NavController, caseId: String) {
    val vm: UpdateCaseViewModel = viewModel(factory = UpdateCaseViewModel.Factory(caseId))
    val caseState by vm.case.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val isUpdating by vm.isUpdating.collectAsState()

    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var currentImageFile by remember { mutableStateOf<String?>(null) }
    var newImageUri by remember { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { CaseRepository() }
    val caseCtrl = remember { CaseController(repo) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> newImageUri = uri }

    LaunchedEffect(caseState) {
        caseState?.let { c ->
            name = c.name
            type = c.type
            address = c.address
            currentImageFile = c.image
        }
    }

    LaunchedEffect(Unit) { vm.loadCase() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Update Item") },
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
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {

                    // ---------- IMAGE ----------
                    val imageModel: Any? = newImageUri?.let { it }
                        ?: currentImageFile?.let { "gs://foundit-12345.appspot.com/images/$it" } // ← CHANGE THIS

                    if (imageModel != null) {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = "Item image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            placeholder = painterResource(id = R.drawable.ic_menu_gallery)
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    Button(
                        onClick = { picker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Change Photo")
                    }

                    Spacer(Modifier.height(24.dp))

                    // ---------- FORM ----------
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = type,
                        onValueChange = { type = it },
                        label = { Text("Type") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Found Location") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(32.dp))

                    // ---------- UPDATE ----------
                    Button(
                        onClick = {
                            if (name.isBlank() || type.isBlank() || address.isBlank()) return@Button

                            scope.launch {
                                try {
                                    val uid = FirebaseAuth.getInstance().currentUser?.uid
                                        ?: throw IllegalStateException("Not logged in")

                                    val finalImage = newImageUri?.let {
                                        caseCtrl.uploadImage(it, context)
                                    } ?: currentImageFile!!

                                    val updated = Case(
                                        id = caseId,
                                        name = name,
                                        type = type,
                                        image = finalImage,
                                        address = address,
                                        reporter = uid,
                                        reporterContact = FirebaseAuth.getInstance().currentUser?.email ?: "",
                                        isClaimed = caseState?.isClaimed ?: false,
                                        claimant = caseState?.claimant ?: ""
                                    )
                                    vm.updateCase(updated)
                                    navController.popBackStack()
                                } catch (e: Exception) {
                                    // TODO: Show Snackbar
                                }
                            }
                        },
                        enabled = !isUpdating,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (isUpdating) "Updating…" else "Update Item")
                    }
                }
            }
        }
    }
}