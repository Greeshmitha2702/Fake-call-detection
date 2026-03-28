package com.atos.fakecallguard.service

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.Connection
import android.telecom.TelecomManager
import com.atos.fakecallguard.data.CallLogRepository
import com.atos.fakecallguard.data.ContactRepository
import com.atos.fakecallguard.data.PhoneNumberUtils
import com.atos.fakecallguard.detector.SpoofRiskDetector
import com.atos.fakecallguard.model.CallFeatures
import com.atos.fakecallguard.model.DetectionLogEntry
import java.util.Calendar

class FakeCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val incomingRaw = callDetails.handle?.schemeSpecificPart ?: ""
        if (incomingRaw.isBlank()) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val now = System.currentTimeMillis()

        val contactRepo = ContactRepository(contentResolver)
        val callLogRepo = CallLogRepository(contentResolver)
        val detector = SpoofRiskDetector()

        val match = try {
            contactRepo.findContactByIncomingNumber(incomingRaw)
        } catch (_: SecurityException) {
            null
        }
        val stats = try {
            callLogRepo.getStatsForNumber(incomingRaw, now)
        } catch (_: SecurityException) {
            com.atos.fakecallguard.data.CallHistoryStats(daysSinceLastInteraction = null, callsInLastHour = 0)
        }

        val normalizedIncoming = PhoneNumberUtils.normalize(incomingRaw)
        val exactMatch = match?.normalizedNumber?.let { it == normalizedIncoming } ?: false

        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val isOddHour = hour <= 6 || hour >= 23

        val verificationFailed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            callDetails.callerNumberVerificationStatus ==
                Connection.VERIFICATION_STATUS_FAILED
        } else {
            false
        }

        val verificationNotVerified = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            callDetails.callerNumberVerificationStatus ==
                Connection.VERIFICATION_STATUS_NOT_VERIFIED
        } else {
            true
        }

        val untrustedPresentation = callDetails.callerDisplayNamePresentation !=
            TelecomManager.PRESENTATION_ALLOWED

        val features = CallFeatures(
            incomingNumber = incomingRaw,
            knownContactName = match?.name,
            isKnownContact = match != null,
            exactContactNumberMatch = exactMatch,
            duplicateContactCountForNumber = match?.duplicateCount ?: 0,
            daysSinceLastInteraction = stats.daysSinceLastInteraction,
            callsFromSameNumberInLastHour = stats.callsInLastHour,
            isOddHour = isOddHour,
            callerVerificationFailed = verificationFailed,
            callerVerificationNotVerified = verificationNotVerified,
            numberPresentationUntrusted = untrustedPresentation
        )

        val result = detector.evaluate(features)

        DetectionLogStore(this).save(
            DetectionLogEntry(
                timestampMillis = now,
                number = incomingRaw,
                contactName = match?.name,
                score = result.score,
                level = result.level.name,
                suspicious = result.isSuspiciousKnownContactImpersonation,
                reasons = result.reasons
            )
        )

        val shouldBlock = result.score >= 60 && result.isSuspiciousKnownContactImpersonation

        val response = CallResponse.Builder()
            .setDisallowCall(shouldBlock)
            .setRejectCall(shouldBlock)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()

        respondToCall(callDetails, response)
    }
}
