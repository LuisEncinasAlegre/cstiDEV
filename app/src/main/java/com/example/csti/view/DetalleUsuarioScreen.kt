package com.example.csti.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.csti.R
import com.example.csti.data.usuario
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleUsuarioScreen(navController: NavController, usuarioId: String) {
    var user by remember { mutableStateOf<usuario?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    // Load user details from Firestore
    LaunchedEffect(usuarioId) {
        coroutineScope.launch {
            try {
                val docRef = db.collection("Usuario").document(usuarioId)
                val documentSnapshot = docRef.get().await()
                if (documentSnapshot.exists()) {
                    user = documentSnapshot.toObject(usuario::class.java)
                } else {
                    Log.e("DetalleUsuarioScreen", "Document not found")
                }
            } catch (e: Exception) {
                Log.e("DetalleUsuarioScreen", "Error fetching user details: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (user != null) {
        DetalleUsuarioEditableContent(navController, user!!, usuarioId, db)
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Usuario no encontrado", color = Color.Red, fontSize = 18.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleUsuarioEditableContent(
    navController: NavController,
    user: usuario,
    usuarioId: String,
    db: FirebaseFirestore
) {
    var isEditing by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) } // State for the delete confirmation dialog

    // User details states
    var nombre by remember { mutableStateOf(user.nombre) }
    var correo by remember { mutableStateOf(user.correo) }
    var rol by remember { mutableStateOf(user.rol) }
    var contacto by remember { mutableStateOf(user.contacto) }
    var nombreUsuario by remember { mutableStateOf(user.nombre_usuario) }
    var contrasena by remember { mutableStateOf(user.contrasena) }
    var estatus by remember { mutableStateOf(user.estatus == "activo") }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back button
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.Start),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
        ) {
            Text("< Volver", color = Color.White, fontSize = 10.sp)
        }

        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(180.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Información del Usuario", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        // Editable fields
        EditableUserDetailField("Nombre", nombre, isEditing) { nombre = it }
        Spacer(modifier = Modifier.height(8.dp))
        EditableUserDetailField("Correo Electrónico", correo, isEditing) { correo = it }
        Spacer(modifier = Modifier.height(8.dp))
        EditableUserDetailField("Rol", rol, isEditing) { rol = it }
        Spacer(modifier = Modifier.height(8.dp))
        EditableUserDetailField("Contacto", contacto, isEditing) { contacto = it }
        Spacer(modifier = Modifier.height(8.dp))
        EditableUserDetailField("Nombre de Usuario", nombreUsuario, isEditing) { nombreUsuario = it }
        Spacer(modifier = Modifier.height(8.dp))
        EditableUserDetailField("Contraseña", contrasena, isEditing) { contrasena = it }

        Spacer(modifier = Modifier.height(16.dp))

        // Switch for Estatus (Activo/Inactivo)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (estatus) "Activo" else "Inactivo",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = estatus,
                onCheckedChange = { if (isEditing) estatus = it },
                enabled = isEditing
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Edit/Save Button
        Button(
            onClick = {
                if (isEditing) {
                    val updatedUser = user.copy(
                        nombre = nombre,
                        correo = correo,
                        rol = rol,
                        contacto = contacto,
                        nombre_usuario = nombreUsuario,
                        contrasena = contrasena,
                        estatus = if (estatus) "Activo" else "Inactivo"
                    )
                    db.collection("Usuario").document(usuarioId).set(updatedUser)
                        .addOnSuccessListener {
                            Log.d("DetalleUsuarioScreen", "Usuario actualizado exitosamente.")
                        }
                        .addOnFailureListener { e ->
                            Log.e("DetalleUsuarioScreen", "Error actualizando usuario: ${e.message}")
                        }
                }
                isEditing = !isEditing
            },
            colors = ButtonDefaults.buttonColors(containerColor = if (isEditing) Color(0xFF1f3b3c) else Color(0xFF1f3b3c)),
        ) {
            Text(if (isEditing) "Guardar Cambios" else "Editar", color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Delete Button
        Button(
            onClick = { showDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("Eliminar", color = Color.White)
        }

        // Confirmation Dialog
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Confirmar Eliminación") },
                text = { Text("¿Seguro que quieres eliminar a este usuario?") },
                confirmButton = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    db.collection("Usuario").document(usuarioId).delete().await()
                                    navController.popBackStack() // Navigate back after deletion
                                } catch (e: Exception) {
                                    Log.e("DetalleUsuarioScreen", "Error eliminando usuario: ${e.message}")
                                }
                            }
                            showDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Eliminar", color = Color.White)
                    }
                },
                dismissButton = {
                    Button(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditableUserDetailField(label: String, value: String, isEditable: Boolean, onValueChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = value,
            onValueChange = { if (isEditable) onValueChange(it) },
            enabled = isEditable,
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.textFieldColors(
                disabledTextColor = Color.Black,
                containerColor = Color(0xFFECECEC),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(20.dp)
        )
    }
}
