package com.eyeq.app.features.visualacuity

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontStyle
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
fun VisualAcuityScreen(
    onMainMenu: () -> Unit,
    viewModel: VisualAcuityViewModel = hiltViewModel()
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
        VisualAcuityPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "What is a Visual Acuity Test?",
                description = "A visual acuity test checks how clearly you can read numbers as they become progressively smaller on the chalkboard.",
                instructions = listOf(
                    "Hold your phone approximately 30 cm (12 inches) from your eyes in good lighting.",
                    "Cover the opposite eye gently without pressing on it.",
                    "Read the numbers shown on the green chalkboard and select the matching option.",
                    "Press STOP when you can no longer read the numbers clearly.",
                    "Repeat for your other eye if desired."
                ),
                disclaimer = "Informal educational self-screening only. Digital font sizes are not clinically calibrated Snellen measurements and do not replace an eye exam.",
                onBackClick = onMainMenu
            ) {
                EyeQPurplePillButton(
                    text = "TEST LEFT EYE",
                    onClick = { viewModel.startTest(EyeSide.LEFT) },
                    modifier = Modifier.fillMaxWidth(0.72f)
                )
                Spacer(modifier = Modifier.height(14.dp))
                EyeQPurplePillButton(
                    text = "TEST RIGHT EYE",
                    onClick = { viewModel.startTest(EyeSide.RIGHT) },
                    modifier = Modifier.fillMaxWidth(0.72f)
                )
            }
        }

        VisualAcuityPhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            val question = state.currentQuestion
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${state.eyeSide.label} • Screen ${state.currentIndex + 1}/${state.totalLevels}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EyeQColors.TextPrimary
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
                    Spacer(modifier = Modifier.height(20.dp))

                    // Classroom chalkboard with wooden frame & easel legs matching Fig 6.2.2
                    ChalkboardDisplay(
                        text = question?.code.orEmpty(),
                        fontSizeSp = question?.fontSizeSp ?: 32f
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (question != null) {
                        val rows = question.options.chunked(2)
                        rows.forEach { rowOptions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowOptions.forEach { option ->
                                    val isSelected = state.selectedOption == option
                                    val isCorrect = option == question.code
                                    val bgColor = when {
                                        state.selectedOption == null -> Color.White.copy(alpha = 0.92f)
                                        isCorrect -> Color(0xFFC8E6C9)
                                        isSelected -> Color(0xFFFFCDD2)
                                        else -> Color.White.copy(alpha = 0.6f)
                                    }
                                    val borderColor = when {
                                        state.selectedOption == null -> EyeQColors.PurpleButton
                                        isCorrect -> EyeQColors.FeedbackCorrectGreen
                                        isSelected -> EyeQColors.FeedbackWrongRed
                                        else -> Color.Gray.copy(alpha = 0.4f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bgColor)
                                            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                                            .clickable(enabled = state.selectedOption == null) {
                                                viewModel.selectOption(option)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = option,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EyeQColors.TextPrimary,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EyeQPurplePillButton(
                            text = "STOP",
                            onClick = viewModel::stopTestEarly,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        EyeQPurplePillButton(
                            text = if (state.currentIndex + 1 == state.totalLevels) "FINISH" else "NEXT",
                            onClick = viewModel::nextQuestion,
                            enabled = state.selectedOption != null,
                            modifier = Modifier.weight(1f)
                        )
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

        VisualAcuityPhase.RESULTS -> {
            EyeQResultScreen(
                headline = "Your result is ${state.score}/${state.totalLevels}!",
                summary = state.summaryMessage,
                onRetry = viewModel::retry,
                onMainMenu = onMainMenu,
                extraContent = {
                    Text(
                        text = "Correct: ${state.score}  •  Incorrect: ${state.incorrectCount}",
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.TextPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Disclaimer: This is an informal educational self-screening, not a clinical prescription or medical diagnosis.",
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
private fun ChalkboardDisplay(
    text: String,
    fontSizeSp: Float
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(EyeQColors.ChalkboardWood, RoundedCornerShape(4.dp))
                .padding(10.dp)
                .background(EyeQColors.ChalkboardGreen, RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
        }
        // Wooden easel legs
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            val w = size.width
            val h = size.height
            drawLine(
                color = EyeQColors.ChalkboardWoodDark,
                start = Offset(w * 0.45f, 0f),
                end = Offset(w * 0.36f, h),
                strokeWidth = 10.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = EyeQColors.ChalkboardWoodDark,
                start = Offset(w * 0.55f, 0f),
                end = Offset(w * 0.64f, h),
                strokeWidth = 10.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = EyeQColors.ChalkboardWood,
                start = Offset(w * 0.50f, 0f),
                end = Offset(w * 0.50f, h),
                strokeWidth = 8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = EyeQColors.ChalkboardWood,
                start = Offset(w * 0.34f, h * 0.45f),
                end = Offset(w * 0.66f, h * 0.45f),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
