package com.vintagecafe.inventaris.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Colors & Gradient Steps
val EmeraldPrimary = Color(0xFF10B981)
val TealMedium = Color(0xFF0D9488)
val TealDeep = Color(0xFF0F766E)

val SoftMint = Color(0xFFD1FAE5)
val SoftMintLight = Color(0xFFE6F4F1)

// Semantic Colors
val SemanticSuccessText = Color(0xFF10B981)
val SemanticSuccessBg = Color(0xFFECFDF5)

val SemanticWarningText = Color(0xFFF59E0B)
val SemanticWarningBg = Color(0xFFFFFBEB)

val SemanticErrorText = Color(0xFFEF4444)
val SemanticErrorBg = Color(0xFFFEF2F2)

// Neutral Surfaces & Text
val ScreenBackground = Color(0xFFF8FAFC)
val SurfaceWhite = Color(0xFFFFFFFF)
val BorderLight = Color(0xFFE2E8F0)

val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF64748B)

// Primary Gradient Brush
val PrimaryGradient = Brush.linearGradient(
    colors = listOf(
        EmeraldPrimary,
        TealMedium,
        TealDeep
    )
)
