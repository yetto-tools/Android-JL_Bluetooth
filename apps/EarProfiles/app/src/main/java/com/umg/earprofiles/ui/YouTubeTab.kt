package com.umg.earprofiles.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.ui.graphics.Color
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import kotlinx.coroutines.Job
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import android.content.Intent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Offset as ScrollOffset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import android.widget.Toast
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class FeedState(val key: String, val kind: Int, val videos: List<Video>, val error: String?)

private data class Video(val id: String, val title: String, val channel: String, val thumbnail: String)

enum class Feed(val label: String) {
    Home("Inicio"), Music("Música"), Saved("Favoritos"), History("Historial")
}

private val categories = listOf("Principal", "Música", "Conciertos", "Rock", "Pop", "Salsa", "Jazz", "Electrónica")

private class Library(context: Context) {
    private val prefs = context.getSharedPreferences("videos", Context.MODE_PRIVATE)
    private fun read(name: String): List<Video> {
        val entries = JSONArray(prefs.getString(name, "[]") ?: "[]")
        return List(entries.length()) {
            val v = entries.getJSONArray(it)
            Video(v.getString(0), v.getString(1), v.getString(2), v.getString(3))
        }
    }
    private fun write(name: String, videos: List<Video>) {
        val entries = JSONArray()
        videos.forEach { entries.put(JSONArray(listOf(it.id, it.title, it.channel, it.thumbnail))) }
        prefs.edit().putString(name, entries.toString()).apply()
    }
    var saved by mutableStateOf(read("saved"))
        private set
    var history by mutableStateOf(read("history"))
        private set
    fun toggle(video: Video) {
        saved = if (saved.any { it.id == video.id }) saved.filterNot { it.id == video.id } else listOf(video) + saved
        write("saved", saved)
    }
    fun forget(video: Video) {
        history = history.filterNot { it.id == video.id }
        write("history", history)
    }
    fun open(video: Video) {
        history = (listOf(video) + history.filterNot { it.id == video.id }).take(50)
        write("history", history)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeTab(query: String, section: Feed, editing: Boolean, audioOnly: Boolean, fullscreen: Boolean,
    setFullscreen: (Boolean) -> Unit, isHome: Boolean, setAudioOnly: (Boolean) -> Unit = {}, onWatch: (Float) -> Unit = {}, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val library = remember { Library(context) }
    var category by remember(section, query) { mutableStateOf(if (section == Feed.Music) "Música" else "Principal") }
    val local = query.isEmpty() && (section == Feed.Saved || section == Feed.History)
    var results by remember { mutableStateOf<List<Video>>(emptyList()) }
    var retry by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<Video?>(null) }
    var orientationMode by remember(selected?.id) { mutableIntStateOf(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) }
    val progress = remember(selected?.id) { longArrayOf(0L) }
    var minimized by remember { mutableStateOf(false) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val dragging by remember { derivedStateOf { dragY > 0f } }
    var openId by remember { mutableStateOf<String?>(null) }
    val appPrefs = remember { context.getSharedPreferences("videos", Context.MODE_PRIVATE) }
    // Subtitles stay off until the user turns them on; the choice is remembered.
    var captions by remember { mutableStateOf(appPrefs.getBoolean("captions", false)) }
    var speed by remember { mutableFloatStateOf(appPrefs.getFloat("speed", 1f)) }
    val setSpeed = { value: Float -> speed = value; appPrefs.edit().putFloat("speed", value).apply() }
    val setCaptions = { on: Boolean -> captions = on; appPrefs.edit().putBoolean("captions", on).apply() }
    // Leaving the YouTube tab shrinks the video to the bar so the other screens stay usable.
    LaunchedEffect(isHome) { if (!isHome) minimized = true }
    BackHandler(enabled = isHome && !editing && selected != null) { if (minimized) selected = null else minimized = true }
    BackHandler(enabled = fullscreen) { setFullscreen(false) }
    if (fullscreen) DisposableEffect(context) {
        val activity = context as Activity
        val orientation = activity.requestedOrientation
        val bars = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        val behavior = bars.systemBarsBehavior
        activity.requestedOrientation = orientationMode
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        bars.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            bars.show(WindowInsetsCompat.Type.systemBars())
            bars.systemBarsBehavior = behavior
            // Back to portrait first (the page shape is gone), then hand rotation back to the sensor.
            activity.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            activity.window.decorView.postDelayed({ activity.requestedOrientation = orientation }, 700)
        }
    }
    // A new video while maximized (autoplay) can have another shape: follow it.
    LaunchedEffect(fullscreen, orientationMode) {
        if (fullscreen) (context as Activity).requestedOrientation = orientationMode
    }
    LaunchedEffect(query, category, local, retry) {
        if (local) return@LaunchedEffect
        loading = true
        error = null
        try {
            results = searchVideos(query.ifBlank {
                if (category == "Principal") "música popular Guatemala videos oficiales" else "$category videos musicales"
            })
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error = "No se pudieron cargar los videos."
        }
        loading = false
    }
    // Up-next: what the user queued, then what YouTube suggests for the open video.
    var queue by remember { mutableStateOf<List<Video>>(emptyList()) }
    var related by remember { mutableStateOf<List<Video>>(emptyList()) }
    var relatedLoading by remember { mutableStateOf(false) }
    var autoplay by remember { mutableStateOf(appPrefs.getBoolean("autoplay", true)) }
    // Keep yt-dlp current in the background, once the app has settled, so the alternative player is ready when needed.
    val engineContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    LaunchedEffect(Unit) { delay(20_000); warmUpEngine(engineContext) }
    // The chosen video comes first: suggestions wait until it is playing (or a few seconds pass).
    var videoUp by remember(selected?.id) { mutableStateOf(false) }
    LaunchedEffect(selected?.id) {
        related = emptyList()
        val id = selected?.id ?: return@LaunchedEffect
        relatedLoading = true
        withTimeoutOrNull(8000) { snapshotFlow { videoUp }.first { it } }
        try {
            related = fetchRelated(id)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {}
        relatedLoading = false
    }
    val play = { video: Video ->
        queue = queue.filterNot { it.id == video.id }
        selected = video
        minimized = false
        library.open(video)
    }
    // Next: the queue first, then a suggestion that hasn't been watched yet. Keeps the bar/expanded state.
    val playNext = {
        val next = queue.firstOrNull()
            ?: related.firstOrNull { r -> r.id != selected?.id && library.history.none { it.id == r.id } }
            ?: related.firstOrNull { it.id != selected?.id }
        if (next != null) {
            queue = queue.filterNot { it.id == next.id }
            selected = next
            library.open(next)
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val player = remember { arrayOfNulls<WebView>(1) }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> player[0]?.apply {
                    evaluateJavascript("document.querySelector('video')?.pause()", null)
                    onPause()
                }
                Lifecycle.Event.ON_RESUME -> player[0]?.onResume()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            player[0]?.loadUrl("about:blank")
            player[0] = null
        }
    }

    val density = LocalDensity.current
    var headerPx by remember { mutableIntStateOf(0) }
    var topPx by remember { mutableIntStateOf(0) }
    // Scrolling the suggestions pushes the title and controls away, leaving only the video (0 = shown).
    var collapse by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(selected?.id, minimized) { collapse = 0f }
    val collapsible by rememberUpdatedState((headerPx - topPx).coerceAtLeast(0).toFloat())
    val watchingNow by rememberUpdatedState(selected != null && !minimized && !fullscreen)
    val collapser = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: ScrollOffset, source: NestedScrollSource): ScrollOffset {
                if (!watchingNow || available.y >= 0f) return ScrollOffset.Zero
                val next = (collapse + available.y).coerceAtLeast(-collapsible)
                return ScrollOffset(0f, next - collapse).also { collapse = next }
            }
            override fun onPostScroll(consumed: ScrollOffset, available: ScrollOffset, source: NestedScrollSource): ScrollOffset {
                if (!watchingNow || available.y <= 0f) return ScrollOffset.Zero
                val next = (collapse + available.y).coerceAtMost(0f)
                return ScrollOffset(0f, next - collapse).also { collapse = next }
            }
        }
    }
    // The app bars give way to an expanded video and come back as it is dragged down.
    val expandedAnim by animateFloatAsState(
        if (selected != null && !minimized && isHome && !editing) 1f else 0f, tween(220), label = "watch")
    val reportWatch by rememberUpdatedState(onWatch)
    LaunchedEffect(Unit) {
        val travel = with(density) { 240.dp.toPx() }
        snapshotFlow { expandedAnim * (1f - (dragY / travel).coerceIn(0f, 1f)) }.collect { reportWatch(it) }
    }
    // Where this area starts while the bars are hidden; the player cancels the shift the bars cause when they return.
    var boxTop by remember { mutableIntStateOf(0) }
    var restTop by remember { mutableIntStateOf(-1) }
    // While dragging, the list moves up behind the player so no empty strip shows above it.
    val watching = selected != null && !minimized
    val feedTopPx = {
        if (selected != null && !minimized && !fullscreen) {
            if (dragging) 0 else (headerPx + collapse).coerceAtLeast(topPx.toFloat()).roundToInt()
        } else 0
    }

    Box(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).onGloballyPositioned {
        boxTop = it.positionInWindow().y.roundToInt()
        if (selected == null) restTop = -1 else if (expandedAnim >= 0.999f && dragY == 0f) restTop = boxTop
    }) {

        if (isHome && !fullscreen) Column(
            Modifier.fillMaxSize().nestedScroll(collapser)
                .layout { measurable, constraints ->
                    val top = feedTopPx()
                    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = (constraints.maxHeight - top).coerceAtLeast(0)))
                    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, top) }
                }
                .padding(bottom = if (selected != null && minimized) 64.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val videos = when {
                watching -> queue + related.filterNot { r -> queue.any { it.id == r.id } }
                !local -> results
                section == Feed.Saved -> library.saved
                else -> library.history
            }
            if (watching) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("A continuación", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text("Reproducción automática", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(8.dp))
                    Switch(autoplay, { autoplay = it; appPrefs.edit().putBoolean("autoplay", it).apply() })
                }
            } else if (query.isEmpty() && !local && selected == null) {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(if (section == Feed.Music) categories.drop(1) else categories) { name ->
                        Surface(onClick = { category = name }, shape = RoundedCornerShape(24.dp),
                            color = if (category == name) Color(0xFF38272D) else Color.Transparent) {
                            Text(name, Modifier.padding(horizontal = 12.dp, vertical = 9.dp), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                Text(query.ifBlank { if (local) section.label else "Más videos" }, Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val kind = when {
                watching -> if (videos.isNotEmpty()) 3 else if (relatedLoading) 0 else 2
                !local && loading -> 0
                !local && error != null -> 1
                videos.isEmpty() -> 2
                else -> 3
            }
            // Sections fade into each other; list updates inside one section (delete, favorite) don't re-trigger it.
            AnimatedContent(
                targetState = FeedState("$section|$query|$category|$watching", kind, videos, error),
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                contentKey = { "${it.key}|${it.kind}" },
                label = "feed"
            ) { state ->
                when (state.kind) {
                    0 -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    1 -> Column(Modifier.padding(16.dp)) {
                        Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { retry++ }) { Text("Reintentar") }
                    }
                    2 -> Text(when {
                        watching -> "No hay videos relacionados."
                        !local -> "No encontramos videos. Prueba otra búsqueda."
                        section == Feed.Saved -> "Toca el corazón de un video para guardarlo aquí."
                        else -> "Aquí verás los últimos videos que abras."
                    }, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else -> LazyColumn {
                        items(state.videos.filterNot { it.id == selected?.id }, key = { it.id }) { video ->
                            val row = @Composable {
                                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).clickable {
                                    if (openId == video.id) openId = null
                                    else play(video)
                                }) {
                                    AsyncImage(model = ImageRequest.Builder(context).data(video.thumbnail).crossfade(200).build(), contentDescription = null,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color(0xFF222222)),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                    Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 18.dp)) {
                                        Column(Modifier.weight(1f)) {
                                            val queued = queue.any { it.id == video.id }
                                            if (queued) Text("En cola", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                            Text(video.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Text(video.channel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                        }
                                        SaveButton(video, library)
                                        VideoMenu(queue.any { it.id == video.id },
                                            onNext = {
                                                queue = listOf(video) + queue.filterNot { it.id == video.id }
                                                Toast.makeText(context, "Se reproducirá a continuación", Toast.LENGTH_SHORT).show()
                                            },
                                            onQueue = {
                                                val queued = queue.any { it.id == video.id }
                                                queue = if (queued) queue.filterNot { it.id == video.id } else queue + video
                                                Toast.makeText(context, if (queued) "Quitado de la cola" else "Añadido a la cola", Toast.LENGTH_SHORT).show()
                                            })
                                    }
                                }
                            }
                            Box(Modifier.animateItem()) { if (local && section == Feed.History) SwipeActions(
                                open = openId == video.id,
                                onOpenChange = { opened -> openId = if (opened) video.id else if (openId == video.id) null else openId },
                                onShare = {
                                    openId = null
                                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                                        .putExtra(Intent.EXTRA_TEXT, "${video.title}\nhttps://youtu.be/${video.id}"), null))
                                },
                                onDelete = { openId = null; library.forget(video) },
                                content = row
                            ) else row() }
                        }
                    }
                }
            }
        }

        selected?.let { video -> key(video.id, audioOnly) {
            var fallback by remember { mutableStateOf(false) }
            var started by remember { mutableStateOf(false) }
            // Every playback surface can report the end; only the first one moves on.
            val advanced = remember { booleanArrayOf(false) }
            val onEnded = { if (autoplay && !advanced[0]) { advanced[0] = true; playNext() } }
            var paused by remember { mutableStateOf(true) }
            LaunchedEffect(started) {
                if (!audioOnly && !started) {
                    delay(12000)
                    fallback = true
                }
            }
            var visible by remember(video.id, fullscreen) { mutableStateOf(true) }
            // Double tap on the left/right half seeks 10 s, with a brief hint on that side.
            var flash by remember(video.id) { mutableIntStateOf(0) }
            var flashTick by remember(video.id) { mutableIntStateOf(0) }
            LaunchedEffect(flashTick) { if (flash != 0) { delay(600); flash = 0 } }
            val seekBy = { direction: Int ->
                player[0]?.evaluateJavascript("(()=>{const v=document.querySelector('video');if(v)v.currentTime=Math.max(0,v.currentTime+(${direction * 10}))})()", null)
                flash = direction
                flashTick++
            }
            val tapGestures = Modifier.pointerInput(Unit) {
                detectTapGestures(onTap = { visible = !visible }, onDoubleTap = { at -> seekBy(if (at.x < size.width / 2) -1 else 1) })
            }
            LaunchedEffect(fullscreen, visible) {
                if (visible && (fullscreen || !paused)) {
                    delay(4500)
                    visible = false
                }
            }
            val mini = minimized && !fullscreen
            val threshold = with(density) { 90.dp.toPx() }
            val travel = with(density) { 240.dp.toPx() }
            val scope = rememberCoroutineScope()
            var settle by remember { mutableStateOf<Job?>(null) }
            // Mode changes (expanded <-> bar) ease in instead of cutting.
            val enter = remember { Animatable(1f) }
            LaunchedEffect(mini) {
                enter.snapTo(0f)
                enter.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
            }
            // Release phase: a spring seeded with the finger's velocity finishes the motion.
            fun settleTo(target: Float, velocity: Float, done: () -> Unit) {
                settle?.cancel()
                settle = scope.launch {
                    animate(dragY, target, velocity, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)) { value, _ -> dragY = value }
                    done()
                }
            }
            // Track phase: the player is the finger (no easing). Catching it mid-settle cancels the spring.
            val dragState = remember(mini) {
                DraggableState { delta -> dragY = if (mini) dragY + delta else (dragY + delta).coerceAtLeast(0f) }
            }
            val dragGesture = Modifier.draggable(
                orientation = Orientation.Vertical,
                state = dragState,
                onDragStarted = { settle?.cancel() },
                onDragStopped = { velocity ->
                    // Distance OR velocity decides, so a quick flick is enough.
                    if (!mini) {
                        if (dragY > threshold || (velocity > 900f && dragY > 24f)) settleTo(travel, velocity) { minimized = true; dragY = 0f }
                        else settleTo(0f, velocity) {}
                    } else if (dragY < -threshold / 2 || velocity < -900f) { minimized = false; dragY = 0f }
                    else if (dragY > threshold || velocity > 1200f) settleTo(travel, velocity) { selected = null; minimized = false; dragY = 0f }
                    else settleTo(0f, velocity) {}
                }
            )
            Box(
                Modifier.align(if (mini) Alignment.BottomCenter else Alignment.TopCenter).zIndex(1f)
                    // Translate first so the background moves with the content instead of staying behind.
                    .graphicsLayer {
                        // Linked values: fade follows drag progress; upward pull on the bar is rubber-banded.
                        val progress = (dragY / travel).coerceIn(0f, 1f)
                        val shift = (1f - enter.value) * (if (mini) 28.dp else 20.dp).toPx()
                        val barShift = if (!mini && restTop >= 0) boxTop - restTop else 0
                        translationY = (if (dragY < 0f) dragY * 0.4f else dragY) + shift - barShift
                        alpha = enter.value * (1f - progress)
                    }
                    .then(when {
                        fullscreen -> Modifier.fillMaxSize().background(Color.Black)
                        mini -> Modifier.fillMaxWidth().height(64.dp).background(MaterialTheme.colorScheme.surface)
                        else -> Modifier.fillMaxWidth()
                    })
                    .onSizeChanged { if (!mini && !fullscreen) headerPx = it.height }
            ) {
                if (audioOnly || fallback) {
                    // Audio keeps playing while minimized; its controls come back when expanded.
                    Box(if (mini) Modifier.size(0.dp) else Modifier.fillMaxWidth().onSizeChanged { topPx = it.height }) {
                        NativeStream(video.id, progress, audioOnly, fullscreen, onEnded, video.title, video.channel, video.thumbnail, speed, setSpeed) { setFullscreen(!fullscreen) }
                    }
                } else Box(when {
                    fullscreen -> Modifier.fillMaxSize().background(Color.Black)
                    mini -> Modifier.size(114.dp, 64.dp).align(Alignment.CenterStart)
                    else -> Modifier.fillMaxWidth().onSizeChanged { topPx = it.height }
                }) {
                    AndroidView(
                        factory = { context -> WebView(context).apply {
                            // Keep Chromium's initial draw inside the video, even during a resize.
                            setBackgroundColor(android.graphics.Color.BLACK)
                            outlineProvider = android.view.ViewOutlineProvider.BOUNDS
                            clipToOutline = true
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            // Selecting a result is the playback gesture, outside the WebView.
                            settings.mediaPlaybackRequiresUserGesture = false
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            player[0] = this
                        } },
                        update = { view ->
                            if (view.tag != video.id) {
                                view.tag = video.id
                                view.loadUrl(
                                    "https://www.youtube.com/embed/${video.id}?autoplay=1&playsinline=1&controls=0&start=${progress[0] / 1000}",
                                    mapOf("Referer" to "https://${view.context.packageName}/")
                                )
                            }
                        },
                        onRelease = { view ->
                            if (player[0] === view) player[0] = null
                            view.stopLoading()
                            view.loadUrl("about:blank")
                            view.destroy()
                        },
                        modifier = (if (fullscreen || mini) Modifier.fillMaxSize() else Modifier.fillMaxWidth().heightIn(min = 200.dp).aspectRatio(16f / 9f))
                            .clipToBounds().background(Color.Black)
                    )
                    if (!started) CircularProgressIndicator(Modifier.align(Alignment.Center).size(if (mini) 20.dp else 40.dp))
                    if (flash != 0 && !mini) Box(
                        Modifier.align(if (flash < 0) Alignment.CenterStart else Alignment.CenterEnd).padding(horizontal = 32.dp)
                            .background(Color.Black.copy(alpha = .55f), CircleShape).padding(horizontal = 16.dp, vertical = 12.dp)
                    ) { Text(if (flash < 0) "−10 s" else "+10 s", color = Color.White, fontWeight = FontWeight.Bold) }
                    if (fullscreen) {
                        Box(Modifier.matchParentSize().then(tapGestures))
                        Column(Modifier.align(Alignment.BottomCenter).background(Color.Black.copy(alpha = .75f))) {
                            AnimatedVisibility(visible, enter = fadeIn(tween(150)), exit = fadeOut(tween(120))) {
                                PlaybackControls(video.id, true, true, { setFullscreen(false) }, progress, { orientationMode = it }, { started = true; videoUp = true },
                                    onError = { fallback = true }, onEnded = onEnded,
                                    captions = captions, onCaptions = setCaptions, speed = speed, onSpeed = setSpeed,
                                    onAudioOnly = { setFullscreen(false); setAudioOnly(true) }) { player[0] }
                            }
                        }
                    } else {
                        // The WebView swallows touches, so the gestures live on a transparent layer above it.
                        Box(Modifier.matchParentSize().then(dragGesture).then(
                            if (mini) Modifier.clickable { minimized = false }
                            else tapGestures))
                        if (!mini && !audioOnly && !fallback) {
                            // Tapping the video toggles its controls, like the YouTube app.
                            if (visible) IconButton(onClick = { minimized = true }, Modifier.align(Alignment.TopStart)) {
                                Icon(Icons.Default.KeyboardArrowDown, "Minimizar video", tint = Color.White)
                            }
                            Column(Modifier.align(Alignment.BottomCenter).background(Color.Black.copy(alpha = .6f))) {
                                PlaybackControls(video.id, false, visible, { setFullscreen(true) }, progress, { orientationMode = it }, { started = true; videoUp = true },
                                    captions = captions, onCaptions = setCaptions, speed = speed, onSpeed = setSpeed, onAudioOnly = { setAudioOnly(true) },
                                    onPaused = { paused = it }, onError = { fallback = true }, onEnded = onEnded) { player[0] }
                            }
                        }
                    }
                }
                if (mini) Row(
                    Modifier.fillMaxSize().padding(start = 122.dp).then(dragGesture).clickable { minimized = false },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(video.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(video.channel, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    if (!audioOnly && !fallback) {
                        IconButton(onClick = {
                            player[0]?.evaluateJavascript("(()=>{const v=document.querySelector('video');if(v){v.paused?v.play():v.pause()}})()", null)
                        }) {
                            if (paused) Icon(Icons.Default.PlayArrow, "Reproducir")
                            else {
                                val tint = LocalContentColor.current
                                Canvas(Modifier.size(20.dp).semantics { contentDescription = "Pausa" }) {
                                    for (x in listOf(size.width * .3f, size.width * .7f))
                                        drawLine(tint, Offset(x, size.height * .1f), Offset(x, size.height * .9f), size.width * .2f)
                                }
                            }
                        }
                        // Keeps position, pause state and the stall fallback up to date while the bar is small.
                        PlaybackControls(video.id, false, false, {}, progress, {}, { started = true; videoUp = true },
                            captions = captions, onPaused = { paused = it }, onError = { fallback = true }, onEnded = onEnded) { player[0] }
                    }
                    IconButton(onClick = { selected = null; minimized = false }) { Icon(Icons.Default.Close, "Cerrar video") }
                }
                if (!fullscreen && !mini) Column(Modifier.zIndex(-1f).graphicsLayer { translationY = collapse }
                    .padding(top = with(density) { topPx.toDp() }).background(MaterialTheme.colorScheme.background)) {
                    Row(Modifier.fillMaxWidth().then(dragGesture).padding(start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { minimized = true }) { Icon(Icons.Default.KeyboardArrowDown, "Minimizar video") }
                        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                            Text(video.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(video.channel, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        }
                        if (audioOnly) TextButton(onClick = { setAudioOnly(false) }) { Text("Ver video") }
                        SaveButton(video, library)
                        IconButton(onClick = { selected = null }) { Icon(Icons.Default.Close, "Cerrar video") }
                    }
                }
            }
        } }
    }
}

private data class Quad(val label: String, val color: Color, val icon: androidx.compose.ui.graphics.vector.ImageVector, val action: () -> Unit)

/** iOS-style row: drag right-to-left to reveal Share and Delete behind it. */
@Composable
private fun SwipeActions(open: Boolean, onOpenChange: (Boolean) -> Unit, onShare: () -> Unit, onDelete: () -> Unit,
    content: @Composable () -> Unit) {
    val widthPx = with(LocalDensity.current) { 172.dp.toPx() }
    var x by remember { mutableFloatStateOf(0f) }
    var target by remember { mutableFloatStateOf(0f) }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    fun settle(to: Float, velocity: Float) {
        target = to
        job?.cancel()
        job = scope.launch {
            animate(x, to, velocity, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) { value, _ -> x = value }
        }
    }
    // Closing from outside (another row opened, an action was used) settles without velocity.
    LaunchedEffect(open) {
        val to = if (open) -widthPx else 0f
        if (to != target) settle(to, 0f)
    }
    Box(Modifier.fillMaxWidth().clipToBounds()) {
        // Compact round actions, centered on the row. They scale and fade in with the reveal.
        Row(
            Modifier.matchParentSize().padding(end = 12.dp).graphicsLayer {
                val p = (-x / widthPx).coerceIn(0f, 1f)
                alpha = p
                scaleX = 0.7f + 0.3f * p
                scaleY = 0.7f + 0.3f * p
            },
            horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically
        ) {
            for ((label, color, icon, action) in listOf(
                Quad("Compartir", Color(0xFF0A84FF), Icons.Default.Share, onShare),
                Quad("Eliminar", Color(0xFFFF453A), Icons.Default.Delete, onDelete))) {
                val source = remember { MutableInteractionSource() }
                val pressed by source.collectIsPressedAsState()
                val press by animateFloatAsState(if (pressed) 0.9f else 1f, tween(100), label = "press")
                Column(Modifier.width(80.dp).graphicsLayer { scaleX = press; scaleY = press }
                    .clickable(interactionSource = source, indication = null, onClick = action),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(48.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = Color.White)
                    }
                    Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
        Box(Modifier.offset { IntOffset(x.roundToInt(), 0) }.draggable(
            orientation = Orientation.Horizontal,
            state = rememberDraggableState { delta ->
                val next = x + delta
                // Past either end the row resists instead of stopping dead.
                val outward = (next > 0f && delta > 0f) || (next < -widthPx && delta < 0f)
                x += if (outward) delta * 0.25f else delta
            },
            onDragStarted = { job?.cancel() },
            onDragStopped = { velocity ->
                val opened = if (velocity < -800f) true else if (velocity > 800f) false else x < -widthPx * 0.4f
                onOpenChange(opened)
                settle(if (opened) -widthPx else 0f, velocity)
            }
        )) { content() }
    }
}

@Composable
private fun SaveButton(video: Video, library: Library) {
    val saved = library.saved.any { it.id == video.id }
    IconButton(onClick = { library.toggle(video) }) {
        if (saved) Icon(Icons.Default.Favorite, "Quitar de favoritos", tint = MaterialTheme.colorScheme.primary)
        else Icon(Icons.Default.FavoriteBorder, "Guardar en favoritos")
    }
}

private val resolutions = mapOf("highres" to "8K", "hd2160" to "2160p", "hd1440" to "1440p",
    "hd1080" to "1080p", "hd720" to "720p", "large" to "480p", "medium" to "360p",
    "small" to "240p", "tiny" to "144p", "auto" to "Auto")

@Composable
private fun SkipTen(forward: Boolean, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        val tint = LocalContentColor.current
        Box(Modifier.size(30.dp).clearAndSetSemantics {
            contentDescription = if (forward) "Avanzar 10 segundos" else "Retroceder 10 segundos"
        }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(25.dp)) {
                val line = 2.dp.toPx()
                scale(if (forward) 1f else -1f, 1f) {
                    drawArc(tint, -45f, 315f, false, style = Stroke(line, cap = StrokeCap.Round))
                    val tip = Offset(center.x, 0f)
                    for (y in listOf(-1, 1)) {
                        drawLine(tint, tip, tip + Offset(-4.dp.toPx(), y * 3.dp.toPx()), line, StrokeCap.Round)
                    }
                }
            }
            Text("10", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaybackControls(id: String, fullscreen: Boolean, visible: Boolean, toggle: () -> Unit,
    progress: LongArray, onOrientation: (Int) -> Unit, onReady: () -> Unit,
    onPaused: (Boolean) -> Unit = {}, onError: () -> Unit = {}, onEnded: () -> Unit = {}, captions: Boolean = false, onCaptions: (Boolean) -> Unit = {}, onAudioOnly: () -> Unit = {},
    speed: Float = 1f, onSpeed: (Float) -> Unit = {},
    player: () -> WebView?) {
    val speedNow by rememberUpdatedState(speed)
    val captionsOn by rememberUpdatedState(captions)
    val errorNow by rememberUpdatedState(onError)
    val endedNow by rememberUpdatedState(onEnded)
    val stalled = remember(id) { intArrayOf(0) }
    var menu by remember(id) { mutableStateOf(false) }
    var speedPage by remember(id) { mutableStateOf(false) }
    var levels by remember(id) { mutableStateOf(emptyList<String>()) }
    var quality by remember(id) { mutableStateOf("Auto") }
    var paused by remember(id) { mutableStateOf(true) }
    var position by remember(id) { mutableIntStateOf(0) }
    var duration by remember(id) { mutableIntStateOf(0) }
    var dragging by remember(id) { mutableStateOf<Float?>(null) }
    var ready by remember(id) { mutableStateOf(false) }
    fun command(action: String) {
        player()?.evaluateJavascript("(()=>{const v=document.querySelector('video');if(v){$action}})()", null)
    }
    val shown by rememberUpdatedState(visible || menu)
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(id) {
        while (true) {
            // Nothing to poll while the screen is off or the app is in the background.
            if (!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) { delay(2000); continue }
            // The costly page scans only matter until the player is up (to catch embed errors).
            val full = !ready
            player()?.evaluateJavascript(
                """(() => {
                    const v = document.querySelector('video');
                    const t = $full ? ((document.body && document.body.innerText) || '') : '';
                    if (/Error\\s*1\\d\\d|configuraci[oó]n del reproductor|Video unavailable|Playback error/i.test(t)) return 'ERR';
                    if (!v) return null;
                    if (Math.abs(v.playbackRate - ${speedNow}) > 0.01) v.playbackRate = ${speedNow};
                    let cc = document.getElementById('appcc');
                    if (!cc) { cc = document.createElement('style'); cc.id = 'appcc'; document.head.appendChild(cc); }
                    cc.textContent = ${captionsOn} ? '' : '.ytp-caption-window-container,.caption-window{display:none!important}';
                    if (${captionsOn} && v.dataset.appCc !== '1') {
                        v.dataset.appCc = '1';
                        const q = document.querySelector('.html5-video-player');
                        q?.loadModule?.('captions');
                        const t = q?.getOption?.('captions', 'tracklist');
                        if (t && t.length) q.setOption('captions', 'track', t[0]);
                    }
                    const p = document.querySelector('.html5-video-player');
                    if ($full) document.querySelectorAll('.ytPlayerControlsContainerHost, .player-controls-content, .player-controls-background-container').forEach(el => {
                        if (!el.contains(v)) el.style.setProperty('display','none','important');
                    });
                    // Some mobile embeds decode normally but collapse the video and its parents.
                    if (innerHeight > 0 && (v.getBoundingClientRect().height === 0 || v.dataset.appHeight !== String(innerHeight))) {
                        v.dataset.appHeight = String(innerHeight);
                        for (let node = v; node; node = node.parentElement) {
                            node.style.setProperty('height', innerHeight + 'px', 'important');
                        }
                        v.style.setProperty('top', '0px', 'important');
                        v.style.setProperty('left', '0px', 'important');
                        v.style.setProperty('width', '100%', 'important');
                        v.style.objectFit = 'contain';
                    }
                    return v.readyState >= 2 ? [v.paused, Math.floor(v.currentTime),
                        Number.isFinite(v.duration) ? Math.floor(v.duration) : 0,
                        p?.getAvailableQualityLevels?.() || [], p?.getPlaybackQuality?.() || '',v.videoHeight,v.videoWidth,v.ended] : (!v.currentSrc && p && p.getPlayerState && p.getPlayerState() === -1 ? 'NOSRC' : null);
                })()"""
            ) { state ->
                // Embed refused (e.g. Error 153): hand over to the fallback at once instead of waiting out the timer.
                if (state.contains("ERR")) errorNow()
                else if (state.contains("NOSRC")) { if (++stalled[0] >= 12) errorNow() }
                else stalled[0] = 0
                if (state.startsWith("[")) {
                    val data = JSONArray(state)
                    paused = data.optBoolean(0)
                    onPaused(paused)
                    if (data.optBoolean(7)) endedNow()
                    position = data.optInt(1)
                    progress[0] = position * 1000L
                    val width = data.optInt(6)
                    val height = data.optInt(5)
                    if (width > 0 && height > 0) onOrientation(when {
                        width > height * 1.05 -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        height > width * 1.05 -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                        else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    })
                    duration = data.optInt(2)
                    val choices = data.optJSONArray(3) ?: JSONArray()
                    levels = List(choices.length()) { choices.optString(it) }.filter { it in resolutions && it != "auto" }
                    quality = resolutions[data.optString(4)] ?: "${data.optInt(5)}p"
                    ready = true
                    onReady()
                }
            }
            // Smooth slider while the controls are on screen; a slower beat otherwise (still catches the end of the video).
            delay(if (shown || !ready) 500 else 1500)
        }
    }
    if (!visible && !menu) return
    val elapsed = dragging ?: position.toFloat()
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("%d:%02d".format(elapsed.toInt() / 60, elapsed.toInt() % 60), style = MaterialTheme.typography.labelMedium)
        Slider(
            value = elapsed,
            enabled = duration > 0,
            valueRange = 0f..duration.coerceAtLeast(1).toFloat(),
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                dragging?.let { position = it.toInt(); command("v.currentTime=$it") }
                dragging = null
            },
            thumb = { Box(Modifier.size(if (dragging == null) 12.dp else 16.dp).background(accent, CircleShape)) },
            track = {
                Box(Modifier.fillMaxWidth().height(4.dp).background(Color.White.copy(alpha = .24f), CircleShape)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth((elapsed / duration.coerceAtLeast(1)).coerceIn(0f, 1f))
                        .background(accent, CircleShape))
                }
            },
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp).semantics { contentDescription = "Posición del video" }
        )
        Text("%d:%02d".format(duration / 60, duration % 60), style = MaterialTheme.typography.labelMedium)
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(.8f), contentAlignment = Alignment.Center) {
            TextButton(onClick = {
                    val on = !captionsOn
                    onCaptions(on)
                    if (!on) command("const p=document.querySelector('.html5-video-player');p?.unloadModule?.('captions');v.dataset.appCc='0'")
                },
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 48.dp).semantics {
                    contentDescription = if (captionsOn) "Desactivar subtítulos" else "Activar subtítulos"
                }) {
                val ccColor by animateColorAsState(if (captionsOn) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = .6f), tween(150), label = "cc")
                Text("CC", color = ccColor,
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1,
                    modifier = Modifier.background(Color.White.copy(alpha = .13f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp))
            }
        }
        Box(Modifier.weight(.9f), contentAlignment = Alignment.Center) {
            TextButton(onClick = { menu = true }, contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 48.dp).semantics { contentDescription = "Calidad del video" }) {
                Text(if (speed == 1f) quality else "$quality · ${speed}x", color = Color.White, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false,
                    modifier = Modifier.background(Color.White.copy(alpha = .13f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false; speedPage = false }) {
                if (speedPage) {
                    listOf(.25f, .5f, .75f, 1f, 1.25f, 1.5f, 1.75f, 2f).forEach { value ->
                        DropdownMenuItem(
                            text = { Text(if (value == 1f) "Normal" else "${value}x", fontWeight = if (value == speed) FontWeight.Bold else null) },
                            modifier = Modifier.height(40.dp),
                            onClick = {
                                onSpeed(value)
                                command("v.playbackRate=$value")
                                menu = false
                                speedPage = false
                            })
                    }
                } else {
                    // First, so it stays reachable when the list is cut off (landscape).
                    DropdownMenuItem(text = { Text("Solo audio") }, modifier = Modifier.height(40.dp), onClick = {
                        menu = false
                        onAudioOnly()
                    })
                    DropdownMenuItem(text = { Text("Velocidad: " + if (speed == 1f) "Normal" else "${speed}x") }, modifier = Modifier.height(40.dp),
                        onClick = { speedPage = true })
                    HorizontalDivider()
                    (listOf("auto") + levels).forEach { level ->
                        DropdownMenuItem(text = { Text(resolutions.getValue(level)) }, modifier = Modifier.height(40.dp), onClick = {
                            command("const p=document.querySelector('.html5-video-player');p?.setPlaybackQualityRange?.('$level','$level');p?.setPlaybackQuality?.('$level')")
                            menu = false
                        })
                    }
                }
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SkipTen(false, ready) { command("v.currentTime=Math.max(0,v.currentTime-10)") }
        }
        FilledIconButton(modifier = Modifier.size(40.dp), enabled = ready, onClick = { command("v.paused?v.play():v.pause()") }) {
            // Play and pause swap with a short crossfade instead of a hard cut.
            Crossfade(paused, animationSpec = tween(120), label = "playPause") { isPaused ->
                if (isPaused) Icon(Icons.Default.PlayArrow, "Reproducir", Modifier.size(24.dp))
                else {
                    val tint = LocalContentColor.current
                    Canvas(Modifier.size(16.dp).semantics { contentDescription = "Pausa" }) {
                        for (x in listOf(size.width * .3f, size.width * .7f))
                            drawLine(tint, Offset(x, size.height * .1f), Offset(x, size.height * .9f), size.width * .2f)
                    }
                }
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SkipTen(true, ready) { command("v.currentTime+=10") }
        }
        IconButton(onClick = toggle, modifier = Modifier.weight(1.7f)) {
            val color = LocalContentColor.current
            Canvas(Modifier.size(24.dp).semantics { contentDescription = if (fullscreen) "Salir de pantalla completa" else "Pantalla completa" }) {
                for (x in listOf(-1, 1)) for (y in listOf(-1, 1)) {
                    val r = size.width * if (fullscreen) .16f else .4f
                    val corner = center + Offset(x * r, y * r)
                    val length = size.width * if (fullscreen) .24f else -.24f
                    drawLine(color, corner, corner + Offset(x * length, 0f), 2.dp.toPx())
                    drawLine(color, corner, corner + Offset(0f, y * length), 2.dp.toPx())
                }
            }
        }
    }
}

@Composable
private fun VideoMenu(inQueue: Boolean, onNext: () -> Unit, onQueue: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.Default.MoreVert, "Más opciones") }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem(text = { Text("Reproducir a continuación") }, onClick = { open = false; onNext() })
            DropdownMenuItem(text = { Text(if (inQueue) "Quitar de la cola" else "Añadir a la cola") }, onClick = { open = false; onQueue() })
        }
    }
}

