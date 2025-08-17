package com.example.cdruntriton.ui.contact

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor

@Composable
fun ContactFormScreen(
    onContactSent: () -> Unit,
    contactViewModel: ContactViewModel = viewModel()
) {
    val context = LocalContext.current

    // Estados de los campos del formulario
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    // Departamento seleccionado (tesorería, secretaría, etc.)
    var selectedDepartment by remember { mutableStateOf("Asuntos generales") }

    // Lista de departamentos y correos asociados
    val departmentList = listOf(
        "Asuntos generales" to "clubruntriton@gmail.com",
        "Tesorería" to "tesorera.runtriton@gmail.com",
        "Secretaría" to "secretaria.runtriton@gmail.com",
        "Montaña" to "montana.runtriton@gmail.com",
        "Vestuario" to "vestuario.runtriton@gmail.com",
        "Web, Cronicas y Ranking" to "cronicasruntriton@gmail.com"

        // Agrega más según tus necesidades
    )

    // Fondo con gradiente
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryColor, DarkColor)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Contacta con Nosotros",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tu opinión, dudas o sugerencias son muy importantes.",
                fontSize = 16.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Campo Nombre
            CustomTextField(
                value = name,
                label = "Nombre",
                onValueChange = { name = it }
            )

            // Campo Email
            CustomTextField(
                value = email,
                label = "Correo Electrónico",
                onValueChange = { email = it }
            )

            // Dropdown para elegir departamento
            DepartmentDropdown(
                departmentList = departmentList,
                selectedDepartment = selectedDepartment,
                onDepartmentSelected = { selectedDepartment = it }
            )

            // Campo Asunto
            CustomTextField(
                value = subject,
                label = "Asunto",
                onValueChange = { subject = it }
            )

            // Campo Mensaje
            CustomTextField(
                value = message,
                label = "Mensaje",
                onValueChange = { message = it },
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (name.isNotEmpty() && email.isNotEmpty() &&
                        subject.isNotEmpty() && message.isNotEmpty()
                    ) {
                        // Busca el correo del departamento
                        val departmentEmail = departmentList.firstOrNull {
                            it.first == selectedDepartment
                        }?.second ?: "clubruntriton@gmail.com"

                        contactViewModel.sendContactEmail(
                            context = context,
                            name = name,
                            email = email,
                            departmentEmail = departmentEmail,
                            subject = subject,
                            message = message,
                            onSuccess = {
                                Toast.makeText(context, "Mensaje enviado con éxito", Toast.LENGTH_LONG).show()
                                // Limpia los campos o navega a otra pantalla
                                onContactSent()
                            },
                            onError = { errorMsg ->
                                Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                            }
                        )
                    } else {
                        Toast.makeText(
                            context,
                            "Por favor, completa todos los campos",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Enviar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Campo de texto reutilizable.
 */
@Composable
fun CustomTextField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
        maxLines = maxLines,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            errorContainerColor = Color.White
        )
    )
}

/**
 * DropdownMenu para seleccionar el departamento.
 */
@Composable
fun DepartmentDropdown(
    departmentList: List<Pair<String, String>>,
    selectedDepartment: String,
    onDepartmentSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        OutlinedTextField(
            value = selectedDepartment,
            onValueChange = {},
            label = { Text("Sección") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = "Expandir"
                    )
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedLabelColor = Color.White,     // <-- Etiqueta en blanco al enfocar
                unfocusedLabelColor = Color.White
            )
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            departmentList.forEach { (departmentName, _) ->
                DropdownMenuItem(
                    text = { Text(departmentName) },
                    onClick = {
                        onDepartmentSelected(departmentName)
                        expanded = false
                    }
                )
            }
        }
    }
}