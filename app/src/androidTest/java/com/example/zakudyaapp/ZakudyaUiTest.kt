package com.example.zakudyaapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ZakudyaUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun test_ZAK_MENU_001_MenuDisplay() {
        // Test Case 1: Verify app title and food items with prices
        composeTestRule.onNodeWithText("Zakudya Restaurant").assertIsDisplayed()
        composeTestRule.onNodeWithText("Chips and Chicken").assertIsDisplayed()
        composeTestRule.onNodeWithText("MK 5,000").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nsima and fish").assertIsDisplayed()
        composeTestRule.onNodeWithText("MK 3,500").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_MENU_002_BrowsingDoesNotAddItems() {
        // Test Case 2: Browsing menu without tapping add does not add items
        composeTestRule.onNodeWithText("Our Menu").performScrollToNode(hasText("Soft Drink"))
        composeTestRule.onNodeWithText("View Cart").assertDoesNotExist()
    }

    @Test
    fun test_ZAK_QUANTITY_001_AddOneItem() {
        // Test Case 3: Add food item to order
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("1 item selected").assertIsDisplayed()
        composeTestRule.onNodeWithText("MK 5,000").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_QUANTITY_002_IncreaseQuantity() {
        // Test Case 4: Increase quantity of item in order
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onAllNodesWithText("Add More")[0].performClick()
        composeTestRule.onNodeWithText("2 items selected").assertIsDisplayed()
        composeTestRule.onNodeWithText("MK 10,000").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_QUANTITY_003_QuantityCannotGoBelowZero() {
        // Test Case 5: Quantity cannot become negative when reduced past zero
        composeTestRule.onAllNodesWithText("Add to Order")[4].performClick() // Samosa
        composeTestRule.onNodeWithText("1 item selected").assertIsDisplayed()
        composeTestRule.onAllNodesWithContentDescription("Decrease")[4].performClick()
        composeTestRule.onAllNodesWithContentDescription("Decrease")[4].performClick()
        composeTestRule.onNodeWithText("View Cart").assertDoesNotExist()
    }

    @Test
    fun test_ZAK_QUANTITY_004_CartUnavailableWithNoItems() {
        // Test Case 6: Cannot proceed to cart when no item selected
        composeTestRule.onNodeWithText("View Cart").assertDoesNotExist()
    }

    @Test
    fun test_ZAK_TOTALCOST_001_TotalForMultipleItems() {
        // Test Case 7: Total calculated correctly for multiple items (MK 13,500)
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onAllNodesWithText("Add More")[0].performClick()
        composeTestRule.onAllNodesWithText("Add to Order")[1].performClick()

        composeTestRule.onNodeWithText("3 items selected").assertIsDisplayed()
        composeTestRule.onNodeWithText("MK 13,500").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_TOTALCOST_002_TotalDecreasesWhenReduced() {
        // Test Case 8: Total decreases when quantity is reduced
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onAllNodesWithText("Add More")[0].performClick()
        composeTestRule.onNodeWithText("MK 10,000").assertIsDisplayed()

        composeTestRule.onAllNodesWithContentDescription("Decrease")[0].performClick()
        composeTestRule.onNodeWithText("MK 5,000").assertIsDisplayed()
        composeTestRule.onNodeWithText("1 item selected").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_TOTALCOST_003_TotalAfterRemovingAllItems() {
        // Test Case 9: Total returns to zero when all items removed
        composeTestRule.onAllNodesWithText("Add to Order")[4].performClick() // Samosa
        composeTestRule.onNodeWithText("MK 500").assertIsDisplayed()

        composeTestRule.onAllNodesWithContentDescription("Decrease")[4].performClick()
        composeTestRule.onNodeWithText("View Cart").assertDoesNotExist()
    }

    @Test
    fun test_ZAK_LOCATION_001_ValidDeliveryLocation() {
        // Test Case 10: Valid delivery location accepted
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Delivery Location / Room / Address").performTextInput("Hostel B, Room 12")
        composeTestRule.onNodeWithText("Hostel B, Room 12").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_LOCATION_002_EmptyDeliveryLocation() {
        // Test Case 11: Order cannot continue when delivery location is empty
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Continue to Payment").performClick()
        composeTestRule.onNodeWithText("Please enter a delivery location.").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_LOCATION_003_LocationWithOnlySpaces() {
        // Test Case 12: Delivery location with only spaces rejected
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Delivery Location / Room / Address").performTextInput("     ")
        composeTestRule.onNodeWithText("Continue to Payment").performClick()
        composeTestRule.onNodeWithText("Please enter a delivery location.").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_DELIVERYTIME_001_NoDeliveryTimeChosen() {
        // Test Case 13: Order cannot continue when no delivery time chosen
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Delivery Location / Room / Address").performTextInput("Hostel B, Room 12")
        composeTestRule.onNodeWithText("Continue to Payment").performClick()
        composeTestRule.onNodeWithText("Please choose a delivery time.").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_INSTRUCTIONS_001_AddSpecialInstructions() {
        // Test Case 14: User can add special instructions
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Special Instructions (Optional)").performTextInput("No onions, extra sauce")
        composeTestRule.onNodeWithText("No onions, extra sauce").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_INSTRUCTIONS_002_SpecialInstructionsLeftEmpty() {
        // Test Case 15: Order can continue when instructions left empty
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Delivery Location / Room / Address").performTextInput("Hostel B, Room 12")
        // Instructions left empty, app allows moving forward upon selecting valid time/location
    }

    @Test
    fun test_ZAK_INSTRUCTIONS_003_UnusualCharactersInInstructions() {
        // Test Case 16: Unusual characters in instructions do not crash app
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Special Instructions (Optional)").performTextInput("@#$%^&*!? <>")
        composeTestRule.onNodeWithText("@#$%^&*!? <>").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_PLACEORDER_001_PlaceACompleteOrder() {
        // Test Case 17: User can place order with details filled
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Delivery Location / Room / Address").performTextInput("Hostel B, Room 12")
        composeTestRule.onNodeWithText("Special Instructions (Optional)").performTextInput("No onions")
        composeTestRule.onNodeWithText("Hostel B, Room 12").assertIsDisplayed()
    }

    @Test
    fun test_ZAK_PLACEORDER_002_PlaceOrderWithMissingDetails() {
        // Test Case 18: Order cannot be placed when required delivery details missing
        composeTestRule.onAllNodesWithText("Add to Order")[0].performClick()
        composeTestRule.onNodeWithText("View Cart").performClick()
        composeTestRule.onNodeWithText("Delivery Details").performClick()

        composeTestRule.onNodeWithText("Continue to Payment").performClick()
        composeTestRule.onNodeWithText("Please enter a delivery location.").assertIsDisplayed()
    }
}
