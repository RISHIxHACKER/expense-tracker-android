package com.rishi.expensetracker.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIcons {

    data class IconChoice(val key: String, val label: String, val icon: ImageVector)

    val allChoices: List<IconChoice> = listOf(
        IconChoice("restaurant", "Food", Icons.Rounded.Restaurant),
        IconChoice("directions_car", "Travel", Icons.Rounded.DirectionsCar),
        IconChoice("receipt_long", "Bills", Icons.Rounded.ReceiptLong),
        IconChoice("shopping_bag", "Shopping", Icons.Rounded.ShoppingBag),
        IconChoice("favorite", "Health", Icons.Rounded.Favorite),
        IconChoice("movie", "Entertainment", Icons.Rounded.Movie),
        IconChoice("school", "Education", Icons.Rounded.School),
        IconChoice("category", "Other", Icons.Rounded.Category),
        IconChoice("local_cafe", "Coffee", Icons.Rounded.LocalCafe),
        IconChoice("home", "Home", Icons.Rounded.Home),
        IconChoice("flight", "Trips", Icons.Rounded.Flight),
        IconChoice("fitness_center", "Fitness", Icons.Rounded.FitnessCenter),
        IconChoice("pets", "Pets", Icons.Rounded.Pets),
        IconChoice("card_giftcard", "Gifts", Icons.Rounded.CardGiftcard),
        IconChoice("subscriptions", "Subscriptions", Icons.Rounded.Subscriptions),
        IconChoice("local_gas_station", "Fuel", Icons.Rounded.LocalGasStation),
        IconChoice("work", "Work", Icons.Rounded.Work),
        IconChoice("savings", "Savings", Icons.Rounded.Savings)
    )

    private val iconMap: Map<String, ImageVector> = allChoices.associate { it.key to it.icon }

    fun resolve(iconName: String): ImageVector =
        iconMap[iconName] ?: Icons.Rounded.AccountBalanceWallet
}
