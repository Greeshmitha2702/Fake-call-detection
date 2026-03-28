package com.atos.fakecallguard.model

data class CallFeatures(
    val incomingNumber: String,
    val knownContactName: String?,
    val isKnownContact: Boolean,
    val exactContactNumberMatch: Boolean,
    val duplicateContactCountForNumber: Int,
    val daysSinceLastInteraction: Long?,
    val callsFromSameNumberInLastHour: Int,
    val isOddHour: Boolean,
    val callerVerificationFailed: Boolean,
    val callerVerificationNotVerified: Boolean,
    val numberPresentationUntrusted: Boolean
)
