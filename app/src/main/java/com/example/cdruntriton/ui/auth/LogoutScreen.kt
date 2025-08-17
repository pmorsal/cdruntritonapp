package com.example.cdruntriton.ui.auth

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.robotoFontFamily

@Composable
fun LogoutScreen(
    navController: NavHostController,
    context: Context,
    authViewModel: AuthViewModel
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        // Botón para cerrar sesión
        Button(
            onClick = { showDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            elevation = ButtonDefaults.buttonElevation(10.dp),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(50.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PrimaryColor, DarkColor)
                    )
                )
        ) {
            Text(
                text = "Cerrar Sesión",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Firma de diseño en la parte inferior
        Text(
            text = "Created by {@gus}",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontWeight = FontWeight.SemiBold,
            fontFamily = robotoFontFamily,
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.CenterHorizontally)
        )
    }

    // Dialog para confirmar el logout
    LogoutConfirmationDialog(
        showDialog = showDialog,
        onDismiss = {
            showDialog = false
            navController.navigate("home") {
                popUpTo("home") { inclusive = true }
            }
        },
        onConfirm = {
            showDialog = false
            authViewModel.logoutUser(context)
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }
    )
}

@Composable
fun LogoutConfirmationDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Confirmar Logout",
                    fontFamily = robotoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas cerrar sesión? Todas tus claves y preferencias serán borradas, y tendrás que volver a iniciar sesión.",
                    fontFamily = robotoFontFamily,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(
                        text = "Aceptar",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Cancelar",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        )
    }
}





