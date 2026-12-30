package com.eyeq.app.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyeq.app.R
import com.eyeq.app.core.components.EyeQGradientPillButton
import com.eyeq.app.core.components.EyeQHomeHeader
import com.eyeq.app.core.components.EyeQLogo
import com.eyeq.app.core.components.EyeQScaffold
import com.eyeq.app.core.theme.EyeQColors

/**
 * Recreates the original EyeQ Home Screen from EyeQ.pdf Fig 6.2.1:
 * - Black EYEQ toolbar (with non-intrusive profile, history, settings icons)
 * - Soft mint-green to golden-yellow vertical gradient background
 * - Centered "EYEQ APP" header with small eye icons
 * - 6 rounded mint-to-cyan gradient activity buttons
 * - Circular blue EyeQ logo and lowercase "eyeq" wordmark
 */
@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    EyeQScaffold(
        title = stringResource(R.string.app_name),
        actions = {
            IconButton(onClick = onHistoryClick) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = stringResource(R.string.cd_history),
                    tint = EyeQColors.ToolbarWhite
                )
            }
            IconButton(onClick = onProfileClick) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(R.string.cd_profile),
                    tint = EyeQColors.ToolbarWhite
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = EyeQColors.ToolbarWhite
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                EyeQHomeHeader()
                Spacer(modifier = Modifier.height(18.dp))

                uiState.primaryButtons.forEach { button ->
                    EyeQGradientPillButton(
                        text = button.label,
                        onClick = { onNavigate(button.route) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
            ) {
                EyeQLogo(ringSize = 152.dp, showWordmark = true)
            }
        }
    }
}
