package com.mdtiktok.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

private val Bg = Color(0xFF090909)
private val Panel = Color(0xFF171717)
private val Red = Color(0xFFFF2442)
private val Muted = Color(0xFFAAAAAA)

private data class Video(val author: String, val caption: String, val url: String)

private val demoVideos = listOf(
    Video("Google Samples", "Big Buck Bunny — демонстрационный ролик", "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
    Video("Google Samples", "Elephant Dream — демонстрационный ролик", "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"),
    Video("Google Samples", "For Bigger Escapes — демонстрационный ролик", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"),
    Video("Google Samples", "For Bigger Fun — демонстрационный ролик", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App(this) }
    }
}

@Composable
private fun App(context: Context) {
    var tab by remember { mutableStateOf("Лента") }
    var privacy by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Red, background = Bg, surface = Panel)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF101010)) {
                    listOf("Лента", "Поиск", "Создать", "Уведомления", "Профиль").forEach { label ->
                        val icon = when (label) {
                            "Лента" -> Icons.Filled.Home
                            "Поиск" -> Icons.Filled.Search
                            "Создать" -> Icons.Filled.Add
                            "Уведомления" -> Icons.Filled.Favorite
                            else -> Icons.Filled.Person
                        }
                        NavigationBarItem(
                            selected = tab == label,
                            onClick = { tab = label; privacy = false },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 9.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Red, selectedTextColor = Red, indicatorColor = Color(0xFF351018), unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                "Лента" -> VideoFeed(Modifier.padding(padding))
                "Профиль" -> if (privacy) Privacy(context, Modifier.padding(padding)) { privacy = false } else Profile(Modifier.padding(padding)) { privacy = true }
                else -> CenterPage(tab, "Этот раздел будет подключён следующим этапом.", Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun VideoFeed(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { demoVideos.size })
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = true
            setMediaItem(MediaItem.fromUri(demoVideos[0].url))
            prepare()
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        player.setMediaItem(MediaItem.fromUri(demoVideos[pagerState.currentPage].url))
        player.prepare()
        player.playWhenReady = true
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    Box(modifier.fillMaxSize().background(Color.Black)) {
        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val video = demoVideos[page]
            Box(Modifier.fillMaxSize()) {
                if (page == pagerState.currentPage) {
                    AndroidView(
                        factory = { viewContext ->
                            PlayerView(viewContext).apply {
                                this.player = player
                                useController = true
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            }
                        },
                        update = { it.player = player },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(Color(0xFF151515)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Red)
                    }
                }
                Column(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth()
                        .background(Color(0x99000000)).padding(start = 16.dp, end = 78.dp, top = 18.dp, bottom = 22.dp)
                ) {
                    Text("@${video.author}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(video.caption, color = Color.White, fontSize = 14.sp)
                    Text("Демо-видео из открытого тестового набора", color = Color.LightGray, fontSize = 11.sp)
                }
                Column(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    var liked by remember(page) { mutableStateOf(false) }
                    IconButton(onClick = { liked = !liked }) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Лайк", tint = if (liked) Red else Color.White, modifier = Modifier.size(32.dp))
                    }
                    Text(if (liked) "1" else "♡", color = Color.White, fontSize = 12.sp)
                    Spacer(Modifier.height(18.dp))
                    Icon(Icons.Filled.ChatBubble, contentDescription = "Комментарии", tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.height(18.dp))
                    Icon(Icons.Filled.Share, contentDescription = "Поделиться", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
        Text("MD-TIKTOK  ·  ДЕМО ЛЕНТА", color = Color.White, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp))
    }
}

@Composable
private fun Profile(modifier: Modifier, open: () -> Unit) {
    Column(modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(76.dp).background(Red, CircleShape), contentAlignment = Alignment.Center) { Text("M", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(14.dp))
        Text("Профиль MD-TIKTOK", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Демонстрационный профиль", color = Muted)
        Spacer(Modifier.height(28.dp))
        Button(onClick = open, colors = ButtonDefaults.buttonColors(containerColor = Red), modifier = Modifier.fillMaxWidth()) { Text("Настройки конфиденциальности") }
    }
}

@Composable
private fun Privacy(context: Context, modifier: Modifier, back: () -> Unit) {
    val prefs = remember { context.getSharedPreferences("md_privacy", Context.MODE_PRIVATE) }
    var region by remember { mutableStateOf(prefs.getString("region", "Нидерланды") ?: "Нидерланды") }
    var lang by remember { mutableStateOf(prefs.getString("language", "Русский") ?: "Русский") }
    var privateProfile by remember { mutableStateOf(prefs.getBoolean("private_profile", false)) }
    var recommendations by remember { mutableStateOf(prefs.getBoolean("recommendations", true)) }
    var activity by remember { mutableStateOf(prefs.getBoolean("activity", false)) }
    var dialog by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Red, fontSize = 32.sp, modifier = Modifier.clickable { back() }.padding(end = 14.dp))
            Column {
                Text("Конфиденциальность", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Дополнительные настройки", color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("КОНТЕНТ И РЕГИОН", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        ChoiceRow("Предпочитаемый регион", region) { dialog = "region" }
        ChoiceRow("Язык контента", lang) { dialog = "language" }
        Text("ПАРАМЕТРЫ ПРИВАТНОСТИ", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 20.dp))
        ToggleRow("Приватный профиль", "Локальная настройка MD-TIKTOK", privateProfile) { privateProfile = it; prefs.edit().putBoolean("private_profile", it).apply() }
        ToggleRow("Персонализация контента", "Предпочтение для будущей интеграции", recommendations) { recommendations = it; prefs.edit().putBoolean("recommendations", it).apply() }
        ToggleRow("Статус активности", "Показывать статус в этом приложении", activity) { activity = it; prefs.edit().putBoolean("activity", it).apply() }
        Spacer(Modifier.height(16.dp))
        Text("Регион и язык сохраняются только как локальные предпочтения MD-TIKTOK. Они не меняют серверный регион, IP-адрес или настройки официального TikTok.", color = Muted, fontSize = 12.sp)
    }
    if (dialog.isNotEmpty()) {
        val options = if (dialog == "region") listOf("Нидерланды", "США", "Великобритания", "Германия", "Франция", "Испания", "Россия", "Япония") else listOf("Русский", "English", "Nederlands", "Deutsch", "Français", "Español", "日本語")
        AlertDialog(onDismissRequest = { dialog = "" }, containerColor = Panel,
            title = { Text(if (dialog == "region") "Выбрать регион" else "Язык контента", color = Color.White) },
            text = { Column { options.forEach { option -> Text(option, color = Color.White, modifier = Modifier.fillMaxWidth().clickable {
                if (dialog == "region") { region = option; prefs.edit().putString("region", option).apply() }
                else { lang = option; prefs.edit().putString("language", option).apply() }
                dialog = ""
            }.padding(vertical = 10.dp)) } } },
            confirmButton = { TextButton(onClick = { dialog = "" }) { Text("Закрыть", color = Red) } }
        )
    }
}

@Composable
private fun ChoiceRow(title: String, value: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { click() }.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, color = Color.White); Text(value, color = Muted, fontSize = 12.sp) }
        Text("›", color = Red, fontSize = 26.sp)
    }
    HorizontalDivider(color = Color(0xFF292929))
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) { Text(title, color = Color.White); Text(subtitle, color = Muted, fontSize = 11.sp) }
        Switch(checked = checked, onCheckedChange = change, colors = SwitchDefaults.colors(checkedThumbColor = Red, checkedTrackColor = Color(0xFF70202D)))
    }
    HorizontalDivider(color = Color(0xFF292929))
}

@Composable
private fun CenterPage(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(Bg).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Red, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(description, color = Color.White, fontSize = 15.sp)
    }
}
