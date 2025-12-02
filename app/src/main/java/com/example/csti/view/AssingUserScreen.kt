package com.example.csti.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.csti.R
import com.example.csti.data.usuario
import com.example.csti.model.MainViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun AssignUserScreen(navController: NavController, solicitudId: String, mainViewModel: MainViewModel = viewModel()) {
    var usuarios by remember { mutableStateOf<List<usuario>>(emptyList()) }
    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    // Fetch users from the "Usuario" collection
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val users = db.collection("Usuario")
                    .get()
                    .await()
                    .mapNotNull { it.toObject(usuario::class.java) }
                usuarios = users
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    // User selection UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(bottom = 16.dp)
                .align(Alignment.Start),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
        ) {
            Text("< Volver", color = Color.White, fontSize = 10.sp)
        }

        // Logo en el centro
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.CenterHorizontally),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Selecciona un usuario para asignar el reporte", style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally) )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(usuarios) { user ->
                UserItem(user, onClick = {
                    // Update the "usuarioAsignado" field in Firestore
                    db.collection("solicitud").document(solicitudId)
                        .update("usuarioAsignado", user.nombre)
                        .addOnSuccessListener {
                            navController.popBackStack() // Go back to the report screen
                        }
                })
            }
        }


@Composable
fun UserItem(usuario: usuario, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(text = usuario.nombre ?: "", style = MaterialTheme.typography.bodyLarge)
            Text(text = usuario.rol ?: "", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
    }
}
