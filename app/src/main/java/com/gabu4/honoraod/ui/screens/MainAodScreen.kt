package com.gabu4.honoraod.ui.screens

import android.app.LocaleManager
import android.os.LocaleList
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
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
import com.gabu4.honoraod.R
import com.gabu4.honoraod.ui.components.AdbCommandDialog
import com.gabu4.honoraod.ui.components.AodSettingsSection
import com.gabu4.honoraod.ui.components.DiagnosticDashboardCard
import com.gabu4.honoraod.ui.components.ExecutionResultBanner
import com.gabu4.honoraod.ui.state.AodUiState
import com.gabu4.honoraod.ui.viewmodel.AodViewModel
import rikka.shizuku.Shizuku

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
    var showLicenseDialog by remember { mutableStateOf(false) }
    var showDiagnostics by remember { mutableStateOf(false) }
    var userSelectedScreen by remember { mutableStateOf(false) }

    DisposableEffect(viewModel) {
        val binderReceivedListener = Shizuku.OnBinderReceivedListener {
            viewModel.refreshDiagnostics()
        }
        val binderDeadListener = Shizuku.OnBinderDeadListener {
            viewModel.refreshDiagnostics()
        }
        val permissionResultListener = Shizuku.OnRequestPermissionResultListener { _, _ ->
            viewModel.refreshDiagnostics()
        }

        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)

        onDispose {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
            Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        }
    }

    LaunchedEffect(currentLanguage) {
        viewModel.refreshDiagnostics()
    }

    LaunchedEffect(uiState.diagnosticResult, userSelectedScreen) {
        val result = uiState.diagnosticResult ?: return@LaunchedEffect
        if (!userSelectedScreen) {
            showDiagnostics = !result.permissionStatus.hasAnyExecutionMethod
        }
    }

    val executionPermissionMissing =
        uiState.diagnosticResult?.permissionStatus?.hasAnyExecutionMethod == false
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
                            imageVector = Icons.Rounded.AccessTime,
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
                    BadgedBox(
                        badge = {
                            if (executionPermissionMissing && !showDiagnostics) {
                                Badge(containerColor = MaterialTheme.colorScheme.error) {
                                    Text("!")
                                }
                            }
                        }
                    ) {
                        IconButton(
                            onClick = {
                                userSelectedScreen = true
                                if (!showDiagnostics) viewModel.refreshDiagnostics()
                                showDiagnostics = !showDiagnostics
                            }
                        ) {
                            Icon(
                                imageVector = if (showDiagnostics) {
                                    Icons.Rounded.Tune
                                } else {
                                    Icons.Rounded.PhoneAndroid
                                },
                                contentDescription = stringResource(
                                    when {
                                        showDiagnostics -> R.string.open_aod_settings
                                        executionPermissionMissing ->
                                            R.string.open_diagnostics_permission_warning
                                        else -> R.string.open_diagnostics
                                    }
                                ),
                                tint = if (executionPermissionMissing && !showDiagnostics) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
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
        when {
            uiState.diagnosticResult == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            showDiagnostics -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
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
                    item { AboutLicenseFooter(onClick = { showLicenseDialog = true }) }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { AodSettingsPanel(uiState, viewModel) }
                    item { AboutLicenseFooter(onClick = { showLicenseDialog = true }) }
                }
            }
        }
    }

    if (showLicenseDialog) {
        val licenseText = remember(context) {
            context.assets.open("LICENSE").bufferedReader().use { it.readText() }
        }
        AlertDialog(
            onDismissRequest = { showLicenseDialog = false },
            title = { Text(stringResource(R.string.license_dialog_title)) },
            text = {
                Text(
                    text = stringResource(R.string.license_dialog_notice) + "\n\n" + licenseText,
                    modifier = Modifier
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenseDialog = false }) {
                    Text(stringResource(R.string.button_got_it))
                }
            }
        )
    }

    if (uiState.showAdbDialog) {
        AdbCommandDialog(onDismiss = { viewModel.showAdbDialog(false) })
    }
}

@Composable
private fun AboutLicenseFooter(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.about_license),
            modifier = Modifier.fillMaxWidth()
        )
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
