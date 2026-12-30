package com.eyeq.app.features.numberhunt

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun NumberHuntScreen(
    onMainMenu: () -> Unit,
    viewModel: NumberHuntViewModel = hiltViewModel()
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
        NumberHuntPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "Number Hunt Game",
                description = "Press on the numbers from 1 to 20 in ascending order. The game ends immediately if any number is tapped out of order.",
                instructions = listOf(
                    "Start by finding and tapping the number 1.",
                    "Continue in ascending order (2, 3, 4 … up to 20).",
                    "Correctly tapped numbers disappear from the grid.",
                    "One out-of-order tap ends the game immediately."
                ),
                onBackClick = onMainMenu
            ) {
                EyeQPurplePillButton(
                    text = "CONTINUE",
                    onClick = viewModel::startGame,
                    modifier = Modifier.fillMaxWidth(0.62f)
                )
            }
        }

        NumberHuntPhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Time: ${state.elapsedSeconds}s",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = EyeQColors.TextPrimary
                        )
                        Text(
                            text = "Score: ${state.score}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = EyeQColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.score.toFloat() / NumberHuntEngine.TOTAL_NUMBERS },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EyeQColors.PurpleButton,
                        trackColor = Color.White.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // 4x5 shuffled grid matching Fig 6.2.10
                    val rows = state.numbers.chunked(4)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rows.forEach { rowNumbers ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowNumbers.forEach { number ->
                                    val cleared = number in state.clearedNumbers
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1.2f)
                                            .alpha(if (cleared) 0f else 1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFCFE6DC))
                                            .clickable(enabled = !cleared) {
                                                viewModel.onNumberTapped(number)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = number.toString(),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EyeQColors.TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        NumberHuntPhase.RESULTS -> {
            val summary = if (state.completedAll) {
                "You found all 20 numbers in ${state.elapsedSeconds}s!"
            } else {
                "Game Over! You tapped ${state.wrongTappedNumber} instead of ${state.nextExpected}. Time: ${state.elapsedSeconds}s."
            }
            EyeQResultScreen(
                headline = "Final Score: ${state.score}/${NumberHuntEngine.TOTAL_NUMBERS}",
                summary = summary,
                retryLabel = "PLAY AGAIN",
                onRetry = viewModel::startGame,
                onMainMenu = onMainMenu
            )
        }
    }
}
