package com.nickolas.spotifyambient

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.activity.ComponentActivity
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
import androidx.compose.material.icons.filled.AudioLines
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

class SpotifyNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.spotify.music") return
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val artist = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        getSharedPreferences("ambient", Context.MODE_PRIVATE).edit()
            .putString("track", title)
            .putString("artist", artist)
            .putBoolean("spotify_seen", true)
            .putBoolean("playing", true)
            .apply()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName == "com.spotify.music") {
            getSharedPreferences("ambient", Context.MODE_PRIVATE).edit()
                .putBoolean("playing", false).apply()
        }
    }
}

@Composable
private fun AmbientScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("ambient", Context.MODE_PRIVATE) }
    var syncEnabled by remember { mutableStateOf(prefs.getBoolean("sync_enabled", false)) }
    var track by remember { mutableStateOf(prefs.getString("track", "").orEmpty()) }
    var artist by remember { mutableStateOf(prefs.getString("artist", "").orEmpty()) }
    var playing by remember { mutableStateOf(prefs.getBoolean("playing", false)) }
    var accessGranted by remember { mutableStateOf(hasNotificationAccess(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            track = prefs.getString("track", "").orEmpty()
            artist = prefs.getString("artist", "").orEmpty()
            playing = prefs.getBoolean("playing", false)
            accessGranted = hasNotificationAccess(context)
            delay(1200)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Lilac,
        secondary = Violet,
        background = Night,
        surface = Panel,
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF170B26), Night, Color(0xFF08050D)))
            )
        ) {
            Box(
                Modifier.align(Alignment.TopEnd).size(230.dp)
                    .background(Brush.radialGradient(listOf(Color(0x554C1D95), Color.Transparent)), CircleShape)
            )
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(44.dp).clip(RoundedCornerShape(15.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF4C1D95), Violet, Lilac))),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.AudioLines, null, tint = Color.White, modifier = Modifier.size(25.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("AMBIENT", fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("FEEL THE SOUND.", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(color = Color(0xFF1E1530), shape = CircleShape, border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF49305F))) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).background(if (accessGranted) Color(0xFF4ADE80) else Color(0xFFFBBF24), CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text(if (accessGranted) "READY" else "SETUP", color = if (accessGranted) Color(0xFF86EFAC) else Color(0xFFFCD34D), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("YOUR MUSIC.", fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                    Text("YOUR ATMOSPHERE.", fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.Black,
                        color = Lilac, letterSpacing = (-1).sp)
                    Text("Transforme o som em luz.", color = Muted, fontSize = 13.sp)
                }

                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("NOW PLAYING", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
                            Spacer(Modifier.weight(1f))
                            Text(if (playing) "● PLAYING" else "○ WAITING", color = if (playing) Color(0xFF86EFAC) else Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(82.dp).clip(RoundedCornerShape(17.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFF32105B), Color(0xFF9333EA), Color(0xFFC084FC)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(38.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(if (track.isBlank()) "Waiting for Spotify..." else track,
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(if (artist.isBlank()) "Abra o Spotify e dê play" else artist,
                                    color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(if (accessGranted) "ANDROID MEDIA DETECTION" else "NOTIFICATION ACCESS REQUIRED",
                                    color = Lilac, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
                            }
                        }
                        if (!accessGranted) {
                            Button(
                                onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Violet),
                                shape = RoundedCornerShape(14.dp)
                            ) { Text("CONNECT SPOTIFY", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp) }
                            Text("Permita o acesso às notificações para detectar faixa e artista.", color = Muted, fontSize = 11.sp)
                        }
                    }
                }

                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("AMBIENT SYNC", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Sincronização de iluminação", color = Muted, fontSize = 11.sp)
                            }
                            Switch(
                                checked = syncEnabled,
                                onCheckedChange = {
                                    syncEnabled = it
                                    prefs.edit().putBoolean("sync_enabled", it).apply()
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Violet,
                                    uncheckedThumbColor = Muted, uncheckedTrackColor = Color(0xFF393044))
                            )
                        }
                        Box(
                            Modifier.fillMaxWidth().height(2.dp)
                                .background(Brush.horizontalGradient(listOf(Color.Transparent, Violet, Lilac, Color.Transparent)))
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, null, tint = Lilac)
                            Spacer(Modifier.width(8.dp))
                            Text(if (syncEnabled) "SYNC ENABLED" else "SYNC DISABLED",
                                color = if (syncEnabled) Color(0xFFD8B4FE) else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text("BETA", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                        Text("O botão salva sua preferência. O envio de cores à lâmpada ainda depende da identificação do controlador.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }

                GlowCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("LIVE COLOR", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.7.sp)
                            Spacer(Modifier.weight(1f))
                            Text("PREVIEW", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        val pulse = rememberInfiniteTransition(label = "glow")
                        val alpha by pulse.animateFloat(initialValue = .72f, targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
                        Box(
                            Modifier.fillMaxWidth().height(72.dp).shadow(18.dp, RoundedCornerShape(16.dp), ambientColor = Violet.copy(alpha = alpha))
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF4C1D95), Violet, Lilac)))
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("#9333EA  ·  RGB 147, 51, 234", color = Muted, fontSize = 10.sp)
                            Spacer(Modifier.weight(1f))
                            Text("DEMO", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                GlowCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Smartphone, null, tint = Lilac)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("SMART BULB", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Aquário Haus · aguardando integração", color = Muted, fontSize = 10.sp)
                        }
                        Icon(Icons.Default.Bluetooth, null, tint = Muted)
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, null, tint = Color(0xFF786987), modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("SPOTIFY AMBIENT  •  BUILD 0.2.0", color = Color(0xFF786987), fontSize = 9.sp, letterSpacing = 1.sp)
                }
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
