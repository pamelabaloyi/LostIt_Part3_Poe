package com.example.foundit.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.util.*

@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    var lang by remember { mutableStateOf("English") }

    Column(Modifier.padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(32.dp))

        Text("Language")
        listOf("English", "Afrikaans", "Zulu").forEach { text ->
            Row {
                RadioButton(
                    selected = lang == text,
                    onClick = {
                        lang = text
                        val locale = when (text) {
                            "Afrikaans" -> Locale("af")
                            "Zulu" -> Locale("zu")
                            else -> Locale.ENGLISH
                        }
                        val config = context.resources.configuration
                        config.setLocale(locale)
                        context.resources.updateConfiguration(config, context.resources.displayMetrics)
                    }
                )
                Text(text, Modifier.padding(start = 8.dp))
            }
        }
    }
}