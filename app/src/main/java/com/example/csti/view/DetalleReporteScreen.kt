package com.example.csti.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.csti.data.solicitud
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleReporteScreen(navController: NavController, solicitudId: String, fromMisReportes: Boolean) {
    var solicitud by remember { mutableStateOf<solicitud?>(null) }
    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(solicitudId) {
        coroutineScope.launch {
            val docRef = db.collection("Solicitud").document(solicitudId)
            docRef.get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        solicitud = document.toObject(solicitud!!::class.java)
                    }
                }
                .addOnFailureListener {
                    // Manejar el error aquí
                }
        }
    }

    if (solicitud != null) {
        DetalleReporteContent(navController, solicitud!!, fromMisReportes)
    } else {
        CircularProgressIndicator()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleReporteContent(navController: NavController, solicitud: solicitud, fromMisReportes: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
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

        // Sección de Aula y No. Empleado
        Row(modifier = Modifier.fillMaxWidth()) {
            // Sección de Aula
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
            // Sección de No. Empleado
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "No. Empleado",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = solicitud.id_profesor ?: "",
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

        // Imagen debajo de la descripción
        Image(
            painter = painterResource(id = R.drawable.pc),
            contentDescription = "Imagen del problema",
            modifier = Modifier
                .width(200.dp)
                .fillMaxWidth()
                .height(150.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Opciones adicionales si accede desde "Mis Reportes"
        if (fromMisReportes) {
            Spacer(modifier = Modifier.height(32.dp))
            // Botón de Guardar Feedback
            Button(
                onClick = { /* Lógica para guardar el feedback */ },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 80.dp, end = 80.dp)
            ) {
                Text("Guardar Feedback", color = Color.White)
            }
        }
    }
}
