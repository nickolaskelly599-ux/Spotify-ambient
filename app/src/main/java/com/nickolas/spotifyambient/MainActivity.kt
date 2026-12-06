package com.nickolas.spotifyambient

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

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

class SpotifyNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        // Recupera também a notificação que já estava na tela antes de abrir o app.
        activeNotifications?.filter { it.packageName == "com.spotify.music" }?.forEach { saveSpotifyNotification(it) }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        saveSpotifyNotification(sbn)
    }

    private fun saveSpotifyNotification(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.spotify.music") return
        val n = sbn.notification
        val extras = n.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val artist = (extras.getCharSequence(Notification.EXTRA_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT))?.toString().orEmpty()
        if (title.isBlank()) return

        val prefs = getSharedPreferences("ambient", Context.MODE_PRIVATE)
        var artSaved = false
        val art = try {
            val picture = extras.get(Notification.EXTRA_PICTURE) as? Bitmap
            val largeIconBitmap = n.getLargeIcon()?.loadDrawable(this)?.toBitmapSafe()
            picture ?: largeIconBitmap
        } catch (_: Exception) { null }

        if (art != null) {
            try {
                FileOutputStream(File(filesDir, "spotify_art.png")).use {
                    art.compress(Bitmap.CompressFormat.PNG, 95, it)
                }
                artSaved = true
            } catch (_: Exception) { }
        }

        prefs.edit()
            .putString("track", title)
            .putString("artist", artist)
            .putBoolean("playing", true)
            .putBoolean("art_available", artSaved)
            .putLong("updated_at", System.currentTimeMillis())
            .apply()
    }
}
private fun Drawable.toBitmapSafe(): Bitmap {
    if (this is BitmapDrawable) return bitmap
    val w = intrinsicWidth.coerceAtLeast(1)
    val h = intrinsicHeight.coerceAtLeast(1)
    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bmp ->
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
    }
}

