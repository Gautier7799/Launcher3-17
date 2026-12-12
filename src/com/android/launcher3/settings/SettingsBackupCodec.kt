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

/** Pure JSON serialization for the launcher settings backup file. */
internal object SettingsBackupCodec {
    const val VERSION = 1

    data class Backup(
        val settings: Map<String, Any>,
        val smartActions: Map<String, Any>,
    )

    fun encode(settings: Map<String, Any>, smartActions: Map<String, Any>): String {
        return JSONObject()
            .put("version", VERSION)
            .put("settings", settings.toJson())
            .put("smart_actions", smartActions.toJson())
            .toString(2)
    }

    fun decode(text: String): Backup {
        val root = JSONObject(text)
        check(root.optInt("version", 0) == VERSION) { "Unsupported backup version" }
        return Backup(
            settings = root.optJSONObject("settings").toMap(),
            smartActions = root.optJSONObject("smart_actions").toMap(),
        )
    }

    private fun Map<String, Any>.toJson(): JSONObject {
        val json = JSONObject()
        forEach { (key, value) -> json.put(key, value.toJsonValue()) }
        return json
    }

    private fun Any.toJsonValue(): Any = when (this) {
        is Int -> typed("int", this)
        is Long -> typed("long", this)
        is Float -> typed("float", this)
        is Double -> typed("double", this)
        else -> this
    }

    private fun typed(type: String, value: Any): JSONObject =
        JSONObject().put("type", type).put("value", value)

    private fun JSONObject?.toMap(): Map<String, Any> {
        if (this == null) return emptyMap()
        val result = linkedMapOf<String, Any>()
        val keys = keys()
        while (keys.hasNext()) {
            val key = keys.next()
            result[key] = get(key).fromJsonValue()
        }
        return result
    }

    private fun Any.fromJsonValue(): Any = when (this) {
        is JSONObject -> when (optString("type")) {
            "int" -> getInt("value")
            "long" -> getLong("value")
            "float" -> getDouble("value").toFloat()
            "double" -> getDouble("value")
            else -> this
        }
        else -> this
    }
}
