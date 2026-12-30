package com.eyeq.app.features.eyequiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun EyeAwarenessQuizScreen(
    onMainMenu: () -> Unit,
    viewModel: EyeQuizViewModel = hiltViewModel()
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
        EyeQuizPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "What is the Eye Awareness Quiz?",
                description = "Test your knowledge about eye anatomy, healthy screen habits, and basic vision facts through 10 multiple-choice questions.",
                instructions = listOf(
                    "Read each question carefully and choose one of the four options.",
                    "Tap SUBMIT ANSWER to receive instant feedback and an explanation.",
                    "Use SKIP if you want to move to the next question.",
                    "Review your final score and a fun fact at the end."
                ),
                disclaimer = "Educational content only — not medical advice.",
                onBackClick = onMainMenu
            ) {
                EyeQPurplePillButton(
                    text = "START QUIZ",
                    onClick = viewModel::startQuiz,
                    modifier = Modifier.fillMaxWidth(0.68f)
                )
            }
        }

        EyeQuizPhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            val question = state.currentQuestion
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Question ${state.currentIndex + 1}/${state.totalQuestions}",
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
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (state.currentIndex + 1).toFloat() / state.totalQuestions },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EyeQColors.PurpleButton,
                        trackColor = Color.White.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(22.dp))

                    if (question != null) {
                        Text(
                            text = question.question,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = EyeQColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        question.options.forEachIndexed { idx, optionText ->
                            val selected = state.selectedOptionIndex == idx
                            val isCorrect = idx == question.correctIndex
                            val textColor = when {
                                state.isSubmitted && isCorrect -> EyeQColors.FeedbackCorrectGreen
                                state.isSubmitted && selected && !isCorrect -> EyeQColors.FeedbackWrongRed
                                else -> EyeQColors.TextPrimary
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !state.isSubmitted) {
                                        viewModel.selectOption(idx)
                                    }
                                    .padding(vertical = 4.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { if (!state.isSubmitted) viewModel.selectOption(idx) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = EyeQColors.PurpleButton
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = optionText,
                                    fontSize = 15.sp,
                                    fontWeight = if (state.isSubmitted && isCorrect) FontWeight.Bold else FontWeight.Normal,
                                    color = textColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (state.isSubmitted) {
                            Text(
                                text = if (state.isLastCorrect) {
                                    "Correct!"
                                } else {
                                    "Wrong! The correct answer is: ${question.options[question.correctIndex]}"
                                },
                                fontWeight = FontWeight.Bold,
                                color = if (state.isLastCorrect) EyeQColors.FeedbackCorrectGreen else EyeQColors.FeedbackWrongRed,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.80f))
                            ) {
                                Text(
                                    text = question.explanation,
                                    fontSize = 13.sp,
                                    color = EyeQColors.TextSecondary,
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            EyeQPurplePillButton(
                                text = if (state.currentIndex + 1 == state.totalQuestions) "VIEW RESULTS" else "NEXT",
                                onClick = viewModel::nextQuestion,
                                modifier = Modifier.fillMaxWidth(0.65f)
                            )
                        } else {
                            EyeQPurplePillButton(
                                text = "SUBMIT ANSWER",
                                onClick = viewModel::submitAnswer,
                                enabled = state.selectedOptionIndex != null,
                                modifier = Modifier.fillMaxWidth(0.65f)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            EyeQPurplePillButton(
                                text = "MAIN MENU",
                                onClick = viewModel::requestExit,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            EyeQPurplePillButton(
                                text = "SKIP",
                                onClick = viewModel::skipQuestion,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        EyeQuizPhase.RESULTS -> {
            EyeQResultScreen(
                headline = "Your Score : ${state.score}/${state.totalQuestions}",
                summary = EyeQuizBank.evaluateSummary(state.score, state.totalQuestions),
                retryLabel = "RETRY QUIZ",
                onRetry = viewModel::startQuiz,
                onMainMenu = onMainMenu,
                extraContent = {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "FUN FACT:",
                                fontWeight = FontWeight.ExtraBold,
                                color = EyeQColors.TextPrimary,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = EyeQuizBank.funFact,
                                color = EyeQColors.TextSecondary,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            )
        }
    }
}
