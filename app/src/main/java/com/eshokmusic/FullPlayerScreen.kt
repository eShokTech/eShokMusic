package com.eshokmusic

import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val PlayerInk = Color(0xFF09080D)
private val PlayerPanel = Color(0xFF211B2B)
private val PlayerViolet = Color(0xFF946BE5)
private val PlayerLilac = Color(0xFFD6C4FF)
private val PlayerWhite = Color(0xFFF8F5FC)
private val PlayerMuted = Color(0xFF9B93A8)

@Composable
internal fun FullPlayerScreen(
    title: String,
    artist: String,
    artworkUri: String?,
    isPlaying: Boolean,
    position: Float,
    duration: Float,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackTen: () -> Unit,
    onForwardTen: () -> Unit
) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF30203F), Color(0xFF17111F), PlayerInk))
            ).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 22.dp, vertical = 8.dp)
        ) {
            val compact = maxHeight < 690.dp
            val artSize = min(maxWidth.value * 0.78f, maxHeight.value * if (compact) 0.27f else 0.34f).coerceIn(145f, 310f).dp
            var dragDistance by remember { mutableStateOf(0f) }
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().height(42.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { change, amount ->
                                    if (amount > 0) dragDistance += amount
                                    change.consume()
                                },
                                onDragEnd = {
                                    if (dragDistance > 72.dp.toPx()) onClose()
                                    dragDistance = 0f
                                },
                                onDragCancel = { dragDistance = 0f }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Box(Modifier.width(42.dp).height(4.dp).clip(CircleShape).background(PlayerLilac.copy(alpha = 0.7f)))
                        Spacer(Modifier.height(7.dp))
                        Text("DESLIZA HACIA ABAJO", color = PlayerMuted, fontSize = 7.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("REPRODUCIENDO", color = PlayerLilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.2.sp)
                        Text("eShokMusic", color = PlayerMuted, fontSize = 11.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("✦", color = PlayerLilac, fontSize = 19.sp)
                }

                Spacer(Modifier.weight(if (compact) 0.18f else 0.42f))
                AnimatedAlbumArtwork(artworkUri, artSize, isPlaying)
                Spacer(Modifier.weight(if (compact) 0.18f else 0.42f))

                Column(Modifier.fillMaxWidth()) {
                    Text(title, color = PlayerWhite, fontSize = if (compact) 20.sp else 23.sp,
                        lineHeight = if (compact) 25.sp else 29.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(7.dp))
                    Text(artist, color = PlayerLilac, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(if (compact) 10.dp else 16.dp))
                PolarTimeline(position, duration, onSeek, Modifier.fillMaxWidth(), if (compact) 38.dp else 46.dp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(playerTime(position), color = PlayerMuted, fontSize = 10.sp)
                    Text("-${playerTime((duration - position).coerceAtLeast(0f))}", color = PlayerMuted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                    PlayerAction("↶", "10 SEG", onBackTen, 25)
                    PlayerAction("◀|", "ANTERIOR", onPrevious, 25)
                    Box(Modifier.size(if (compact) 76.dp else 88.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFE6D9FF), Color(0xFF9B70E8), Color(0xFF65439C))))
                        .clickable(onClick = onToggle), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(if (compact) 61.dp else 71.dp).clip(CircleShape).background(PlayerInk.copy(alpha = 0.92f)), contentAlignment = Alignment.Center) {
                            Text(if (isPlaying) "Ⅱ" else "▶", color = PlayerLilac, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    PlayerAction("|▶", "SIGUIENTE", onNext, 25)
                    PlayerAction("↷", "10 SEG", onForwardTen, 25)
                }
                Spacer(Modifier.weight(if (compact) 0.18f else 0.45f))
                Text("TU MÚSICA. TU ESPACIO.", color = PlayerMuted, fontSize = 8.sp, letterSpacing = 2.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
internal fun AnimatedAlbumArtwork(artworkUri: String?, size: Dp, isPlaying: Boolean) {
    val context = LocalContext.current
    var bitmap by remember(artworkUri) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(artworkUri) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                artworkUri?.let { uri ->
                    context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it) }
                }
            }.getOrNull()
        }
    }
    val transition = rememberInfiniteTransition(label = "albumMotion")
    val pulse by transition.animateFloat(
        initialValue = 1f, targetValue = if (isPlaying) 1.035f else 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "albumPulse"
    )
    Box(
        Modifier.size(size).graphicsLayer {
            scaleX = pulse
            scaleY = pulse
        }.clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFB99AF3), Color(0xFF65439C), Color(0xFF24182F)))),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap!!.asImageBitmap(), contentDescription = "Carátula de canción", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.2f)))))
        } else {
            Box(Modifier.size(size * 0.72f).clip(CircleShape).background(Color(0xFF17111F).copy(alpha = 0.88f)))
            Text("♫", color = PlayerLilac, fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.Light)
            Text("eS", color = Color.White.copy(alpha = 0.17f), fontSize = (size.value * 0.12f).sp,
                fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp))
        }
    }
}

