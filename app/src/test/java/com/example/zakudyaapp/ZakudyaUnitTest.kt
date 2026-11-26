package com.example.zakudyaapp

import com.example.zakudyaapp.ui.model.calculateTotal
import com.example.zakudyaapp.ui.model.formatKwacha
import com.example.zakudyaapp.ui.model.menuItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZakudyaUnitTest {

    @Test
    fun testFormatKwacha() {
        assertEquals("MK 5,000", formatKwacha(5000))
        assertEquals("MK 1,200", formatKwacha(1200))
        assertEquals("MK 300", formatKwacha(300))
    }

    @Test
    fun testMenuCatalogNotEmptyAndValid() {
        assertTrue("Menu list should not be empty", menuItems.isNotEmpty())
        for (item in menuItems) {
            assertTrue("Item name should not be blank", item.name.isNotBlank())
            assertTrue("Item price should be greater than 0", item.price > 0)
        }
    }

    @Test
    fun testCalculateTotalWithNoItems() {
        val quantities = List(menuItems.size) { 0 }
        val total = calculateTotal(menuItems, quantities)
        assertEquals(0, total)
    }

    @Test
    fun testCalculateTotalForOneItem() {
        val quantities = mutableListOf(1).apply { repeat(menuItems.size - 1) { add(0) } }
        val total = calculateTotal(menuItems, quantities)
        assertEquals(menuItems[0].price, total)
    }

    @Test
    fun testCalculateTotalForMultipleItemsWithDifferentQuantities() {
        val quantities = mutableListOf(2, 1).apply { repeat(menuItems.size - 2) { add(0) } }
        val expectedTotal = (menuItems[0].price * 2) + (menuItems[1].price * 1)
        val total = calculateTotal(menuItems, quantities)
        assertEquals(expectedTotal, total)
    }

    @Test
    fun testCalculateTotalDecreasesWhenQuantityReduced() {
        val quantitiesBefore = mutableListOf(2, 1).apply { repeat(menuItems.size - 2) { add(0) } }
        val totalBefore = calculateTotal(menuItems, quantitiesBefore)

        val quantitiesAfter = mutableListOf(1, 1).apply { repeat(menuItems.size - 2) { add(0) } }
        val totalAfter = calculateTotal(menuItems, quantitiesAfter)

        assertTrue("Total should decrease when quantity is reduced", totalAfter < totalBefore)
        assertEquals(menuItems[0].price + menuItems[1].price, totalAfter)
    }
}
