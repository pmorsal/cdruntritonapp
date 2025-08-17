package com.example.cdruntriton.ui.runtrientreno.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.robotoFontFamily
import com.example.cdruntriton.ui.theme.utilComponents.CustomTimePicker
import com.example.cdruntriton.ui.theme.utilComponents.DropdownTimeSelector
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingForm(onSubmit: (titulo: String, fecha: String, hora: String, lugar: String, descripcion: String, duracionAviso: Long) -> Unit) {
    // Declaración de los estados para los campos de texto
    var titulo by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var lugar by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var duracionAviso by remember { mutableIntStateOf(1) }
    var duracionUnidad by remember { mutableStateOf("Horas") }

    // Estados para mostrar los DatePicker y TimePicker
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val calendar = Calendar.getInstance()
    val datePickerState = rememberDatePickerState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Campo de Título
        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título", fontFamily = robotoFontFamily) },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            textStyle = LocalTextStyle.current.copy(fontFamily = robotoFontFamily)
        )

        // Campo de Fecha
        OutlinedTextField(
            value = fecha,
            onValueChange = { },
            label = { Text("Fecha del Evento (DD/MM/AAAA)", fontFamily = robotoFontFamily) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showDatePicker = !showDatePicker }) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = "Select date")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clickable { showDatePicker = true },
            textStyle = LocalTextStyle.current.copy(fontFamily = robotoFontFamily)
        )

        // Mostrar el DatePicker como Popup si está habilitado
        if (showDatePicker) {
            Popup(onDismissRequest = { showDatePicker = false }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val selectedDate = datePickerState.selectedDateMillis
                            if (selectedDate != null) {
                                fecha = dateFormat.format(Date(selectedDate))
                            }
                            showDatePicker = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        elevation = ButtonDefaults.buttonElevation(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(PrimaryColor, DarkColor)
                                    ),
                                    shape = MaterialTheme.shapes.small
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Confirmar", fontFamily = robotoFontFamily, color = Color.White)
                        }
                    }
                }
            }
        }

        // Campo de Hora
        OutlinedTextField(
            value = hora,
            onValueChange = { },
            label = { Text("Hora del Evento (HH:mm)", fontFamily = robotoFontFamily) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showTimePicker = !showTimePicker }) {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.baseline_access_time_24),
                        contentDescription = "Select time"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clickable { showTimePicker = true },
            textStyle = LocalTextStyle.current.copy(fontFamily = robotoFontFamily)
        )

        // Mostrar TimePicker en un Popup si está habilitado
        if (showTimePicker) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { showTimePicker = false },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium)
                        .padding(16.dp)
                ) {
                    CustomTimePicker(onTimeSelected = { hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        hora = timeFormat.format(calendar.time)
                        showTimePicker = false
                    })
                }
            }
        }

        // Campo de Lugar
        OutlinedTextField(
            value = lugar,
            onValueChange = { lugar = it },
            label = { Text("Lugar", fontFamily = robotoFontFamily) },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            textStyle = LocalTextStyle.current.copy(fontFamily = robotoFontFamily)
        )

        // Campo de Descripción
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción", fontFamily = robotoFontFamily) },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            textStyle = LocalTextStyle.current.copy(fontFamily = robotoFontFamily)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Selector de Duración del Aviso
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = duracionAviso.toString(),
                onValueChange = { duracionAviso = it.toIntOrNull() ?: 1 },
                label = { Text("Duración de Aviso", fontFamily = robotoFontFamily) },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = robotoFontFamily)
            )
            Spacer(modifier = Modifier.width(8.dp))
            DropdownTimeSelector(
                label = "Unidad",
                options = listOf("Horas", "Días"),
                selectedOption = duracionUnidad,
                onOptionSelected = { duracionUnidad = it }
            )
        }

        Spacer(modifier = Modifier.height(60.dp))

        // Botón de Publicar con degradado
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PrimaryColor, DarkColor)
                    ),
                    shape = MaterialTheme.shapes.small
                )
        ) {
            Button(
                onClick = {
                    val duracionEnMinutos = if (duracionUnidad == "Días") duracionAviso * 1440 else duracionAviso * 60
                    onSubmit(titulo, fecha, hora, lugar, descripcion, duracionEnMinutos.toLong())
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxSize()
            ) {
                Text("Publicar", fontFamily = robotoFontFamily, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        // Mensaje Explicativo
        Text(
            text = "* La duración del aviso indica cuántas horas o días estará publicado el entrenamiento antes de que se elimine automáticamente.",
            fontSize = 16.sp,
            color = Color.Gray,
            fontFamily = robotoFontFamily,
            modifier = Modifier.padding(top = 200.dp)
        )
    }
}







