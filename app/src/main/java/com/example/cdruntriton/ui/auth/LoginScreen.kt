package com.example.cdruntriton.ui.auth

import android.util.Log
import androidx.compose.foundation.Image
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.robotoFontFamily
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.MaterialTheme
import com.google.firebase.auth.AuthResult
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    onContactRedirect: () -> Unit
) {
    val viewModel = authViewModel // usá este en lugar de viewModel()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Observa los flows del ViewModel
    val socioId by viewModel.socioId.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var input by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var isCodeScreen by remember { mutableStateOf(false) }

    // En cuanto socioId tenga algo, cargamos datos y navegamos a home
    LaunchedEffect(socioId) {
        Log.d("LoginScreen", "LaunchedEffect: socioId es $socioId")
        if (!socioId.isNullOrEmpty()) {
            viewModel.loadUserData(socioId!!)
            navController.navigate("home") {
                popUpTo("login") { inclusive = true }
            }
        }
    }



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor)))
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logo
                Image(
                    painter = painterResource(id = R.drawable.runtri_blanco),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(400.dp)
                        .padding(bottom = 30.dp)
                )

                // Pantallas del proceso de login
                if (!isCodeScreen) {
                    // Paso 1: Pedir email/teléfono
                    InputFieldWithButton(
                        label = "Email o Teléfono",
                        value = input,
                        onValueChange = { input = it },
                        buttonText = "Enviar Código",
                        isLoading = isLoading,
                        onClick = {
                            coroutineScope.launch {
                                val result = viewModel.checkIfUserExistsAndSendCode(input, context)
                                if (result) {
                                    isCodeScreen = true
                                    snackbarHostState.showSnackbar("Código enviado. Revisa tu correo.")
                                } else {
                                    snackbarHostState.showSnackbar("Usuario no encontrado.")
                                }
                            }
                        }
                    )
                } else {
                    // Paso 2: Ingresar código
                    InputFieldWithButton(
                        label = "Código de 6 dígitos",
                        value = code,
                        onValueChange = { code = it },
                        buttonText = "Verificar Código",
                        isLoading = isLoading,
                        onClick = {
                            coroutineScope.launch {
                                val verified = viewModel.verifyCode(
                                    input = input,
                                    enteredCode = code,
                                    context = context,
                                    snackbarHostState = snackbarHostState,
                                    onSuccess = {
                                        // Ya no navegamos aquí; la LaunchedEffect se encarga
                                    }
                                )
                                if (!verified) {
                                    snackbarHostState.showSnackbar("Código incorrecto o expirado.")
                                } else {
                                    // Limpia estados de pantalla
                                    input = ""
                                    code = ""
                                    isCodeScreen = false
                                    snackbarHostState.showSnackbar("Bienvenido, acceso exitoso.")
                                    // Como verified == true, ya se asignó _socioId.value
                                    // => LaunchedEffect(socioId) hará loadUserData y navegará a Home
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Link a Contacto
                Text(
                    text = "¿Problemas para iniciar sesión? Contáctanos",
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.clickable { onContactRedirect() }
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Pie de página
                Text(
                    text = "Created by {@gus}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontFamily = robotoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}



@Composable
fun InputFieldWithButton(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    buttonText: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CustomTextField(value = value, label = label, onValueChange = onValueChange)
        Spacer(modifier = Modifier.height(16.dp))
        CustomButton(text = buttonText, isLoading = isLoading, onClick = onClick)
    }
}


@Composable
fun CustomTextField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        textStyle = TextStyle(
            fontSize = 18.sp,
            color = Color.Black // Color del texto ingresado
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedIndicatorColor = Color.White,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
            cursorColor = Color.White,
            focusedLabelColor = Color.LightGray,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        )
    )
}

@Composable
fun CustomButton(text: String, isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.secondary
        ),
        elevation = ButtonDefaults.buttonElevation(10.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Text(text, fontWeight = FontWeight.SemiBold, fontFamily = robotoFontFamily)
        }
    }
}





