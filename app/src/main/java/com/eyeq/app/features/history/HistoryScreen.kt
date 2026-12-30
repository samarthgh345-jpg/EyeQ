package com.eyeq.app.features.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyeq.app.core.components.EyeQPurplePillButton
import com.eyeq.app.core.components.EyeQScaffold
import com.eyeq.app.core.database.TestSessionEntity
import com.eyeq.app.core.theme.EyeQColors
import com.eyeq.app.domain.model.ActivityType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    onMainMenu: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    uiState.selectedSession?.let { session ->
        SessionDetailDialog(
            session = session,
            dateText = dateFormatter.format(Date(session.completedAtMillis)),
            onDelete = { viewModel.deleteSession(session.id) },
            onDismiss = viewModel::closeSessionDetail
        )
    }

    EyeQScaffold(
        title = "HISTORY",
        onBackClick = onBackClick,
        actions = {
            IconButton(
                onClick = {
                    viewModel.exportCsv(context) { chooser ->
                        context.startActivity(chooser)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Export CSV",
                    tint = EyeQColors.ToolbarWhite
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Module filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedActivityFilter == null,
                    onClick = { viewModel.selectFilter(null) },
                    label = { Text("All") }
                )
                ActivityType.entries.forEach { activity ->
                    FilterChip(
                        selected = uiState.selectedActivityFilter == activity.id,
                        onClick = { viewModel.selectFilter(activity.id) },
                        label = { Text(activity.displayName) }
                    )
                }
            }

            if (uiState.statusMessage != null) {
                Text(
                    text = uiState.statusMessage.orEmpty(),
                    color = EyeQColors.PurpleButton,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (sessions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No completed sessions saved yet.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EyeQColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Complete any test or game to automatically record your results here.",
                        fontSize = 13.sp,
                        color = EyeQColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    EyeQPurplePillButton(
                        text = "MAIN MENU",
                        onClick = onMainMenu
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sessions, key = { it.id }) { session ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.openSessionDetail(session) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.activityName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EyeQColors.TextPrimary
                                    )
                                    Text(
                                        text = "Score: ${session.score}/${session.maxScore}  •  ${session.accuracyPercent}%  •  ${session.durationMillis / 1000}s",
                                        fontSize = 13.sp,
                                        color = EyeQColors.TextSecondary
                                    )
                                    Text(
                                        text = dateFormatter.format(Date(session.completedAtMillis)),
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteSession(session.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete entry",
                                        tint = EyeQColors.FeedbackWrongRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionDetailDialog(
    session: TestSessionEntity,
    dateText: String,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(session.activityName, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Score: ${session.score} / ${session.maxScore}")
                Text("Accuracy: ${session.accuracyPercent}%")
                Text("Correct: ${session.correctCount}  •  Incorrect: ${session.incorrectCount}")
                Text("Duration: ${session.durationMillis / 1000}s")
                Text("Mode / Difficulty: ${session.difficulty}")
                if (session.details.isNotBlank()) {
                    Text("Details: ${session.details}")
                }
                Text("Completed: $dateText")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Informal educational screening record only — not a medical diagnosis.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = EyeQColors.PurpleButton, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text("Delete", color = EyeQColors.FeedbackWrongRed, fontWeight = FontWeight.Bold)
            }
        }
    )
}
