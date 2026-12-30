package com.eyeq.app.features.memorymatch

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryMatchScreen(
    onMainMenu: () -> Unit,
    viewModel: MemoryMatchViewModel = hiltViewModel()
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
        MemoryMatchPhase.INSTRUCTIONS -> {
            EyeQInstructionScreen(
                title = "Memory Match",
                description = "Objective: Find and match pairs of cards before time or moves run out.",
                instructions = listOf(
                    "Flip two cards at a time.",
                    "If they match, they stay face-up and score a point.",
                    "If they do not match, they flip back after a short delay.",
                    "Symbols are included alongside colours for accessibility."
                ),
                onBackClick = onMainMenu
            ) {
                EyeQPurplePillButton(
                    text = "START GAME",
                    onClick = viewModel::openSetup,
                    modifier = Modifier.fillMaxWidth(0.65f)
                )
            }
        }

        MemoryMatchPhase.SETUP -> {
            var diffExpanded by remember { mutableStateOf(false) }
            var modeExpanded by remember { mutableStateOf(false) }

            EyeQScaffold(onBackClick = onMainMenu) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ExposedDropdownMenuBox(
                        expanded = diffExpanded,
                        onExpandedChange = { diffExpanded = !diffExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = state.difficulty.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Difficulty") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = diffExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = diffExpanded,
                            onDismissRequest = { diffExpanded = false }
                        ) {
                            MemoryDifficulty.entries.forEach { diff ->
                                DropdownMenuItem(
                                    text = { Text("${diff.label} (${diff.pairCount} pairs)") },
                                    onClick = {
                                        viewModel.selectDifficulty(diff)
                                        diffExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ExposedDropdownMenuBox(
                        expanded = modeExpanded,
                        onExpandedChange = { modeExpanded = !modeExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = state.mode.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Game Mode") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = modeExpanded,
                            onDismissRequest = { modeExpanded = false }
                        ) {
                            MemoryMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(mode.label) },
                                    onClick = {
                                        viewModel.selectMode(mode)
                                        modeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                    EyeQPurplePillButton(
                        text = "START GAME",
                        onClick = viewModel::startGame,
                        modifier = Modifier.fillMaxWidth(0.65f)
                    )
                }
            }
        }

        MemoryMatchPhase.PLAYING -> {
            BackHandler { viewModel.requestExit() }
            EyeQScaffold(onBackClick = viewModel::requestExit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Score: ${state.score} | High Score: ${state.highScore}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.TextPrimary
                    )
                    Text(
                        text = "Time Left: ${state.timeLeftSeconds}s" +
                            (state.movesLeft?.let { "  •  Moves Left: $it" } ?: "  •  Moves: ${state.movesUsed}"),
                        fontSize = 13.sp,
                        color = EyeQColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val cols = state.difficulty.columns
                    val rows = state.cards.chunked(cols)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rows.forEach { rowCards ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowCards.forEach { card ->
                                    val revealed = card.isFaceUp || card.isMatched
                                    val bg by animateColorAsState(
                                        targetValue = if (revealed) card.color else EyeQColors.TileNeutral,
                                        label = "cardBg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .aspectRatio(1f, matchHeightConstraintsFirst = true)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .border(
                                                width = 1.dp,
                                                color = Color.White.copy(alpha = 0.7f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable(enabled = !revealed && !state.isResolving) {
                                                viewModel.onCardClicked(card.id)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (revealed) {
                                            Text(
                                                text = card.symbol,
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    EyeQPurplePillButton(
                        text = "RESTART GAME",
                        onClick = viewModel::startGame,
                        modifier = Modifier.fillMaxWidth(0.65f)
                    )
                }
            }
        }

        MemoryMatchPhase.RESULTS -> {
            val headline = if (state.didWin) "Congratulations! You Won!" else "Game Over!"
            val summary = "Matched Pairs: ${state.score}/${state.difficulty.pairCount}  •  Moves: ${state.movesUsed}  •  Time: ${state.elapsedSeconds}s"
            EyeQResultScreen(
                headline = headline,
                summary = summary,
                retryLabel = "PLAY AGAIN",
                onRetry = viewModel::startGame,
                onMainMenu = onMainMenu
            )
        }
    }
}
