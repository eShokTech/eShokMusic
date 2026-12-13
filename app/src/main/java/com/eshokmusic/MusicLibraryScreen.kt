package com.eshokmusic

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.eshokmusic.library.AudioAlbum
import com.eshokmusic.library.AudioFolder
import com.eshokmusic.library.AudioLibraryRepository
import com.eshokmusic.library.AudioTrack
import com.eshokmusic.playback.MusicPlaybackService
import com.eshokmusic.ui.theme.EShokMusicTheme
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.sin
import com.eshokmusic.update.AppUpdater

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val controllerState = mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EShokMusicTheme {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF0B0A0F)) {
                    MusicLibraryScreen(controllerState.value)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, MusicPlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener(
            { runCatching { future.get() }.onSuccess { controllerState.value = it } },
            ContextCompat.getMainExecutor(this)
        )
    }

    override fun onStop() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controllerState.value = null
        super.onStop()
    }
}

private val Ink = Color(0xFF0B0A0F)
private val Panel = Color(0xFF17141F)
private val PanelRaised = Color(0xFF211B2B)
private val Violet = Color(0xFF8B65D8)
private val SoftViolet = Color(0xFFCBB9E8)
private val Muted = Color(0xFF918B9D)
private val White = Color(0xFFF7F4FB)

