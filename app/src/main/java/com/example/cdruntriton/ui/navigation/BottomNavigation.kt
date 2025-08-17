package com.example.cdruntriton.ui.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.cdruntriton.ui.tienda.TiendaViewModel


@Composable
fun BottomNavigationBar(
    navController: NavHostController,
    tiendaViewModel: TiendaViewModel, // Recibe tiendaViewModel como parámetro
    onMenuClick: () -> Unit
) {
    NavigationBar {


        // Elemento de Notificaciones
        NavigationBarItem(
            icon = { Icon(NavigationItem.Notificaciones.icon, contentDescription = null) },
            label = { Text(NavigationItem.Notificaciones.title) },
            selected = currentRoute(navController) == NavigationItem.Notificaciones.route, // Corrección aquí
            onClick = { navController.navigate(NavigationItem.Notificaciones.route) }
        )


        // Icono del carrito con el contador de productos
        NavigationBarItem(
            icon = {
                BadgedBox(
                    badge = {
                        if (tiendaViewModel.cantidadEnCarrito > 0) {
                            Badge {
                                Text(tiendaViewModel.cantidadEnCarrito.toString())
                            }
                        }
                    }
                ) {
                    Icon(NavigationItem.Carrito.icon, contentDescription = null)
                }
            },
            label = { Text(NavigationItem.Carrito.title) },
            selected = false,
            onClick = {
                navController.navigate(NavigationItem.Carrito.route)
            }
        )

        NavigationBarItem(
            icon = { Icon(NavigationItem.Menu.icon, contentDescription = null) },
            label = { Text(NavigationItem.Menu.title) },
            selected = false,
            onClick = {
                onMenuClick()
            }
        )
    }
}

    @Composable
    fun currentRoute(navController: NavHostController): String? {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        return navBackStackEntry?.destination?.route
    }



