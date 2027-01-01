package com.example.honoraod.service

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import com.example.honoraod.data.model.AodCommand
import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.data.model.BatchExecutionResult
import com.example.honoraod.data.model.ExecutionMode
import com.example.honoraod.data.model.ExecutionResult
import com.example.honoraod.data.model.SettingTarget
import java.io.BufferedReader
import java.io.InputStreamReader

class CommandExecutionService(private val context: Context) {

    /**
     * Reads a system setting value from Settings.Secure, Settings.System, or Settings.Global.
     */
    fun getSetting(target: SettingTarget, key: String): String? {
        return try {
            when (target) {
                SettingTarget.SECURE -> Settings.Secure.getString(context.contentResolver, key)
                SettingTarget.SYSTEM -> Settings.System.getString(context.contentResolver, key)
                SettingTarget.GLOBAL -> Settings.Global.getString(context.contentResolver, key)
                SettingTarget.SHELL -> executeRawShell("settings get secure $key").output.takeIf { it.isNotBlank() }
            }
        } catch (e: Throwable) {
            null
        }
    }

    /**
     * Executes a single [AodCommand] using the best available execution mode or preferred mode.
     */
    fun executeCommand(command: AodCommand, preferredMode: ExecutionMode? = null): ExecutionResult {
        // If a specific preferred mode is requested, try that first
        if (preferredMode != null) {
            val result = executeInMode(command, preferredMode)
            if (result.isSuccess) return result
        }

        // Default strategy: Settings API -> Shizuku -> Root -> Manual ADB error fallback
        if (command.target != SettingTarget.SHELL && hasWriteSecureSettingsPermission()) {
            val settingsResult = executeViaSettingsApi(command)
            if (settingsResult.isSuccess) return settingsResult
        }

        if (ShizukuHelper.hasShizukuPermission()) {
            val shizukuResult = executeViaShizuku(command)
            if (shizukuResult.isSuccess) return shizukuResult
        }

        if (isRootAvailable()) {
            val rootResult = executeViaRoot(command)
            if (rootResult.isSuccess) return rootResult
        }

        return ExecutionResult(
            command = command,
            isSuccess = false,
            errorMessage = "No granted execution permission or root/Shizuku available. Execute manually via ADB: '${command.toAdbCommand()}'",
            executionMode = ExecutionMode.MANUAL_ADB
        )
    }

    /**
     * Executes all commands in an [AodPreset] sequentially.
     */
    fun executePreset(preset: AodPreset, preferredMode: ExecutionMode? = null): BatchExecutionResult =
        executeCommands(preset.id, preset.commands, preferredMode)

    fun executeCommands(
        batchId: String,
        commands: List<AodCommand>,
        preferredMode: ExecutionMode? = null
    ): BatchExecutionResult {
        val results = commands.map { command -> executeCommand(command, preferredMode) }
        val successCount = results.count { it.isSuccess }

        return BatchExecutionResult(
            presetId = batchId,
            totalCommands = commands.size,
            successfulCommands = successCount,
            failedCommands = results.size - successCount,
            results = results
        )
    }

    /**
     * Executes command specifically via the chosen [ExecutionMode].
     */
    private fun executeInMode(command: AodCommand, mode: ExecutionMode): ExecutionResult {
        return when (mode) {
            ExecutionMode.SETTINGS_PROVIDER -> executeViaSettingsApi(command)
            ExecutionMode.SHIZUKU -> executeViaShizuku(command)
            ExecutionMode.ROOT -> executeViaRoot(command)
            ExecutionMode.MANUAL_ADB -> ExecutionResult(
                command = command,
                isSuccess = false,
                output = command.toAdbCommand(),
                errorMessage = "Manual ADB execution mode requested",
                executionMode = ExecutionMode.MANUAL_ADB
            )
        }
    }

    /**
     * Direct Settings Provider API execution.
     */
    private fun executeViaSettingsApi(command: AodCommand): ExecutionResult {
        return try {
            val success = when (command.target) {
                SettingTarget.SECURE -> Settings.Secure.putString(context.contentResolver, command.key, command.value)
                SettingTarget.SYSTEM -> Settings.System.putString(context.contentResolver, command.key, command.value)
                SettingTarget.GLOBAL -> Settings.Global.putString(context.contentResolver, command.key, command.value)
                SettingTarget.SHELL -> false
            }

            if (success) {
                ExecutionResult(
                    command = command,
                    isSuccess = true,
                    output = "Successfully set ${command.key} = ${command.value} via Settings Provider",
                    executionMode = ExecutionMode.SETTINGS_PROVIDER
                )
            } else {
                ExecutionResult(
                    command = command,
                    isSuccess = false,
                    errorMessage = "Settings Provider returned false for key ${command.key}",
                    executionMode = ExecutionMode.SETTINGS_PROVIDER
                )
            }
        } catch (e: Throwable) {
            ExecutionResult(
                command = command,
                isSuccess = false,
                errorMessage = "Settings API error: ${e.message}",
                executionMode = ExecutionMode.SETTINGS_PROVIDER
            )
        }
    }

    /**
     * Execution via Shizuku shell process.
     */
    private fun executeViaShizuku(command: AodCommand): ExecutionResult {
        val shellCmd = command.toRawShellCommand()
        val shellResult = ShizukuHelper.executeCommand(shellCmd)
        return ExecutionResult(
            command = command,
            isSuccess = shellResult.isSuccess,
            output = shellResult.output,
            errorMessage = if (shellResult.isSuccess) null else shellResult.error.ifBlank { "Exit code ${shellResult.exitCode}" },
            executionMode = ExecutionMode.SHIZUKU
        )
    }

    /**
     * Execution via Root su shell process.
     */
    private fun executeViaRoot(command: AodCommand): ExecutionResult {
        val shellResult = executeRawShell("su -c '${command.toRawShellCommand()}'")
        return ExecutionResult(
            command = command,
            isSuccess = shellResult.isSuccess,
            output = shellResult.output,
            errorMessage = if (shellResult.isSuccess) null else shellResult.error.ifBlank { "Root exit code ${shellResult.exitCode}" },
            executionMode = ExecutionMode.ROOT
        )
    }

    /**
     * Low-level raw shell command execution helper using ProcessBuilder.
     */
    fun executeRawShell(command: String): ShellResult {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(false)
                .start()

            val stdoutReader = BufferedReader(InputStreamReader(process.inputStream))
            val stderrReader = BufferedReader(InputStreamReader(process.errorStream))

            val stdoutBuilder = StringBuilder()
            var line: String?
            while (stdoutReader.readLine().also { line = it } != null) {
                stdoutBuilder.append(line).append("\n")
            }

            val stderrBuilder = StringBuilder()
            while (stderrReader.readLine().also { line = it } != null) {
                stderrBuilder.append(line).append("\n")
            }

            val exitCode = process.waitFor()
            ShellResult(
                exitCode = exitCode,
                output = stdoutBuilder.toString().trim(),
                error = stderrBuilder.toString().trim()
            )
        } catch (e: Throwable) {
            ShellResult(
                exitCode = -1,
                output = "",
                error = e.message ?: "Shell execution failed"
            )
        }
    }

    fun hasWriteSecureSettingsPermission(): Boolean {
        return context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
    }

    fun isRootAvailable(): Boolean {
        return try {
            val process = ProcessBuilder("su", "-c", "id").start()
            val exitCode = process.waitFor()
            exitCode == 0
        } catch (e: Throwable) {
            false
        }
    }
}
