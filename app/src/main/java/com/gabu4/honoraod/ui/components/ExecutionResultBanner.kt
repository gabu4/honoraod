package com.gabu4.honoraod.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gabu4.honoraod.R
import com.gabu4.honoraod.data.model.BatchExecutionResult
import com.gabu4.honoraod.data.model.ExecutionMode
import kotlinx.coroutines.delay

@Composable
fun ExecutionResultBanner(
    result: BatchExecutionResult?,
    statusMessage: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVisible = result != null || !statusMessage.isNullOrBlank()

    LaunchedEffect(isVisible, statusMessage, result?.timestamp) {
        if (isVisible) {
            delay(3_000)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val isSuccess = result?.isFullySuccessful ?: true
        val bgColor = if (isSuccess) Color(0xFF1B5E20) else Color(0xFFC62828)
        val icon = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Error

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = bgColor,
            contentColor = Color.White,
            shadowElevation = 4.dp,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = statusMessage ?: stringResource(
                                if (isSuccess) R.string.banner_preset_success else R.string.banner_preset_warning
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        if (result != null) {
                            val modeLabel = when (result.results.firstOrNull()?.executionMode) {
                                ExecutionMode.SETTINGS_PROVIDER -> stringResource(R.string.execution_mode_settings)
                                ExecutionMode.SHIZUKU -> stringResource(R.string.execution_mode_shizuku)
                                ExecutionMode.ROOT -> stringResource(R.string.execution_mode_root)
                                ExecutionMode.MANUAL_ADB -> stringResource(R.string.execution_mode_manual)
                                null -> stringResource(R.string.execution_auto_short)
                            }
                            Text(
                                text = pluralStringResource(
                                    R.plurals.banner_mode,
                                    result.totalCommands,
                                    modeLabel,
                                    result.successfulCommands,
                                    result.totalCommands
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.banner_dismiss),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
