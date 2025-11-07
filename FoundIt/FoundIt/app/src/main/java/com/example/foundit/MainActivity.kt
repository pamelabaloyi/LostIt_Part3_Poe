package com.example.foundit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.foundit.navigation.AppNavGraph
import com.example.foundit.ui.theme.FoundItTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Subscribe to FCM topic based on user UID (or "guest" if no user is signed in)
        val userUid = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        FirebaseMessaging.getInstance().subscribeToTopic(userUid)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Successfully subscribed to the topic
                    println("Subscribed to topic: $userUid")
                } else {
                    // Subscription failed
                    println("Subscription to topic failed")
                }
            }

        setContent {
            FoundItTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(navController = navController)
                }
            }
        }
    }
}
