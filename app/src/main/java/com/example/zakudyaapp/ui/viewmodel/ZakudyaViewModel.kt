package com.example.zakudyaapp.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import com.example.zakudyaapp.R
import com.example.zakudyaapp.ui.model.FoodItem

data class CustomerUser(
    val name: String,
    val email: String,
    val phone: String
)

data class UserAccount(
    val name: String,
    val email: String,
    val phone: String,
    val pass: String
)

data class OrderRecord(
    val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val itemsSummary: String,
    val total: Int,
    val location: String,
    val time: String,
    val paymentMethod: String,
    val timestamp: Long = System.currentTimeMillis()
)

class ZakudyaViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("zakudya_prefs", Context.MODE_PRIVATE)

    // Live reactive menu items list with categories
    val menuItems = mutableStateListOf(
        FoodItem("Chips and Chicken", 5000, R.drawable.chips_chicken, "Crispy golden fries with tender seasoned chicken", "Meals"),
        FoodItem("Nsima and fish", 3500, R.drawable.nsima_fish, "Traditional thick maize meal served with savory spiced fish", "Meals"),
        FoodItem("Nsima and offals", 4000, R.drawable.nsima_offals, "Traditional thick maize meal served with tender seasoned offals", "Meals"),
        FoodItem("Rice and sausage", 3000, R.drawable.rice_sausage, "Aromatic spiced rice with slow-cooked tender beef stew", "Meals"),
        FoodItem("Rice and Beans", 2500, R.drawable.rice_beans, "Aromatic spiced rice served with savory cooked beans", "Meals"),
        FoodItem("Samosa", 500, R.drawable.samosa, "Crispy pastry filled with seasoned meat or vegetables", "Snacks"),
        FoodItem("Mandazi", 300, R.drawable.mandazi, "Sweet, fluffy traditional fried golden dough buns", "Snacks"),
        FoodItem("Soft Drink", 1200, R.drawable.mandazi, "Chilled refreshing beverage (Coca-Cola, Fanta, Sprite)", "Drinks")
    )

    // Quantities mapped to menu items
    val quantities = mutableStateListOf<Int>().apply { repeat(menuItems.size) { add(0) } }

    // Navigation and workflow state
    var currentScreen = mutableStateOf("menu")
    var hasActiveOrder = mutableStateOf(prefs.getBoolean("has_active_order", false))
    val orderedQuantities = mutableStateListOf<Int>().apply {
        repeat(menuItems.size) { i ->
            add(prefs.getInt("ordered_qty_$i", 0))
        }
    }

    // Customer Authentication & Registration state
    var isUserAuthenticated = mutableStateOf(prefs.getBoolean("user_authenticated", false))
    var currentCustomer = mutableStateOf(
        CustomerUser(
            name = prefs.getString("cust_name", "Zakudya Foodie") ?: "Zakudya Foodie",
            email = prefs.getString("cust_email", "foodie@zakudya.mw") ?: "foodie@zakudya.mw",
            phone = prefs.getString("cust_phone", "+265 99 123 4567") ?: "+265 99 123 4567"
        )
    )

    // Registered user accounts database in SharedPreferences
    private fun getRegisteredAccounts(): MutableMap<String, UserAccount> {
        val usersStr = prefs.getString("registered_users_json", "") ?: ""
        val map = mutableMapOf<String, UserAccount>()
        // Default pre-registered demo account
        map["foodie@zakudya.mw"] = UserAccount("Zakudya Foodie", "foodie@zakudya.mw", "+265 99 123 4567", "password123")

        if (usersStr.isNotBlank()) {
            usersStr.split(";").forEach { entry ->
                val parts = entry.split("|")
                if (parts.size >= 4) {
                    map[parts[1]] = UserAccount(parts[0], parts[1], parts[2], parts[3])
                }
            }
        }
        return map
    }

    private fun saveAccount(account: UserAccount) {
        val accounts = getRegisteredAccounts()
        accounts[account.email] = account
        val serialized = accounts.values.joinToString(";") { "${it.name}|${it.email}|${it.phone}|${it.pass}" }
        prefs.edit().putString("registered_users_json", serialized).apply()
    }

    fun registerUser(name: String, email: String, phone: String, pass: String): Boolean {
        saveAccount(UserAccount(name, email, phone, pass))
        authenticateUser(name, email, phone)
        return true
    }

    fun validateLogin(email: String, pass: String): Boolean {
        val accounts = getRegisteredAccounts()
        val account = accounts[email]
        if (account != null && account.pass == pass) {
            authenticateUser(account.name, account.email, account.phone)
            return true
        }
        return false
    }

    // Order Alert Notification state
    var showNewOrderAlert = mutableStateOf(false)
    var lastPlacedOrderRecord = mutableStateOf<OrderRecord?>(null)
    val orderHistory = mutableStateListOf<OrderRecord>()

    // Admin authentication state
    var isAdminLoggedIn = mutableStateOf(false)

    // Profile & Checkout state (Transient per session)
    var permanentAddress = mutableStateOf("")
    var location = mutableStateOf(prefs.getString("order_location", "") ?: "")
    var time = mutableStateOf(prefs.getString("order_time", "") ?: "")
    var instructions = mutableStateOf(prefs.getString("order_instructions", "") ?: "")
    var paymentMethod = mutableStateOf("Cash on Delivery")

    // Settings state with local persistence
    var isNotificationsEnabled = mutableStateOf(prefs.getBoolean("notifications", true))
    var selectedTheme = mutableStateOf(prefs.getString("theme", "System Default") ?: "System Default")
    var selectedLanguage = mutableStateOf(prefs.getString("language", "English") ?: "English")

    fun authenticateUser(name: String = "Zakudya Foodie", email: String = "foodie@zakudya.mw", phone: String = "+265 99 123 4567") {
        isUserAuthenticated.value = true
        currentCustomer.value = CustomerUser(name, email, phone)
        prefs.edit()
            .putBoolean("user_authenticated", true)
            .putString("cust_name", name)
            .putString("cust_email", email)
            .putString("cust_phone", phone)
            .apply()
    }

    fun logoutCustomer() {
        isUserAuthenticated.value = false
        for (i in quantities.indices) {
            quantities[i] = 0
        }
        hasActiveOrder.value = false
        for (i in orderedQuantities.indices) {
            orderedQuantities[i] = 0
        }
        orderHistory.clear()
        prefs.edit()
            .putBoolean("user_authenticated", false)
            .putBoolean("has_active_order", false)
            .apply()
    }

    fun updateAddress(newAddress: String) {
        permanentAddress.value = newAddress
    }

    fun updatePaymentMethod(newMethod: String) {
        paymentMethod.value = newMethod
    }

    fun updateSettings(notifs: Boolean, theme: String, lang: String) {
        isNotificationsEnabled.value = notifs
        selectedTheme.value = theme
        selectedLanguage.value = lang
        prefs.edit()
            .putBoolean("notifications", notifs)
            .putString("theme", theme)
            .putString("language", lang)
            .apply()
    }

    fun addFoodItem(name: String, price: Int, description: String, imageRes: Int = R.drawable.mandazi) {
        menuItems.add(FoodItem(name, price, imageRes, description, "Meals"))
        quantities.add(0)
        orderedQuantities.add(0)
    }

    fun calculateTotal(): Int {
        return menuItems.indices.sumOf { menuItems[it].price * quantities[it] }
    }

    fun calculateOrderedTotal(): Int {
        return menuItems.indices.sumOf { menuItems[it].price * orderedQuantities[it] }
    }

    fun itemCount(): Int = quantities.sum()

    fun placeOrder() {
        hasActiveOrder.value = true
        val itemsText = menuItems.indices
            .filter { quantities[it] > 0 }
            .joinToString(", ") { "${quantities[it]}x ${menuItems[it].name}" }

        val record = OrderRecord(
            orderId = "ZK-${System.currentTimeMillis().toString().takeLast(6)}",
            customerName = currentCustomer.value.name,
            customerPhone = currentCustomer.value.phone,
            itemsSummary = itemsText,
            total = calculateTotal(),
            location = location.value,
            time = time.value,
            paymentMethod = paymentMethod.value
        )
        lastPlacedOrderRecord.value = record
        orderHistory.add(0, record)
        showNewOrderAlert.value = true

        val editor = prefs.edit().putBoolean("has_active_order", true)
        for (i in quantities.indices) {
            orderedQuantities[i] = quantities[i]
            editor.putInt("ordered_qty_$i", quantities[i])
            quantities[i] = 0
        }
        editor.putString("order_location", location.value)
            .putString("order_time", time.value)
            .putString("order_instructions", instructions.value)
            .apply()
        currentScreen.value = "confirm"
    }

    fun resetOrder() {
        for (i in orderedQuantities.indices) orderedQuantities[i] = 0
        hasActiveOrder.value = false
        location.value = ""
        time.value = ""
        instructions.value = ""
        paymentMethod.value = "Cash on Delivery"

        prefs.edit()
            .putBoolean("has_active_order", false)
            .remove("order_location")
            .remove("order_time")
            .remove("order_instructions")
            .apply()

        currentScreen.value = "menu"
    }
}
