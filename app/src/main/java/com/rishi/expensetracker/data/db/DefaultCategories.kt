package com.rishi.expensetracker.data.db

object DefaultCategories {
    val items: List<CategoryEntity> = listOf(
        CategoryEntity(
            name = "Food",
            iconName = "restaurant",
            colorHex = "#F97316",
            isDefault = true
        ),
        CategoryEntity(
            name = "Travel",
            iconName = "directions_car",
            colorHex = "#3B82F6",
            isDefault = true
        ),
        CategoryEntity(
            name = "Bills",
            iconName = "receipt_long",
            colorHex = "#A855F7",
            isDefault = true
        ),
        CategoryEntity(
            name = "Shopping",
            iconName = "shopping_bag",
            colorHex = "#EC4899",
            isDefault = true
        ),
        CategoryEntity(
            name = "Health",
            iconName = "favorite",
            colorHex = "#EF4444",
            isDefault = true
        ),
        CategoryEntity(
            name = "Entertainment",
            iconName = "movie",
            colorHex = "#EAB308",
            isDefault = true
        ),
        CategoryEntity(
            name = "Education",
            iconName = "school",
            colorHex = "#14B8A6",
            isDefault = true
        ),
        CategoryEntity(
            name = "Other",
            iconName = "category",
            colorHex = "#64748B",
            isDefault = true
        )
    )
}
