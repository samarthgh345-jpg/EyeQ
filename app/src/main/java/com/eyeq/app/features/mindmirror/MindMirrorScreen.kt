package com.eyeq.app.features.mindmirror

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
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
fun MindMirrorScreen(
    onMainMenu: () -> Unit,
    viewModel: MindMirrorViewModel = hiltViewModel()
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
        MindMirrorPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "Mind Mirror",
                description = "Memorize the geometric pattern briefly shown, then compare it to the second pattern and decide whether they are the SAME or DIFFERENT.",
                instructions = listOf(
                    "Choose your preview difficulty below.",
                    "Study the geometric line-art pattern during the preview phase.",
                    "Once hidden, compare the second pattern from memory.",
                    "Tap SAME or DIFFERENT to complete all ${state.totalRounds} rounds."
                ),
                onBackClick = onMainMenu
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    MindMirrorDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = state.difficulty == diff,
                            onClick = { viewModel.selectDifficulty(diff) },
                            label = { Text(diff.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                EyeQPurplePillButton(
                    text = "START TEST",
                    onClick = viewModel::startTest,
                    modifier = Modifier.fillMaxWidth(0.68f)
                )
            }
        }

        MindMirrorPhase.PREVIEW, MindMirrorPhase.COMPARE -> {
            BackHandler { viewModel.requestExit() }
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Round ${state.round}/${state.totalRounds}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = EyeQColors.TextPrimary
                        )
                        Text(
                            text = "Score: ${state.score}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = EyeQColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.round.toFloat() / state.totalRounds },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EyeQColors.PurpleButton,
                        trackColor = Color.White.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(26.dp))
                    Text(
                        text = if (state.phase == MindMirrorPhase.PREVIEW) {
                            "Memorize this pattern!"
                        } else {
                            "Is this pattern the SAME or DIFFERENT?"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Two side-by-side white/black line-art frames matching Fig 6.2.14
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PatternCard(
                            segments = if (state.phase == MindMirrorPhase.PREVIEW || state.lastAnswerCorrect != null) {
                                state.puzzle.leftSegments
                            } else null,
                            label = "Pattern A",
                            modifier = Modifier.weight(1f)
                        )
                        PatternCard(
                            segments = if (state.phase == MindMirrorPhase.COMPARE) {
                                state.puzzle.rightSegments
                            } else null,
                            label = "Pattern B",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    if (state.phase == MindMirrorPhase.COMPARE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val sameColor = when (state.lastAnswerCorrect) {
                                true -> if (state.puzzle.areSame) EyeQColors.FeedbackCorrectGreen else EyeQColors.PurpleButton
                                false -> if (!state.puzzle.areSame) EyeQColors.FeedbackWrongRed else EyeQColors.PurpleButton
                                null -> EyeQColors.PurpleButton
                            }
                            val diffColor = when (state.lastAnswerCorrect) {
                                true -> if (!state.puzzle.areSame) EyeQColors.FeedbackCorrectGreen else EyeQColors.PurpleButton
                                false -> if (state.puzzle.areSame) EyeQColors.FeedbackWrongRed else EyeQColors.PurpleButton
                                null -> EyeQColors.PurpleButton
                            }
                            EyeQPurplePillButton(
                                text = "SAME",
                                onClick = { viewModel.answer(true) },
                                enabled = state.lastAnswerCorrect == null,
                                containerColor = sameColor,
                                modifier = Modifier.weight(1f)
                            )
                            EyeQPurplePillButton(
                                text = "DIFFERENT",
                                onClick = { viewModel.answer(false) },
                                enabled = state.lastAnswerCorrect == null,
                                containerColor = diffColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (state.lastAnswerCorrect != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (state.lastAnswerCorrect == true) "Correct!" else "Incorrect!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.lastAnswerCorrect == true) {
                                EyeQColors.FeedbackCorrectGreen
                            } else {
                                EyeQColors.FeedbackWrongRed
                            }
                        )
                    }
                }
            }
        }

        MindMirrorPhase.RESULTS -> {
            EyeQResultScreen(
                headline = "Score: ${state.score}/${state.totalRounds}",
                summary = "Accuracy: ${state.accuracyPercent}%  •  Difficulty: ${state.difficulty.name.lowercase().replaceFirstChar { it.uppercase() }}",
                retryLabel = "RETRY TEST",
                onRetry = viewModel::startTest,
                onMainMenu = onMainMenu
            )
        }
    }
}

@Composable
private fun PatternCard(
    segments: Set<Int>?,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(Color.White)
                .border(3.dp, Color.Black)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (segments == null) {
                Text(
                    text = "?",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.LightGray
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val stroke = 4.dp.toPx()
                    val color = Color.Black

                    val lines = listOf(
                        Offset(0f, h * 0.5f) to Offset(w, h * 0.5f),          // 0 mid H
                        Offset(w * 0.5f, 0f) to Offset(w * 0.5f, h),          // 1 mid V
                        Offset(0f, 0f) to Offset(w, h),                       // 2 diag TL-BR
                        Offset(w, 0f) to Offset(0f, h),                       // 3 diag TR-BL
                        Offset(0f, h * 0.5f) to Offset(w * 0.5f, 0f),         // 4 diamond TL
                        Offset(w * 0.5f, 0f) to Offset(w, h * 0.5f),          // 5 diamond TR
                        Offset(w, h * 0.5f) to Offset(w * 0.5f, h),           // 6 diamond BR
                        Offset(w * 0.5f, h) to Offset(0f, h * 0.5f),          // 7 diamond BL
                        Offset(w * 0.25f, 0f) to Offset(w * 0.25f, h),        // 8 left V
                        Offset(w * 0.75f, 0f) to Offset(w * 0.75f, h),        // 9 right V
                        Offset(0f, h * 0.25f) to Offset(w, h * 0.25f)         // 10 top H
                    )

                    lines.forEachIndexed { idx, (start, end) ->
                        if (idx in segments) {
                            drawLine(color = color, start = start, end = end, strokeWidth = stroke, cap = StrokeCap.Round)
                        }
                    }
                    // 11: center circle matching Fig 6.2.14 geometric aesthetic
                    if (11 in segments) {
                        drawCircle(
                            color = color,
                            radius = size.minDimension * 0.22f,
                            center = Offset(w * 0.5f, h * 0.5f),
                            style = Stroke(width = stroke)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = EyeQColors.TextSecondary)
    }
}
