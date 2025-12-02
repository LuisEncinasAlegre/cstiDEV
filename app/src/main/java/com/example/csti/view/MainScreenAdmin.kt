package com.example.csti.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.csti.R
import com.example.csti.data.solicitud
import com.example.csti.model.MainViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun MainScreenAdmin(navController: NavController, mainViewModel: MainViewModel = viewModel()) {
    var solicitudes by remember { mutableStateOf<List<solicitud>>(emptyList()) }
    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val reportes = db.collection("solicitud")
                    .get()
                    .await()
                    .mapNotNull { it.toObject(solicitud::class.java) }
                solicitudes = reportes
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }
    // Ordenar las solicitudes para que las con estatus "URGENTE" aparezcan al inicio y las "FINALIZADO" al final
    val sortedSolicitudes = solicitudes.sortedWith(
        compareByDescending<solicitud> { it.estatus == "URGENTE" }
            .thenBy { it.estatus == "FINALIZADO" }
    )


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(Color.White),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 50.dp)
                .size(250.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Botones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { /* Lógica para ir a Reportes */ },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF637373)),
                border = BorderStroke(1.dp, Color(0xFF1f3b3c)),
                elevation = ButtonDefaults.elevatedButtonElevation(6.dp),
            ) {
                Text("Reportes", color = Color.White, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Button(
                onClick = { navController.navigate("misReportes") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
            ) {
                Text("Mis Proyectos", color = Color.White, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Button(
                onClick = { navController.navigate("login") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
            ) {
                Text("Cerrar Sesión, adios bye", color = Color.White, fontSize = 10.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {navController.navigate("GestionUsuarioView")}, // Lógica Gestión de Usuarios
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 30.dp, end = 3.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
            ) {
                Text("Gestión de Usuarios", color = Color.White, fontSize = 10.sp)
            }
            Button(
                onClick = { navController.navigate("ReporteSistema") }, // Navigate to the ReporteSistema screen
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 3.dp, end = 30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
            ) {
                Text("Reporte del sistema", color = Color.White, fontSize = 10.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.height(16.dp))

        // Encabezado de la lista
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    modifier = Modifier.padding(start = 20.dp),
                    text = "Aula",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    modifier = Modifier.padding(end = 20.dp),
                    text = "Descripción",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Listado de reportes
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(sortedSolicitudes) { reporte ->
                    AdminReportItem(reporte) { selectedReporte ->
                        navController.navigate("DetalleReporteAdminScreen/${selectedReporte.id}")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminReportItem(solicitud: solicitud, onClick: (solicitud) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = when (solicitud.estatus) {
            "URGENTE" -> Color(0xFFEA695D)
            "FINALIZADO" -> Color(0xFF6CD36C) // Cambia a tu color preferido para "FINALIZADO"
            else -> Color(0xFFF2EEEE)
        }),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick(solicitud) },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = solicitud.aula ?: "", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = solicitud.descripcion_problema ?: "", fontSize = 16.sp)
            }
        }
    }
}
