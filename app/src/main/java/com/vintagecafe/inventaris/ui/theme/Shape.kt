package com.vintagecafe.inventaris.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),  // Input fields, buttons
    large = RoundedCornerShape(16.dp),   // Cards
    extraLarge = RoundedCornerShape(20.dp) // Hero Card
)
