package com.mdtiktok.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090909)
private val Panel = Color(0xFF171717)
private val Red = Color(0xFFFF2442)
private val Muted = Color(0xFFAAAAAA)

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
                "Лента" -> Feed(Modifier.padding(padding))
                "Профиль" -> if (privacy) Privacy(context, Modifier.padding(padding)) { privacy = false } else Profile(Modifier.padding(padding)) { privacy = true }
                else -> CenterPage(tab, "Этот раздел будет подключён следующим этапом.", Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Feed(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                Text("MD-", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                Text("TIKTOK", color = Red, fontSize = 23.sp, fontWeight = FontWeight.Black)
            }
        }
        items(6) { n ->
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)) {
                Text("creator_${n + 1}  ·  Оригинальный звук", color = Color.White, modifier = Modifier.padding(8.dp))
                Box(Modifier.fillMaxWidth().height(360.dp).background(Brush.linearGradient(listOf(Color(0xFF351018), Panel, Color(0xFF300A12))), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("▶", color = Color.White, fontSize = 54.sp)
                        Text("ДЕМО ВИДЕО #${n + 1}", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Реальные видео ещё не подключены", color = Muted, fontSize = 12.sp)
                    }
                }
                Text("♡   Лайк       Комментарий       Поделиться", color = Color.White, modifier = Modifier.padding(12.dp))
            }
        }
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
        ToggleRow("Приватный профиль", "Локальная настройка MD-TIKTOK", privateProfile) {
            privateProfile = it; prefs.edit().putBoolean("private_profile", it).apply()
        }
        ToggleRow("Персонализация контента", "Предпочтение для будущей интеграции", recommendations) {
            recommendations = it; prefs.edit().putBoolean("recommendations", it).apply()
        }
        ToggleRow("Статус активности", "Показывать статус в этом приложении", activity) {
            activity = it; prefs.edit().putBoolean("activity", it).apply()
        }
        Spacer(Modifier.height(16.dp))
        Text("Регион и язык сохраняются только как локальные предпочтения MD-TIKTOK. Они не меняют серверный регион, IP-адрес или настройки официального TikTok.", color = Muted, fontSize = 12.sp)
    }

    if (dialog.isNotEmpty()) {
        val options = if (dialog == "region") listOf("Нидерланды", "США", "Великобритания", "Германия", "Франция", "Испания", "Россия", "Япония") else listOf("Русский", "English", "Nederlands", "Deutsch", "Français", "Español", "日本語")
        AlertDialog(
            onDismissRequest = { dialog = "" },
            containerColor = Panel,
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
