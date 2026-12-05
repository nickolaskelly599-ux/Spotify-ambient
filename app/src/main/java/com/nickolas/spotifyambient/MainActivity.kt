package com.nickolas.spotifyambient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpotifyAmbientApp() }
    }
}

@Composable
private fun SpotifyAmbientApp() {
    var syncEnabled by remember { mutableStateOf(false) }
    val purple = Color(0xFF7652A8)
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFFB99AE8), secondary = Color(0xFF1DB954),
        background = Color(0xFF101014), surface = Color(0xFF1B1B22)
    )) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("SPOTIFY AMBIENT", color = Color(0xFFB99AE8), fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Sua música,\nna iluminação.", color = Color.White,
                        fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                    Text("Sincronização de cores entre Spotify e sua lâmpada.",
                        color = Color.LightGray, fontSize = 14.sp)
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202027)),
                    shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MusicNote, null, tint = Color(0xFF1DB954))
                            Spacer(Modifier.width(10.dp))
                            Text("Sincronização", color = Color.White,
                                fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            Spacer(Modifier.weight(1f))
                            Text(if (syncEnabled) "ATIVA" else "PAUSADA",
                                color = if (syncEnabled) Color(0xFF77D99A) else Color.LightGray,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { syncEnabled = !syncEnabled },
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (syncEnabled) Color(0xFF7B4148) else Color(0xFF1DB954),
                                contentColor = Color.White),
                            shape = RoundedCornerShape(16.dp)) {
                            Text(if (syncEnabled) "DESLIGAR SINCRONIZAÇÃO"
                                else "LIGAR SINCRONIZAÇÃO", fontWeight = FontWeight.Bold)
                        }
                        Text(if (syncEnabled)
                            "Modo ativado na interface. A conexão com Spotify e lâmpada será implementada nas próximas etapas."
                            else "Pausado. O aplicativo não deve enviar novas cores enquanto estiver desligado.",
                            color = Color.LightGray, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202027)),
                    shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, null, tint = Color(0xFFFFD36A))
                            Spacer(Modifier.width(10.dp))
                            Text("Prévia da iluminação", color = Color.White,
                                fontWeight = FontWeight.SemiBold)
                        }
                        Box(Modifier.fillMaxWidth().height(72.dp)
                            .background(purple, RoundedCornerShape(16.dp)))
                        Text("Cor de demonstração · #7652A8",
                            color = Color.LightGray, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("VERSÃO 0.1.0 · PROTÓTIPO", color = Color.Gray,
                    fontSize = 10.sp, letterSpacing = 1.5.sp)
            }
        }
    }
}
