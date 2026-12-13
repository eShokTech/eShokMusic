package com.eshokmusic

import androidx.compose.foundation.background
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val PlayerInk = Color(0xFF0B0A0F)
private val PlayerPanel = Color(0xFF211B2B)
private val PlayerViolet = Color(0xFF8B65D8)
private val PlayerLilac = Color(0xFFCBB9E8)
private val PlayerWhite = Color(0xFFF7F4FB)
private val PlayerMuted = Color(0xFF918B9D)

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
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF292039), PlayerInk, PlayerInk))
            ).padding(horizontal = 26.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("⌄", color = PlayerLilac, fontSize = 32.sp,
                    modifier = Modifier.clickable(onClick = onClose).padding(8.dp))
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("REPRODUCIENDO", color = PlayerLilac, fontSize = 9.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("eShokMusic", color = PlayerMuted, fontSize = 10.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("•••", color = PlayerLilac, fontSize = 20.sp, modifier = Modifier.padding(8.dp))
            }

            Spacer(Modifier.weight(0.65f))
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp).size(300.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF9B77E5), Color(0xFF392653), Color(0xFF17121F)))),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(220.dp).clip(RoundedCornerShape(110.dp))
                    .background(Color(0xFF17121F).copy(alpha = 0.72f)))
                Box(Modifier.size(170.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFCBB9E8), PlayerViolet))))
                Box(Modifier.size(72.dp).clip(CircleShape).background(Color(0xFF211B2B)))
                Box(Modifier.size(18.dp).clip(CircleShape).background(PlayerLilac))
                Text("eS", color = Color.White.copy(alpha = 0.14f), fontSize = 38.sp,
                    fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.BottomEnd).padding(22.dp))
            }
            Spacer(Modifier.weight(0.65f))

            Column(Modifier.fillMaxWidth()) {
                Text(title, color = PlayerWhite, fontSize = 23.sp, lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(7.dp))
                Text(artist, color = PlayerLilac, fontSize = 14.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(22.dp))

            Slider(
                value = if (duration > 0f) position.coerceIn(0f, duration) else 0f,
                onValueChange = onSeek,
                valueRange = 0f..duration.coerceAtLeast(1f),
                enabled = duration > 0f
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(playerTime(position), color = PlayerMuted, fontSize = 10.sp)
                Text("-${playerTime((duration - position).coerceAtLeast(0f))}", color = PlayerMuted, fontSize = 10.sp)
            }
            Spacer(Modifier.height(18.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly) {
                PlayerAction("↶", "10 s", onBackTen, 25)
                PlayerAction("|◀", "Anterior", onPrevious, 27)
                Box(Modifier.size(76.dp).clip(CircleShape).background(PlayerLilac)
                    .clickable(onClick = onToggle), contentAlignment = Alignment.Center) {
                    Text(if (isPlaying) "Ⅱ" else "▶", color = PlayerInk, fontSize = 30.sp,
                        fontWeight = FontWeight.Bold)
                }
                PlayerAction("▶|", "Siguiente", onNext, 27)
                PlayerAction("↷", "10 s", onForwardTen, 25)
            }
            Spacer(Modifier.weight(0.8f))
            Text("TU MÚSICA. TU ESPACIO.", color = PlayerMuted, fontSize = 9.sp,
                letterSpacing = 2.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PlayerAction(symbol: String, label: String, onClick: () -> Unit, size: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(3.dp)) {
        Text(symbol, color = PlayerWhite, fontSize = size.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(3.dp))
        Text(label, color = PlayerMuted, fontSize = 8.sp)
    }
}

private fun playerTime(milliseconds: Float): String {
    val seconds = (milliseconds / 1000f).toInt().coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
