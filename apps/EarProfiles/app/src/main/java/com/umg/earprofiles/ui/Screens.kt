package com.umg.earprofiles.ui

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.umg.earprofiles.audio.EqPresets
import com.umg.earprofiles.audio.EqService
import com.umg.earprofiles.audio.FilePlayer
import com.umg.earprofiles.audio.HeadsetController
import com.umg.earprofiles.audio.PhoneEqualizer
import com.umg.earprofiles.audio.SpeakerLayout
import com.umg.earprofiles.audio.TestTone
import com.umg.earprofiles.bt.A2dpDevices
import com.umg.earprofiles.profile.Profile
import com.umg.earprofiles.profile.ProfileRepository

/**
 * Top-level screen: a top bar, two sections, a commit bar while a preview is pending
 * (so Keep and Revert are always visible), and a snackbar for messages.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarProfilesRoot(
    repo: ProfileRepository,
    ensurePermissions: (() -> Unit) -> Unit,
    status: String?,
    onStatusConsumed: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onPickAudio: () -> Unit
) {
    var tab by remember { mutableStateOf(3) }
    var menuOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var fullscreen by remember { mutableStateOf(false) }
    // 1 while a video is expanded (bars hidden), 0 when the bars are fully shown; follows the minimize drag.
    var watch by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val statusPx = WindowInsets.statusBars.getTop(density)
    val navPx = WindowInsets.navigationBars.getBottom(density)
    var audioOnly by remember { mutableStateOf(false) }
    var accountOpen by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(TextFieldValue()) }
    var query by remember { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current
    fun submitSearch() {
        query = draft.text.trim()
        editing = false
    }
    var section by remember { mutableStateOf(Feed.Home) }
    fun navigate(to: Feed) {
        section = to
        query = ""
        editing = false
    }
    BackHandler(enabled = tab == 3 && (section != Feed.Home || query.isNotEmpty())) { navigate(Feed.Home) }
    val focus = remember { FocusRequester() }
    BackHandler(enabled = tab != 3) { tab = 3 }
    BackHandler(enabled = editing) { editing = false }
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val gains by PhoneEqualizer.gainsDb.collectAsState()
    val confirmed by PhoneEqualizer.confirmed.collectAsState()
    val previewing = gains.isNotEmpty() && gains != confirmed

    // Messages from file operations and errors disappear on their own instead of staying on screen.
    LaunchedEffect(status) {
        if (status != null) {
            snackbar.showSnackbar(status)
            onStatusConsumed()
        }
    }

    if (accountOpen) {
        AlertDialog(
            onDismissRequest = { accountOpen = false },
            title = { Text("Mi cuenta de YouTube") },
            text = {
                Column {
                    Text("Se abrirá YouTube en la aplicación o el navegador. El historial de este dispositivo se guarda por separado.")
                    listOf(
                        "Iniciar sesión o cambiar de cuenta" to "account_switcher",
                        "Mis canales y suscripciones" to "feed/channels",
                        "Videos de suscripciones" to "feed/subscriptions",
                        "Historial de YouTube" to "feed/history",
                        "Listas de reproducción" to "feed/playlists",
                        "Ver más tarde" to "playlist?list=WL"
                    ).forEach { (label, path) ->
                        TextButton(onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/$path")))
                            } catch (_: android.content.ActivityNotFoundException) {
                                android.widget.Toast.makeText(context, "Instala YouTube o un navegador para abrir tu cuenta.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        }) { Text(label) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { accountOpen = false }) { Text("Cerrar") } }
        )
    }
    Scaffold(
        topBar = {
            if (!fullscreen) TopAppBar(
                modifier = Modifier.collapse(statusPx) { if (tab == 3) watch else 0f },
                navigationIcon = {
                    if (editing) IconButton(onClick = { editing = false }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Cancelar edición")
                    }
                },
                title = {
                    if (editing) {
                        BasicTextField(
                            value = draft, onValueChange = { draft = it },
                            modifier = Modifier.fillMaxWidth().focusRequester(focus),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                            decorationBox = { field ->
                                Box {
                                    if (draft.text.isEmpty()) Text("Canción o artista", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    field()
                                }
                            }
                        )
                        LaunchedEffect(Unit) { focus.requestFocus() }
                    } else if (tab == 3) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(color = Color(0xFFFF0033), shape = RoundedCornerShape(6.dp)) {
                            Icon(Icons.Default.PlayArrow, null, Modifier.width(30.dp).height(21.dp), tint = Color.White)
                        }
                        Text("YouTube", fontWeight = FontWeight.Bold)
                    } else Text(listOf("Ecualizador", "Perfiles", "Archivos locales")[tab])
                },
                actions = {
                    if (editing && draft.text.isNotEmpty()) IconButton(onClick = {
                        draft = TextFieldValue()
                        focus.requestFocus()
                        keyboard?.show()
                    }) {
                        Icon(Icons.Default.Close, "Borrar texto")
                    }
                    if (tab == 3) IconButton(onClick = {
                        if (editing) submitSearch()
                        else {
                            draft = TextFieldValue(query, selection = TextRange(query.length))
                            editing = true
                        }
                    }) {
                        Icon(Icons.Default.Search, if (editing && draft.text.isBlank()) "Quitar búsqueda" else "Buscar")
                    }
                    if (!editing) Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.Settings, "Ajustes") }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text("Mi cuenta de YouTube") }, onClick = {
                                menuOpen = false
                                accountOpen = true
                            })
                            listOf("YouTube" to 3, "Ecualizador" to 0, "Perfiles" to 1, "Archivos locales" to 2).forEach { (label, destination) ->
                                DropdownMenuItem(text = { Text(label) }, onClick = {
                                    tab = destination
                                    menuOpen = false
                                })
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (tab == 0 && previewing) CommitBar(context)
            if (tab == 3 && !editing && !fullscreen) {
                Row(Modifier.fillMaxWidth().collapse(navPx) { watch }.background(MaterialTheme.colorScheme.surface).navigationBarsPadding().height(60.dp)) {
                    Feed.entries.forEach { destination ->
                        val active = query.isEmpty() && section == destination
                        val color by animateColorAsState(if (active) Color.White else Color.LightGray, tween(150), label = "navLabel")
                        val tint by animateColorAsState(if (active) MaterialTheme.colorScheme.primary else Color.LightGray, tween(150), label = "navIcon")
                        Column(Modifier.weight(1f).height(60.dp).clickable { navigate(destination) },
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(when (destination) {
                                Feed.Home -> Icons.Default.Home
                                Feed.Music -> Icons.Default.PlayArrow
                                Feed.Saved -> Icons.Default.Favorite
                                Feed.History -> Icons.Default.List
                            }, null, Modifier.size(24.dp), tint = tint)
                            Text(destination.label, style = MaterialTheme.typography.labelSmall, color = color)
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            YouTubeTab(query, section, editing, audioOnly, fullscreen, { fullscreen = it },
                isHome = tab == 3, setAudioOnly = { audioOnly = it }, onWatch = { watch = it }, modifier = if (tab == 3) Modifier.weight(1f) else Modifier)
            if (tab != 3) {
                Box(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 12.dp)) {
                    when (tab) {
                        0 -> EqualizerTab(repo, ensurePermissions)
                        1 -> ProfilesTab(repo, ensurePermissions, onExport, onImport)
                        2 -> PlayerTab(onPickAudio)
                    }
                }
            }
        }
    }
}

/** Fixed bar shown only while a preview is not saved: the two decisions are always in reach. */
@Composable
private fun CommitBar(context: Context) {
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Preview, not saved",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { PhoneEqualizer.revert() }) { Text("Revert") }
            Button(onClick = { PhoneEqualizer.keep(); EqService.start(context) }) { Text("Keep") }
        }
    }
}

