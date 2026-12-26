package com.xillyam.launchers23

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class LauncherApp(
    val title: String,
    val packageName: String,
    val icon: Drawable
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IOSLauncher() }
    }
}

@Composable
private fun IOSLauncher() {
    val context = LocalContext.current
    val pm = context.packageManager

    var apps by remember { mutableStateOf(emptyList<LauncherApp>()) }
    var search by remember { mutableStateOf("") }
    var control by remember { mutableStateOf(false) }
    var library by remember { mutableStateOf(false) }
    var time by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            date = SimpleDateFormat("EEEE d MMMM", Locale.getDefault())
                .format(now).replaceFirstChar { it.uppercase() }
            delay(1000)
        }
    }

    LaunchedEffect(Unit) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        apps = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull {
                val info = it.activityInfo ?: return@mapNotNull null
                LauncherApp(
                    it.loadLabel(pm).toString(),
                    info.packageName,
                    it.loadIcon(pm)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.title.lowercase() }
    }

    val filtered = apps.filter {
        it.title.contains(search, ignoreCase = true)
    }

    val dockApps = remember(apps) {
        val preferred = listOf(
            "phone", "messaging", "camera", "chrome"
        )
        preferred.mapNotNull { word ->
            apps.firstOrNull {
                it.title.contains(word, true) ||
                it.packageName.contains(word, true)
            }
        }.distinctBy { it.packageName }.take(4)
            .ifEmpty { apps.take(4) }
    }

    val bg = Color(0xFF101B39)
    val glass = Color(0xFFB8C9E8).copy(alpha = 0.16f)
    val white = Color.White

    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF172E64),
                            Color(0xFF506DAB),
                            Color(0xFFB3A6C9),
                            Color(0xFF263C70),
                            bg
                        )
                    )
                )
                .pointerInput(Unit) {
                    var distance = 0f
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, delta ->
                            distance += delta
                        },
                        onDragEnd = {
                            if (distance > 100) control = true
                            if (distance < -100) library = true
                            distance = 0f
                        }
                    )
                }
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 16.dp)
            ) {
                // Status header
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("9:41", color = white, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SignalCellularAlt, null, tint = white)
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.Wifi, null, tint = white)
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.BatteryFull, null, tint = white)
                    }
                }

                Spacer(Modifier.height(35.dp))

                // Clock
                Text(
                    time,
                    color = white,
                    fontSize = 76.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-4).sp
                )
                Text(
                    date,
                    color = white.copy(alpha = .9f),
                    fontSize = 17.sp
                )

                Spacer(Modifier.height(26.dp))

                // Widget cards
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .height(125.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(glass)
                            .border(
                                1.dp,
                                white.copy(alpha = .17f),
                                RoundedCornerShape(25.dp)
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            Icons.Default.Cloud,
                            null,
                            tint = white,
                            modifier = Modifier.size(27.dp)
                        )
                        Text("Météo", color = white, fontSize = 17.sp)
                        Text(
                            "Consultez la météo",
                            color = white.copy(alpha = .75f),
                            fontSize = 10.sp
                        )
                    }

                    Column(
                        Modifier
                            .weight(1f)
                            .height(125.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(glass)
                            .border(
                                1.dp,
                                white.copy(alpha = .17f),
                                RoundedCornerShape(25.dp)
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            null,
                            tint = white,
                            modifier = Modifier.size(27.dp)
                        )
                        Text("Calendrier", color = white, fontSize = 17.sp)
                        Text(date, color = white.copy(alpha = .75f), fontSize = 10.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Search
                Surface(
                    color = white.copy(alpha = .18f),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, tint = white)
                        Spacer(Modifier.width(10.dp))
                        androidx.compose.foundation.text.BasicTextField(
                            value = search,
                            onValueChange = { search = it },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = white,
                                fontSize = 14.sp
                            ),
                            decorationBox = { inner ->
                                Box {
                                    if (search.isEmpty()) {
                                        Text(
                                            "Rechercher",
                                            color = white.copy(alpha = .7f),
                                            fontSize = 14.sp
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Applications
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(filtered.take(20), key = { it.packageName }) { app ->
                        AppIcon(app) {
                            pm.getLaunchIntentForPackage(app.packageName)
                                ?.let(context::startActivity)
                        }
                    }
                }

                // Dock
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(RoundedCornerShape(29.dp))
                        .background(white.copy(alpha = .22f))
                        .border(
                            1.dp,
                            white.copy(alpha = .2f),
                            RoundedCornerShape(29.dp)
                        )
                        .padding(horizontal = 13.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        AndroidView(
                            factory = {
                                ImageView(it).apply {
                                    scaleType = ImageView.ScaleType.FIT_CENTER
                                }
                            },
                            update = { view ->
                                view.setImageDrawable(app.icon)
                                view.setOnClickListener {
                                    pm.getLaunchIntentForPackage(app.packageName)
                                        ?.let(context::startActivity)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Glissez vers le haut pour la bibliothèque",
                    color = white.copy(alpha = .8f),
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Control Center
            AnimatedVisibility(
                visible = control,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = .65f))
                        .clickable { control = false },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(Color(0xFF30384D).copy(alpha = .97f))
                            .padding(20.dp)
                            .clickable(enabled = false) {},
                        verticalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Centre de contrôle",
                                color = white,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { control = false }) {
                                Icon(Icons.Default.Close, null, tint = white)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ControlTile("Wi-Fi", Icons.Default.Wifi, Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                            }
                            ControlTile("Bluetooth", Icons.Default.Bluetooth, Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ControlTile("Luminosité", Icons.Default.Brightness6, Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                            }
                            ControlTile("Réglages", Icons.Default.Settings, Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        }
                        Text(
                            "Panneau Liquid Glass",
                            color = white.copy(alpha = .65f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // App library
            if (library) {
                DialogBox(
                    apps = filtered,
                    foreground = white,
                    search = search,
                    onSearch = { search = it },
                    onClose = { library = false },
                    onOpen = { app ->
                        pm.getLaunchIntentForPackage(app.packageName)
                            ?.let(context::startActivity)
                        library = false
                    }
                )
            }
        }
    }
}

@Composable
private fun AppIcon(app: LauncherApp, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        AndroidView(
            factory = {
                ImageView(it).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
            },
            update = { it.setImageDrawable(app.icon) },
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(15.dp))
        )
        Spacer(Modifier.height(5.dp))
        Text(
            app.title,
            color = Color.White,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ControlTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .height(95.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF56627D))
            .clickable(onClick = onClick)
            .padding(15.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, null, tint = Color.White)
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}

@Composable
private fun DialogBox(
    apps: List<LauncherApp>,
    foreground: Color,
    search: String,
    onSearch: (String) -> Unit,
    onClose: () -> Unit,
    onOpen: (LauncherApp) -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Color(0xFF252D43),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Bibliothèque", color = foreground, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, null, tint = foreground)
                }
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = search,
                    onValueChange = onSearch,
                    singleLine = true,
                    placeholder = { Text("Rechercher une app") }
                )
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.heightIn(max = 380.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        AppIcon(app) { onOpen(app) }
                    }
                }
            }
        },
        confirmButton = {}
    )
}
