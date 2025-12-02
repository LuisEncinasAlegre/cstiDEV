package com.example.csti.view

import android.util.Log
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import com.example.csti.data.solicitud
import com.example.csti.model.SharedUserViewModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.GlobalScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleReporteAdminScreen(navController: NavController, solicitudId: String, sharedUserViewModel: SharedUserViewModel) {
    var solicitud by remember { mutableStateOf<solicitud?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var currentUserName by remember { mutableStateOf<String>("") }

    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    // Fetch solicitud data
    LaunchedEffect(solicitudId) {
        coroutineScope.launch {
            val docRef = db.collection("solicitud").document(solicitudId)
            docRef.get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        solicitud = document.data?.let { data ->
                            solicitud(
                                id = data["id"] as? String,
                                aula = data["aula"] as? String,
                                descripcion_problema = data["descripcion_problema"] as? String,
                                estatus = data["estatus"] as? String,
                                fecha_hora_envio = data["fecha_hora_envio"] as? Timestamp,
                                id_profesor = data["id_profesor"] as? String,
                                id_solicitud = data["id_solicitud"] as? String,
                                usuarioAsignado = data["usuarioAsignado"] as? String,
                            )
                        }!!
                    } else {
                        Log.e("DetalleReporteAdminScreen", "Document not found")
                    }
                    isLoading = false
                }
                .addOnFailureListener { e ->
                    Log.e("DetalleReporteAdminScreen", "Error al cargar solicitud: ${e.message}")
                    isLoading = false
                }
        }
    }

    // Fetch current user's username from SharedUserViewModel
    LaunchedEffect(sharedUserViewModel.username.collectAsState().value) {
        currentUserName = sharedUserViewModel.username.value
    }

    // Update UI based on loading state and data
    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (solicitud != null) {
        DetalleReporteAdminContent(navController, solicitud!!, currentUserName)
    } else {
        // Handle error or document not found
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleReporteAdminContent(navController: NavController, solicitud: solicitud, currentUserName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Botón de Volver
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
            modifier = Modifier.size(180.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Sección de Aula y No. Solicitud
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Aula",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = solicitud.aula ?: "",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    colors = TextFieldDefaults.textFieldColors(
                        disabledTextColor = Color.Black,
                        containerColor = Color(0xFFECECEC)
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "No. Solicitud",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = solicitud.id_solicitud ?: "",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    colors = TextFieldDefaults.textFieldColors(
                        disabledTextColor = Color.Black,
                        containerColor = Color(0xFFECECEC)
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sección de Descripción
        Text(
            text = "Descripción",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = solicitud.descripcion_problema ?: "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            colors = TextFieldDefaults.textFieldColors(
                disabledTextColor = Color.Black,
                containerColor = Color(0xFFECECEC),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(20.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = "Asignado a: ${solicitud.usuarioAsignado ?: "Sin Asignar"}",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                colors = TextFieldDefaults.textFieldColors(
                    disabledTextColor = Color.Black,
                    containerColor = Color(0xFFECECEC),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Botones adicionales para el administrador
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    GlobalScope.launch {
                        val docRef = FirebaseFirestore.getInstance().collection("solicitud").document(solicitud.id_solicitud!!)
                        docRef.update("estatus", "FINALIZADO")
                            .addOnSuccessListener {
                                Log.d("DetalleReporteAdminScreen", "Estatus actualizado a FINALIZADO")
                            }
                            .addOnFailureListener { e ->
                                Log.e("DetalleReporteAdminScreen", "Error al actualizar estatus: ${e.message}")
                            }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Finalizar", color = Color.White)
            }
            Spacer(modifier =Modifier.width(16.dp))
            Button(
                onClick = {
                    // Lógica para tomar reporte
                    GlobalScope.launch {
                        val docRef = FirebaseFirestore.getInstance().collection("solicitud").document(solicitud.id_solicitud!!)
                        docRef.update("usuarioAsignado", currentUserName)
                            .addOnSuccessListener {
                                Log.d("DetalleReporteAdminScreen", "Usuario asignado actualizado a $currentUserName")
                            }
                            .addOnFailureListener { e ->
                                Log.e("DetalleReporteAdminScreen", "Error al asignar reporte: ${e.message}")
                            }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Tomar Reporte", color = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    navController.navigate("AssignUserScreen/${solicitud.id_solicitud}")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Asignar Reporte", color = Color.White)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    GlobalScope.launch {
                        val docRef = FirebaseFirestore.getInstance().collection("solicitud").document(solicitud.id_solicitud!!)
                        docRef.update("estatus", "URGENTE")
                            .addOnSuccessListener {
                                Log.d("DetalleReporteAdminScreen", "Estatus actualizado a URGENTE")
                            }
                            .addOnFailureListener { e ->
                                Log.e("DetalleReporteAdminScreen", "Error al actualizar estatus: ${e.message}")
                            }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c)),
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 32.dp, end = 50.dp, start = 50.dp)
            ) {
                Text("Marcar Urgente", color = Color.White)
            }
        }
    }
}