private fun youtubei(endpoint: String, fields: JSONObject): JSONObject {
    val connection = URL("https://www.youtube.com/youtubei/v1/$endpoint?prettyPrint=false").openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        val client = JSONObject().put("clientName", "WEB").put("clientVersion", "2.20260114.08.00").put("hl", "es").put("gl", "GT")
        val body = fields.put("context", JSONObject().put("client", client))
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        check(connection.responseCode in 200..299)
        return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
    } finally { connection.disconnect() }
}

private suspend fun searchVideos(query: String): List<Video> = withContext(Dispatchers.IO) {
    val found = mutableListOf<Video>()
    collectVideos(youtubei("search", JSONObject().put("query", query).put("params", "EgIQAQ==")), found)
    found.distinctBy { it.id }.take(30)
}

private suspend fun fetchRelated(id: String): List<Video> = withContext(Dispatchers.IO) {
    val found = mutableListOf<Video>()
    collectLockups(youtubei("next", JSONObject().put("videoId", id)), found)
    found.filterNot { it.id == id }.distinctBy { it.id }.take(25)
}

private fun collectLockups(value: Any?, found: MutableList<Video>) {
    when (value) {
        is JSONObject -> {
            val lockup = value.optJSONObject("lockupViewModel")
            if (lockup != null && lockup.optString("contentType") == "LOCKUP_CONTENT_TYPE_VIDEO") {
                val id = lockup.optString("contentId")
                val meta = lockup.optJSONObject("metadata")?.optJSONObject("lockupMetadataViewModel")
                val title = meta?.optJSONObject("title")?.optString("content").orEmpty()
                val channel = meta?.optJSONObject("metadata")?.optJSONObject("contentMetadataViewModel")?.optJSONArray("metadataRows")
                    ?.optJSONObject(0)?.optJSONArray("metadataParts")?.optJSONObject(0)?.optJSONObject("text")?.optString("content").orEmpty()
                if (id.matches(Regex("[A-Za-z0-9_-]{11}")) && title.isNotBlank())
                    found.add(Video(id, title, channel, "https://i.ytimg.com/vi/$id/hqdefault.jpg"))
            }
            val keys = value.keys()
            while (keys.hasNext()) collectLockups(value.opt(keys.next()), found)
        }
        is JSONArray -> for (i in 0 until value.length()) collectLockups(value.opt(i), found)
    }
}

private fun collectVideos(value: Any?, found: MutableList<Video>) {
    when (value) {
        is JSONObject -> {
            val video = value.optJSONObject("videoRenderer")
            if (video != null) {
                val id = video.optString("videoId")
                val title = video.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text").orEmpty()
                val channel = video.optJSONObject("ownerText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text").orEmpty()
                if (id.matches(Regex("[A-Za-z0-9_-]{11}")) && title.isNotBlank())
                    found.add(Video(id, title, channel, "https://i.ytimg.com/vi/$id/hqdefault.jpg"))
            }
            val keys = value.keys()
            while (keys.hasNext()) collectVideos(value.opt(keys.next()), found)
        }
        is JSONArray -> for (i in 0 until value.length()) collectVideos(value.opt(i), found)
    }
}

