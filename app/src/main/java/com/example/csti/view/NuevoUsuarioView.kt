package com.example.csti.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.navigation.NavController
import com.example.csti.R
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoUsuarioView(navController: NavController) {
    var contacto by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var nombre_usuario by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("admin") }
    val estatus = "Activo" // Default status set to "Activo"
    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(top = 0.dp)
                .align(Alignment.Start),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
        ) {
            Text("< Volver", color = Color.White, fontSize = 10.sp)
        }
        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
                .size(180.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Agregar Usuario",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Input Fields
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = nombre_usuario,
            onValueChange = { nombre_usuario = it },
            label = { Text("Nombre de Usuario") },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = contacto,
            onValueChange = { contacto = it },
            label = { Text("Contacto") },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo Electrónico") },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation() // Mask password
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = rol,
            onValueChange = { rol = it },
            label = { Text("Rol") },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Adding the user to Firestore
        Button(
            onClick = {
                coroutineScope.launch {
                    try {
                        // Check if the document with name "U3" or other exists
                        var documentName = "U3"
                        var documentExists = true
                        var counter = 3

                        // Keep checking until a unique name is found
                        while (documentExists) {
                            val docRef = db.collection("Usuario").document(documentName)
                            val documentSnapshot = docRef.get().await()

                            if (documentSnapshot.exists()) {
                                counter++
                                documentName = "U$counter"
                            } else {
                                documentExists = false
                            }
                        }

                        // Create a new user document
                        val newUser = hashMapOf(
                            "contacto" to contacto,
                            "contrasena" to contrasena,
                            "nombre" to nombre,
                            "nombre_usuario" to nombre_usuario,
                            "correo" to correo,
                            "rol" to rol,
                            "estatus" to estatus, // Set status to "Activo"
                            "id_usuario" to documentName // Set id_usuario to the document name
                        )

                        // Add to Firestore with the dynamic document name
                        db.collection("Usuario").document(documentName).set(newUser).await()

                        // Navigate back after saving
                        navController.popBackStack()
                    } catch (e: Exception) {
                        // Handle error (optional: show a message to the user)
                        e.printStackTrace()
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c)),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Guardar Usuario", color = Color.White)
        }
    }
}
