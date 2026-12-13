package com.eshokmusic

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.eshokmusic.playback.MusicPlaybackService
import com.eshokmusic.ui.theme.EShokMusicTheme
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val controllerState = mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EShokMusicTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B0A0F)
                ) {
                    MusicHomeScreen(controller = controllerState.value)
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
            {
                runCatching { future.get() }.onSuccess { controller ->
                    controllerState.value = controller
                }
            },
            ContextCompat.getMainExecutor(this)
        )
    }

    override fun onStop() {
        controllerFuture?.let { future -> MediaController.releaseFuture(future) }
        controllerFuture = null
        controllerState.value = null
        super.onStop()
    }
}

private val Ink = Color(0xFF0B0A0F)
private val Panel = Color(0xFF15131C)
private val Violet = Color(0xFF8B65D8)
private val SoftViolet = Color(0xFFCBB9E8)
private val Muted = Color(0xFF918B9D)

@Composable
private fun MusicHomeScreen(controller: Player?) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var isPlaying by remember(controller) { mutableStateOf(controller?.isPlaying == true) }
    var title by remember(controller) { mutableStateOf("Nada está sonando") }
    var artist by remember(controller) { mutableStateOf("Selecciona un archivo de audio") }
    var duration by remember(controller) { mutableFloatStateOf(0f) }
    var position by remember(controller) { mutableFloatStateOf(0f) }

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                title = mediaMetadata.title?.toString() ?: "Audio sin título"
                artist = mediaMetadata.artist?.toString() ?: "Archivo local"
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                duration = controller?.duration?.takeIf { it > 0 }?.toFloat() ?: 0f
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                title = mediaItem?.mediaMetadata?.title?.toString() ?: "Audio sin título"
                artist = mediaItem?.mediaMetadata?.artist?.toString() ?: "Archivo local"
            }
        }
        controller?.addListener(listener)
        onDispose { controller?.removeListener(listener) }
    }

    LaunchedEffect(controller) {
        while (true) {
            position = controller?.currentPosition?.coerceAtLeast(0L)?.toFloat() ?: 0f
            duration = controller?.duration?.takeIf { it > 0 }?.toFloat() ?: 0f
            delay(400)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null && controller != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = uri.lastPathSegment
                ?.substringAfterLast('/')
                ?.substringAfterLast(':')
                ?.substringBeforeLast('.')
                ?.ifBlank { "Audio local" }
                ?: "Audio local"
            val item = MediaItem.Builder()
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(displayName)
                        .setArtist("Archivo local")
                        .build()
                )
                .build()
            controller.setMediaItem(item)
            controller.prepare()
            controller.play()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GeometricMark()
            Column(Modifier.padding(start = 12.dp)) {
                Text("eShokMusic", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("TU MÚSICA. TU ESPACIO.", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("0.1.0.002", color = Muted, fontSize = 10.sp)
        }

        Spacer(Modifier.height(30.dp))
        Text("REPRODUCTOR", color = SoftViolet, fontSize = 10.sp, letterSpacing = 2.4.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Text("El sonido\nes tuyo.", color = Color.White, fontSize = 38.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Panel)
                .border(1.dp, Color(0xFF30283C), RoundedCornerShape(26.dp))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(128.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(Violet.copy(alpha = 0.16f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(88.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Violet)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Panel)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .size(18.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(SoftViolet)
            )
            Text(
                if (isPlaying) "REPRODUCIENDO" else "LISTO PARA SONAR",
                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                color = SoftViolet,
                fontSize = 9.sp,
                letterSpacing = 1.8.sp
            )
        }

        Spacer(Modifier.height(22.dp))
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(artist, color = Muted, fontSize = 12.sp, maxLines = 1)
        Spacer(Modifier.height(12.dp))

        Slider(
            value = if (duration > 0f) position.coerceIn(0f, duration) else 0f,
            onValueChange = { position = it },
            onValueChangeFinished = {
                if (duration > 0f) controller?.seekTo(position.toLong())
            },
            valueRange = 0f..duration.coerceAtLeast(1f),
            enabled = controller != null && duration > 0f
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(position), color = Muted, fontSize = 10.sp)
            Text(formatTime(duration), color = Muted, fontSize = 10.sp)
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    controller?.let { player ->
                        player.seekTo((player.currentPosition - 10_000L).coerceAtLeast(0L))
                    }
                },
                enabled = controller != null
            ) {
                Text("−10", color = SoftViolet, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.size(18.dp))
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(Violet)
                    .clickable {
                        controller?.let {
                            if (it.isPlaying) it.pause() else it.play()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(if (isPlaying) "Ⅱ" else "▶", color = Color.White, fontSize = 24.sp)
            }
            Spacer(Modifier.size(18.dp))
            IconButton(
                onClick = {
                    controller?.let { player ->
                        val end = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
                        player.seekTo((player.currentPosition + 10_000L).coerceAtMost(end))
                    }
                },
                enabled = controller != null
            ) {
                Text("+10", color = SoftViolet, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Panel)
                .clickable { audioPicker.launch(arrayOf("audio/*")) }
                .padding(vertical = 17.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("+   ELEGIR ARCHIVO DE AUDIO", color = SoftViolet, fontSize = 11.sp, letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 22.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Panel)
                .padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Inicio", "Canciones", "Álbumes", "Ajustes").forEachIndexed { index, label ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { selectedTab = index }
                ) {
                    Text(
                        text = listOf("⌂", "♫", "▦", "⚙")[index],
                        color = if (selectedTab == index) SoftViolet else Muted,
                        fontSize = 19.sp
                    )
                    Text(
                        text = label,
                        color = if (selectedTab == index) Color.White else Muted,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

private fun formatTime(milliseconds: Float): String {
    val totalSeconds = (milliseconds / 1000f).toInt().coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
private fun GeometricMark() {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Violet),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF17121F))
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(SoftViolet)
        )
    }
}
