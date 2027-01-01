package com.gabu4.honoraod.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gabu4.honoraod.R
import com.gabu4.honoraod.data.model.CompatibilityStatus
import com.gabu4.honoraod.data.model.DeviceDiagnosticResult

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnosticDashboardCard(
    diagnosticResult: DeviceDiagnosticResult?,
    isLoading: Boolean,
    onRefreshDiagnostics: () -> Unit,
    onOpenAdbDialog: () -> Unit,
    onRequestShizuku: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedRecommendations by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header Row with Title & Refresh Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = stringResource(R.string.diagnostic_title),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.diagnostic_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.diagnostic_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onRefreshDiagnostics,
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.refresh_diagnostics)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (diagnosticResult == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                return@Column
            }

            val deviceInfo = diagnosticResult.deviceInfo
            val permissionStatus = diagnosticResult.permissionStatus

            // Honor 400/600 Detection & Compatibility Badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Honor 400/600 Detection Badge
                if (deviceInfo.isHonor400or600Series) {
                    StatusBadge(
                        text = stringResource(R.string.honor_series_detected, if (deviceInfo.isHonor400Series) "400" else "600"),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        icon = Icons.Rounded.Smartphone
                    )
                } else if (deviceInfo.isHonorDevice) {
                    StatusBadge(
                        text = stringResource(R.string.honor_device_model, deviceInfo.model),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        icon = Icons.Rounded.Smartphone
                    )
                } else {
                    StatusBadge(
                        text = stringResource(R.string.non_honor_device, deviceInfo.manufacturer),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = Icons.Rounded.Info
                    )
                }

                // Compatibility Rating Badge
                val (compatText, compatColor, compatTextColor) = when (diagnosticResult.compatibilityStatus) {
                    CompatibilityStatus.FULLY_SUPPORTED -> Triple(stringResource(R.string.compat_fully_supported), Color(0xFF2E7D32), Color.White)
                    CompatibilityStatus.PARTIALLY_SUPPORTED_NEED_PERMISSIONS -> Triple(stringResource(R.string.compat_permissions_needed), Color(0xFFE65100), Color.White)
                    CompatibilityStatus.PARTIALLY_SUPPORTED_OTHER_HONOR -> Triple(stringResource(R.string.compat_honor_standard), Color(0xFF1565C0), Color.White)
                    CompatibilityStatus.UNSUPPORTED_NON_HONOR -> Triple(stringResource(R.string.compat_generic_settings), Color(0xFF616161), Color.White)
                }

                StatusBadge(
                    text = compatText,
                    containerColor = compatColor,
                    contentColor = compatTextColor,
                    icon = if (diagnosticResult.compatibilityStatus == CompatibilityStatus.FULLY_SUPPORTED) Icons.Rounded.CheckCircle else Icons.Rounded.Warning
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hardware Details Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.device_model_format, deviceInfo.brand, deviceInfo.model, deviceInfo.device),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (deviceInfo.magicOsVersion != null) {
                            stringResource(R.string.device_os_magic_format, deviceInfo.androidVersion, deviceInfo.sdkInt, deviceInfo.magicOsVersion)
                        } else {
                            stringResource(R.string.device_os_format, deviceInfo.androidVersion, deviceInfo.sdkInt)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Permissions Status Header
            Text(
                text = stringResource(R.string.execution_permissions),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.execution_permissions_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Permissions Grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PermissionIndicatorRow(
                    name = stringResource(R.string.secure_settings_permission),
                    isGranted = permissionStatus.hasWriteSecureSettings,
                    subtext = if (permissionStatus.hasWriteSecureSettings) stringResource(R.string.settings_api_active) else stringResource(R.string.permission_direct_required)
                )

                val shizukuText = when {
                    permissionStatus.canExecuteViaShizuku -> stringResource(R.string.shizuku_active)
                    permissionStatus.isShizukuAvailable -> stringResource(R.string.shizuku_permission_needed)
                    else -> stringResource(R.string.shizuku_unavailable)
                }
                PermissionIndicatorRow(
                    name = stringResource(R.string.shizuku_service),
                    isGranted = permissionStatus.canExecuteViaShizuku,
                    warning = permissionStatus.isShizukuAvailable && !permissionStatus.isShizukuPermissionGranted,
                    subtext = shizukuText
                )

                PermissionIndicatorRow(
                    name = stringResource(R.string.root_access),
                    isGranted = permissionStatus.isRootAvailable,
                    subtext = if (permissionStatus.isRootAvailable) stringResource(R.string.root_available) else stringResource(R.string.root_missing)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons Row (Grant ADB / Request Shizuku)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenAdbDialog,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeveloperMode,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.button_grant_adb), fontSize = 13.sp)
                }

                if (permissionStatus.isShizukuAvailable && !permissionStatus.isShizukuPermissionGranted) {
                    OutlinedButton(
                        onClick = onRequestShizuku,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.button_shizuku), fontSize = 13.sp)
                    }
                }
            }

            // Summary Message & Recommendations Accordion
            if (diagnosticResult.recommendations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expandedRecommendations = !expandedRecommendations }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pluralStringResource(
                                R.plurals.recommendations_count,
                                diagnosticResult.recommendations.size,
                                diagnosticResult.recommendations.size
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = if (expandedRecommendations) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = stringResource(R.string.toggle_recommendations),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                AnimatedVisibility(visible = expandedRecommendations) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = diagnosticResult.summaryMessage,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        diagnosticResult.recommendations.forEachIndexed { idx, rec ->
                            Text(
                                text = "• $rec",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PermissionIndicatorRow(
    name: String,
    isGranted: Boolean,
    warning: Boolean = false,
    subtext: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            val (icon, tint) = when {
                isGranted -> Pair(Icons.Rounded.CheckCircle, Color(0xFF2E7D32))
                warning -> Pair(Icons.Rounded.Warning, Color(0xFFE65100))
                else -> Pair(Icons.Rounded.Warning, MaterialTheme.colorScheme.error)
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtext,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    if (isGranted) Color(0xFFE8F5E9)
                    else if (warning) Color(0xFFFFF3E0)
                    else Color(0xFFFFEBEE)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = stringResource(
                    if (isGranted) R.string.permission_granted
                    else if (warning) R.string.permission_action_required
                    else R.string.permission_missing
                ),
                style = MaterialTheme.typography.labelSmall,
                color = if (isGranted) Color(0xFF1B5E20) else if (warning) Color(0xFFE65100) else Color(0xFFC62828),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}
