package com.eyeq.app.features.numbersequence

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun NumberSequenceScreen(
    onMainMenu: () -> Unit,
    viewModel: NumberSequenceViewModel = hiltViewModel()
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
        NumberSequencePhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "Number Sequence Game",
                description = "Watch the tiles highlight in yellow, then tap them in the exact same order. The game ends if the sequence is misclicked.",
                instructions = listOf(
                    "Observe the 3×3 grid as tiles flash bright yellow.",
                    "Repeat the exact sequence by tapping the numbered tiles.",
                    "Each round adds one more step to the sequence.",
                    "Any wrong tap ends the run and displays your best sequence length."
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

        NumberSequencePhase.SHOWING, NumberSequencePhase.INPUT -> {
            BackHandler { viewModel.requestExit() }
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Score: ${state.score}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (state.phase == NumberSequencePhase.SHOWING) {
                            "Watch the sequence… (Length: ${state.sequence.size})"
                        } else {
                            "Your turn! (${state.inputIndex}/${state.sequence.size})"
                        },
                        fontSize = 14.sp,
                        color = EyeQColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // 3x3 grid matching Fig 6.2.11 with bright yellow highlight
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (row in 0 until 3) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (col in 0 until 3) {
                                    val tile = row * 3 + col + 1
                                    val isHighlighted = state.highlightedTile == tile
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isHighlighted) EyeQColors.SequenceHighlightYellow
                                                else Color(0xFFC9CBCB)
                                            )
                                            .clickable(enabled = state.phase == NumberSequencePhase.INPUT) {
                                                viewModel.onTileTapped(tile)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tile.toString(),
                                            fontSize = 22.sp,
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

        NumberSequencePhase.RESULTS -> {
            EyeQResultScreen(
                headline = "Game Over! Your score: ${state.score}",
                summary = "Longest sequence completed: ${state.maxSequenceLength}",
                retryLabel = "PLAY AGAIN",
                onRetry = viewModel::startGame,
                onMainMenu = onMainMenu
            )
        }
    }
}
