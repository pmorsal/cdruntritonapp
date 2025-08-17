package com.example.cdruntriton.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationItem(var route: String, var icon: ImageVector, var title: String) {
    data object Notificaciones : NavigationItem("notificaciones", Icons.Filled.Notifications, "Notificaciones")
    data object Carrito : NavigationItem("Carrito", Icons.Filled.ShoppingCart, "Carrito")
    data object Menu : NavigationItem("menu", Icons.Filled.Menu, "Menú")
}