// ---- Equalizer tab ---------------------------------------------------------

@Composable
private fun EqualizerTab(repo: ProfileRepository, ensurePermissions: (() -> Unit) -> Unit) {
    val context = LocalContext.current
    var audioDevices by remember { mutableStateOf<List<BluetoothDevice>?>(null) }
    var permitted by remember { mutableStateOf(hasBluetoothConnect(context)) }
    var refreshTick by remember { mutableStateOf(0) }
    LaunchedEffect(refreshTick) {
        permitted = hasBluetoothConnect(context)
        if (permitted) A2dpDevices.list(context) { audioDevices = it }
    }
    LaunchedEffect(Unit) { PhoneEqualizer.start() }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutputCard(audioDevices, permitted, ensurePermissions) { refreshTick++ }
        LayoutCard()
        EqCard(repo)
    }
}

/** Where the equalizer is heard: all phone output, with any connected Bluetooth audio listed. */
@Composable
private fun OutputCard(
    devices: List<BluetoothDevice>?,
    permitted: Boolean,
    ensurePermissions: (() -> Unit) -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth(), colors = surfaceCardColors()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Applies to all phone audio", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "Refresh devices") }
            }
            when {
                !permitted -> {
                    Text("Bluetooth permission is needed to list connected audio. The equalizer works without it.",
                        style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { ensurePermissions { onRefresh() } }) { Text("Allow") }
                        OutlinedButton(onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null))
                            )
                        }) { Text("Open settings") }
                    }
                }
                devices == null -> Text("Looking for connected audio…", style = MaterialTheme.typography.bodyMedium)
                devices.isEmpty() -> Text(
                    "Phone speaker, wired or Bluetooth. Connected Bluetooth audio is listed here.",
                    style = MaterialTheme.typography.bodyMedium)
                else -> devices.forEach { device ->
                    Text(deviceName(device), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/** True when the app may read connected Bluetooth devices (always true before Android 12). */
private fun hasBluetoothConnect(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

/** Plays a chosen audio file through the 10-band equalizer inside the app. */
@Composable
private fun PlayerTab(onPickAudio: () -> Unit) {
    val title by FilePlayer.title.collectAsState()
    val playing by FilePlayer.playing.collectAsState()
    val error by FilePlayer.error.collectAsState()
    val position by FilePlayer.positionMs.collectAsState()
    val duration by FilePlayer.durationMs.collectAsState()
    val gains by FilePlayer.eq.gainsDb.collectAsState()
    var selectedPreset by remember { mutableStateOf<String?>(null) }
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val hasFile = title != null
    val frequencies = FilePlayer.eq.frequencies.toList()
    val hasVideo by FilePlayer.hasVideo.collectAsState()
    val hasMedia by FilePlayer.hasMedia.collectAsState()
    val fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (hasVideo) {
            AndroidView(
                factory = { ctx -> PlayerView(ctx).apply { player = FilePlayer.player(ctx) } },
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
            )
        }
        Card(Modifier.fillMaxWidth(), colors = surfaceCardColors()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Now playing", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    if (hasFile) {
                        Pill(
                            text = if (playing) "Playing" else "Paused",
                            container = if (playing) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.tertiaryContainer,
                            content = if (playing) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                Text(title ?: "No file open", style = MaterialTheme.typography.headlineSmall, maxLines = 2)
                if (!hasFile) {
                    Text("Choose an audio file stored on this phone to play it through the equalizer below.",
                        style = MaterialTheme.typography.bodySmall)
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Slider(
                    value = dragFraction ?: fraction,
                    onValueChange = { dragFraction = it },
                    onValueChangeFinished = {
                        dragFraction?.let { FilePlayer.seekTo((it * duration).toLong()) }
                        dragFraction = null
                    },
                    valueRange = 0f..1f,
                    enabled = hasFile && duration > 0
                )
                Row {
                    Text(formatTime(position), style = MaterialTheme.typography.labelMedium)
                    Box(Modifier.weight(1f))
                    Text(formatTime(duration), style = MaterialTheme.typography.labelMedium)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onPickAudio) { Text("Open file") }
                    if (hasFile) {
                        if (hasMedia) {
                            OutlinedButton(onClick = { FilePlayer.previous() }) { Text("Previous") }
                            OutlinedButton(onClick = { FilePlayer.next() }) { Text("Next") }
                        }
                        OutlinedButton(onClick = { FilePlayer.togglePause() }) {
                            Text(if (playing) "Pause" else "Resume")
                        }
                        OutlinedButton(onClick = { FilePlayer.stop() }) { Text("Stop") }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), colors = surfaceCardColors()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Equalizer", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = {
                        selectedPreset = null
                        FilePlayer.eq.reset()
                    }) { Text("Flat") }
                }
                EqCurve(
                    gains = gains,
                    range = -12 to 12,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    onBandChange = { index, db -> FilePlayer.eq.setGain(index, db) }
                )
                EqPresets.all.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { preset ->
                            FilterChip(
                                selected = selectedPreset == preset.name,
                                onClick = {
                                    selectedPreset = preset.name
                                    preset.gainsFor(frequencies).forEachIndexed { i, g -> FilePlayer.eq.setGain(i, g) }
                                },
                                label = { Text(preset.name, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                frequencies.forEachIndexed { index, hz ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(formatHz(hz), style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(64.dp))
                        Slider(
                            value = gains[index].toFloat(),
                            onValueChange = {
                                selectedPreset = null
                                FilePlayer.eq.setGain(index, it.toInt())
                            },
                            valueRange = -12f..12f,
                            modifier = Modifier.weight(1f).semantics {
                                contentDescription = "${formatHz(hz)} band"
                                stateDescription = formatDb(gains[index])
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            )
                        )
                        Text(formatDb(gains[index]), style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(56.dp))
                    }
                }
            }
        }
    }
}

/** m:ss for playback times. */
private fun formatTime(ms: Long): String = "%d:%02d".format(ms / 60_000, (ms / 1000) % 60)

/** Speaker layout choices. The phone cannot drive real 5.1 or 7.1 speakers, so these are approximations. */
@Composable
private fun LayoutCard() {
    val current by SpeakerLayout.current.collectAsState()
    val virtualSupported by SpeakerLayout.virtualSupported.collectAsState()
    Card(Modifier.fillMaxWidth(), colors = surfaceCardColors()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Speaker layout", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SpeakerLayout.Layout.entries.forEach { layout ->
                    FilterChip(
                        selected = current == layout,
                        onClick = { SpeakerLayout.select(layout) },
                        label = { Text(layout.label, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Text(
                when {
                    !virtualSupported -> "This phone does not offer virtual surround, so 5.1 and 7.1 play as stereo."
                    current == SpeakerLayout.Layout.STEREO -> "Normal stereo."
                    current == SpeakerLayout.Layout.SUB ->
                        "Stereo with extra bass below 250 Hz. A phone cannot add a real subwoofer."
                    else -> "Virtual surround on the stereo output. A phone cannot drive real 5.1 or 7.1 speakers."
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun EqCard(repo: ProfileRepository) {
    val centers by PhoneEqualizer.centersHz.collectAsState()
    val gains by PhoneEqualizer.gainsDb.collectAsState()
    val confirmed by PhoneEqualizer.confirmed.collectAsState()
    val range by PhoneEqualizer.range.collectAsState()
    val error by PhoneEqualizer.error.collectAsState()
    val selectedPreset by PhoneEqualizer.activePreset.collectAsState()
    val tonePlaying by TestTone.playing.collectAsState()
    val context = LocalContext.current
    var showSave by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { TestTone.stop() } }

    val hasBands = gains.isNotEmpty()
    val previewing = hasBands && gains != confirmed
    val curveColor = if (previewing) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary

    Card(Modifier.fillMaxWidth(), colors = surfaceCardColors()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Curve", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (hasBands) StatusPill(previewing)
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            EqCurve(
                gains = gains,
                range = range,
                color = curveColor,
                modifier = Modifier.fillMaxWidth().height(128.dp),
                onBandChange = { index, db -> PhoneEqualizer.setBand(index, db) }
            )

            EqPresets.all.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { preset ->
                        FilterChip(
                            selected = selectedPreset == preset.name,
                            enabled = hasBands,
                            onClick = { PhoneEqualizer.applyPreset(preset) },
                            label = { Text(preset.name, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            gains.forEachIndexed { index, gain ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(formatHz(centers.getOrElse(index) { 0 }),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(64.dp))
                    Slider(
                        value = gain.toFloat(),
                        onValueChange = { PhoneEqualizer.setBand(index, it.toInt()) },
                        valueRange = range.first.toFloat()..range.second.toFloat(),
                        modifier = Modifier.weight(1f).semantics {
                            contentDescription = "${formatHz(centers.getOrElse(index) { 0 })} band"
                            stateDescription = formatDb(gain)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        )
                    )
                    Text(formatDb(gain),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(56.dp))
                }
            }

            Text(
                if (previewing) "Changes play now. Keep them below to save, or Revert."
                else "Drag the curve or use the sliders. Changes play right away.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { PhoneEqualizer.reset() }, enabled = hasBands, modifier = Modifier.weight(1f)) {
                    Text("Flat")
                }
                if (tonePlaying) {
                    OutlinedButton(onClick = { TestTone.stop() }, modifier = Modifier.weight(1f)) { Text("Stop tone") }
                } else {
                    OutlinedButton(onClick = { TestTone.start() }, enabled = hasBands, modifier = Modifier.weight(1f)) {
                        Text("Test tone")
                    }
                }
            }
            OutlinedButton(onClick = { showSave = true }, enabled = hasBands, modifier = Modifier.fillMaxWidth()) {
                Text("Save as profile")
            }
        }
    }

    if (showSave) {
        SaveProfileDialog(
            onDismiss = { showSave = false },
            onSave = { name ->
                repo.save(Profile(name = name, phoneGainsDb = PhoneEqualizer.gainsDb.value))
                showSave = false
            }
        )
    }
}

/** Small status label: "Saved" in the accent color, or "Preview" in amber while not saved. */
@Composable
private fun StatusPill(previewing: Boolean) {
    Pill(
        text = if (previewing) "Preview" else "Saved",
        container = if (previewing) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
        content = if (previewing) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
    )
}

@Composable
private fun Pill(text: String, container: Color, content: Color) {
    Surface(shape = RoundedCornerShape(50), color = container) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = content,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

// ---- Profiles tab ----------------------------------------------------------

@Composable
private fun ProfilesTab(
    repo: ProfileRepository,
    ensurePermissions: (() -> Unit) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    val context = LocalContext.current
    val profiles by repo.profiles.collectAsState()
    val confirmed by PhoneEqualizer.confirmed.collectAsState()
    val range by PhoneEqualizer.range.collectAsState()
    var audio by remember { mutableStateOf<BluetoothDevice?>(null) }
    var assignTick by remember { mutableStateOf(0) }
    var pendingDelete by remember { mutableStateOf<Profile?>(null) }
    var pendingApply by remember { mutableStateOf<Profile?>(null) }
    val gainsNow by PhoneEqualizer.gainsDb.collectAsState()
    val confirmedNow by PhoneEqualizer.confirmed.collectAsState()
    val previewPending = gainsNow.isNotEmpty() && gainsNow != confirmedNow
    // Reading assignTick in composition makes the rows recompose when an assignment changes.
    val assignVersion = assignTick
    LaunchedEffect(Unit) { ensurePermissions { A2dpDevices.list(context) { audio = it.firstOrNull() } } }

    val device = audio
    val assignedId = if (assignVersion >= 0 && device != null) HeadsetController.assignedProfileId(device.address) else null

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onImport) { Text("Import") }
            OutlinedButton(onClick = onExport, enabled = profiles.isNotEmpty()) { Text("Export") }
        }
        if (profiles.isEmpty()) {
            Card(Modifier.fillMaxWidth(), colors = surfaceCardColors()) {
                Text("No profiles yet. On the Equalizer tab, set a curve and tap “Save as profile”.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp))
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(profiles, key = { it.id }) { profile ->
                val active = profile.phoneGainsDb.isNotEmpty() && profile.phoneGainsDb == confirmed
                Card(Modifier.fillMaxWidth(), colors = surfaceCardColors()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(profile.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            if (active) Pill("Active",
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.onPrimaryContainer)
                            IconButton(onClick = { pendingDelete = profile }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete ${profile.name}")
                            }
                        }
                        EqCurve(
                            gains = profile.phoneGainsDb,
                            range = range,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )
                        if (profile.phoneGainsDb.isEmpty()) {
                            Text("Empty profile, no EQ bands", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(enabled = profile.phoneGainsDb.isNotEmpty(),
                            onClick = {
                                if (previewPending) pendingApply = profile
                                else applyProfile(context, profile)
                            }) { Text("Apply now") }

                        if (device != null) {
                            val assigned = assignedId == profile.id
                            val replaces = if (!assigned && assignedId != null)
                                profiles.firstOrNull { it.id == assignedId }?.name else null
                            Row(verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.semantics(mergeDescendants = true) {}) {
                                Column(Modifier.weight(1f)) {
                                    Text("Apply when ${deviceName(device)} connects",
                                        style = MaterialTheme.typography.bodyMedium)
                                    if (replaces != null) {
                                        Text("Replaces: $replaces",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                                Switch(checked = assigned, onCheckedChange = { on ->
                                    HeadsetController.assign(device.address, if (on) profile.id else null)
                                    assignTick++
                                })
                            }
                        }
                    }
                }
            }
        }
        if (audio == null) {
            Text("Connect your earphones to set a profile to apply automatically.",
                style = MaterialTheme.typography.bodySmall)
        }
    }

    pendingApply?.let { profile ->
        AlertDialog(
            onDismissRequest = { pendingApply = null },
            title = { Text("Discard the unsaved preview?") },
            text = { Text("The equalizer has changes that are not saved. Applying “${profile.name}” replaces them.") },
            confirmButton = {
                TextButton(onClick = {
                    applyProfile(context, profile)
                    pendingApply = null
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { pendingApply = null }) { Text("Cancel") } }
        )
    }

    pendingDelete?.let { profile ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete “${profile.name}”?") },
            text = { Text("This cannot be undone. Export your profiles first if you want a copy.") },
            confirmButton = {
                TextButton(
                    onClick = { repo.delete(profile.id); pendingDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
}

// ---- Shared pieces --------------------------------------------------------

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
                supportingText = { Text("Give the curve a name you will recognize.") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onSave(name.trim()) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun surfaceCardColors() = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)

/** Applies the profile's EQ to the phone output as the confirmed state. */
private fun applyProfile(context: Context, profile: Profile) {
    PhoneEqualizer.start()
    PhoneEqualizer.applyGains(profile.phoneGainsDb)
    PhoneEqualizer.keep()
    EqService.start(context)
}

/** 1000 Hz -> "1 kHz", 1500 Hz -> "1.5 kHz", 250 Hz -> "250 Hz". */
private fun formatHz(hz: Int): String = when {
    hz < 1000 -> "$hz Hz"
    hz % 1000 == 0 -> "${hz / 1000} kHz"
    else -> "${hz / 1000}.${(hz % 1000) / 100} kHz"
}

private fun formatDb(db: Int): String = if (db > 0) "+$db dB" else "$db dB"

@SuppressLint("MissingPermission")
private fun deviceName(device: BluetoothDevice): String =
    try {
        device.name ?: device.address
    } catch (e: SecurityException) {
        device.address
    }

/** Shrinks a bar down to [keep] pixels and fades it as [fraction] goes 0 -> 1 (video expanded). */
private fun Modifier.collapse(keep: Int, fraction: () -> Float): Modifier = this
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val height = placeable.height - ((placeable.height - keep).coerceAtLeast(0) * fraction()).roundToInt()
        // Fully hidden: also leave the touch area, or its buttons keep catching taps meant for the video.
        layout(placeable.width, height) { if (fraction() >= .99f) placeable.place(0, -placeable.height) else placeable.place(0, 0) }
    }
    .clipToBounds()
    .graphicsLayer { alpha = 1f - fraction() }
