package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Foundry Primary Identity Colors - Modern Dark Hierarchy
val FoundryCharcoalDark = Color(0xFF090A0E)
val FoundryCharcoalSurface = Color(0xFF111319)
val FoundryCharcoalCard = Color(0xFF181B24)
val FoundryCharcoalCardElevated = Color(0xFF202430)
val FoundryBorderDark = Color(0xFF2A2F3E)
val FoundryBorderGlow = Color(0x33FF6B00)

// Vibrant Accent Colors
val FoundryOrangePrimary = Color(0xFFFF6B00)
val FoundryOrangeLight = Color(0xFFFF8533)
val FoundryOrangeDark = Color(0xFFE05300)
val FoundryOrangeGradientEnd = Color(0xFFFF4500)

val FoundryPurpleSecondary = Color(0xFFA855F7)
val FoundryPurpleLight = Color(0xFFC084FC)
val FoundryMagentaAccent = Color(0xFFD946EF)
val FoundryCyanAccent = Color(0xFF06B6D4)
val FoundryEmeraldAccent = Color(0xFF10B981)

// Dark Theme Typography Colors
val FoundryTextPrimaryDark = Color(0xFFF8FAFC)
val FoundryTextSecondaryDark = Color(0xFF94A3B8)
val FoundryTextMutedDark = Color(0xFF64748B)

// Light Theme Alternatives (Clean, Crisp & Modern)
val FoundryLightBg = Color(0xFFF8FAFC)
val FoundryLightSurface = Color(0xFFFFFFFF)
val FoundryLightCard = Color(0xFFFFFFFF)
val FoundryLightBorder = Color(0xFFE2E8F0)
val FoundryTextPrimaryLight = Color(0xFF0F172A)
val FoundryTextSecondaryLight = Color(0xFF475569)
val FoundryTextMutedLight = Color(0xFF94A3B8)

// Modern UI Gradients
val FoundryPrimaryGradient = Brush.horizontalGradient(
    colors = listOf(FoundryOrangePrimary, FoundryOrangeGradientEnd)
)

val FoundryPurpleGradient = Brush.horizontalGradient(
    colors = listOf(FoundryPurpleSecondary, FoundryMagentaAccent)
)

val FoundryHeroGlowGradient = Brush.radialGradient(
    colors = listOf(
        FoundryOrangePrimary.copy(alpha = 0.25f),
        FoundryPurpleSecondary.copy(alpha = 0.12f),
        Color.Transparent
    )
)

