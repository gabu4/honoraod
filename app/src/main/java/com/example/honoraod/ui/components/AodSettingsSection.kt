package com.example.honoraod.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.honoraod.R
import com.example.honoraod.data.model.AodAppearanceMode
import com.example.honoraod.data.model.AodDisplayMode
import com.example.honoraod.data.model.AodSettings

@Composable
fun AodSettingsSection(
    settings: AodSettings?,
    isLoading: Boolean,
    isUpdating: Boolean,
    onAodEnabledChange: (Boolean) -> Unit,
    onDisplayModeChange: (AodDisplayMode) -> Unit,
    onAppearanceModeChange: (AodAppearanceMode) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onStartTimeChange: (Int, Int) -> Unit,
    onEndTimeChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentSettings = settings ?: AodSettings()
    val controlsEnabled = !isUpdating && !(isLoading && settings == null)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.aod_settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (isLoading && settings == null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_loading),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }

            if (settings != null && (
                    settings.isEnabled == null || settings.displayMode == null || settings.appearanceMode == null ||
                        settings.showNotifications == null || (settings.displayMode == AodDisplayMode.SCHEDULED &&
                        (settings.startHour == null || settings.startMinute == null || settings.endHour == null || settings.endMinute == null))
                    )
            ) {
                Text(
                    text = stringResource(R.string.settings_values_unavailable),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SettingSwitchRow(
                title = stringResource(R.string.aod_enabled),
                description = stringResource(R.string.aod_enabled_summary),
                checked = currentSettings.isEnabled == true,
                enabled = controlsEnabled,
                onCheckedChange = onAodEnabledChange
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.aod_display_mode_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                DisplayModeOption(
                    mode = AodDisplayMode.INTELLIGENT,
                    selected = currentSettings.displayMode == AodDisplayMode.INTELLIGENT,
                    enabled = controlsEnabled,
                    onClick = onDisplayModeChange
                )
                DisplayModeOption(
                    mode = AodDisplayMode.SCHEDULED,
                    selected = currentSettings.displayMode == AodDisplayMode.SCHEDULED,
                    enabled = controlsEnabled,
                    onClick = onDisplayModeChange
                )
                DisplayModeOption(
                    mode = AodDisplayMode.CONTINUOUS,
                    selected = currentSettings.displayMode == AodDisplayMode.CONTINUOUS,
                    enabled = controlsEnabled,
                    onClick = onDisplayModeChange
                )
            }

            if (currentSettings.displayMode == AodDisplayMode.SCHEDULED) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.schedule_times_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute -> onStartTimeChange(hour, minute) },
                                    currentSettings.startHour ?: 8,
                                    currentSettings.startMinute ?: 0,
                                    true
                                ).show()
                            },
                            enabled = controlsEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.schedule_start_time), style = MaterialTheme.typography.labelSmall)
                                Text(formatTime(currentSettings.startHour, currentSettings.startMinute), fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute -> onEndTimeChange(hour, minute) },
                                    currentSettings.endHour ?: 23,
                                    currentSettings.endMinute ?: 0,
                                    true
                                ).show()
                            },
                            enabled = controlsEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.schedule_end_time), style = MaterialTheme.typography.labelSmall)
                                Text(formatTime(currentSettings.endHour, currentSettings.endMinute), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.appearance_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppearanceOption(
                        title = stringResource(R.string.appearance_full_screen),
                        description = stringResource(R.string.appearance_full_screen_summary),
                        fullScreen = true,
                        selected = currentSettings.appearanceMode == AodAppearanceMode.FULL_SCREEN,
                        enabled = controlsEnabled,
                        onClick = { onAppearanceModeChange(AodAppearanceMode.FULL_SCREEN) },
                        modifier = Modifier.weight(1f)
                    )
                    AppearanceOption(
                        title = stringResource(R.string.appearance_partial),
                        description = stringResource(R.string.appearance_partial_summary),
                        fullScreen = false,
                        selected = currentSettings.appearanceMode == AodAppearanceMode.PARTIAL ||
                            currentSettings.appearanceMode == AodAppearanceMode.ADAPTIVE_PARTIAL,
                        enabled = controlsEnabled,
                        onClick = { onAppearanceModeChange(AodAppearanceMode.PARTIAL) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SettingSwitchRow(
                title = stringResource(R.string.notifications_title),
                description = stringResource(R.string.notifications_summary),
                checked = currentSettings.showNotifications == true,
                enabled = controlsEnabled,
                onCheckedChange = onNotificationsChange
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun DisplayModeOption(
    mode: AodDisplayMode,
    selected: Boolean,
    enabled: Boolean,
    onClick: (AodDisplayMode) -> Unit
) {
    val (titleId, descriptionId) = when (mode) {
        AodDisplayMode.INTELLIGENT -> R.string.mode_intelligent to R.string.mode_intelligent_summary
        AodDisplayMode.SCHEDULED -> R.string.mode_scheduled to R.string.mode_scheduled_summary
        AodDisplayMode.CONTINUOUS -> R.string.mode_continuous to R.string.mode_continuous_summary
    }

    Surface(
        onClick = { onClick(mode) },
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(titleId), fontWeight = FontWeight.SemiBold)
                Text(stringResource(descriptionId), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = selected, onClick = { onClick(mode) }, enabled = enabled)
        }
    }
}

@Composable
private fun AppearanceOption(
    title: String,
    description: String,
    fullScreen: Boolean,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 116.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (fullScreen) Color(0xFF373148) else Color.Black)
                    .border(2.dp, Color(0xFF686868), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (fullScreen) {
                        Text(stringResource(R.string.appearance_preview_date), color = Color.White.copy(alpha = 0.8f), fontSize = 9.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("18:08", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Light)
                    } else {
                        Text("18:08", color = Color(0xFFF2C8C8), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text(stringResource(R.string.appearance_preview_date), color = Color(0xFFB88C8C), fontSize = 7.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                RadioButton(selected = selected, onClick = null, enabled = enabled)
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTime(hour: Int?, minute: Int?): String =
    if (hour == null || minute == null) "--:--" else "%02d:%02d".format(hour, minute)