@Composable
internal fun PolarTimeline(
    position: Float,
    duration: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 38.dp
) {
    val progress = if (duration > 0f) (position / duration).coerceIn(0f, 1f) else 0f
    val transition = rememberInfiniteTransition(label = "polarStar")
    val glow by transition.animateFloat(
        initialValue = 0.38f, targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(760), repeatMode = RepeatMode.Reverse),
        label = "polarGlow"
    )
    val drift by transition.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1500), repeatMode = RepeatMode.Reverse),
        label = "polarDrift"
    )
    Canvas(
        modifier.height(height)
            .pointerInput(duration) {
                detectTapGestures { point ->
                    if (duration > 0f) onSeek((point.x / size.width).coerceIn(0f, 1f) * duration)
                }
            }
            .pointerInput(duration) {
                detectDragGestures { change, _ ->
                    if (duration > 0f) onSeek((change.position.x / size.width).coerceIn(0f, 1f) * duration)
                }
            }
    ) {
        val centerY = size.height / 2f
        val inset = 10.dp.toPx()
        val trackWidth = size.width - inset * 2
        val dockY = centerY + 4.dp.toPx()
        val wave = Path()
        val segments = 80
        for (i in 0..segments) {
            val x = inset + trackWidth * i / segments
            val y = centerY + sin(i * 0.19f) * 2.2f.dp.toPx()
            if (i == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
        }
        drawPath(wave, Color(0xFF51495D), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        val played = Path()
        for (i in 0..segments) {
            val fraction = i.toFloat() / segments
            if (fraction > progress) break
            val x = inset + trackWidth * fraction
            val y = centerY + sin(i * 0.19f) * 2.2f.dp.toPx()
            if (i == 0) played.moveTo(x, y) else played.lineTo(x, y)
        }
        if (progress > 0f) drawPath(played, Brush.horizontalGradient(listOf(PlayerViolet, PlayerLilac)), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        val starX = (inset + trackWidth * progress).coerceIn(inset, size.width - inset)
        val starY = dockY + drift * 1.1f.dp.toPx()
        drawLine(PlayerLilac.copy(alpha = 0.28f), androidx.compose.ui.geometry.Offset(starX, centerY), androidx.compose.ui.geometry.Offset(starX, starY), strokeWidth = 1.dp.toPx())
        drawCircle(PlayerLilac.copy(alpha = glow * 0.18f), radius = 16.dp.toPx(), center = androidx.compose.ui.geometry.Offset(starX, starY))
        drawCircle(PlayerLilac.copy(alpha = glow * 0.22f), radius = 10.dp.toPx(), center = androidx.compose.ui.geometry.Offset(starX, starY))
        val star = Path()
        val outer = 8.dp.toPx()
        val inner = outer * 0.26f
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = -Math.PI / 2 + i * Math.PI / 5
            val x = starX + cos(angle).toFloat() * radius
            val y = starY + sin(angle).toFloat() * radius
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, Color.White.copy(alpha = 0.82f + glow * 0.18f))
    }
}

@Composable
private fun PlayerAction(symbol: String, label: String, onClick: () -> Unit, size: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier
        .clip(RoundedCornerShape(15.dp)).background(Color.White.copy(alpha = 0.045f))
        .clickable(onClick = onClick).padding(horizontal = 7.dp, vertical = 9.dp)) {
        Text(symbol, color = PlayerWhite, fontSize = size.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(label, color = PlayerMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp)
    }
}

private fun playerTime(milliseconds: Float): String {
    val seconds = (milliseconds / 1000f).toInt().coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