@Composable
private fun AmbientScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("ambient", Context.MODE_PRIVATE) }
    var track by remember { mutableStateOf(prefs.getString("track", "").orEmpty()) }
    var artist by remember { mutableStateOf(prefs.getString("artist", "").orEmpty()) }
    var playing by remember { mutableStateOf(prefs.getBoolean("playing", false)) }
    var accessGranted by remember { mutableStateOf(hasNotificationAccess(context)) }
    var paletteColors by remember { mutableStateOf(listOf(0xFF9333EA.toInt(), 0xFF4C1D95.toInt(), 0xFFC084FC.toInt())) }
    var chosenColor by remember { mutableIntStateOf(0xFF9333EA.toInt()) }
    var artKey by remember { mutableLongStateOf(prefs.getLong("updated_at", 0L)) }
    var artAvailable by remember { mutableStateOf(prefs.getBoolean("art_available", false)) }
    var paletteStatus by remember { mutableStateOf("Aguardando capa do Spotify") }

    LaunchedEffect(Unit) {
        while (true) {
            track = prefs.getString("track", "").orEmpty()
            artist = prefs.getString("artist", "").orEmpty()
            playing = prefs.getBoolean("playing", false)
            accessGranted = hasNotificationAccess(context)
            artAvailable = prefs.getBoolean("art_available", false)
            val updated = prefs.getLong("updated_at", 0L)
            if (updated != 0L && updated != artKey) artKey = updated
            delay(700)
        }
    }

    LaunchedEffect(artKey) {
        if (artKey == 0L) return@LaunchedEffect
        val palette = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(context.filesDir, "spotify_art.png")
                if (!file.exists()) return@runCatching null
                val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath) ?: return@runCatching null
                val p = Palette.from(bitmap).maximumColorCount(32).generate()
                val hsvCandidates = p.swatches.mapNotNull { swatch ->
                    val hsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(swatch.rgb, hsv)
                    // Descarta branco, preto e cinza; prioriza tons com cor perceptível.
                    if (hsv[1] < 0.20f || hsv[2] < 0.22f || hsv[2] > 0.97f) null
                    else {
                        val brownPenalty = if (hsv[0] in 12f..48f) 0.22f else 0f
                        val populationRatio = swatch.population.toFloat() /
                            (bitmap.width.toLong() * bitmap.height.toLong()).coerceAtLeast(1L).toFloat()
                        val score = hsv[1] * 0.78f + populationRatio.coerceIn(0f, 0.15f) - brownPenalty
                        Triple(hsv, score)
                    }
                }.sortedByDescending { it.second }
                val vivid = hsvCandidates.take(6).map { (hsv, _) ->
                    // Preserva o matiz da capa, mas aumenta bastante a saturação.
                    hsv[1] = maxOf(hsv[1], 0.88f)
                    hsv[2] = hsv[2].coerceIn(0.58f, 0.92f)
                    android.graphics.Color.HSVToColor(hsv)
                }.distinct()
                if (vivid.isNotEmpty()) vivid
                else listOf(0xFF9333EA.toInt(), 0xFF2563EB.toInt(), 0xFFDB2777.toInt())
            }.getOrNull()
        }
        if (!palette.isNullOrEmpty()) {
            paletteColors = palette
            chosenColor = palette.first()
            paletteStatus = "Cores saturadas selecionadas · tons neutros descartados"
        } else {
            paletteStatus = "Spotify não disponibilizou a imagem da capa nesta notificação"
        }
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
                        Text("LIVE COLOR SYNC · BETA", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(color = Color(0xFF1E1530), shape = CircleShape) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).background(if (accessGranted) Color(0xFF4ADE80) else Color(0xFFFBBF24), CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text(if (accessGranted) "READY" else "SETUP", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("YOUR MUSIC.", fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                    Text("YOUR COLORS.", fontSize = 29.sp, fontWeight = FontWeight.Black, color = Lilac, letterSpacing = (-1).sp)
                    Text("A cor muda quando o Spotify troca de faixa.", color = Muted, fontSize = 12.sp)
                }

                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("NOW PLAYING", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.weight(1f))
                            Text(if (playing) "● PLAYING" else "○ WAITING", color = if (playing) Color(0xFF86EFAC) else Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(72.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Color(0xFF32105B), Violet, Lilac))), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(34.dp))
                            }
                            Spacer(Modifier.width(13.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(if (track.isBlank()) "Waiting for Spotify..." else track, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(if (artist.isBlank()) "Dê play no Spotify" else artist, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("DETECTADO PELAS NOTIFICAÇÕES", color = Lilac, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!accessGranted) {
                            Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                                modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Violet),
                                shape = RoundedCornerShape(14.dp)) {
                                Icon(Icons.Default.NotificationsActive, null); Spacer(Modifier.width(8.dp)); Text("ATIVAR ACESSO ÀS NOTIFICAÇÕES", fontWeight = FontWeight.ExtraBold)
                            }
                            Text("Ative Spotify Ambient Color Lab na tela que abrir. Depois volte ao app.", color = Muted, fontSize = 11.sp)
                        }
                    }
                }

                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("LIVE EXTRACTED PALETTE", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                            Spacer(Modifier.weight(1f))
                            Text("SATURATED", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            paletteColors.take(6).forEach { rgb ->
                                Box(Modifier.weight(1f).height(60.dp).clip(RoundedCornerShape(11.dp)).background(Color(rgb))
                                    .then(if (chosenColor == rgb) Modifier.border(3.dp, Color.White, RoundedCornerShape(11.dp)) else Modifier))
                            }
                        }
                        Text(paletteStatus, color = Muted, fontSize = 11.sp)
                    }
                }

                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Text("LIVE COLOR PREVIEW", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Box(Modifier.fillMaxWidth().height(118.dp).clip(RoundedCornerShape(17.dp)).background(Color(chosenColor)))
                        Text(String.format("#%06X", 0xFFFFFF and chosenColor), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("RGB ${android.graphics.Color.red(chosenColor)}, ${android.graphics.Color.green(chosenColor)}, ${android.graphics.Color.blue(chosenColor)}", color = Muted, fontSize = 11.sp)
                    }
                }

                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("HOW IT WORKS", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Text("O app lê o título, artista e imagem que o Spotify disponibiliza na notificação. A paleta é calculada localmente com AndroidX Palette.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
                        Text("Se o Spotify não incluir a capa na notificação, a música aparece, mas a cor não poderá ser extraída nessa faixa.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
                    }
                }
                Text("SPOTIFY AMBIENT · NOTIFICATION COLOR BETA 0.4.0", Modifier.fillMaxWidth(), color = Color(0xFF786987), fontSize = 9.sp, letterSpacing = .7.sp)
            }
        }
    }
}

@Composable
private fun GlowCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF21132F), Color(0xFF140D1E))))
        .border(1.dp, Color(0xFF49305F).copy(alpha = .65f), RoundedCornerShape(24.dp)).padding(18.dp), content = content)
}

private fun hasNotificationAccess(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
    return enabled.contains(context.packageName)
}
