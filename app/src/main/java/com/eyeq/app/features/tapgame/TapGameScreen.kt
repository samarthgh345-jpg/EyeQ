package com.eyeq.app.features.tapgame

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
fun TapGameScreen(
    onMainMenu: () -> Unit,
    viewModel: TapGameViewModel = hiltViewModel()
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
        TapGamePhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "Tap Game",
                description = "Tap the orange circle as quickly as you can whenever it moves. The game lasts ${TapGameEngine.GAME_DURATION_SECONDS} seconds.",
                instructions = listOf(
                    "Wait for the bright orange circle to appear on screen.",
                    "Tap directly on the circle to score a point and spawn the next one.",
                    "Tapping outside the circle counts as a miss and affects accuracy.",
                    "Your average reaction time and total score appear at the end."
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

        TapGamePhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Time: ${state.timeLeftSeconds}s",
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
                    LinearProgressIndicator(
                        progress = { state.timeLeftSeconds.toFloat() / TapGameEngine.GAME_DURATION_SECONDS },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EyeQColors.PurpleButton,
                        trackColor = Color.White.copy(alpha = 0.6f)
                    )

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                                onClick = viewModel::onBackgroundTapped
                            )
                    ) {
                        val target = state.target
                        val circleSize = 72.dp
                        if (target != null) {
                            val xOffset = (maxWidth - circleSize) * target.xFraction
                            val yOffset = (maxHeight - circleSize) * target.yFraction
                            Box(
                                modifier = Modifier
                                    .offset(x = xOffset, y = yOffset)
                                    .size(circleSize)
                                    .clip(CircleShape)
                                    .background(EyeQColors.TapTargetOrange)
                                    .clickable { viewModel.onTargetTapped(target.id) }
                            )
                        }
                    }
                }
            }
        }

        TapGamePhase.RESULTS -> {
            EyeQResultScreen(
                headline = "Final Score: ${state.score}",
                summary = "Successful taps: ${state.score}  •  Misses: ${state.misses}  •  Accuracy: ${state.accuracyPercent}%",
                retryLabel = "PLAY AGAIN",
                onRetry = viewModel::startGame,
                onMainMenu = onMainMenu,
                extraContent = {
                    Text(
                        text = if (state.reactionTimesMs.isNotEmpty()) {
                            "Avg Reaction Time: ${state.averageReactionMs} ms  •  Best: ${state.bestReactionMs} ms"
                        } else {
                            "No targets tapped in this round."
                        },
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.TextPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Educational reaction-time game only.",
                        fontSize = 12.sp,
                        color = EyeQColors.TextSecondary
                    )
                }
            )
        }
    }
}
