package com.atos.fakecallguard.detector

import com.atos.fakecallguard.model.CallFeatures
import com.atos.fakecallguard.model.RiskLevel
import com.atos.fakecallguard.model.RiskResult

class SpoofRiskDetector {

    fun evaluate(features: CallFeatures): RiskResult {
        var score = 0
        val reasons = mutableListOf<String>()

        if (features.isKnownContact && !features.exactContactNumberMatch) {
            score += 45
            reasons += "Number is close to a saved contact but not an exact trusted match"
        }

        if (features.isKnownContact && features.duplicateContactCountForNumber > 1) {
            score += 15
            reasons += "Same number appears under multiple contacts"
        }

        if (features.isKnownContact && (features.daysSinceLastInteraction ?: 0L) > 180L) {
            score += 12
            reasons += "No recent interaction with this contact"
        }

        if (features.callsFromSameNumberInLastHour >= 3) {
            score += 20
            reasons += "High repeat-call frequency in the last hour"
        }

        if (features.isOddHour) {
            score += 8
            reasons += "Call timing is unusual"
        }

        if (features.numberPresentationUntrusted) {
            score += 20
            reasons += "Caller ID presentation is restricted or untrusted"
        }

        if (features.callerVerificationFailed) {
            score += 35
            reasons += "Carrier caller-number verification failed"
        } else if (features.callerVerificationNotVerified) {
            score += 10
            reasons += "Carrier caller-number verification unavailable"
        }

        val level = when {
            score >= 60 -> RiskLevel.HIGH
            score >= 35 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        val suspiciousKnownContactImpersonation =
            features.isKnownContact && level != RiskLevel.LOW

        return RiskResult(
            score = score.coerceIn(0, 100),
            level = level,
            isSuspiciousKnownContactImpersonation = suspiciousKnownContactImpersonation,
            reasons = reasons.ifEmpty { listOf("No spoofing risk indicators were detected") }
        )
    }
}
