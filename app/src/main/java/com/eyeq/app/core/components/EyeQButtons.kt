package com.eyeq.app.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyeq.app.core.theme.EyeQColors
import com.eyeq.app.core.utils.FeedbackHelper
import com.eyeq.app.core.utils.LocalEyeQHighContrast
import com.eyeq.app.core.utils.LocalEyeQSettings

/**
 * Reusable mint-green to cyan gradient pill button matching the primary Home Screen buttons
 * in EyeQ.pdf Fig 6.2.1 and Odd Colour Out hub buttons in Fig 6.2.5.
 */
@Composable
fun EyeQGradientPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    gradient: Brush = EyeQColors.PrimaryButtonGradient
) {
    val shape = RoundedCornerShape(50)
    val interactionSource = remember { MutableInteractionSource() }
    val context = LocalContext.current
    val view = LocalView.current
    val settings = LocalEyeQSettings.current
    val highContrast = LocalEyeQHighContrast.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .alpha(if (enabled) 1f else 0.5f)
            .shadow(elevation = 3.dp, shape = shape, clip = false)
            .clip(shape)
            .background(brush = gradient, shape = shape)
            .then(
                if (highContrast) Modifier.border(2.dp, Color.Black, shape) else Modifier
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = rememberRipple(color = Color.White),
                onClick = {
                    FeedbackHelper.performClickFeedback(context, view, settings)
                    onClick()
                }
            )
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            color = if (highContrast) Color.Black else EyeQColors.PrimaryBtnText,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

/**
 * Reusable vivid purple rounded pill button matching the Fun IQ Games submenu (Fig 6.2.1)
 * and action buttons across all EyeQ activities.
 */
@Composable
fun EyeQPurplePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 46.dp,
    containerColor: Color = EyeQColors.PurpleButton,
    contentColor: Color = EyeQColors.PurpleButtonText
) {
    val context = LocalContext.current
    val view = LocalView.current
    val settings = LocalEyeQSettings.current
    val highContrast = LocalEyeQHighContrast.current
    val effectiveContainer = if (highContrast && containerColor == EyeQColors.PurpleButton) {
        Color(0xFF3E00A3)
    } else containerColor

    Button(
        onClick = {
            FeedbackHelper.performClickFeedback(context, view, settings)
            onClick()
        },
        enabled = enabled,
        modifier = modifier.defaultMinSize(minWidth = 120.dp, minHeight = minHeight),
        shape = RoundedCornerShape(50),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 3.dp,
            pressedElevation = 1.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = effectiveContainer,
            contentColor = contentColor,
            disabledContainerColor = EyeQColors.PurpleButtonDisabled,
            disabledContentColor = Color.White.copy(alpha = 0.8f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Text(
            text = text.uppercase(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            textAlign = TextAlign.Center
        )
    }
}
