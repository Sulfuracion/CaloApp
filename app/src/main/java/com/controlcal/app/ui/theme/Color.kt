package com.controlcal.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * CaloApp Design System color palette.
 * All hex values match tokens.json / README.md verbatim.
 */
@Immutable
data class CaloPalette(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val surfaceRaised: Color,
    val outline: Color,
    val ink: Color,
    val inkMuted: Color,
    val brand: Color,
    val brandStrong: Color,
    val onBrand: Color,
    val brandSoft: Color,
    val brandInk: Color,
    val protein: Color,
    val carbs: Color,
    val fat: Color,
    val water: Color,
    val activity: Color,
    val weight: Color,
    val statusGood: Color,
    val statusFair: Color,
    val statusAlert: Color,
    val scrim: Color,
)

object CaloColors {
    val Light = CaloPalette(
        bg = Color(0xFFF4F4F6),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFECECEF),
        surfaceRaised = Color(0xFFFFFFFF),
        outline = Color(0xFFE2E2E6),
        ink = Color(0xFF111114),
        inkMuted = Color(0xFF5C5C63),
        brand = Color(0xFFF0531C),
        brandStrong = Color(0xFFC93D0C),
        onBrand = Color(0xFFFFFFFF),
        brandSoft = Color(0xFFFFE8DF),
        brandInk = Color(0xFFB3340A),
        protein = Color(0xFFE03B6E),
        carbs = Color(0xFFC27C00),
        fat = Color(0xFF7D55E6),
        water = Color(0xFF1F7FE0),
        activity = Color(0xFF17A058),
        weight = Color(0xFF0F8F88),
        statusGood = Color(0xFF17A058),
        statusFair = Color(0xFFC27C00),
        statusAlert = Color(0xFFE0362F),
        scrim = Color(0x66111114),
    )

    val Dark = CaloPalette(
        bg = Color(0xFF000000),
        surface = Color(0xFF1C1C1E),
        surface2 = Color(0xFF2C2C2F),
        surfaceRaised = Color(0xFF262628),
        outline = Color(0xFF38383B),
        ink = Color(0xFFF5F5F7),
        inkMuted = Color(0xFFA1A1A8),
        brand = Color(0xFFFF7448),
        brandStrong = Color(0xFFFF7448),
        onBrand = Color(0xFF1A0A04),
        brandSoft = Color(0xFF3A1B10),
        brandInk = Color(0xFFFF9C7A),
        protein = Color(0xFFFF6B97),
        carbs = Color(0xFFF5B13A),
        fat = Color(0xFFA68BFF),
        water = Color(0xFF4EA6FF),
        activity = Color(0xFF3FCF7F),
        weight = Color(0xFF33C2B9),
        statusGood = Color(0xFF3FCF7F),
        statusFair = Color(0xFFF5B13A),
        statusAlert = Color(0xFFFF6159),
        scrim = Color(0x99000000),
    )
}
