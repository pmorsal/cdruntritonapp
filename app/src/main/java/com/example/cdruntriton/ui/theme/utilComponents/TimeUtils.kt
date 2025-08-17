package com.example.cdruntriton.ui.theme.utilComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor

@Composable
fun DropdownTimeSelector(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.wrapContentSize(Alignment.TopStart)) {
        Text(
            text = "$label: $selectedOption",
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .clickable { expanded = true }
                .padding(10.dp)
        )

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

@Composable
fun CustomTimePicker(onTimeSelected: (Int, Int) -> Unit) {
    var expandedHour by remember { mutableStateOf(false) }
    var expandedMinute by remember { mutableStateOf(false) }
    var selectedHour by remember { mutableIntStateOf(0) }
    var selectedMinute by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Seleccione la Hora", textAlign = TextAlign.Center)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                Text(
                    text = selectedHour.toString().padStart(2, '0'),
                    modifier = Modifier
                        .clickable { expandedHour = true }
                        .padding(8.dp)
                )
                DropdownMenu(
                    expanded = expandedHour,
                    onDismissRequest = { expandedHour = false }
                ) {
                    (0..23).forEach { hour ->
                        DropdownMenuItem(
                            text = { Text(hour.toString().padStart(2, '0')) },
                            onClick = {
                                selectedHour = hour
                                expandedHour = false
                            }
                        )
                    }
                }
            }

            Text(":", modifier = Modifier.padding(horizontal = 4.dp))

            Box {
                Text(
                    text = selectedMinute.toString().padStart(2, '0'),
                    modifier = Modifier
                        .clickable { expandedMinute = true }
                        .padding(8.dp)
                )
                DropdownMenu(
                    expanded = expandedMinute,
                    onDismissRequest = { expandedMinute = false }
                ) {
                    listOf(0, 15, 30, 45).forEach { minute ->
                        DropdownMenuItem(
                            text = { Text(minute.toString().padStart(2, '0')) },
                            onClick = {
                                selectedMinute = minute
                                expandedMinute = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onTimeSelected(selectedHour, selectedMinute) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(listOf(PrimaryColor, DarkColor)),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("Confirmar", color = Color.White)
            }
        }
    }
}
