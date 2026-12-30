package com.eyeq.app.features.colourblindness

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
fun ColourBlindnessScreen(
    onMainMenu: () -> Unit,
    viewModel: ColourBlindnessViewModel = hiltViewModel()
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
        ColourBlindnessPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "What is a Colour Blindness Test?",
                description = "This educational activity uses original algorithmically generated dot-pattern plates to explore colour discrimination.",
                instructions = listOf(
                    "Hold your phone about 30 cm (12 inches) from your eyes with normal brightness.",
                    "Disable blue-light/night filters for more accurate colours.",
                    "Use the numeric keypad to enter the number you see inside each dot plate.",
                    "Tap SUBMIT to check your answer and advance through all ${state.totalPlates} plates."
                ),
                disclaimer = "Educational self-screening only. Original plates are used (not copyrighted Ishihara plates). Results are NOT a medical diagnosis.",
                onBackClick = onMainMenu
            ) {
                EyeQPurplePillButton(
                    text = "START TEST",
                    onClick = viewModel::startTest,
                    modifier = Modifier.fillMaxWidth(0.70f)
                )
            }
        }

        ColourBlindnessPhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            val plate = state.currentPlate
            val dots = remember(plate?.id) {
                plate?.let { ColourBlindnessEngine.generateDots(it) }.orEmpty()
            }

            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Plate ${state.currentIndex + 1}/${state.totalPlates}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EyeQColors.TextPrimary
                        )
                        Text(
                            text = "Score: ${state.correctCount}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EyeQColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (state.currentIndex + 1).toFloat() / state.totalPlates },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EyeQColors.PurpleButton,
                        trackColor = Color.White.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Original dot-pattern plate
                    if (plate != null) {
                        Box(
                            modifier = Modifier.size(210.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f
                                val c = Offset(size.width / 2f, size.height / 2f)
                                dots.forEach { dot ->
                                    val color = if (dot.isForeground) {
                                        plate.fgPalette[dot.colorIndex]
                                    } else {
                                        plate.bgPalette[dot.colorIndex]
                                    }
                                    drawCircle(
                                        color = color,
                                        radius = dot.radius * r,
                                        center = Offset(c.x + dot.x * r, c.y + dot.y * r)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = state.feedbackText
                            ?: "Entered: ${state.enteredInput.ifEmpty { "—" }}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = when (state.isLastCorrect) {
                            true -> EyeQColors.FeedbackCorrectGreen
                            false -> EyeQColors.FeedbackWrongRed
                            null -> EyeQColors.TextPrimary
                        },
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Original 3x4 custom numeric keypad matching Fig 6.2.4
                    Column(
                        modifier = Modifier.fillMaxWidth(0.76f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9")
                        ).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { digit ->
                                    KeypadButton(
                                        label = digit,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.appendDigit(digit) }
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KeypadButton(
                                label = "SUBMIT",
                                modifier = Modifier.weight(1f),
                                bgColor = EyeQColors.SubmitOrange,
                                textColor = Color.White,
                                borderColor = EyeQColors.SubmitOrange,
                                fontSize = 12,
                                onClick = viewModel::submitAnswer
                            )
                            KeypadButton(
                                label = "0",
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.appendDigit("0") }
                            )
                            KeypadButton(
                                label = "CLEAR",
                                modifier = Modifier.weight(1f),
                                bgColor = EyeQColors.ClearRed,
                                textColor = Color.White,
                                borderColor = EyeQColors.ClearRed,
                                fontSize = 12,
                                onClick = viewModel::clearInput
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    if (state.feedbackText != null) {
                        EyeQPurplePillButton(
                            text = if (state.currentIndex + 1 == state.totalPlates) "VIEW RESULTS" else "NEXT PLATE",
                            onClick = viewModel::nextPlate,
                            modifier = Modifier.fillMaxWidth(0.76f)
                        )
                    } else {
                        EyeQPurplePillButton(
                            text = "MAIN MENU",
                            onClick = viewModel::requestExit,
                            modifier = Modifier.fillMaxWidth(0.76f)
                        )
                    }
                }
            }
        }

        ColourBlindnessPhase.RESULTS -> {
            EyeQResultScreen(
                headline = "Your score: ${state.correctCount}/${state.totalPlates}",
                summary = ColourBlindnessEngine.evaluateSummary(state.correctCount, state.totalPlates),
                onRetry = viewModel::startTest,
                onMainMenu = onMainMenu,
                extraContent = {
                    Text(
                        text = "Correct: ${state.correctCount}  •  Incorrect: ${state.incorrectCount}",
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Educational screening only. Display calibration affects colour accuracy; consult a professional eye specialist for clinical testing.",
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
private fun KeypadButton(
    label: String,
    modifier: Modifier = Modifier,
    bgColor: Color = Color.White,
    textColor: Color = EyeQColors.KeypadDigitBlue,
    borderColor: Color = EyeQColors.KeypadBorderCyan,
    fontSize: Int = 20,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
