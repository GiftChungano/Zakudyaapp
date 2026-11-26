package com.example.zakudyaapp

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.zakudyaapp.ui.model.formatKwacha
import com.example.zakudyaapp.ui.screens.*
import com.example.zakudyaapp.ui.theme.ZakudyaAppTheme
import com.example.zakudyaapp.ui.viewmodel.ZakudyaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZakudyaApp()
        }
    }
}

@Composable
fun ZakudyaApp() {
    val context = LocalContext.current.applicationContext as Application
    val viewModel = remember { ZakudyaViewModel(context) }
    val quantities = viewModel.quantities
    val orderedQuantities = viewModel.orderedQuantities

    val darkTheme = when (viewModel.selectedTheme.value) {
        "Light Mode" -> false
        "Dark Mode" -> true
        else -> isSystemInDarkTheme()
    }

    val total = viewModel.calculateTotal()
    val orderedTotal = viewModel.calculateOrderedTotal()
    val itemCount = viewModel.itemCount()

    ZakudyaAppTheme(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (viewModel.currentScreen.value) {
                "menu" -> MenuScreen(
                    quantities = quantities,
                    total = total,
                    itemCount = itemCount,
                    currentScreen = viewModel.currentScreen.value,
                    hasActiveOrder = viewModel.hasActiveOrder.value,
                    onNavigate = { screen ->
                        if ((screen == "cart" || screen == "orders") && !viewModel.isUserAuthenticated.value) {
                            viewModel.currentScreen.value = "auth_screen"
                        } else {
                            viewModel.currentScreen.value = screen
                        }
                    },
                    onContinue = {
                        if (!viewModel.isUserAuthenticated.value) {
                            viewModel.currentScreen.value = "auth_screen"
                        } else {
                            viewModel.currentScreen.value = "cart"
                        }
                    }
                )
                "cart" -> CartScreen(
                    quantities = quantities,
                    total = total,
                    currentScreen = viewModel.currentScreen.value,
                    hasActiveOrder = viewModel.hasActiveOrder.value,
                    onNavigate = { screen ->
                        if (screen == "orders" && !viewModel.isUserAuthenticated.value) {
                            viewModel.currentScreen.value = "auth_screen"
                        } else {
                            viewModel.currentScreen.value = screen
                        }
                    },
                    onBack = { viewModel.currentScreen.value = "menu" },
                    onContinue = { viewModel.currentScreen.value = "details" }
                )
                "details" -> DetailsScreen(
                    total = total,
                    location = viewModel.location.value,
                    onLocationChange = { viewModel.location.value = it },
                    permanentAddress = viewModel.permanentAddress.value,
                    time = viewModel.time.value,
                    onTimeChange = { viewModel.time.value = it },
                    instructions = viewModel.instructions.value,
                    onInstructionsChange = { viewModel.instructions.value = it },
                    onBack = { viewModel.currentScreen.value = "cart" },
                    onContinue = { viewModel.currentScreen.value = "payment" }
                )
                "payment" -> PaymentScreen(
                    total = total,
                    selectedPaymentMethod = viewModel.paymentMethod.value,
                    onPaymentMethodChange = { viewModel.paymentMethod.value = it },
                    onBack = { viewModel.currentScreen.value = "details" },
                    onPlaceOrder = {
                        viewModel.placeOrder()
                    }
                )
                "confirm" -> ConfirmScreen(
                    quantities = orderedQuantities,
                    total = orderedTotal,
                    location = viewModel.location.value,
                    time = viewModel.time.value,
                    instructions = viewModel.instructions.value,
                    paymentMethod = viewModel.paymentMethod.value,
                    onViewOrders = {
                        viewModel.currentScreen.value = "orders"
                    }
                )
                "orders" -> OrdersScreen(
                    hasActiveOrder = viewModel.hasActiveOrder.value,
                    orderedQuantities = orderedQuantities,
                    total = orderedTotal,
                    location = viewModel.location.value,
                    time = viewModel.time.value,
                    instructions = viewModel.instructions.value,
                    paymentMethod = viewModel.paymentMethod.value,
                    currentScreen = viewModel.currentScreen.value,
                    itemCount = itemCount,
                    onNavigate = { viewModel.currentScreen.value = it },
                    onNewOrder = {
                        viewModel.resetOrder()
                    }
                )
                "profile" -> ProfileScreen(
                    currentScreen = viewModel.currentScreen.value,
                    itemCount = itemCount,
                    hasActiveOrder = viewModel.hasActiveOrder.value,
                    customer = viewModel.currentCustomer.value,
                    isCustomerLoggedIn = viewModel.isUserAuthenticated.value,
                    onCustomerLogout = { viewModel.logoutCustomer() },
                    permanentAddress = viewModel.permanentAddress.value,
                    onAddressChange = { viewModel.updateAddress(it) },
                    defaultPaymentMethod = viewModel.paymentMethod.value,
                    onPaymentMethodChange = { viewModel.updatePaymentMethod(it) },
                    isNotificationsEnabled = viewModel.isNotificationsEnabled.value,
                    onNotificationsChange = { notifs ->
                        viewModel.updateSettings(notifs, viewModel.selectedTheme.value, viewModel.selectedLanguage.value)
                    },
                    selectedTheme = viewModel.selectedTheme.value,
                    onThemeChange = { theme ->
                        viewModel.updateSettings(viewModel.isNotificationsEnabled.value, theme, viewModel.selectedLanguage.value)
                    },
                    selectedLanguage = viewModel.selectedLanguage.value,
                    onLanguageChange = { lang ->
                        viewModel.updateSettings(viewModel.isNotificationsEnabled.value, viewModel.selectedTheme.value, lang)
                    },
                    isAdminLoggedIn = viewModel.isAdminLoggedIn.value,
                    onAdminLogout = { viewModel.isAdminLoggedIn.value = false },
                    onNavigate = { screen ->
                        if ((screen == "cart" || screen == "orders") && !viewModel.isUserAuthenticated.value) {
                            viewModel.currentScreen.value = "auth_screen"
                        } else {
                            viewModel.currentScreen.value = screen
                        }
                    }
                )
                "auth_screen" -> AuthScreen(
                    onAuthSuccess = {
                        viewModel.isUserAuthenticated.value = true
                        viewModel.currentScreen.value = "menu"
                    },
                    onBack = { viewModel.currentScreen.value = "menu" },
                    viewModel = viewModel
                )
                "customer_login" -> CustomerLoginScreen(
                    onLoginDone = { name, email, phone ->
                        viewModel.authenticateUser(name, email, phone)
                        viewModel.currentScreen.value = "profile"
                    },
                    onBack = { viewModel.currentScreen.value = "profile" }
                )
                "login" -> LoginScreen(
                    onLoginSuccess = {
                        viewModel.isAdminLoggedIn.value = true
                        viewModel.currentScreen.value = "upload"
                    },
                    onBack = { viewModel.currentScreen.value = "profile" }
                )
                "upload" -> UploadFoodScreen(
                    onAddFood = { name, price, desc, img ->
                        viewModel.addFoodItem(name, price, desc, img)
                        viewModel.currentScreen.value = "menu"
                    },
                    onBack = { viewModel.currentScreen.value = "profile" }
                )
            }
        }
    }

    // Real-Time Order Alert / Notification Popup when food is ordered
    if (viewModel.showNewOrderAlert.value) {
        val lastOrder = viewModel.lastPlacedOrderRecord.value
        AlertDialog(
            onDismissRequest = { viewModel.showNewOrderAlert.value = false },
            title = { Text("🔔 New Food Order Alert!", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Food order successfully placed!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (lastOrder != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Order ID: ${lastOrder.orderId}")
                        Text("Customer: ${lastOrder.customerName}")
                        Text("Phone: ${lastOrder.customerPhone}")
                        Text("Ordered Items: ${lastOrder.itemsSummary}")
                        Text("Total: ${formatKwacha(lastOrder.total)}")
                        Text("Delivery Location: ${lastOrder.location}")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.showNewOrderAlert.value = false
                        viewModel.currentScreen.value = "orders"
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("View Orders & Details")
                }
            }
        )
    }
}
