package com.eyeq.app.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyeq.app.core.theme.EyeQColors

/**
 * Reusable instruction-screen template matching the original EyeQ activity flow:
 * Title -> Overview -> Optional Graphic -> Numbered Instructions -> Action Button(s)
 */
@Composable
fun EyeQInstructionScreen(
    title: String,
    description: String,
    instructions: List<String>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    disclaimer: String? = null,
    illustration: (@Composable () -> Unit)? = null,
    actions: @Composable ColumnScope.() -> Unit
) {
    EyeQScaffold(onBackClick = onBackClick) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = EyeQColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = EyeQColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            if (illustration != null) {
                Spacer(modifier = Modifier.height(20.dp))
                illustration()
            }
            Spacer(modifier = Modifier.height(20.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Instructions:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = EyeQColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                instructions.forEachIndexed { index, step ->
                    Text(
                        text = "${index + 1}. $step",
                        style = MaterialTheme.typography.bodyLarge,
                        color = EyeQColors.TextSecondary,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
            if (!disclaimer.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.72f))
                ) {
                    Text(
                        text = disclaimer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = EyeQColors.TextSecondary,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            actions()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Reusable result-screen template matching the original EyeQ result screens:
 * RESULTS Header Graphic -> Score & Summary -> Extra Content -> Retry & Main Menu buttons.
 */
@Composable
fun EyeQResultScreen(
    headline: String,
    summary: String,
    onRetry: () -> Unit,
    onMainMenu: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String = "RETRY TEST",
    extraContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    EyeQScaffold(onBackClick = onMainMenu) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ResultsHeaderGraphic()
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = headline,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = EyeQColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyLarge,
                color = EyeQColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            if (extraContent != null) {
                Spacer(modifier = Modifier.height(20.dp))
                extraContent()
            }
            Spacer(modifier = Modifier.height(32.dp))
            EyeQPurplePillButton(
                text = retryLabel,
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(0.65f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            EyeQPurplePillButton(
                text = "MAIN MENU",
                onClick = onMainMenu,
                modifier = Modifier.fillMaxWidth(0.65f)
            )
        }
    }
}

/**
 * Confirmation dialog shown when a user attempts to leave an active test/game.
 */
@Composable
fun ExitConfirmationDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit,
    title: String = "Leave Activity?",
    message: String = "Your current progress in this session will be lost."
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirmExit) {
                Text("Leave", color = EyeQColors.FeedbackWrongRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Stay", color = EyeQColors.PurpleButton, fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * Clean wired destination screen for modules scheduled for Phases 3–7.
 */
@Composable
fun ModuleScaffoldPlaceholder(
    title: String,
    phaseLabel: String,
    description: String,
    onBackClick: () -> Unit,
    onMainMenu: () -> Unit
) {
    EyeQScaffold(onBackClick = onBackClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = EyeQColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Scheduled: $phaseLabel",
                        fontWeight = FontWeight.Bold,
                        color = EyeQColors.PurpleButton,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = EyeQColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            EyeQPurplePillButton(
                text = "MAIN MENU",
                onClick = onMainMenu,
                modifier = Modifier.fillMaxWidth(0.65f)
            )
        }
    }
}
