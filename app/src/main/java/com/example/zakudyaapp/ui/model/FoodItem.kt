package com.example.zakudyaapp.ui.model

import com.example.zakudyaapp.R
import java.text.NumberFormat
import java.util.Locale

data class FoodItem(
    val name: String,
    val price: Int,
    val imageRes: Int,
    val description: String,
    val category: String = "Meals"
)

val menuItems = listOf(
    FoodItem("Chips and Chicken", 5000, R.drawable.chips_chicken, "Crispy golden fries with tender seasoned chicken", "Meals"),
    FoodItem("Nsima and fish", 3500, R.drawable.nsima_fish, "Traditional thick maize meal served with savory spiced fish", "Meals"),
    FoodItem("Nsima and offals", 4000, R.drawable.nsima_offals, "Traditional thick maize meal served with tender seasoned offals", "Meals"),
    FoodItem("Rice and sausage", 3000, R.drawable.rice_sausage, "Aromatic spiced rice with slow-cooked tender beef stew", "Meals"),
    FoodItem("Rice and Beans", 2500, R.drawable.rice_beans, "Aromatic spiced rice served with savory cooked beans", "Meals"),
    FoodItem("Samosa", 500, R.drawable.samosa, "Crispy pastry filled with seasoned meat or vegetables", "Snacks"),
    FoodItem("Mandazi", 300, R.drawable.mandazi, "Sweet, fluffy traditional fried golden dough buns", "Snacks"),
    FoodItem("Soft Drink", 1200, R.drawable.soft_drink, "Chilled refreshing beverage (Coca-Cola, Fanta, Sprite)", "Drinks")
)

// Top-level function for calculating total (refactored for testability)
fun calculateTotal(items: List<FoodItem>, quantities: List<Int>): Int {
    return items.indices.sumOf { items[it].price * quantities[it] }
}

fun formatKwacha(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "MK ${formatter.format(amount)}"
}
