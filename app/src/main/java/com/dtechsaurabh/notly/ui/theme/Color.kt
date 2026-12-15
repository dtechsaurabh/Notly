package com.dtechsaurabh.notly.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

/**
 * Official Notly brand palette.
 *
 * Every color used by the UI should come from this object (or from the Material
 * color scheme in [Theme.kt]) instead of being hardcoded inside screens.
 */
object NotlyColors {

    // ── Blue background & wave gradients ───────────────────────────────────
    /** Sky / cyan top-left highlight. */
    val cyanHighlight = Color(0xFF00B8FF)

    /** Bright royal blue mid-tone. */
    val royalBlue = Color(0xFF0066FF)

    /** Deep navy bottom-right base. */
    val deepNavy = Color(0xFF061F6E)

    /** Light wave overlay (drawn at 45% opacity). */
    val lightWave = Color(0xFF38BDF8)

    /** Secondary wave overlay (drawn at 5% opacity). */
    val secondaryWave = Color(0xFF0284C7)

    /** Deep wave colors used by the decorative waves. */
    val deepWave = Color(0xFF04195C)
    val deepWaveMid = Color(0xFF0A369D)
    val deepWaveBright = Color(0xFF1D4ED8)
    val deepWaveBase = Color(0xFF041857)

    /** Glass border highlight (used at 45% opacity). */
    val glassBorder = Color(0xFF7DD3FC)

    // ── Gold / amber accents ──────────────────────────────────────────────
    val paleGold = Color(0xFFFEF08A)
    val lightGold = Color(0xFFFDE047)
    val accentGold = Color(0xFFFACC15)
    val accentAmber = Color(0xFFF59E0B)
    val warmAmber = Color(0xFFF97316)
    val burntOrange = Color(0xFFEA580C)
    val bellShadow = Color(0xFF9A3412)

    // ── White notepad & surfaces ──────────────────────────────────────────
    val surfaceWhite = Color(0xFFFFFFFF)
    val surfaceOffWhite = Color(0xFFF8FAFC)
    val surfaceIceBlue = Color(0xFFF1F6FC)
    val softBlue = Color(0xFFDCE7F5)
    val shadedWhite = Color(0xFFC8DAF0)
    val borderColor = Color(0xFFCBD8EA)

    // ── Metallic binder rings ─────────────────────────────────────────────
    val metalLight = Color(0xFFCBD8EA)
    val metalMedium = Color(0xFF7B93B4)
    val metalDark = Color(0xFF536B8E)
    val deepShadow = Color(0xFF091E42)

    // ── Developer credit ─────────────────────────────────────────────────
    val devCreditStart = Color(0xFF7DD3FC)
    val devCreditMiddle = Color(0xFFE0F2FE)
    val devCreditEnd = Color(0xFF38BDF8)

    // ── Semantic tokens ──────────────────────────────────────────────────
    /** Primary action blue. */
    val primaryBlue = royalBlue

    /** Main ink used for titles and body text on light surfaces. */
    val primaryText = Color(0xFF0B1B3D)

    /** Muted blue-grey used for supporting text. */
    val secondaryText = Color(0xFF536B8E)

    /** Text and icons placed on the blue hero gradients. */
    val onHero = surfaceWhite
    val onHeroMuted = Color(0xFFDCE7F5)

    // Dark-mode surfaces
    val darkBackground = Color(0xFF071433)
    val darkSurface = Color(0xFF0C1D42)
    val darkSurfaceVariant = Color(0xFF142B57)
    val darkOutline = Color(0xFF2C4675)
    val darkOnSurface = Color(0xFFE6EEF8)
    val darkOnSurfaceVariant = Color(0xFFA9BEDC)
}

/**
 * Brand gradients, centralized so every screen shares the same look.
 */
object NotlyGradients {

    /** Hero background used by every screen header. */
    val hero = Brush.linearGradient(
        colors = listOf(
            NotlyColors.cyanHighlight,
            NotlyColors.royalBlue,
            NotlyColors.deepNavy
        ),
        start = Offset.Zero,
        end = Offset(1200f, 900f)
    )

    /** Compact blue gradient for buttons and top bars. */
    val actionBlue = Brush.horizontalGradient(
        colors = listOf(NotlyColors.royalBlue, NotlyColors.deepWaveBright)
    )

    /** Premium gold gradient for important accents. */
    val gold = Brush.linearGradient(
        colors = listOf(
            NotlyColors.paleGold,
            NotlyColors.accentGold,
            NotlyColors.accentAmber,
            NotlyColors.warmAmber
        ),
        start = Offset.Zero,
        end = Offset(320f, 320f)
    )

    /** Softer gold used for bell badges. */
    val goldSoft = Brush.linearGradient(
        colors = listOf(NotlyColors.paleGold, NotlyColors.accentGold)
    )

    /** Subtle sky-blue developer branding gradient. */
    val developerCredit = Brush.horizontalGradient(
        colors = listOf(
            NotlyColors.devCreditStart,
            NotlyColors.devCreditMiddle,
            NotlyColors.devCreditEnd
        )
    )

    /** Deep wave gradient used by the header artwork. */
    val deepWaves = Brush.linearGradient(
        colors = listOf(
            NotlyColors.deepWaveBase.copy(alpha = 0.72f),
            NotlyColors.deepWaveMid.copy(alpha = 0.52f),
            NotlyColors.deepWaveBright.copy(alpha = 0.24f)
        )
    )

    /** Light wave overlay. */
    val lightWaves = Brush.verticalGradient(
        colors = listOf(
            NotlyColors.lightWave.copy(alpha = 0.45f),
            NotlyColors.secondaryWave.copy(alpha = 0.05f)
        )
    )

    /** Solid fallback for disabled controls. */
    fun disabled(color: Color) = SolidColor(color)
}
