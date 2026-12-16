package com.umg.earprofiles.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.umg.earprofiles.EarProfilesApp

class MainActivity : ComponentActivity() {

    private var pendingAction: (() -> Unit)? = null
    private var status by mutableStateOf<String?>(null)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val action = pendingAction
        pendingAction = null
        if (results.values.all { it }) action?.invoke()
        else status = "Bluetooth permissions are required"
    }

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            status = runCatching { "Exported ${repo.exportTo(uri)} profiles" }
                .getOrElse { "Export failed: ${it.message}" }
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            status = runCatching { "Imported ${repo.importFrom(uri)} profiles" }
                .getOrElse { "Import failed: ${it.message}" }
        }
    }

    private val repo by lazy { (application as EarProfilesApp).profiles }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                EarProfilesRoot(
                    repo = repo,
                    ensurePermissions = ::withBluetoothPermissions,
                    status = status,
                    onStatusConsumed = { status = null },
                    onExport = { exportLauncher.launch("earprofiles.json") },
                    onImport = { importLauncher.launch(arrayOf("application/json", "text/plain")) }
                )
            }
        }
    }

    /** Runs [action] once the Bluetooth permissions are granted, asking for them if needed. */
    private fun withBluetoothPermissions(action: () -> Unit) {
        val needed = requiredPermissions().filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) {
            action()
        } else {
            pendingAction = action
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    private fun requiredPermissions(): List<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
}
