package com.atos.fakecallguard.data

import android.content.ContentResolver
import android.provider.CallLog

data class CallHistoryStats(
    val daysSinceLastInteraction: Long?,
    val callsInLastHour: Int
)

class CallLogRepository(private val contentResolver: ContentResolver) {

    fun getStatsForNumber(incomingRaw: String, nowMillis: Long): CallHistoryStats {
        val normalizedIncoming = PhoneNumberUtils.normalize(incomingRaw)
        if (normalizedIncoming.isBlank()) {
            return CallHistoryStats(daysSinceLastInteraction = null, callsInLastHour = 0)
        }

        val projection = arrayOf(
            CallLog.Calls.NUMBER,
            CallLog.Calls.DATE
        )

        var lastInteraction: Long? = null
        var callsLastHour = 0
        val oneHourMs = 60L * 60L * 1000L

        contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            projection,
            null,
            null,
            "${CallLog.Calls.DATE} DESC LIMIT 400"
        )?.use { cursor ->
            val numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
            val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)

            while (cursor.moveToNext()) {
                val number = cursor.getString(numberIdx)
                val date = cursor.getLong(dateIdx)
                val normalizedLog = PhoneNumberUtils.normalize(number)
                if (!PhoneNumberUtils.suffixMatch(normalizedIncoming, normalizedLog)) continue

                if (lastInteraction == null) {
                    lastInteraction = date
                }
                if (nowMillis - date <= oneHourMs) {
                    callsLastHour += 1
                }
            }
        }

        val days = lastInteraction?.let { (nowMillis - it) / (24L * 60L * 60L * 1000L) }
        return CallHistoryStats(daysSinceLastInteraction = days, callsInLastHour = callsLastHour)
    }
}
