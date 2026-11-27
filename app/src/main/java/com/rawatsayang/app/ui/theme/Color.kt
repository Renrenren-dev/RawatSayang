package com.rawatsayang.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Palet diambil dari desain Figma
val RawatPrimary = Color(0xFF496860)
val RawatOnPrimary = Color(0xFFFFFFFF)
val RawatPrimaryContainer = Color(0xFFDCE6E3)
val RawatOnPrimaryContainer = Color(0xFF292E1A)

val RawatSecondary = Color(0xFF6F8F86)
val RawatOnSecondary = Color(0xFFFFFFFF)
val RawatSecondaryContainer = Color(0xFFE8EFED)
val RawatOnSecondaryContainer = Color(0xFF292E1A)

val RawatTertiary = Color(0xFF496860)
val RawatOnTertiary = Color(0xFFFFFFFF)
val RawatTertiaryContainer = Color(0xFFDCE6E3)
val RawatOnTertiaryContainer = Color(0xFF292E1A)

val RawatBackground = Color(0xFFF8F9FA)
val RawatOnBackground = Color(0xFF292E1A)
val RawatSurface = Color(0xFFFFFFFF)
val RawatOnSurface = Color(0xFF292E1A)
val RawatSurfaceVariant = Color(0xFFD9D9D9)   // warna kolom input
val RawatOnSurfaceVariant = Color(0xFF5F665A)

val RawatOutline = Color(0xFF8E9890)
val RawatOutlineVariant = Color(0xFFD9D9D9)

val RawatError = Color(0xFF871919)
val RawatOnError = Color(0xFFFFFFFF)
val RawatErrorContainer = Color(0xFFF3DADA)
val RawatOnErrorContainer = Color(0xFF4A0F0F)

@Immutable
data class RawatExtraColors(
    val disabledContainer: Color = Color(0xFFD9D9D9),
    val onDisabled: Color = Color(0xFF8A9A99),
    val primaryPressed: Color = Color(0xFF3A544D),
    val outlinedPressed: Color = Color(0xFFE8EFED),

    // Banner status (Normal / Waspada / Kritis): warna solid + teks putih
    val success: Color = Color(0xFF198754),
    val successContainer: Color = Color(0xFF198754),
    val onSuccessContainer: Color = Color(0xFFFFFFFF),
    val warning: Color = Color(0xFF875719),
    val warningContainer: Color = Color(0xFF875719),
    val onWarningContainer: Color = Color(0xFFFFFFFF),
    val danger: Color = Color(0xFF871919),
    val dangerContainer: Color = Color(0xFF871919),
    val onDangerContainer: Color = Color(0xFFFFFFFF),
)

val LocalRawatExtraColors = staticCompositionLocalOf { RawatExtraColors() }
