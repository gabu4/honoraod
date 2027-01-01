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
            setOf("preset_always_on_full", "preset_scheduled_daytime", "preset_intelligent"),
            presets.map { it.id }.toSet()
        )
        assertTrue(presets.all { preset ->
            preset.commands.isNotEmpty() && preset.commands.all { it.target == SettingTarget.SECURE }
        })

        val allDay = presets.first { it.id == "preset_always_on_full" }
        assertEquals("2", allDay.commands.first { it.key == "aod_display_mode" }.value)

        val scheduled = presets.first { it.id == "preset_scheduled_daytime" }
        assertEquals("1", scheduled.commands.first { it.key == "aod_display_mode" }.value)
        assertEquals("8", scheduled.commands.first { it.key == "aod_start_hour" }.value)
        assertEquals("0", scheduled.commands.first { it.key == "aod_start_minute" }.value)
        assertEquals("23", scheduled.commands.first { it.key == "aod_end_hour" }.value)
        assertEquals("0", scheduled.commands.first { it.key == "aod_end_minute" }.value)

        val intelligent = presets.first { it.id == "preset_intelligent" }
        assertEquals("0", intelligent.commands.first { it.key == "aod_display_mode" }.value)
    }
}
