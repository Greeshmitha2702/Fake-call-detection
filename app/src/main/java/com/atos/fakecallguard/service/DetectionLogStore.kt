package com.atos.fakecallguard.service

import android.content.Context
import com.atos.fakecallguard.model.DetectionLogEntry
import org.json.JSONArray
import org.json.JSONObject

class DetectionLogStore(context: Context) {

    private val prefs = context.getSharedPreferences("detection_logs", Context.MODE_PRIVATE)

    fun save(entry: DetectionLogEntry) {
        val existing = readAll().toMutableList()
        existing.add(0, entry)
        val bounded = existing.take(25)
        val jsonArray = JSONArray()
        bounded.forEach { item ->
            jsonArray.put(
                JSONObject()
                    .put("timestampMillis", item.timestampMillis)
                    .put("number", item.number)
                    .put("contactName", item.contactName)
                    .put("score", item.score)
                    .put("level", item.level)
                    .put("suspicious", item.suspicious)
                    .put("reasons", JSONArray(item.reasons))
            )
        }
        prefs.edit().putString("entries", jsonArray.toString()).apply()
    }

    fun readAll(): List<DetectionLogEntry> {
        val raw = prefs.getString("entries", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val reasonsArr = obj.optJSONArray("reasons") ?: JSONArray()
                    val reasons = buildList {
                        for (r in 0 until reasonsArr.length()) {
                            add(reasonsArr.optString(r))
                        }
                    }
                    add(
                        DetectionLogEntry(
                            timestampMillis = obj.optLong("timestampMillis"),
                            number = obj.optString("number"),
                            contactName = obj.optString("contactName").ifBlank { null },
                            score = obj.optInt("score"),
                            level = obj.optString("level"),
                            suspicious = obj.optBoolean("suspicious"),
                            reasons = reasons
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
