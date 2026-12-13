package com.eshokmusic

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
                Brush.verticalGradient(listOf(Color(0xFF251B35), Color(0xFF100D16), PlayerInk))
            ).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 22.dp, vertical = 12.dp)
        ) {
            val compact = maxHeight < 690.dp
            val artSize = min(maxWidth.value * 0.78f, maxHeight.value * if (compact) 0.27f else 0.34f).coerceIn(150f, 310f).dp
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                        Text("⌄", color = PlayerLilac, fontSize = 30.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("REPRODUCIENDO", color = PlayerLilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.2.sp)
                        Text("eShokMusic", color = PlayerMuted, fontSize = 11.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Text("✦", color = PlayerLilac, fontSize = 19.sp)
                    }
                }

                Spacer(Modifier.weight(if (compact) 0.25f else 0.55f))
                Box(
                    Modifier.size(artSize).clip(RoundedCornerShape(30.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFA77EF2), Color(0xFF4D326F), Color(0xFF21172F)))),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(artSize * 0.70f).clip(CircleShape).background(Color(0xFF1A1424).copy(alpha = 0.88f)))
                    Box(Modifier.size(artSize * 0.54f).clip(CircleShape).background(Brush.linearGradient(listOf(PlayerLilac, PlayerViolet))))
                    Box(Modifier.size(artSize * 0.23f).clip(CircleShape).background(PlayerPanel))
                    Box(Modifier.size(artSize * 0.055f).clip(CircleShape).background(PlayerLilac))
                    Text("eS", color = Color.White.copy(alpha = 0.15f), fontSize = (artSize.value * 0.13f).sp,
                        fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp))
                }
                Spacer(Modifier.weight(if (compact) 0.25f else 0.55f))

                Column(Modifier.fillMaxWidth()) {
                    Text(title, color = PlayerWhite, fontSize = if (compact) 20.sp else 23.sp,
                        lineHeight = if (compact) 25.sp else 29.sp, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(6.dp))
                    Text(artist, color = PlayerLilac, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(if (compact) 12.dp else 18.dp))
                PolarTimeline(position, duration, onSeek, Modifier.fillMaxWidth(), if (compact) 34.dp else 40.dp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(playerTime(position), color = PlayerMuted, fontSize = 10.sp)
                    Text("-${playerTime((duration - position).coerceAtLeast(0f))}", color = PlayerMuted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(if (compact) 12.dp else 22.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                    PlayerAction("↶", "10 s", onBackTen, 24)
                    PlayerAction("|◀", "Anterior", onPrevious, 25)
                    Box(Modifier.size(if (compact) 70.dp else 82.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(PlayerLilac, Color(0xFFB89BEF))))
                        .clickable(onClick = onToggle), contentAlignment = Alignment.Center) {
                        Text(if (isPlaying) "Ⅱ" else "▶", color = PlayerInk, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    }
                    PlayerAction("▶|", "Siguiente", onNext, 25)
                    PlayerAction("↷", "10 s", onForwardTen, 24)
                }
                Spacer(Modifier.weight(if (compact) 0.25f else 0.6f))
                Text("TU MÚSICA. TU ESPACIO.", color = PlayerMuted, fontSize = 8.sp, letterSpacing = 2.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
            }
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
    val transition = rememberInfiniteTransition()
    val glow by transition.animateFloat(
        initialValue = 0.42f, targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(850), repeatMode = RepeatMode.Reverse)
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
        val trackHeight = 5.dp.toPx()
        val inset = 7.dp.toPx()
        val trackWidth = size.width - inset * 2
        drawRoundRect(Color(0xFF51495D), androidx.compose.ui.geometry.Offset(inset, centerY - trackHeight / 2),
            androidx.compose.ui.geometry.Size(trackWidth, trackHeight), androidx.compose.ui.geometry.CornerRadius(trackHeight))
        val playedWidth = trackWidth * progress
        if (playedWidth > 0f) {
            drawRoundRect(Brush.horizontalGradient(listOf(PlayerViolet, PlayerLilac)),
                androidx.compose.ui.geometry.Offset(inset, centerY - trackHeight / 2),
                androidx.compose.ui.geometry.Size(playedWidth, trackHeight),
                androidx.compose.ui.geometry.CornerRadius(trackHeight))
        }
        val starX = (inset + playedWidth).coerceIn(inset, size.width - inset)
        drawCircle(PlayerLilac.copy(alpha = glow * 0.22f), radius = 13.dp.toPx(), center = androidx.compose.ui.geometry.Offset(starX, centerY))
        drawCircle(PlayerLilac.copy(alpha = glow * 0.18f), radius = 8.dp.toPx(), center = androidx.compose.ui.geometry.Offset(starX, centerY))
        val star = Path()
        val outer = 7.dp.toPx()
        val inner = outer * 0.28f
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = -Math.PI / 2 + i * Math.PI / 5
            val x = starX + cos(angle).toFloat() * radius
            val y = centerY + sin(angle).toFloat() * radius
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, Color.White.copy(alpha = 0.78f + glow * 0.22f))
    }
}

@Composable
private fun PlayerAction(symbol: String, label: String, onClick: () -> Unit, size: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick).padding(3.dp)) {
        Text(symbol, color = PlayerWhite, fontSize = size.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(3.dp))
        Text(label, color = PlayerMuted, fontSize = 8.sp)
    }
}

private fun playerTime(milliseconds: Float): String {
    val seconds = (milliseconds / 1000f).toInt().coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
