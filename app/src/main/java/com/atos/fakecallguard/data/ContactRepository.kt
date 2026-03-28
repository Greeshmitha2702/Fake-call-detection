package com.atos.fakecallguard.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.ContactsContract

data class ContactMatch(
    val name: String,
    val normalizedNumber: String,
    val duplicateCount: Int
)

class ContactRepository(private val contentResolver: ContentResolver) {

    fun findContactByIncomingNumber(incomingRaw: String): ContactMatch? {
        val lookupUri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(incomingRaw)
        )

        val projection = arrayOf(
            ContactsContract.PhoneLookup.DISPLAY_NAME,
            ContactsContract.PhoneLookup.NORMALIZED_NUMBER,
            ContactsContract.PhoneLookup.NUMBER,
            ContactsContract.PhoneLookup._ID,
            ContactsContract.PhoneLookup.CONTACT_ID
        )

        val matches = mutableListOf<Pair<String, String>>()
        contentResolver.query(lookupUri, projection, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
            val normalizedIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.NORMALIZED_NUMBER)
            val rawIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.NUMBER)

            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIdx) ?: "Unknown"
                val normalized = cursor.getString(normalizedIdx)
                    ?: PhoneNumberUtils.normalize(cursor.getString(rawIdx))
                matches += name to normalized
            }
        }

        if (matches.isEmpty()) return null

        val best = matches.first()
        return ContactMatch(
            name = best.first,
            normalizedNumber = best.second,
            duplicateCount = matches.size
        )
    }
}
