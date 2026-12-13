package com.eshokmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eshokmusic.ui.theme.EShokMusicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EShokMusicTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B0A0F)
                ) {
                    MusicHomeScreen()
                }
            }
        }
    }
}

private val Ink = Color(0xFF0B0A0F)
private val Panel = Color(0xFF15131C)
private val Violet = Color(0xFF8B65D8)
private val SoftViolet = Color(0xFFCBB9E8)
private val Muted = Color(0xFF918B9D)

@Composable
private fun MusicHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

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
            Text("0.1.0.001", color = Muted, fontSize = 10.sp)
        }

        Spacer(Modifier.height(34.dp))
        Text("TU COLECCIÓN", color = SoftViolet, fontSize = 10.sp, letterSpacing = 2.4.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Text("El sonido
es tuyo.", color = Color.White, fontSize = 38.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Panel)
                .border(1.dp, Color(0xFF30283C), RoundedCornerShape(26.dp))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 26.dp)
                    .size(124.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Violet.copy(alpha = 0.16f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(78.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Violet)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Panel)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .background(SoftViolet, RoundedCornerShape(5.dp))
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 22.dp)
            ) {
                Text("LISTO PARA SONAR", color = SoftViolet, fontSize = 9.sp, letterSpacing = 1.8.sp)
                Spacer(Modifier.height(9.dp))
                Text("Tu biblioteca,
a un toque.", color = Color.White, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Text("MÚSICA LOCAL · SIN CONEXIÓN", color = Muted, fontSize = 8.sp, letterSpacing = 1.sp)
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Biblioteca", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("0 canciones", color = Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Panel)
                .padding(vertical = 22.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Color(0xFF282034)),
                contentAlignment = Alignment.Center
            ) {
                Text("♪", color = SoftViolet, fontSize = 27.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("Aquí empieza tu música", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text("En la siguiente fase buscaremos tus archivos
de audio y construiremos tu biblioteca.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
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