@Composable
private fun MusicLibraryScreen(controller: Player?) {
    val context = LocalContext.current
    val permission = remember {
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE
    }
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED)
    }
    var tracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var refreshToken by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var selectedAlbumId by remember { mutableStateOf<Long?>(null) }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember(controller) { mutableStateOf(controller?.isPlaying == true) }
    var hasMediaItem by remember(controller) { mutableStateOf((controller?.mediaItemCount ?: 0) > 0) }
    var currentTitle by remember(controller) { mutableStateOf(controller?.mediaMetadata?.title?.toString() ?: "Nada está sonando") }
    var currentArtist by remember(controller) { mutableStateOf(controller?.mediaMetadata?.artist?.toString() ?: "Selecciona una canción") }
    var currentArtworkUri by remember(controller) { mutableStateOf(controller?.mediaMetadata?.artworkUri?.toString()) }
    var duration by remember(controller) { mutableFloatStateOf(0f) }
    var position by remember(controller) { mutableFloatStateOf(0f) }
    var showUpdateSettings by remember { mutableStateOf(false) }
    var showFullPlayer by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf("Consulta las actualizaciones oficiales publicadas en GitHub.") }
    var updateBusy by remember { mutableStateOf(false) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    val updateScope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) refreshToken++
    }

    LaunchedEffect(hasPermission, refreshToken) {
        if (hasPermission) {
            isLoading = true
            tracks = withContext(Dispatchers.IO) {
                runCatching { AudioLibraryRepository.loadTracks(context) }.getOrDefault(emptyList())
            }
            isLoading = false
        }
    }

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing; hasMediaItem = (controller?.mediaItemCount ?: 0) > 0 }
            override fun onPlaybackStateChanged(playbackState: Int) { hasMediaItem = (controller?.mediaItemCount ?: 0) > 0 }
            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                currentTitle = mediaMetadata.title?.toString() ?: "Audio sin título"
                currentArtist = mediaMetadata.artist?.toString() ?: "Artista desconocido"
                currentArtworkUri = mediaMetadata.artworkUri?.toString()
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                hasMediaItem = mediaItem != null || (controller?.mediaItemCount ?: 0) > 0
                currentTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "Audio sin título"
                currentArtist = mediaItem?.mediaMetadata?.artist?.toString() ?: "Artista desconocido"
                currentArtworkUri = mediaItem?.mediaMetadata?.artworkUri?.toString()
            }
        }
        controller?.addListener(listener)
        onDispose { controller?.removeListener(listener) }
    }

    LaunchedEffect(controller) {
        while (true) {
            position = controller?.currentPosition?.coerceAtLeast(0L)?.toFloat() ?: 0f
            duration = controller?.duration?.takeIf { it > 0L }?.toFloat() ?: 0f
            delay(450)
        }
    }

    val albums = remember(tracks) { AudioLibraryRepository.albums(tracks) }
    val folders = remember(tracks) { AudioLibraryRepository.folders(tracks) }
    val filteredTracks = remember(tracks, query, selectedAlbumId, selectedFolder) {
        tracks.filter { track ->
            (selectedAlbumId == null || track.albumId == selectedAlbumId) &&
                (selectedFolder == null || track.folder == selectedFolder) &&
                (query.isBlank() || track.title.contains(query, true) ||
                    track.artist.contains(query, true) || track.album.contains(query, true))
        }
    }

    fun playTrack(track: AudioTrack) {
        val player = controller ?: return
        val queue = filteredTracks
        val startIndex = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val mediaItems = queue.map { song ->
            MediaItem.Builder()
                .setUri(song.contentUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .setArtworkUri(Uri.parse("content://media/external/audio/albumart/${song.albumId}"))
                        .build()
                )
                .build()
        }
        if (mediaItems.isNotEmpty()) {
            hasMediaItem = true
            currentTitle = track.title
            currentArtist = track.artist
            currentArtworkUri = "content://media/external/audio/albumart/${track.albumId}"
            player.setMediaItems(mediaItems, startIndex, 0L)
            player.prepare()
            player.play()
        }
    }

    Column(Modifier.fillMaxSize().background(Ink).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GeometricMark()
            Column(Modifier.padding(start = 12.dp)) {
                Text("eShokMusic", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("TU MÚSICA. TU ESPACIO.", color = Muted, fontSize = 8.sp, letterSpacing = 2.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("0.1.0.008", color = Muted, fontSize = 9.sp)
            Spacer(Modifier.size(12.dp))
            Box(Modifier.size(38.dp).clip(CircleShape).background(Panel).clickable { refreshToken++ }, contentAlignment = Alignment.Center) {
                Text("↻", color = SoftViolet, fontSize = 20.sp)
            }
            Spacer(Modifier.size(8.dp))
            Box(Modifier.size(38.dp).clip(CircleShape).background(Panel).clickable { showUpdateSettings = true }, contentAlignment = Alignment.Center) {
                Text("⚙", color = SoftViolet, fontSize = 19.sp)
            }
        }

        Spacer(Modifier.height(15.dp))
        AuroraHeader(tracks.size)
        Spacer(Modifier.height(15.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⌕", color = SoftViolet, fontSize = 22.sp)
            Spacer(Modifier.size(10.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = White, fontSize = 13.sp),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (query.isEmpty()) Text("Buscar en tu biblioteca", color = Muted, fontSize = 12.sp)
                    inner()
                }
            )
            if (query.isNotEmpty()) Text("×", color = Muted, modifier = Modifier.clickable { query = "" }, fontSize = 19.sp)
        }
        Spacer(Modifier.height(15.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("Canciones", "Álbumes", "Carpetas").forEachIndexed { index, label ->
                val selected = selectedTab == index
                Column(Modifier.clickable { selectedTab = index; selectedAlbumId = null; selectedFolder = null }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, color = if (selected) White else Muted, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    Spacer(Modifier.height(7.dp))
                    Box(Modifier.width(if (selected) 25.dp else 8.dp).height(3.dp).clip(CircleShape).background(if (selected) Violet else Color.Transparent))
                }
            }
            Spacer(Modifier.weight(1f))
            Text("${tracks.size} pistas", color = Muted, fontSize = 9.sp)
        }
        Spacer(Modifier.height(8.dp))

        if (selectedAlbumId != null || selectedFolder != null) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    selectedFolder ?: albums.firstOrNull { it.id == selectedAlbumId }?.title.orEmpty(),
                    color = SoftViolet, fontSize = 11.sp, modifier = Modifier.weight(1f),
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text("Ver todo  ×", color = Muted, fontSize = 10.sp, modifier = Modifier.clickable {
                    selectedAlbumId = null
                    selectedFolder = null
                })
            }
        }

        Spacer(Modifier.height(13.dp))
        when {
            !hasPermission -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                PermissionPrompt { permissionLauncher.launch(permission) }
            }
            isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SoftViolet)
            }
            tracks.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                EmptyLibrary { refreshToken++ }
            }
            selectedTab == 0 -> {
                if (filteredTracks.isEmpty()) Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptySearch()
                } else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(filteredTracks, key = { it.id }) { track -> TrackRow(track) { playTrack(track) } }
                }
            }
            selectedTab == 1 -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(albums, key = { it.id }) { album ->
                    AlbumRow(album) {
                        selectedAlbumId = album.id
                        selectedFolder = null
                        selectedTab = 0
                    }
                }
            }
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(folders, key = { it.path }) { folder ->
                    FolderRow(folder) {
                        selectedFolder = folder.path
                        selectedAlbumId = null
                        selectedTab = 0
                    }
                }
            }
        }

        if (controller != null && hasMediaItem) {
            PlayerDock(
                title = currentTitle, artist = currentArtist, artworkUri = currentArtworkUri, isPlaying = isPlaying,
                position = position, duration = duration,
                onToggle = { if (controller.isPlaying) controller.pause() else controller.play() },
                onSeek = { controller.seekTo(it.toLong()) },
                onPrevious = { controller.seekToPreviousMediaItem() },
                onNext = { controller.seekToNextMediaItem() },
                onExpand = { showFullPlayer = true }
            )
        } else Spacer(Modifier.height(12.dp))
        Spacer(Modifier.height(12.dp))
    }

    if (showFullPlayer && controller != null && hasMediaItem) {
        FullPlayerScreen(
            title = currentTitle,
            artist = currentArtist,
            artworkUri = currentArtworkUri,
            isPlaying = isPlaying,
            position = position,
            duration = duration,
            onClose = { showFullPlayer = false },
            onToggle = { if (controller.isPlaying) controller.pause() else controller.play() },
            onSeek = { controller.seekTo(it.toLong()) },
            onPrevious = { controller.seekToPreviousMediaItem() },
            onNext = { controller.seekToNextMediaItem() },
            onBackTen = { controller.seekTo((controller.currentPosition - 10_000L).coerceAtLeast(0L)) },
            onForwardTen = { controller.seekTo((controller.currentPosition + 10_000L).coerceAtMost(controller.duration.coerceAtLeast(0L))) }
        )
    }

    if (showUpdateSettings) {
        AlertDialog(
            onDismissRequest = { if (!updateBusy) showUpdateSettings = false },
            containerColor = PanelRaised,
            title = { Text("Configuración", color = White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Actualizaciones de eShokMusic", color = SoftViolet, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Versión instalada: 0.1.0.008", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(updateStatus, color = White, fontSize = 12.sp, lineHeight = 18.sp)
                    if (updateBusy) { Spacer(Modifier.height(12.dp)); CircularProgressIndicator(color = SoftViolet) }
                }
            },
            confirmButton = {
                TextButton(enabled = !updateBusy, onClick = {
                    val apk = downloadedApk
                    if (apk != null && apk.exists()) {
                        if (AppUpdater.canInstallPackages(context)) AppUpdater.install(context, apk)
                        else { AppUpdater.requestInstallPermission(context); updateStatus = "Activa Permitir desde esta fuente y vuelve a pulsar Instalar actualización." }
                    } else {
                        updateScope.launch {
                            updateBusy = true
                            updateStatus = "Buscando una versión nueva en GitHub..."
                            runCatching { AppUpdater.downloadLatest(context, "0.1.0.008") }
                                .onSuccess { result ->
                                    if (result.apkFile == null) updateStatus = "Ya tienes la versión más reciente: " + result.latestVersion + "."
                                    else { downloadedApk = result.apkFile; updateStatus = "Versión " + result.latestVersion + " disponible. APK descargado y listo para instalar." }
                                }
                                .onFailure { error -> updateStatus = error.message ?: "No se pudo consultar GitHub." }
                            updateBusy = false
                        }
                    }
                }) { Text(if (downloadedApk != null) "INSTALAR ACTUALIZACIÓN" else "BUSCAR ACTUALIZACIONES", color = SoftViolet) }
            },
            dismissButton = { TextButton(onClick = { showUpdateSettings = false }, enabled = !updateBusy) { Text("CERRAR", color = Muted) } }
        )
    }
}

