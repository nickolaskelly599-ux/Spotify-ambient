package com.nickolas.spotifyambient

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Night = Color(0xFF090611)
private val Panel = Color(0xFF191025)
private val Violet = Color(0xFF9333EA)
private val Lilac = Color(0xFFC084FC)
private val Muted = Color(0xFFB6A8C8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AmbientScreen() }
    }
}

@Composable
private fun AmbientScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var paletteColors by remember { mutableStateOf(listOf(0xFF9333EA.toInt(), 0xFF4C1D95.toInt(), 0xFFC084FC.toInt())) }
    var chosenColor by remember { mutableIntStateOf(0xFF9333EA.toInt()) }
    var imageName by remember { mutableStateOf("Nenhuma imagem selecionada") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedUri = uri
            imageName = uri.lastPathSegment?.substringAfterLast('/') ?: "Imagem selecionada"
        }
    }
    LaunchedEffect(selectedUri) {
        val uri = selectedUri ?: return@LaunchedEffect
        loading = true
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    ?: throw IllegalStateException("Não foi possível abrir a imagem.")
                val p = Palette.from(bitmap).maximumColorCount(12).generate()
                val colors = listOfNotNull(p.vibrantSwatch, p.darkVibrantSwatch, p.lightVibrantSwatch,
                    p.mutedSwatch, p.darkMutedSwatch, p.lightMutedSwatch).distinctBy { it.rgb }.map { it.rgb }
                if (colors.isEmpty()) listOf(p.getDominantColor(0xFF9333EA.toInt())) else colors
            }
        }
        result.onSuccess { colors -> paletteColors = colors; chosenColor = colors.first(); errorMessage = null }
            .onFailure { errorMessage = it.message ?: "Falha ao analisar imagem." }
        loading = false
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Lilac, secondary = Violet, background = Night, surface = Panel)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF170B26), Night, Color(0xFF08050D))))) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Color(0xFF4C1D95), Violet, Lilac))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.GraphicEq, null, tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("AMBIENT", fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("COLOR LAB · BETA", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("TEST BUILD", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("YOUR MUSIC.", fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                    Text("YOUR COLORS.", fontSize = 29.sp, fontWeight = FontWeight.Black, color = Lilac, letterSpacing = (-1).sp)
                    Text("Teste as cores extraídas das capas antes de conectar a lâmpada.", color = Muted, fontSize = 12.sp)
                }
                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("IMAGE SOURCE", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Text(imageName, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Button(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Violet), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Default.Image, null); Spacer(Modifier.width(8.dp)); Text("ESCOLHER CAPA DA GALERIA", fontWeight = FontWeight.ExtraBold)
                        }
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Lilac)
                        errorMessage?.let { Text(it, color = Color(0xFFFCA5A5), fontSize = 11.sp) }
                    }
                }
                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("EXTRACTED PALETTE", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            paletteColors.take(6).forEach { rgb ->
                                Box(Modifier.weight(1f).height(62.dp).clip(RoundedCornerShape(12.dp)).background(Color(rgb))
                                    .then(if (chosenColor == rgb) Modifier.border(3.dp, Color.White, RoundedCornerShape(12.dp)) else Modifier)
                                    .clickable { chosenColor = rgb })
                            }
                        }
                        Text("Toque numa cor para visualizar.", color = Muted, fontSize = 11.sp)
                    }
                }
                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("LIVE COLOR PREVIEW", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(17.dp)).background(Color(chosenColor)))
                        Text(String.format("#%06X", 0xFFFFFF and chosenColor), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("RGB ${android.graphics.Color.red(chosenColor)}, ${android.graphics.Color.green(chosenColor)}, ${android.graphics.Color.blue(chosenColor)}", color = Muted, fontSize = 11.sp)
                    }
                }
                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("NEXT STEP", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Text("Esta versão testa a paleta no celular. Ainda não envia comandos à lâmpada.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                        Text("AndroidX Palette · processamento local · sem login Spotify.", color = Muted, fontSize = 10.sp)
                    }
                }
                Text("SPOTIFY AMBIENT · COLOR LAB BETA 0.3.0", Modifier.fillMaxWidth(), color = Color(0xFF786987), fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun GlowCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = Violet.copy(alpha = .18f))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF21132F), Color(0xFF140D1E))))
            .border(1.dp, Color(0xFF49305F).copy(alpha = .65f), RoundedCornerShape(24.dp))
            .padding(18.dp),
        content = content
    )
}

private fun hasNotificationAccess(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
    return enabled.contains(context.packageName)
}
