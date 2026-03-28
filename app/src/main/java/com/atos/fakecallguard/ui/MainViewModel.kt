package com.atos.fakecallguard.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.atos.fakecallguard.detector.SpoofRiskDetector
import com.atos.fakecallguard.model.CallFeatures
import com.atos.fakecallguard.model.DetectionLogEntry
import com.atos.fakecallguard.model.RiskResult
import com.atos.fakecallguard.service.DetectionLogStore
import java.util.Calendar

data class DemoScenario(
    val incomingNumber: String = "+91 9876543210",
    val knownContactName: String = "Mom",
    val isKnownContact: Boolean = true,
    val exactContactNumberMatch: Boolean = false,
    val duplicateContactCountForNumber: Int = 2,
    val daysSinceLastInteraction: Long = 220,
    val callsFromSameNumberInLastHour: Int = 4,
    val isOddHour: Boolean = true,
    val callerVerificationFailed: Boolean = true,
    val callerVerificationNotVerified: Boolean = false,
    val numberPresentationUntrusted: Boolean = true
)

data class MainUiState(
    val scenario: DemoScenario = DemoScenario(),
    val lastSimulation: RiskResult? = null,
    val logs: List<DetectionLogEntry> = emptyList()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val detector = SpoofRiskDetector()
    private val logStore = DetectionLogStore(application)

    var uiState by mutableStateOf(MainUiState())
        private set

    fun updateScenario(update: (DemoScenario) -> DemoScenario) {
        uiState = uiState.copy(scenario = update(uiState.scenario))
    }

    fun runSimulation() {
        val s = uiState.scenario
        val result = detector.evaluate(
            CallFeatures(
                incomingNumber = s.incomingNumber,
                knownContactName = s.knownContactName,
                isKnownContact = s.isKnownContact,
                exactContactNumberMatch = s.exactContactNumberMatch,
                duplicateContactCountForNumber = s.duplicateContactCountForNumber,
                daysSinceLastInteraction = s.daysSinceLastInteraction,
                callsFromSameNumberInLastHour = s.callsFromSameNumberInLastHour,
                isOddHour = s.isOddHour,
                callerVerificationFailed = s.callerVerificationFailed,
                callerVerificationNotVerified = s.callerVerificationNotVerified,
                numberPresentationUntrusted = s.numberPresentationUntrusted
            )
        )

        logStore.save(
            DetectionLogEntry(
                timestampMillis = Calendar.getInstance().timeInMillis,
                number = s.incomingNumber,
                contactName = s.knownContactName,
                score = result.score,
                level = result.level.name,
                suspicious = result.isSuspiciousKnownContactImpersonation,
                reasons = result.reasons
            )
        )

        uiState = uiState.copy(lastSimulation = result, logs = logStore.readAll())
    }

    fun refreshLogs() {
        uiState = uiState.copy(logs = logStore.readAll())
    }
}
