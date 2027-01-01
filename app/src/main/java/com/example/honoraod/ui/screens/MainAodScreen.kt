package com.example.honoraod.ui.screens

import android.app.LocaleManager
import android.os.LocaleList
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.honoraod.R
import com.example.honoraod.ui.components.AdbCommandDialog
import com.example.honoraod.ui.components.AodSettingsSection
import com.example.honoraod.ui.components.DiagnosticDashboardCard
import com.example.honoraod.ui.components.ExecutionResultBanner
import com.example.honoraod.ui.state.AodUiState
import com.example.honoraod.ui.viewmodel.AodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAodScreen(
    viewModel: AodViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val localeManager = remember(context) { context.getSystemService(LocaleManager::class.java) }
    val appLocales = localeManager.applicationLocales
    val currentLanguage = if (appLocales.isEmpty) {
        LocalConfiguration.current.locales[0].language
    } else {
        appLocales[0].language
    }
    var languageMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(currentLanguage) {
        viewModel.refreshDiagnostics()
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.main_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    Box {
                        TextButton(onClick = { languageMenuExpanded = true }) {
                            Text(if (currentLanguage == "hu") "HU" else "EN")
                        }
                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.language_english)) },
                                onClick = {
                                    viewModel.clearStatusMessage()
                                    localeManager.applicationLocales = LocaleList.forLanguageTags("en")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.language_hungarian)) },
                                onClick = {
                                    viewModel.clearStatusMessage()
                                    localeManager.applicationLocales = LocaleList.forLanguageTags("hu")
                                    languageMenuExpanded = false
                                }
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.showAdbDialog(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeveloperMode,
                            contentDescription = stringResource(R.string.adb_guide),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { viewModel.refreshDiagnostics() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.refresh_diagnostics)
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            ExecutionResultBanner(
                result = uiState.lastExecutionResult,
                statusMessage = uiState.statusMessage,
                onDismiss = { viewModel.clearStatusMessage() }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (maxWidth > 600.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            DiagnosticDashboardCard(
                                diagnosticResult = uiState.diagnosticResult,
                                isLoading = uiState.isLoadingDiagnostics,
                                onRefreshDiagnostics = viewModel::refreshDiagnostics,
                                onOpenAdbDialog = { viewModel.showAdbDialog(true) },
                                onRequestShizuku = viewModel::requestShizukuPermission
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .weight(1.5f)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        item { AodSettingsPanel(uiState, viewModel) }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        DiagnosticDashboardCard(
                            diagnosticResult = uiState.diagnosticResult,
                            isLoading = uiState.isLoadingDiagnostics,
                            onRefreshDiagnostics = viewModel::refreshDiagnostics,
                            onOpenAdbDialog = { viewModel.showAdbDialog(true) },
                            onRequestShizuku = viewModel::requestShizukuPermission
                        )
                    }
                    item { AodSettingsPanel(uiState, viewModel) }
                }
            }
        }
    }

    if (uiState.showAdbDialog) {
        AdbCommandDialog(onDismiss = { viewModel.showAdbDialog(false) })
    }
}

@Composable
private fun AodSettingsPanel(uiState: AodUiState, viewModel: AodViewModel) {
    AodSettingsSection(
        settings = uiState.aodSettings,
        isLoading = uiState.isLoadingAodSettings,
        isUpdating = uiState.isUpdatingAodSettings,
        onAodEnabledChange = viewModel::setAodEnabled,
        onDisplayModeChange = viewModel::setDisplayMode,
        onAppearanceModeChange = viewModel::setAppearanceMode,
        onNotificationsChange = viewModel::setNotificationsEnabled,
        onStartTimeChange = viewModel::setStartTime,
        onEndTimeChange = viewModel::setEndTime
    )
}
