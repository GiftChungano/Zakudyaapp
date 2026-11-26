package com.example.zakudyaapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ZakudyaBottomNavBar(
    currentScreen: String,
    itemCount: Int,
    hasActiveOrder: Boolean,
    onTabSelected: (String) -> Unit
) {
    if (currentScreen == "menu" || currentScreen == "cart" || currentScreen == "orders" || currentScreen == "profile") {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            NavigationBarItem(
                icon = { Icon(Icons.Default.Restaurant, contentDescription = "Menu") },
                label = { Text("Menu") },
                selected = currentScreen == "menu",
                onClick = { onTabSelected("menu") }
            )
            NavigationBarItem(
                icon = {
                    Box {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        if (itemCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text("$itemCount")
                            }
                        }
                    }
                },
                label = { Text("Cart") },
                selected = currentScreen == "cart",
                onClick = { onTabSelected("cart") }
            )
            NavigationBarItem(
                icon = {
                    Box {
                        Icon(Icons.Default.Receipt, contentDescription = "Orders")
                        if (hasActiveOrder) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text("1")
                            }
                        }
                    }
                },
                label = { Text("Orders") },
                selected = currentScreen == "orders",
                onClick = { onTabSelected("orders") }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                label = { Text("Profile") },
                selected = currentScreen == "profile",
                onClick = { onTabSelected("profile") }
            )
        }
    }
}