@Composable
private fun TrackRow(track: AudioTrack, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel.copy(alpha = 0.72f))
            .clickable(onClick = onClick).padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF7654B6), Color(0xFF30233F)))),
            contentAlignment = Alignment.Center) {
            Text("♫", color = SoftViolet, fontSize = 25.sp)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(track.title, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(track.artist, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(formatTime(track.durationMs.toFloat()), color = Muted, fontSize = 9.sp)
            Spacer(Modifier.height(5.dp))
            Text("▶", color = SoftViolet, fontSize = 11.sp)
        }
    }
}
@Composable
private fun AlbumRow(album: AudioAlbum, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GeometricAlbumArt(album.id.toInt(), 52)
        Column(Modifier.weight(1f).padding(start = 13.dp)) {
            Text(album.title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(album.artist, color = Muted, fontSize = 10.sp)
        }
        Text("${album.trackCount} pistas  ›", color = SoftViolet, fontSize = 10.sp)
    }
}

@Composable
private fun FolderRow(folder: AudioFolder, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).clickable(onClick = onClick).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(PanelRaised), contentAlignment = Alignment.Center) {
            Text("▰", color = SoftViolet, fontSize = 20.sp)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(folder.path.substringAfterLast('/').ifBlank { folder.path }, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(folder.path, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("${folder.trackCount}  ›", color = SoftViolet, fontSize = 10.sp)
    }
}

@Composable
private fun PlayerDock(
    title: String, artist: String, artworkUri: String?, isPlaying: Boolean, position: Float, duration: Float,
    onToggle: () -> Unit, onSeek: (Float) -> Unit, onPrevious: () -> Unit, onNext: () -> Unit,
    onExpand: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF332441), Color(0xFF1C1725))))
            .clickable(onClick = onExpand).padding(horizontal = 13.dp, vertical = 11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedAlbumArtwork(artworkUri, 43.dp, isPlaying)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("REPRODUCIENDO AHORA", color = SoftViolet, fontSize = 7.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(title, color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable(onClick = onPrevious), contentAlignment = Alignment.Center) { Text("‹", color = White, fontSize = 22.sp) }
            Spacer(Modifier.size(5.dp))
            Box(Modifier.size(39.dp).clip(CircleShape).background(SoftViolet).clickable(onClick = onToggle), contentAlignment = Alignment.Center) { Text(if (isPlaying) "Ⅱ" else "▶", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.size(5.dp))
            Box(Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable(onClick = onNext), contentAlignment = Alignment.Center) { Text("›", color = White, fontSize = 22.sp) }
        }
        PolarTimeline(position, duration, onSeek, Modifier.fillMaxWidth(), 25.dp)
    }
}
@Composable
private fun PermissionPrompt(onGrant: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GeometricAlbumArt(7, 76)
        Spacer(Modifier.height(18.dp))
        Text("Tu música está esperando", color = White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Text("Permite el acceso a los archivos de audio para organizar tu biblioteca local.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(18.dp))
        ActionPill("PERMITIR ACCESO", onGrant)
    }
}

@Composable
private fun EmptyLibrary(onRefresh: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GeometricAlbumArt(19, 76)
        Spacer(Modifier.height(18.dp))
        Text("Todavía no hay canciones", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Text("Agrega música al dispositivo y vuelve a escanear.", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(18.dp))
        ActionPill("VOLVER A ESCANEAR", onRefresh)
    }
}

@Composable
private fun EmptySearch() {
    Text("No encontramos coincidencias.", color = Muted, fontSize = 12.sp)
}

@Composable
private fun ActionPill(label: String, onClick: () -> Unit) {
    Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Violet).clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 12.dp)) {
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

@Composable
private fun AuroraHeader(trackCount: Int) {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "homeAurora")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(6200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ), label = "auroraPhase"
    )
    Box(Modifier.fillMaxWidth().height(94.dp).clip(RoundedCornerShape(22.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF21192D), Color(0xFF121019))))) {
        Canvas(Modifier.fillMaxSize()) {
            val colors = listOf(Color(0xFF9B6DE2), Color(0xFF56BDA9), Color(0xFF7C65D8))
            colors.forEachIndexed { index, color ->
                val path = Path()
                val base = size.height * (0.48f + index * 0.12f)
                for (step in 0..48) {
                    val x = size.width * step / 48f
                    val wave = sin(step * 0.13f + phase * 6.28f + index * 1.6f) * size.height * 0.20f
                    val y = base + wave
                    if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.lineTo(size.width, size.height)
                path.lineTo(0f, size.height)
                path.close()
                drawPath(path, Brush.verticalGradient(listOf(color.copy(alpha = 0.025f), color.copy(alpha = 0.17f), Color.Transparent)))
            }
        }
        Column(Modifier.align(Alignment.CenterStart).padding(start = 18.dp)) {
            Text("TU BIBLIOTECA", color = SoftViolet, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp)
            Spacer(Modifier.height(5.dp))
            Text("$trackCount canciones", color = White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("Tu música, bajo tus propias luces.", color = Muted, fontSize = 10.sp)
        }
        Text("✦", Modifier.align(Alignment.CenterEnd).padding(end = 22.dp), color = SoftViolet, fontSize = 25.sp)
    }
}

@Composable
private fun GeometricMark() {
    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Violet), contentAlignment = Alignment.Center) {
        Box(Modifier.size(20.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF17121F)))
        Box(Modifier.size(8.dp).clip(CircleShape).background(SoftViolet))
    }
}

@Composable
private fun GeometricAlbumArt(seed: Int, size: Int) {
    val tones = listOf(Color(0xFF6C4AB6), Color(0xFF49336C), Color(0xFF8B65D8), Color(0xFF332A45))
    val tone = tones[(seed and Int.MAX_VALUE) % tones.size]
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(13.dp)).background(tone.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
        Box(Modifier.size((size * 0.62f).dp).clip(RoundedCornerShape((size * 0.18f).dp)).background(tone))
        Box(Modifier.size((size * 0.22f).dp).clip(CircleShape).background(SoftViolet))
    }
}

private fun formatTime(milliseconds: Float): String {
    val totalSeconds = (milliseconds / 1000f).toInt().coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}
