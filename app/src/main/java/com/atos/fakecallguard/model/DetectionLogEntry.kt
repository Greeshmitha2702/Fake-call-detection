package com.atos.fakecallguard.model

data class DetectionLogEntry(
    val timestampMillis: Long,
    val number: String,
    val contactName: String?,
    val score: Int,
    val level: String,
    val suspicious: Boolean,
    val reasons: List<String>
)
