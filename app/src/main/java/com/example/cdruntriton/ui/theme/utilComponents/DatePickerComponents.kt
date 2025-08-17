package com.example.cdruntriton.ui.theme.utilComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val formattedDate = datePickerState.selectedDateMillis?.let {
        convertMillisToDate(it)
    } ?: selectedDate

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            shape = RoundedCornerShape(13.dp),
            value = formattedDate,
            onValueChange = { },
            label = { Text("Fecha de Nacimiento ") },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Seleccionar fecha"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )

        if (showDatePicker) {
            Popup(
                onDismissRequest = { showDatePicker = false },
                alignment = Alignment.Center // Centra el popup en la pantalla
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 4.dp)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally // Centra el contenido horizontalmente
                ) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                onDateSelected(convertMillisToDate(it))
                            }
                            showDatePicker = false
                        },
                        modifier = Modifier
                            .width(200.dp) // Tamaño recomendado para accesibilidad
                            .height(48.dp), // Altura estándar de botones accesibles
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp) // Para evitar espacios internos adicionales
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize() // Ocupa todo el tamaño del botón
                                .background(
                                    brush = Brush.horizontalGradient(colors = listOf(Color.Red, Color.Black)),
                                    shape = MaterialTheme.shapes.medium // Forma del botón
                                ),
                            contentAlignment = Alignment.Center // Centra el texto en el botón
                        ) {
                            Text(
                                text = "Confirmar",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White // Color del texto para contraste
                            )
                        }
                    }

                }
            }
        }
    }
}



fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

