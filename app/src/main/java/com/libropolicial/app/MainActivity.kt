
package com.libropolicial.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("libro_local", MODE_PRIVATE)

        setContent {
            var pantalla by remember { mutableStateOf("inicio") }
            var reseña by remember { mutableStateOf("") }
            var tipo by remember { mutableStateOf("Novedad") }
            var registros by remember {
                mutableStateOf(
                    try {
                        val array = JSONArray(prefs.getString("registros", "[]"))
                        (0 until array.length()).map {
                            array.getJSONObject(it)
                        }
                    } catch (_: Exception) {
                        emptyList<JSONObject>()
                    }
                )
            }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF60A5FA),
                    background = Color(0xFF101827),
                    surface = Color(0xFF1E293B)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF101827)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            "🛡 LIBRO POLICIAL",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "Gestión documental policial · v0.4",
                            color = Color.LightGray
                        )

                        Spacer(Modifier.height(18.dp))

                        when (pantalla) {
                            "inicio" -> {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(0xFF123B2D)
                                    )
                                ) {
                                    Text(
                                        "● MODO LOCAL · Sin sincronización",
                                        modifier = Modifier.padding(14.dp),
                                        color = Color(0xFF86EFAC)
                                    )
                                }

                                Spacer(Modifier.height(20.dp))

                                MenuButton("Nueva constancia") {
                                    pantalla = "nueva"
                                }
                                MenuButton("Libro diario") {
                                    pantalla = "diario"
                                }
                                MenuButton("Generar minuta") {
                                    pantalla = "minuta"
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(
                                    "Registros guardados: ${registros.size}",
                                    color = Color.LightGray
                                )
                                Text(
                                    "Los datos se almacenan en este teléfono.",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            "nueva", "minuta" -> {
                                Text(
                                    if (pantalla == "minuta")
                                        "Nueva minuta"
                                    else "Nueva constancia",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(Modifier.height(12.dp))

                                var fecha by remember {
                                    mutableStateOf(
                                        java.text.SimpleDateFormat(
                                            "dd/MM/yyyy",
                                            java.util.Locale.getDefault()
                                        ).format(java.util.Date())
                                    )
                                }

                                OutlinedTextField(
                                    value = fecha,
                                    onValueChange = { fecha = it },
                                    label = { Text("Fecha") },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(Modifier.height(10.dp))

                                var hora by remember {
                                    mutableStateOf(
                                        java.text.SimpleDateFormat(
                                            "HH:mm",
                                            java.util.Locale.getDefault()
                                        ).format(java.util.Date())
                                    )
                                }

                                OutlinedTextField(
                                    value = hora,
                                    onValueChange = { hora = it },
                                    label = { Text("Hora") },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(Modifier.height(10.dp))

                                var expandido by remember {
                                    mutableStateOf(false)
                                }

                                Box {
                                    OutlinedButton(
                                        onClick = { expandido = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(tipo)
                                    }

                                    DropdownMenu(
                                        expanded = expandido,
                                        onDismissRequest = {
                                            expandido = false
                                        }
                                    ) {
                                        listOf(
                                            "Novedad",
                                            "Notificación judicial",
                                            "Constatación de domicilio",
                                            "Paradero",
                                            "Siniestro vial",
                                            "Aprehensión",
                                            "Persecución / fuga",
                                            "Daños materiales"
                                        ).forEach {
                                            DropdownMenuItem(
                                                text = { Text(it) },
                                                onClick = {
                                                    tipo = it
                                                    expandido = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = reseña,
                                    onValueChange = { reseña = it },
                                    label = { Text("Reseña") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f, fill = false),
                                    minLines = 5
                                )

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        if (reseña.isNotBlank()) {
                                            val nuevo = JSONObject().apply {
                                                put("numero", registros.size + 1)
                                                put("fecha", fecha)
                                                put("hora", hora)
                                                put("tipo", tipo)
                                                put("reseña", reseña.trim())
                                            }

                                            val nuevos =
                                                registros + nuevo

                                            val array = JSONArray()
                                            nuevos.forEach {
                                                array.put(it)
                                            }

                                            prefs.edit()
                                                .putString(
                                                    "registros",
                                                    array.toString()
                                                )
                                                .apply()

                                            registros = nuevos
                                            reseña = ""
                                            pantalla = "inicio"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Guardar registro")
                                }

                                TextButton(
                                    onClick = {
                                        pantalla = "inicio"
                                    }
                                ) {
                                    Text("Volver")
                                }
                            }

                            "diario" -> {
                                Text(
                                    "LIBRO DIARIO",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(Modifier.height(12.dp))

                                if (registros.isEmpty()) {
                                    Text(
                                        "Todavía no hay registros.",
                                        color = Color.LightGray
                                    )
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        items(registros.reversed()) { item ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 5.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor =
                                                        Color(0xFF1E293B)
                                                )
                                            ) {
                                                Column(
                                                    Modifier.padding(14.dp)
                                                ) {
                                                    Text(
                                                        "Constancia N° ${
                                                            item.optInt("numero")
                                                        }",
                                                        color = Color(0xFF93C5FD),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        "${item.optString("fecha")} · ${
                                                            item.optString("hora")
                                                        }",
                                                        color = Color.LightGray
                                                    )
                                                    Text(
                                                        item.optString("tipo"),
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        item.optString("reseña"),
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                TextButton(
                                    onClick = { pantalla = "inicio" }
                                ) {
                                    Text("Volver al inicio")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuButton(
    titulo: String,
    accion: () -> Unit
) {
    Button(
        onClick = accion,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(titulo, modifier = Modifier.padding(7.dp))
    }
}
