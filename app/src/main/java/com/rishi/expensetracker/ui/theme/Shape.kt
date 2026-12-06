package com.rishi.expensetracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val ExpenseTrackerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(Dimens.ChipRadius),
    large = RoundedCornerShape(Dimens.CardRadius),
    extraLarge = RoundedCornerShape(Dimens.NavBarRadius)
)
