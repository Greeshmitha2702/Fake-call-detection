package com.atos.fakecallguard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainScreen(
    state: MainUiState,
    contactsPermissionGranted: Boolean,
    callLogPermissionGranted: Boolean,
    onRequestPermissions: () -> Unit,
    onUpdateScenario: ((DemoScenario) -> DemoScenario) -> Unit,
    onRunSimulation: () -> Unit,
    onRefreshLogs: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Text(
                text = "Fake Call Guard MVP",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "All detection runs entirely on-device. No call data leaves the phone.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            Card(colors = CardDefaults.cardColors()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Permissions", fontWeight = FontWeight.SemiBold)
                    Text("Contacts: ${if (contactsPermissionGranted) "Granted" else "Missing"}")
                    Text("Call Log: ${if (callLogPermissionGranted) "Granted" else "Missing"}")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onRequestPermissions) { Text("Grant Required Permissions") }
                        Button(onClick = onRefreshLogs) { Text("Refresh Logs") }
                    }
                }
            }
        }

        item {
            Card {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Demo Scenario", fontWeight = FontWeight.SemiBold)

                    OutlinedTextField(
                        value = state.scenario.incomingNumber,
                        onValueChange = { value ->
                            onUpdateScenario { it.copy(incomingNumber = value) }
                        },
                        label = { Text("Incoming Number") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.scenario.knownContactName,
                        onValueChange = { value ->
                            onUpdateScenario { it.copy(knownContactName = value) }
                        },
                        label = { Text("Claimed Contact Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.scenario.isKnownContact,
                            onCheckedChange = { checked -> onUpdateScenario { it.copy(isKnownContact = checked) } }
                        )
                        Text("Matches a saved contact")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.scenario.exactContactNumberMatch,
                            onCheckedChange = { checked ->
                                onUpdateScenario { it.copy(exactContactNumberMatch = checked) }
                            }
                        )
                        Text("Exact trusted number match")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.scenario.callerVerificationFailed,
                            onCheckedChange = { checked ->
                                onUpdateScenario { it.copy(callerVerificationFailed = checked) }
                            }
                        )
                        Text("Carrier caller verification failed")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.scenario.numberPresentationUntrusted,
                            onCheckedChange = { checked ->
                                onUpdateScenario { it.copy(numberPresentationUntrusted = checked) }
                            }
                        )
                        Text("Caller ID presentation untrusted")
                    }

                    Button(onClick = onRunSimulation) {
                        Text("Run Local Risk Detection")
                    }
                }
            }
        }

        state.lastSimulation?.let { result ->
            item {
                Card {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Last Simulation Result", fontWeight = FontWeight.SemiBold)
                        Text("Score: ${result.score} / 100")
                        Text("Risk: ${result.level}")
                        Text(
                            "Known-contact impersonation suspicious: " +
                                if (result.isSuspiciousKnownContactImpersonation) "YES" else "NO"
                        )
                        Text("Signals:")
                        result.reasons.forEach { Text("- $it") }
                    }
                }
            }
        }

        item {
            Text("Detection Log", style = MaterialTheme.typography.titleMedium)
        }

        items(state.logs) { log ->
            Card {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${log.contactName ?: "Unknown"} | ${log.number}")
                    Text("${log.level} risk (${log.score})")
                    Text(
                        if (log.suspicious) "Flagged as suspicious impersonation"
                        else "No impersonation flag"
                    )
                    Text(dateFormat.format(Date(log.timestampMillis)))
                }
            }
        }
    }
}
