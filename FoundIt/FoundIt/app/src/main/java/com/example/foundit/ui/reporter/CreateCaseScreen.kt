package com.example.foundit.ui.reporter

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.foundit.controller.CaseController
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import com.example.foundit.utils.NetworkUtils.isOnline // FIXED IMPORT
import com.example.foundit.viewmodel.CreateCaseViewModel // We'll create this
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCaseScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ViewModel & Controller
    val viewModel = remember { CreateCaseViewModel(context) }
    val caseController = remember { CaseController(CaseRepository()) }

    // Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Report New Item") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Fill in the details", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(name, { name = it }, label = { Text("Item Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(type, { type = it }, label = { Text("Type (e.g., Wallet)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(address, { address = it }, label = { Text("Found Location") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { photoPicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.CameraAlt, null)
                Spacer(Modifier.width(8.dp))
                Text("Select Photo")
            }

            imageUri?.let {
                Spacer(Modifier.height(12.dp))
                Text("Photo selected", color = MaterialTheme.colorScheme.primary)
            }

            errorMessage?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isBlank() || type.isBlank() || address.isBlank() || imageUri == null) {
                        errorMessage = "Fill all fields + select photo"
                        return@Button
                    }

                    isUploading = true
                    errorMessage = null

                    val currentUser = FirebaseAuth.getInstance().currentUser
                    val newCase = Case(
                        name = name,
                        type = type,
                        image = "", // Will be filled online
                        address = address,
                        reporter = currentUser?.uid ?: "guest",
                        reporterContact = currentUser?.email ?: ""
                    )

                    // OFFLINE FIRST: Save locally
                    viewModel.saveCaseOffline(
                        case = newCase,
                        onSuccess = {
                            Toast.makeText(context, "Saved offline! Syncing...", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onFail = {
                            Toast.makeText(context, "Save failed", Toast.LENGTH_SHORT).show()
                            isUploading = false
                        }
                    )

                    // ONLINE: Upload image + save to Firebase
                    if (isOnline(context)) {
                        scope.launch {
                            try {
                                val imageFileName = caseController.uploadImage(imageUri!!, context)
                                caseController.create(newCase.copy(image = imageFileName))
                            } catch (e: Exception) {
                                errorMessage = "Upload failed: ${e.message}"
                            } finally {
                                isUploading = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = !isUploading
            ) {
                if (isUploading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Submit Report")
                }
            }
        }
    }
}