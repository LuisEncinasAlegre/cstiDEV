package com.example.csti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.csti.model.SharedUserViewModel
import com.example.csti.navigation.NavGraph
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        val db = FirebaseFirestore.getInstance()

        setContent {
            CSTIApp()
        }
    }
}

@Composable
fun CSTIApp() {
    val navController = rememberNavController()
    val sharedUserViewModel = viewModel<SharedUserViewModel>() // Create ViewModel here
    NavGraph(navController = navController, sharedUserViewModel = sharedUserViewModel)
}