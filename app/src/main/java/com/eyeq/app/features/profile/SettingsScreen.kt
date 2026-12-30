package com.eyeq.app.features.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyeq.app.core.components.EyeQPurplePillButton
import com.eyeq.app.core.components.EyeQScaffold
import com.eyeq.app.core.theme.EyeQColors

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onMainMenu: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.showClearDataDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissClearAllData,
            title = { Text("Clear All User Data?", fontWeight = FontWeight.Bold) },
            text = {
                Text("This permanently deletes your profile, all saved test/game history, unlocked milestones, and preferences from this device.")
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmClearAllData) {
                    Text("Clear All", color = EyeQColors.FeedbackWrongRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissClearAllData) {
                    Text("Cancel", color = EyeQColors.PurpleButton, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    EyeQScaffold(title = "SETTINGS", onBackClick = onBackClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Preferences", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EyeQColors.TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound Effects", color = EyeQColors.TextPrimary)
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = viewModel::setSoundEnabled
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vibration Feedback", color = EyeQColors.TextPrimary)
                        Switch(
                            checked = settings.vibrationEnabled,
                            onCheckedChange = viewModel::setVibrationEnabled
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Text Scale: ${String.format("%.2f", settings.textScale)}×", color = EyeQColors.TextPrimary)
                    Slider(
                        value = settings.textScale,
                        onValueChange = viewModel::setTextScale,
                        valueRange = 0.85f..1.35f
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Theme Identity", color = EyeQColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.themeMode == "classic_eyeq",
                            onClick = { viewModel.setThemeMode("classic_eyeq") },
                            label = { Text("Classic EyeQ") }
                        )
                        FilterChip(
                            selected = settings.themeMode == "high_contrast",
                            onClick = { viewModel.setThemeMode("high_contrast") },
                            label = { Text("High Contrast") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Privacy & Medical Disclaimer", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EyeQColors.TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "EyeQ works 100% offline. All profiles, test results, and milestones are stored locally on your device and are never uploaded or shared without your action.\n\nEyeQ provides informal educational self-screening activities only. It does not diagnose eye diseases or replace professional eye examinations.",
                        fontSize = 13.sp,
                        color = EyeQColors.TextSecondary
                    )
                }
            }

            if (uiState.statusMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.statusMessage.orEmpty(),
                    fontWeight = FontWeight.Bold,
                    color = EyeQColors.FeedbackCorrectGreen
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            EyeQPurplePillButton(
                text = "CLEAR ALL USER DATA",
                onClick = viewModel::requestClearAllData,
                containerColor = EyeQColors.FeedbackWrongRed,
                modifier = Modifier.fillMaxWidth(0.78f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            EyeQPurplePillButton(
                text = "MAIN MENU",
                onClick = onMainMenu,
                modifier = Modifier.fillMaxWidth(0.78f)
            )
        }
    }
}
