package com.eyeq.app.features.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyeq.app.core.components.EyeQLogo
import com.eyeq.app.core.components.EyeQPurplePillButton
import com.eyeq.app.core.components.EyeQScaffold
import com.eyeq.app.core.theme.EyeQColors

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onMainMenu: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var name by rememberSaveable { mutableStateOf("") }
    var ageText by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(profile?.id, profile?.updatedAtMillis) {
        profile?.let {
            name = it.name
            ageText = it.age?.toString().orEmpty()
            notes = it.notes
        } ?: run {
            name = ""
            ageText = ""
            notes = ""
        }
    }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDelete,
            title = { Text("Delete Profile?", fontWeight = FontWeight.Bold) },
            text = { Text("Your local profile details will be permanently removed.") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDeleteProfile) {
                    Text("Delete", color = EyeQColors.FeedbackWrongRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDelete) {
                    Text("Cancel", color = EyeQColors.PurpleButton, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    EyeQScaffold(title = "EYEQ PROFILE", onBackClick = onBackClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EyeQLogo(ringSize = 90.dp, showWordmark = false)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (profile == null) "Guest Mode" else profile!!.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = EyeQColors.TextPrimary
            )
            Text(
                text = "Stored locally on this device only.",
                fontSize = 12.sp,
                color = EyeQColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            viewModel.clearMessage()
                        },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = {
                            ageText = it
                            viewModel.clearMessage()
                        },
                        label = { Text("Age (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = {
                            notes = it
                            viewModel.clearMessage()
                        },
                        label = { Text("Personal Notes (e.g., wears glasses)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (uiState.statusMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.statusMessage.orEmpty(),
                    fontWeight = FontWeight.Bold,
                    color = EyeQColors.FeedbackCorrectGreen,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            EyeQPurplePillButton(
                text = if (profile == null) "CREATE PROFILE" else "UPDATE PROFILE",
                onClick = { viewModel.saveOrUpdateProfile(name, ageText, notes) },
                modifier = Modifier.fillMaxWidth(0.75f)
            )

            if (profile != null) {
                Spacer(modifier = Modifier.height(12.dp))
                EyeQPurplePillButton(
                    text = "DELETE PROFILE",
                    onClick = viewModel::requestDelete,
                    containerColor = EyeQColors.FeedbackWrongRed,
                    modifier = Modifier.fillMaxWidth(0.75f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            EyeQPurplePillButton(
                text = "MAIN MENU",
                onClick = onMainMenu,
                modifier = Modifier.fillMaxWidth(0.75f)
            )
        }
    }
}
