package com.example.cdruntriton.ui.runtrientreno.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cdruntriton.ui.theme.robotoFontFamily


@Composable
fun ParticipantsCounter(participants: List<String>) {
    Text(
        text = "Participantes: ${participants.size}", // Mostrar el tamaño de la lista actualizada
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 16.sp,
            color = Color.Black,
            fontFamily = robotoFontFamily
        ),
        modifier = Modifier.padding(8.dp)
    )
}







