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
import com.example.csti.data.usuario
import com.example.csti.model.MainViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun GestionUsuarioView(navController: NavController, mainViewModel: MainViewModel = viewModel()) {
    var usuarios by remember { mutableStateOf<List<usuario>>(emptyList()) }
    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val users = db.collection("Usuario")
                    .get()
                    .await()
                    .mapNotNull { it.toObject(usuario::class.java) }
                usuarios = users
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }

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

        // Botones de navegación
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { navController.navigate("MainScreenAdmin") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c)),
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
                Text("Cerrar Sesión", color = Color.White, fontSize = 10.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { navController.navigate("GestionUsuarioView") }, // Lógica Gestión de Usuarios
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 30.dp, end = 3.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF637373))
            ) {
                Text("Gestión de Usuarios", color = Color.White, fontSize = 10.sp)
            }
            Button(
                onClick = {navController.navigate("ReporteSistema")}, // Lógica Reporte del Sistema
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 3.dp, end = 30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
            ) {
                Text("Reporte del sistema", color = Color.White, fontSize = 10.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Add New User Button
        Button(
            onClick = { navController.navigate("NuevoUsuarioView") },
            modifier = Modifier
                .align(Alignment.End)
                .padding(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
        ) {
            Text("Agregar Usuario", color = Color.White, fontSize = 9.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))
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
                    text = "Nombre",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    modifier = Modifier.padding(end = 20.dp),
                    text = "Rol",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Listado de usuarios
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(usuarios) { user ->
                    UserItem(user) { selectedUser ->
                        navController.navigate("DetalleUsuarioScreen/${selectedUser.id_usuario}")
                    }
                }
            }
        }
    }
}

@Composable
fun UserItem(usuario: usuario, onClick: (usuario) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2EEEE)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick(usuario) },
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
                Text(text = usuario.nombre ?: "", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = usuario.rol ?: "", fontSize = 16.sp)
            }
        }
    }
}