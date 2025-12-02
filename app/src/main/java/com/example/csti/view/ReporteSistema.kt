package com.example.csti.view

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.csti.R
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.Calendar

@Composable
fun ReporteSistema(navController: NavController) {
    var selectedMonth by remember { mutableStateOf(1) }
    var selectedYear by remember { mutableStateOf(2024) }
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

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

        // Título
        Text(
            text = "Reporte del Sistema",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        // Dropdowns for selecting month and year
        DropdownSelector(
            label = "Mes",
            options = (1..12).toList().map { it.toString() },
            selectedOption = selectedMonth.toString(),
            onOptionSelected = { option -> selectedMonth = option.toInt() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        DropdownSelector(
            label = "Año",
            options = (2020..2025).toList().map { it.toString() },
            selectedOption = selectedYear.toString(),
            onOptionSelected = { option -> selectedYear = option.toInt() }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    exportDataToCSV(db, selectedMonth, selectedYear, context)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1f3b3c))
        ) {
            Text("Descargar", color = Color.White)
        }
    }
}

@Composable
fun DropdownSelector(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column {
            Text(label, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
            OutlinedButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selectedOption)
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

suspend fun exportDataToCSV(
    db: FirebaseFirestore,
    month: Int,
    year: Int,
    context: Context
) {
    val fileName = "Reporte_${month}_$year.csv"
    val filePath = "${context.getExternalFilesDir(null)}/$fileName"

    try {
        val querySnapshot = db.collection("solicitud").get().await()
        val filteredData = querySnapshot.documents.filter {
            val timestamp = it.getTimestamp("fecha_hora_envio")?.toDate()
            timestamp?.let { date ->
                val calendar = Calendar.getInstance()
                calendar.time = date
                calendar.get(Calendar.MONTH) + 1 == month && calendar.get(Calendar.YEAR) == year
            } ?: false
        }

        val file = File(filePath)
        file.bufferedWriter().use { writer ->
            writer.write("ID,Descripcion,Usuario Asignado,Fecha\n") // CSV Header
            for (doc in filteredData) {
                val id = doc.getString("id") ?: ""
                val descripcion = doc.getString("descripcion_problema") ?: ""
                val usuarioAsignado = doc.getString("usuarioAsignado") ?: ""
                val fecha = doc.getTimestamp("fecha_hora_envio")?.toDate().toString() ?: ""
                writer.write("$id,$descripcion,$usuarioAsignado,$fecha\n")
            }
        }

        Toast.makeText(context, "Archivo guardado en: $filePath", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Log.e("ReporteSistema", "Error exporting data: ${e.message}")
        Toast.makeText(context, "Error al exportar datos", Toast.LENGTH_LONG).show()
    }
}
