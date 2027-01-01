package com.example.honoraod

import com.example.honoraod.data.model.SettingTarget
import com.example.honoraod.data.repository.PresetRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetRepositoryTest {

    @Test
    fun testOnlyAodPresetsAreAvailable() {
        val presets = PresetRepository.allPresets

        assertEquals(3, presets.size)
        assertEquals(
            setOf("preset_always_on_full", "preset_scheduled_daytime", "preset_tap_to_show"),
            presets.map { it.id }.toSet()
        )
        assertTrue(presets.all { preset ->
            preset.commands.isNotEmpty() && preset.commands.all { it.target == SettingTarget.SECURE }
        })
    }
}
