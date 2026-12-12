/*
 * Copyright (C) 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.launcher3.settings

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SettingsBackupCodecTest {

    @Test
    fun roundTripPreservesScalarValues() {
        val settings = mapOf(
            "pref_ios_dock" to true,
            "pref_ios_dock_opacity" to 60,
            "pref_double_tap_action" to "app_library",
            "launcher.initial_timestamp" to 42L,
        )
        val smartActions = mapOf(
            "actions" to """[{"hour":8,"minute":30,"app":"YouTube"}]""",
        )

        val decoded = SettingsBackupCodec.decode(
            SettingsBackupCodec.encode(settings, smartActions),
        )

        assertEquals(settings, decoded.settings)
        assertEquals(smartActions, decoded.smartActions)
    }

    @Test
    fun missingSectionsDecodeAsEmpty() {
        val decoded = SettingsBackupCodec.decode("""{"version":1}""")

        assertEquals(emptyMap<String, Any>(), decoded.settings)
        assertEquals(emptyMap<String, Any>(), decoded.smartActions)
    }

    @Test
    fun plainScalarBackupRemainsCompatible() {
        val settings = JSONObject()
            .put("pref_ios_dock", true)
            .put("pref_ios_dock_opacity", 60)
        val json = JSONObject()
            .put("version", SettingsBackupCodec.VERSION)
            .put("settings", settings)
            .toString()

        val decoded = SettingsBackupCodec.decode(json)

        assertEquals(true, decoded.settings["pref_ios_dock"])
        assertEquals(60, decoded.settings["pref_ios_dock_opacity"])
    }

    @Test
    fun unsupportedVersionIsRejected() {
        val json = JSONObject().put("version", SettingsBackupCodec.VERSION + 1).toString()

        assertThrows(IllegalStateException::class.java) {
            SettingsBackupCodec.decode(json)
        }
    }
}
