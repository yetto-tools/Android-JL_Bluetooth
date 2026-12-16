package com.umg.earprofiles.ui

import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jieli.bluetooth.bean.base.VoiceMode
import com.jieli.bluetooth.bean.device.eq.EqInfo
import com.umg.earprofiles.bt.EarController
import com.umg.earprofiles.profile.ProfileRepository
import com.umg.earprofiles.profile.Profile

private const val EQ_MIN_DB = -12
private const val EQ_MAX_DB = 12

/** Top-level screen: bottom navigation, plus a status line for errors and file operations. */
@Composable
fun EarProfilesRoot(
    repo: ProfileRepository,
    ensurePermissions: (() -> Unit) -> Unit,
    status: String?,
    onStatusConsumed: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    var tab by remember { mutableStateOf(0) }
    val error by EarController.lastError.collectAsState()
    val message = error ?: status

    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf("Device", "Controls", "Profiles").forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Text(title.first().toString()) },
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    0 -> DeviceTab(ensurePermissions)
                    1 -> ControlTab(repo)
                    else -> ProfilesTab(repo, onExport, onImport)
                }
            }
            if (message != null) {
                Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(message, Modifier.weight(1f))
                        TextButton(onClick = {
                            EarController.clearError()
                            onStatusConsumed()
                        }) { Text("OK") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceTab(ensurePermissions: (() -> Unit) -> Unit) {
    val devices by EarController.devices.collectAsState()
    val connected by EarController.connected.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Connected: ${connected?.let { EarController.deviceName(it) } ?: "none"}",
            style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { ensurePermissions { EarController.startScan() } }) { Text("Scan") }
            OutlinedButton(onClick = { EarController.stopScan() }) { Text("Stop") }
            if (connected != null) {
                OutlinedButton(onClick = { EarController.disconnect() }) { Text("Disconnect") }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(devices, key = { it.address }) { device ->
                DeviceRow(device) { EarController.connect(device) }
            }
        }
    }
}

@Composable
private fun DeviceRow(device: BluetoothDevice, onConnect: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(EarController.deviceName(device))
                Text(device.address, style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onConnect) { Text("Connect") }
        }
    }
}

@Composable
private fun ControlTab(repo: ProfileRepository) {
    val connected by EarController.connected.collectAsState()
    val volume by EarController.volume.collectAsState()
    val modes by EarController.voiceModes.collectAsState()
    val currentMode by EarController.currentVoiceMode.collectAsState()
    val eq by EarController.eq.collectAsState()

    if (connected == null) {
        Text("Connect to the earphones on the Device tab to control them.")
        return
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VolumeSection(volume.current, volume.max)
        NoiseSection(modes, currentMode)
        EqSection(eq, repo)
        Button(onClick = { EarController.refreshAll() }) { Text("Read from earphones") }
    }
}

@Composable
private fun VolumeSection(current: Int, max: Int) {
    var local by remember(current) { mutableStateOf(current.toFloat()) }
    Column {
        Text("Volume: ${local.toInt()} / $max", style = MaterialTheme.typography.titleSmall)
        Slider(
            value = local,
            onValueChange = { local = it },
            valueRange = 0f..max.coerceAtLeast(1).toFloat(),
            onValueChangeFinished = { EarController.setVolume(local.toInt()) }
        )
    }
}

@Composable
private fun NoiseSection(modes: List<VoiceMode>, currentMode: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Noise control", style = MaterialTheme.typography.titleSmall)
        if (modes.isEmpty()) {
            Text("The earphones did not report any noise modes.")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            modes.forEach { mode ->
                FilterChip(
                    selected = mode.mode == currentMode,
                    onClick = { EarController.setNoiseMode(mode.mode) },
                    label = { Text(noiseModeName(mode.mode)) }
                )
            }
        }
    }
}

@Composable
private fun EqSection(eq: EqInfo?, repo: ProfileRepository) {
    val freqs = eq?.freqs?.toList() ?: com.jieli.bluetooth.constant.BluetoothConstant.DEFAULT_EQ_FREQS.toList()
    val deviceGains = eq?.value?.map { it.toInt() } ?: List(freqs.size) { 0 }
    var gains by remember(deviceGains) { mutableStateOf(deviceGains) }
    var showSave by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Equalizer (dB per band)", style = MaterialTheme.typography.titleSmall)
        gains.forEachIndexed { index, gain ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${freqs.getOrElse(index) { 0 }} Hz", Modifier.padding(end = 8.dp))
                Slider(
                    value = gain.toFloat(),
                    onValueChange = { value ->
                        gains = gains.toMutableList().also { it[index] = value.toInt() }
                    },
                    valueRange = EQ_MIN_DB.toFloat()..EQ_MAX_DB.toFloat(),
                    modifier = Modifier.weight(1f)
                )
                Text("$gain", Modifier.padding(start = 8.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                EarController.setEq(EqInfo.MODE_CUSTOM, gains, freqs)
            }) { Text("Apply EQ") }
            OutlinedButton(onClick = { showSave = true }) { Text("Save as profile") }
        }
    }

    if (showSave) {
        SaveProfileDialog(
            onDismiss = { showSave = false },
            onSave = { name ->
                val volume = EarController.volume.value.current
                val noise = EarController.currentVoiceMode.value
                repo.save(Profile(name = name, volume = volume, noiseMode = noise,
                    eqMode = EqInfo.MODE_CUSTOM, eqGains = gains, eqFreqs = freqs))
                showSave = false
            }
        )
    }
}

@Composable
private fun SaveProfileDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save profile") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onSave(name.trim()) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ProfilesTab(repo: ProfileRepository, onExport: () -> Unit, onImport: () -> Unit) {
    val profiles by repo.profiles.collectAsState()
    val connected by EarController.connected.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onImport) { Text("Import") }
            OutlinedButton(onClick = onExport, enabled = profiles.isNotEmpty()) { Text("Export") }
        }
        if (profiles.isEmpty()) {
            Text("No profiles yet. Adjust the earphones on the Controls tab and save a profile.")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(profiles, key = { it.id }) { profile ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(profile.name, style = MaterialTheme.typography.titleMedium)
                        Text("Volume ${profile.volume} · ${noiseModeName(profile.noiseMode)} · " +
                            "${profile.eqGains.size} EQ bands",
                            style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = connected != null,
                                onClick = { EarController.applyProfile(profile) }) { Text("Apply") }
                            OutlinedButton(onClick = { repo.delete(profile.id) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}

private fun noiseModeName(mode: Int): String = when (mode) {
    VoiceMode.VOICE_MODE_CLOSE -> "Off"
    VoiceMode.VOICE_MODE_DENOISE -> "Noise cancelling"
    VoiceMode.VOICE_MODE_TRANSPARENT -> "Transparency"
    else -> "Mode $mode"
}
