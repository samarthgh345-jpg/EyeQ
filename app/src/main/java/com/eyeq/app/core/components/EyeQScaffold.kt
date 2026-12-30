package com.eyeq.app.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyeq.app.core.theme.EyeQColors

/**
 * Original EyeQ screen frame:
 * - Solid black/near-black top application toolbar displaying "EYEQ"
 * - Full-screen soft mint-green to warm pale-yellow vertical gradient background
 */
@Composable
fun EyeQScaffold(
    modifier: Modifier = Modifier,
    title: String = "EYEQ",
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EyeQColors.ToolbarBlack)
            .statusBarsPadding()
    ) {
        EyeQTopBar(
            title = title,
            onBackClick = onBackClick,
            actions = actions
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EyeQColors.BackgroundGradient)
                .navigationBarsPadding(),
            content = content
        )
    }
}

@Composable
fun EyeQTopBar(
    title: String = "EYEQ",
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(EyeQColors.ToolbarBlack)
            .padding(horizontal = if (onBackClick != null) 4.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = EyeQColors.ToolbarWhite
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = title,
            color = EyeQColors.ToolbarWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            modifier = Modifier.weight(1f)
        )
        actions()
    }
}
