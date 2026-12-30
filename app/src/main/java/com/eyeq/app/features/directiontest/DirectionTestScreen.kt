package com.eyeq.app.features.directiontest

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyeq.app.core.components.ExitConfirmationDialog
import com.eyeq.app.core.components.EyeQInstructionScreen
import com.eyeq.app.core.components.EyeQPurplePillButton
import com.eyeq.app.core.components.EyeQResultScreen
import com.eyeq.app.core.components.EyeQScaffold
import com.eyeq.app.core.theme.EyeQColors

@Composable
fun DirectionTestScreen(
    onMainMenu: () -> Unit,
    viewModel: DirectionTestViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.showExitDialog) {
        ExitConfirmationDialog(
            onConfirmExit = {
                viewModel.dismissExit()
                onMainMenu()
            },
            onDismiss = viewModel::dismissExit
        )
    }

    when (state.phase) {
        DirectionPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "What is Vision Directional Test?",
                description = "Identify the direction shown on the compass using arrows, words, or Landolt C openings. Symbols progressively get smaller and lighter across 20 screens.",
                instructions = listOf(
                    "Sit in a comfortable, well-lit environment and hold the phone at eye level.",
                    "Look at the direction word, arrow, or Landolt C opening inside the compass.",
                    "Swipe up, down, left, or right within 5 seconds (or use the accessible direction buttons).",
                    "Your score out of 20 is displayed at the end."
                ),
                disclaimer = "Informal educational self-screening only. Not a clinical visual acuity diagnosis.",
                illustration = { CompassBadge(sizeDp = 120f) },
                onBackClick = onMainMenu
            ) {
                EyeQPurplePillButton(
                    text = "START TEST",
                    onClick = viewModel::startTest,
                    modifier = Modifier.fillMaxWidth(0.70f)
                )
            }
        }

        DirectionPhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            val challenge = state.currentChallenge
            var dragX by remember(state.currentIndex) { mutableFloatStateOf(0f) }
            var dragY by remember(state.currentIndex) { mutableFloatStateOf(0f) }

            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(state.currentIndex) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragX += dragAmount.x
                                    dragY += dragAmount.y
                                },
                                onDragEnd = {
                                    DirectionTestEngine.classifySwipe(dragX, dragY)?.let { dir ->
                                        viewModel.submitDirection(dir)
                                    }
                                    dragX = 0f
                                    dragY = 0f
                                }
                            )
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Screen ${state.currentIndex + 1}/${state.totalLevels}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EyeQColors.TextPrimary
                        )
                        Text(
                            text = "Time: ${state.secondsLeft}s",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (state.secondsLeft <= 2) EyeQColors.FeedbackWrongRed else EyeQColors.TextPrimary
                        )
                        Text(
                            text = "Score: ${state.score}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EyeQColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (state.currentIndex + 1).toFloat() / state.totalLevels },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EyeQColors.PurpleButton,
                        trackColor = Color.White.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Original circular compass dial matching Fig 6.2.3
                    Box(
                        modifier = Modifier.size(270.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CompassBadge(sizeDp = 270f)
                        if (challenge != null) {
                            Box(
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.94f)),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    challenge.showWord -> Text(
                                        text = challenge.direction.label,
                                        fontSize = (challenge.sizeDp * 0.48f).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EyeQColors.TextPrimary.copy(alpha = challenge.alpha)
                                    )
                                    challenge.useLandoltC -> LandoltCOptotype(
                                        direction = challenge.direction,
                                        sizeDp = challenge.sizeDp,
                                        alpha = challenge.alpha
                                    )
                                    else -> Text(
                                        text = challenge.direction.symbol,
                                        fontSize = (challenge.sizeDp * 0.85f).sp,
                                        color = EyeQColors.TextPrimary.copy(alpha = challenge.alpha)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Swipe in the shown direction or tap a button:",
                        fontSize = 13.sp,
                        color = EyeQColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Accessible directional buttons
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        DirectionButton(SwipeDirection.UP, state.feedbackText == null, viewModel::submitDirection)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DirectionButton(SwipeDirection.LEFT, state.feedbackText == null, viewModel::submitDirection)
                            Spacer(modifier = Modifier.width(48.dp))
                            DirectionButton(SwipeDirection.RIGHT, state.feedbackText == null, viewModel::submitDirection)
                        }
                        DirectionButton(SwipeDirection.DOWN, state.feedbackText == null, viewModel::submitDirection)
                    }

                    if (state.feedbackText != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    if (state.isLastCorrect == true) EyeQColors.FeedbackCorrectGreen
                                    else EyeQColors.ToastDarkBg
                                )
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = state.feedbackText.orEmpty(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        DirectionPhase.RESULTS -> {
            EyeQResultScreen(
                headline = "Your Score : ${state.score}/${state.totalLevels}",
                summary = DirectionTestEngine.evaluateSummary(state.score),
                onRetry = viewModel::startTest,
                onMainMenu = onMainMenu,
                extraContent = {
                    Text(
                        text = "Accuracy: ${state.accuracyPercent}%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EyeQColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Informal educational screening only — not a medical diagnosis.",
                        fontSize = 12.sp,
                        color = EyeQColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            )
        }
    }
}

@Composable
private fun DirectionButton(
    direction: SwipeDirection,
    enabled: Boolean,
    onClick: (SwipeDirection) -> Unit
) {
    SmallFloatingActionButton(
        onClick = { if (enabled) onClick(direction) },
        containerColor = EyeQColors.PurpleButton,
        contentColor = Color.White,
        shape = CircleShape,
        modifier = Modifier
            .size(46.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .semantics { contentDescription = "Select direction ${direction.label}" }
    ) {
        Text(text = direction.symbol, fontSize = 18.sp)
    }
}

@Composable
private fun CompassBadge(sizeDp: Float) {
    Box(
        modifier = Modifier.size(sizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = Color(0xFFFAF3DE), radius = r, center = c)
            drawCircle(color = Color(0xFF423A2E), radius = r, center = c, style = Stroke(width = 4.dp.toPx()))
            drawCircle(color = Color(0xFFB5A47D), radius = r * 0.86f, center = c, style = Stroke(width = 1.5.dp.toPx()))
            for (i in 0 until 24) {
                val angle = Math.toRadians(i * 15.0)
                val inner = if (i % 6 == 0) r * 0.72f else r * 0.80f
                val start = Offset(c.x + (kotlin.math.cos(angle) * inner).toFloat(), c.y + (kotlin.math.sin(angle) * inner).toFloat())
                val end = Offset(c.x + (kotlin.math.cos(angle) * r * 0.86f).toFloat(), c.y + (kotlin.math.sin(angle) * r * 0.86f).toFloat())
                drawLine(color = Color(0xFF6B5D44), start = start, end = end, strokeWidth = if (i % 6 == 0) 2.5.dp.toPx() else 1.dp.toPx())
            }
        }
        Text("N", fontWeight = FontWeight.Bold, color = Color(0xFFC62828), modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp), fontSize = 13.sp)
        Text("S", fontWeight = FontWeight.Bold, color = Color(0xFF423A2E), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp), fontSize = 13.sp)
        Text("W", fontWeight = FontWeight.Bold, color = Color(0xFF423A2E), modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp), fontSize = 13.sp)
        Text("E", fontWeight = FontWeight.Bold, color = Color(0xFF423A2E), modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp), fontSize = 13.sp)
    }
}

@Composable
private fun LandoltCOptotype(direction: SwipeDirection, sizeDp: Float, alpha: Float) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val stroke = (size.minDimension * 0.22f).coerceAtLeast(3f)
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        // Gap centered at direction.angleDegrees (60-degree opening)
        val startAngle = direction.angleDegrees + 30f
        drawArc(
            color = EyeQColors.TextPrimary.copy(alpha = alpha),
            startAngle = startAngle,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
    }
}
