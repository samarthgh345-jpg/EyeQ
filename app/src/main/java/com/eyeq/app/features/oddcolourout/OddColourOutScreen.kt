package com.eyeq.app.features.oddcolourout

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.eyeq.app.core.components.EyeQGradientPillButton
import com.eyeq.app.core.components.EyeQInstructionScreen
import com.eyeq.app.core.components.EyeQPurplePillButton
import com.eyeq.app.core.components.EyeQResultScreen
import com.eyeq.app.core.components.EyeQScaffold
import com.eyeq.app.core.theme.EyeQColors

@Composable
fun OddColourOutScreen(
    onMainMenu: () -> Unit,
    viewModel: OddColourViewModel = hiltViewModel()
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
        OddColourPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "What is The Odd Colour Out?",
                description = "Spot the tile with a subtly different shade. The grid grows from 2×2 up to 7×7 as your score rises.",
                instructions = listOf(
                    "Find and tap the tile with the different colour shade.",
                    "Find The Odd One: Advance as far as possible. One mistake ends the run.",
                    "Speed Challenge: Clear ${OddColourEngine.SPEED_CHALLENGE_LEVELS} levels as fast as you can.",
                    "Unlock milestones based on your actual performance."
                ),
                disclaimer = "Educational visual perception activity only — not a medical diagnosis.",
                onBackClick = onMainMenu
            ) {
                EyeQPurplePillButton(
                    text = "START",
                    onClick = viewModel::openHub,
                    modifier = Modifier.fillMaxWidth(0.65f)
                )
            }
        }

        OddColourPhase.HUB -> {
            EyeQScaffold(onBackClick = onMainMenu) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "LET'S PLAY!",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black,
                        color = EyeQColors.PurpleButton,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(36.dp))
                    EyeQGradientPillButton(
                        text = "FIND THE ODD ONE",
                        onClick = { viewModel.startMode(OddColourMode.FIND_THE_ODD_ONE) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    EyeQGradientPillButton(
                        text = "SPEED CHALLENGE",
                        onClick = { viewModel.startMode(OddColourMode.SPEED_CHALLENGE) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    EyeQGradientPillButton(
                        text = "MILESTONES",
                        onClick = viewModel::openMilestones
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    EyeQGradientPillButton(
                        text = "MAIN MENU",
                        onClick = onMainMenu
                    )
                }
            }
        }

        OddColourPhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            val puzzle = state.puzzle
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Level: ${state.level}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.TextPrimary
                    )
                    Text(
                        text = "Time: ${state.elapsedSeconds}s",
                        fontSize = 15.sp,
                        color = EyeQColors.TextSecondary
                    )
                    Text(
                        text = "Score: ${state.score}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EyeQColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    // 2x2 up to 7x7 coloured tile grid matching Fig 6.2.5
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.65f))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (row in 0 until puzzle.gridSize) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (col in 0 until puzzle.gridSize) {
                                    val idx = row * puzzle.gridSize + col
                                    val color = if (idx == puzzle.oddIndex) puzzle.oddColor else puzzle.baseColor
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(color)
                                            .clickable { viewModel.onTileSelected(idx) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        EyeQPurplePillButton(
                            text = "RECOLOR",
                            onClick = viewModel::recolorCurrent
                        )
                        EyeQPurplePillButton(
                            text = "MODES",
                            onClick = viewModel::openHub
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        OddColourPhase.RESULTS -> {
            val subtitle = if (state.mode == OddColourMode.SPEED_CHALLENGE) {
                "Completed ${OddColourEngine.SPEED_CHALLENGE_LEVELS} levels in ${state.elapsedSeconds}s (Best: ${state.bestSpeedTimeSeconds ?: state.elapsedSeconds}s)"
            } else {
                "Score: ${state.score}  •  Time: ${state.elapsedSeconds}s  •  Level reached: ${state.level}"
            }
            EyeQResultScreen(
                headline = if (state.mode == OddColourMode.SPEED_CHALLENGE) "Your Time: ${state.elapsedSeconds}s" else "Final Score: ${state.score}",
                summary = subtitle,
                retryLabel = "PLAY AGAIN",
                onRetry = { viewModel.startMode(state.mode) },
                onMainMenu = onMainMenu,
                extraContent = {
                    if (state.newlyUnlockedTitle != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(EyeQColors.ToastDarkBg)
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Milestone Unlocked: ${state.newlyUnlockedTitle}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    EyeQPurplePillButton(
                        text = "MILESTONES",
                        onClick = viewModel::openMilestones
                    )
                }
            )
        }

        OddColourPhase.MILESTONES -> {
            EyeQScaffold(onBackClick = viewModel::openHub) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MILESTONES",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EyeQColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    state.milestones.forEach { milestone ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (milestone.unlocked) Color(0xFFFFF8E1) else Color.White.copy(alpha = 0.72f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (milestone.unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                    contentDescription = if (milestone.unlocked) "Unlocked" else "Locked",
                                    tint = if (milestone.unlocked) Color(0xFFF5A623) else Color(0xFF424242),
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = milestone.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EyeQColors.TextPrimary
                                    )
                                    Text(
                                        text = milestone.description,
                                        fontSize = 13.sp,
                                        color = EyeQColors.TextSecondary,
                                        textAlign = TextAlign.Start
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    EyeQPurplePillButton(
                        text = "MAIN MENU",
                        onClick = onMainMenu,
                        modifier = Modifier.fillMaxWidth(0.65f)
                    )
                }
            }
        }
    }
}
