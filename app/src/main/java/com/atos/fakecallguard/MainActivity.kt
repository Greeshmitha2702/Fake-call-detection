package com.atos.fakecallguard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.atos.fakecallguard.ui.MainScreen
import com.atos.fakecallguard.ui.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private var contactsGranted by mutableStateOf(false)
    private var callLogGranted by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        contactsGranted = result[Manifest.permission.READ_CONTACTS] == true
        callLogGranted = result[Manifest.permission.READ_CALL_LOG] == true
        viewModel.refreshLogs()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshPermissionState()
        viewModel.refreshLogs()

        setContent {
            MainScreen(
                state = viewModel.uiState,
                contactsPermissionGranted = contactsGranted,
                callLogPermissionGranted = callLogGranted,
                onRequestPermissions = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.READ_CONTACTS,
                            Manifest.permission.READ_CALL_LOG,
                            Manifest.permission.READ_PHONE_STATE
                        )
                    )
                },
                onUpdateScenario = viewModel::updateScenario,
                onRunSimulation = viewModel::runSimulation,
                onRefreshLogs = viewModel::refreshLogs
            )
        }
    }

    private fun refreshPermissionState() {
        contactsGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        callLogGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    }
}
