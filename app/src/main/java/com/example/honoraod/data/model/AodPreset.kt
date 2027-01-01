package com.example.honoraod.data.model

/**
 * Target system table for settings modifications or raw shell execution.
 */
enum class SettingTarget {
    SECURE,
    SYSTEM,
    GLOBAL,
    SHELL
}

/**
 * Represents a single setting key-value pair or shell command to be executed.
 */
data class AodCommand(
    val id: String,
    val target: SettingTarget,
    val key: String,
    val value: String,
    val defaultValue: String? = null,
    val description: String = ""
) {
    /**
     * Generates standard ADB shell command string for manual user execution.
     */
    fun toAdbCommand(): String {
        return when (target) {
            SettingTarget.SECURE -> "adb shell settings put secure $key $value"
            SettingTarget.SYSTEM -> "adb shell settings put system $key $value"
            SettingTarget.GLOBAL -> "adb shell settings put global $key $value"
            SettingTarget.SHELL -> "adb shell $key $value"
        }
    }

    /**
     * Generates direct shell command string without the "adb shell" prefix.
     */
    fun toRawShellCommand(): String {
        return when (target) {
            SettingTarget.SECURE -> "settings put secure $key $value"
            SettingTarget.SYSTEM -> "settings put system $key $value"
            SettingTarget.GLOBAL -> "settings put global $key $value"
            SettingTarget.SHELL -> "$key $value"
        }
    }
}

/**
 * High-level preset containing a sequence of AOD commands and display metadata.
 */
data class AodPreset(
    val id: String,
    val title: String,
    val description: String,
    val commands: List<AodCommand>,
    val isRecommended: Boolean = false,
    val tags: List<String> = emptyList(),
    val iconName: String = "Tune"
) {
    /**
     * Generates a multi-line ADB shell script representation of all commands in this preset.
     */
    fun toAdbScript(): String {
        return commands.joinToString(separator = "\n") { it.toAdbCommand() }
    }
}

/**
 * Execution method utilized during command application.
 */
enum class ExecutionMode {
    SETTINGS_PROVIDER,
    SHIZUKU,
    ROOT,
    MANUAL_ADB
}

/**
 * Result of executing an individual [AodCommand].
 */
data class ExecutionResult(
    val command: AodCommand,
    val isSuccess: Boolean,
    val output: String = "",
    val errorMessage: String? = null,
    val executionMode: ExecutionMode = ExecutionMode.SETTINGS_PROVIDER
)

/**
 * Result of executing a full [AodPreset].
 */
data class BatchExecutionResult(
    val presetId: String,
    val totalCommands: Int,
    val successfulCommands: Int,
    val failedCommands: Int,
    val results: List<ExecutionResult>,
    val timestamp: Long = System.currentTimeMillis()
) {
    val isFullySuccessful: Boolean
        get() = failedCommands == 0 && totalCommands > 0
}
