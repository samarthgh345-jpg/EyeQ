package com.eyeq.app.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyeq.app.core.theme.EyeQColors

/**
 * Original circular EyeQ eye logo with lowercase blue "eyeq" wordmark
 * recreating Fig 6.2.1 from EyeQ.pdf.
 */
@Composable
fun EyeQLogo(
    modifier: Modifier = Modifier,
    ringSize: Dp = 148.dp,
    showWordmark: Boolean = true
) {
    Column(
        modifier = modifier.semantics { contentDescription = "EyeQ Logo" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer blue ring
            drawCircle(
                color = EyeQColors.LogoBlueRing,
                radius = radius,
                center = center
            )

            // Inner white sclera
            drawCircle(
                color = Color.White,
                radius = radius * 0.72f,
                center = center
            )

            // Subtle upper sclera shadow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x18000000)),
                    center = center,
                    radius = radius * 0.72f
                ),
                radius = radius * 0.72f,
                center = center
            )

            // Outer dark brown iris ring
            drawCircle(
                color = EyeQColors.LogoIrisOuter,
                radius = radius * 0.44f,
                center = center
            )

            // Warm brown iris body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9C5E37),
                        EyeQColors.LogoIrisInner,
                        EyeQColors.LogoIrisOuter
                    ),
                    center = center,
                    radius = radius * 0.42f
                ),
                radius = radius * 0.41f,
                center = center
            )

            // Radial iris fibers
            val fiberCount = 28
            for (i in 0 until fiberCount) {
                val angle = Math.toRadians((i * (360.0 / fiberCount)))
                val startR = radius * 0.21f
                val endR = radius * 0.39f
                val start = Offset(
                    x = center.x + (kotlin.math.cos(angle) * startR).toFloat(),
                    y = center.y + (kotlin.math.sin(angle) * startR).toFloat()
                )
                val end = Offset(
                    x = center.x + (kotlin.math.cos(angle) * endR).toFloat(),
                    y = center.y + (kotlin.math.sin(angle) * endR).toFloat()
                )
                drawLine(
                    color = if (i % 2 == 0) Color(0x33D4A373) else Color(0x28361B0A),
                    start = start,
                    end = end,
                    strokeWidth = radius * 0.018f
                )
            }

            // Pupil
            drawCircle(
                color = EyeQColors.LogoPupil,
                radius = radius * 0.20f,
                center = center
            )

            // Corneal highlights
            drawCircle(
                color = Color.White.copy(alpha = 0.88f),
                radius = radius * 0.085f,
                center = Offset(center.x - radius * 0.14f, center.y - radius * 0.13f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = radius * 0.035f,
                center = Offset(center.x + radius * 0.12f, center.y + radius * 0.13f)
            )
        }

        if (showWordmark) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "eyeq",
                color = EyeQColors.LogoBlueText,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp
            )
        }
    }
}

/**
 * Small monochrome eye icon used beside "EYEQ APP" on the Home Screen header.
 */
@Composable
fun SmallEyeIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.05f, h * 0.5f)
            quadraticBezierTo(w * 0.5f, h * 0.05f, w * 0.95f, h * 0.5f)
            quadraticBezierTo(w * 0.5f, h * 0.95f, w * 0.05f, h * 0.5f)
            close()
        }
        drawPath(path = path, color = Color(0xFF424242), style = Stroke(width = w * 0.09f))
        drawCircle(color = Color(0xFF333333), radius = w * 0.19f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(w * 0.44f, h * 0.43f))
    }
}

@Composable
fun EyeQHomeHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        SmallEyeIcon()
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "EYEQ APP",
            color = EyeQColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        SmallEyeIcon()
    }
}

/**
 * Reusable "RESULTS" banner with angled magnifying glass overlay recreating
 * the original result screens across Visual Acuity, Directional, Colour Blindness, and Quiz.
 */
@Composable
fun ResultsHeaderGraphic(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(260.dp)
            .height(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.56f
            val cy = size.height * 0.45f
            val lensR = size.height * 0.34f

            // Magnifying glass handle
            rotate(degrees = 38f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = Color(0xFF1A1A1A),
                    topLeft = Offset(cx + lensR - 2f, cy - 7.dp.toPx()),
                    size = Size(54.dp.toPx(), 14.dp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }

            // Glass lens fill
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = lensR,
                center = Offset(cx, cy)
            )

            // Glass rim
            drawCircle(
                color = Color(0xFF2B2B2B),
                radius = lensR,
                center = Offset(cx, cy),
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Text(
            text = "RESULTS",
            color = EyeQColors.ResultsNavy,
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )
    }
}
