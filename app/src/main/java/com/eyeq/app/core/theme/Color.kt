package com.eyeq.app.core.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Original EyeQ colour palette extracted from EyeQ.pdf Figures 6.2.1 – 6.2.14.
 */
object EyeQColors {
    // Top Toolbar
    val ToolbarBlack = Color(0xFF121212)
    val ToolbarWhite = Color(0xFFFFFFFF)

    // Original mint-green to warm pale-yellow vertical gradient background
    val BackgroundMintTop = Color(0xFFCDEFE8)
    val BackgroundAquaUpper = Color(0xFFD9F3EB)
    val BackgroundCreamMid = Color(0xFFEFF5D1)
    val BackgroundYellowLower = Color(0xFFFCE48B)
    val BackgroundGoldBottom = Color(0xFFF5B832)

    // Primary Home Buttons: mint-green -> bright cyan horizontal gradient
    val PrimaryBtnStart = Color(0xFF1BE08E)
    val PrimaryBtnMid = Color(0xFF14D4BA)
    val PrimaryBtnEnd = Color(0xFF00B4EE)
    val PrimaryBtnText = Color(0xFF10242A)

    // Fun IQ Games & Action Pill Buttons: vivid purple
    val PurpleButton = Color(0xFF6A00F4)
    val PurpleButtonPressed = Color(0xFF5200BC)
    val PurpleButtonDisabled = Color(0xFFA782DC)
    val PurpleButtonText = Color(0xFFFFFFFF)

    // EyeQ Logo Branding
    val LogoBlueRing = Color(0xFF1CA3EC)
    val LogoBlueText = Color(0xFF1697DE)
    val LogoIrisOuter = Color(0xFF4F2B16)
    val LogoIrisInner = Color(0xFF7D482A)
    val LogoPupil = Color(0xFF111111)

    // Module-specific accents matching original screenshots
    val ChalkboardGreen = Color(0xFF1B5E1A)
    val ChalkboardWood = Color(0xFF8B5A2B)
    val ChalkboardWoodDark = Color(0xFF633D1A)
    val SubmitOrange = Color(0xFFFF6D00)
    val ClearRed = Color(0xFFFF1744)
    val KeypadBorderCyan = Color(0xFF00B8D4)
    val KeypadDigitBlue = Color(0xFF0077C2)
    val TapTargetOrange = Color(0xFFFF4500)
    val SequenceHighlightYellow = Color(0xFFFFEA00)
    val TileNeutral = Color(0xFFDCE3DF)
    val FeedbackCorrectGreen = Color(0xFF2E7D32)
    val FeedbackWrongRed = Color(0xFFC62828)
    val ToastDarkBg = Color(0xFF323232)

    // Neutral Text
    val TextPrimary = Color(0xFF1A1A1A)
    val TextSecondary = Color(0xFF333333)
    val ResultsNavy = Color(0xFF0B2E4F)

    // Reusable Brushes
    val BackgroundGradient: Brush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to BackgroundMintTop,
            0.22f to BackgroundAquaUpper,
            0.48f to BackgroundCreamMid,
            0.78f to BackgroundYellowLower,
            1.00f to BackgroundGoldBottom
        )
    )

    val PrimaryButtonGradient: Brush = Brush.horizontalGradient(
        colors = listOf(PrimaryBtnStart, PrimaryBtnMid, PrimaryBtnEnd)
    )
}
