package com.example.honoraod

import com.example.honoraod.data.model.AodCommand
import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.data.model.BatchExecutionResult
import com.example.honoraod.data.model.ExecutionResult
import com.example.honoraod.data.model.SettingTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AodPresetTest {

    @Test
    fun testAdbCommandGeneration() {
        val secureCmd = AodCommand("1", SettingTarget.SECURE, "aod_display_mode", "1")
        assertEquals("adb shell settings put secure aod_display_mode 1", secureCmd.toAdbCommand())
        assertEquals("settings put secure aod_display_mode 1", secureCmd.toRawShellCommand())

        val systemCmd = AodCommand("2", SettingTarget.SYSTEM, "test_key", "600000")
        assertEquals("adb shell settings put system test_key 600000", systemCmd.toAdbCommand())

        val globalCmd = AodCommand("3", SettingTarget.GLOBAL, "stay_on_while_plugged_in", "7")
        assertEquals("adb shell settings put global stay_on_while_plugged_in 7", globalCmd.toAdbCommand())

        val shellCmd = AodCommand("4", SettingTarget.SHELL, "reboot", "aod")
        assertEquals("adb shell reboot aod", shellCmd.toAdbCommand())
    }

    @Test
    fun testPresetScriptGeneration() {
        val preset = AodPreset(
            id = "test_preset",
            title = "Test Preset",
            description = "Test description",
            commands = listOf(
                AodCommand("1", SettingTarget.SECURE, "aod_switch", "1"),
                AodCommand("2", SettingTarget.SECURE, "aod_display_mode", "1")
            )
        )

        val script = preset.toAdbScript()
        val expected = "adb shell settings put secure aod_switch 1\nadb shell settings put secure aod_display_mode 1"
        assertEquals(expected, script)
    }

    @Test
    fun testBatchExecutionResultFullySuccessful() {
        val cmd = AodCommand("1", SettingTarget.SECURE, "key", "val")
        val execResult = ExecutionResult(cmd, isSuccess = true)

        val batchSuccess = BatchExecutionResult(
            presetId = "p1",
            totalCommands = 1,
            successfulCommands = 1,
            failedCommands = 0,
            results = listOf(execResult)
        )
        assertTrue(batchSuccess.isFullySuccessful)

        val batchFail = BatchExecutionResult(
            presetId = "p1",
            totalCommands = 1,
            successfulCommands = 0,
            failedCommands = 1,
            results = listOf(execResult.copy(isSuccess = false))
        )
        assertFalse(batchFail.isFullySuccessful)
    }
}
