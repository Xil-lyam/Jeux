package com.xillyam.launchers23

import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog

private data class LauncherApp(
    val title: String, val packageName: String, val icon: Drawable
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherHome() }
    }
}

@Composable
private fun LauncherHome() {
    val context = LocalContext.current
    val pm = context.packageManager
    var apps by remember { mutableStateOf(emptyList<LauncherApp>()) }
    var search by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(true) }
    var control by remember { mutableStateOf(false) }
    var drawer by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = pm.queryIntentActivities(query, 0).mapNotNull { ri: ResolveInfo ->
            val info = ri.activityInfo ?: return@mapNotNull null
            LauncherApp(ri.loadLabel(pm).toString(), info.packageName, ri.loadIcon(pm))
        }.distinctBy { it.packageName }.sortedBy { it.title.lowercase() }
    }

    val background = if (dark) Color(0xFF111218) else Color(0xFFF2F3F8)
    val panel = if (dark) Color(0xFF242631) else Color.White
    val foreground = if (dark) Color.White else Color(0xFF171820)
    val secondary = if (dark) Color(0xFFB8BBC7) else Color(0xFF686B76)
    val visibleApps = apps.filter { it.title.contains(search, true) }

    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(if (dark)
                    listOf(Color(0xFF273047), background, Color(0xFF101116))
                else listOf(Color(0xFFE5EAF7), background, Color(0xFFF3F4F8))
                )
            ).pointerInput(Unit) {
                var distance = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, delta -> distance += delta },
                    onDragEnd = {
                        if (distance > 70f) control = true
                        if (distance < -70f) drawer = true
                        distance = 0f
                    }
                )
            }
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 22.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Launcher S23", color = foreground, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = { dark = !dark }) {
                        Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, null, tint = foreground)
                    }
                }
                Spacer(Modifier.height(25.dp))
                Text("Bonjour", color = foreground, fontSize = 34.sp, fontWeight = FontWeight.Light)
                Text("Votre journée, en un regard.", color = secondary, fontSize = 14.sp)
                Spacer(Modifier.height(24.dp))
                Surface(color = panel.copy(alpha = .9f), shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().height(112.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("VOS APPLICATIONS", color = secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${apps.size} applications disponibles", color = foreground, fontSize = 21.sp)
                        Text("Glissez vers le haut pour ouvrir la bibliothèque", color = secondary, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, placeholder = { Text("Rechercher une app…") },
                    leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4), modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(visibleApps.take(20), key = { it.packageName }) { app ->
                        AppIcon(app, foreground) {
                            pm.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                        }
                    }
                }
                Surface(color = panel.copy(alpha = .92f), shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth().height(68.dp)) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        apps.take(4).forEach { app ->
                            AndroidView(factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
                                update = { view ->
                                    view.setImageDrawable(app.icon)
                                    view.setOnClickListener {
                                        pm.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                                    }
                                }, modifier = Modifier.size(38.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("↑ Bibliothèque     ↓ Centre de contrôle", color = secondary, fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            AnimatedVisibility(control, enter = fadeIn(), exit = fadeOut()) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .72f))
                    .clickable { control = false }, contentAlignment = Alignment.TopCenter) {
                    Column(Modifier.fillMaxWidth().padding(22.dp).padding(top = 28.dp)
                        .clip(RoundedCornerShape(30.dp)).background(Color(0xFF252936)).padding(20.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Centre de contrôle", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { control = false }) { Icon(Icons.Default.Close, null, tint = Color.White) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickTile("Wi-Fi", Icons.Default.Wifi) { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
                            QuickTile("Bluetooth", Icons.Default.Bluetooth) { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickTile("Écran", Icons.Default.Brightness6) { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
                            QuickTile("Réglages", Icons.Default.Settings) { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Panneau personnalisé : les raccourcis ouvrent les réglages Android.", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            }

            if (drawer) {
                Dialog(onDismissRequest = { drawer = false }) {
                    Surface(color = panel, shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(.85f)) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Bibliothèque", color = foreground, fontSize = 22.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { drawer = false }) { Icon(Icons.Default.Close, null, tint = foreground) }
                            }
                            OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(),
                                singleLine = true, placeholder = { Text("Rechercher…") },
                                leadingIcon = { Icon(Icons.Default.Search, null) })
                            LazyVerticalGrid(columns = GridCells.Fixed(4),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.padding(top = 12.dp)) {
                                items(visibleApps, key = { it.packageName }) { app ->
                                    AppIcon(app, foreground) {
                                        pm.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                                        drawer = false
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIcon(app: LauncherApp, textColor: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        AndroidView(factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
            update = { it.setImageDrawable(app.icon) }, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)))
        Spacer(Modifier.height(5.dp))
        Text(app.title, color = textColor, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun QuickTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(color = Color(0xFF3A4050), shape = RoundedCornerShape(16.dp),
        modifier = Modifier.width(140.dp).height(72.dp).clickable(onClick = onClick)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = Color.White)
            Text(label, color = Color.White, fontSize = 12.sp)
        }
    }
}
