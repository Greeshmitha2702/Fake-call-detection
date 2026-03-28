package com.atos.fakecallguard.model

enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH
}

data class RiskResult(
    val score: Int,
    val level: RiskLevel,
    val isSuspiciousKnownContactImpersonation: Boolean,
    val reasons: List<String>
)
