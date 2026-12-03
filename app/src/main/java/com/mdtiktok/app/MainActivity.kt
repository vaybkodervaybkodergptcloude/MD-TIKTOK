package com.mdtiktok.app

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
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
        setContent { MDTikTokApp() }
    }
}

@Composable
fun MDTikTokApp() {
    var selectedTab by remember { mutableStateOf("Лента") }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red,
            background = Bg,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF101010)) {
                    NavItem("Лента", Icons.Filled.Home, selectedTab) { selectedTab = it }
                    NavItem("Поиск", Icons.Filled.Search, selectedTab) { selectedTab = it }
                    NavItem("Создать", Icons.Filled.Add, selectedTab) { selectedTab = it }
                    NavItem("Уведомления", Icons.Filled.Favorite, selectedTab) { selectedTab = it }
                    NavItem("Профиль", Icons.Filled.Person, selectedTab) { selectedTab = it }
                }
            }
        ) { padding ->
            when (selectedTab) {
                "Лента" -> FeedScreen(Modifier.padding(padding))
                "Поиск" -> SimpleScreen("Поиск", "Здесь появятся поиск видео и авторов.")
                "Создать" -> SimpleScreen("Создать видео", "Следующий этап — выбор и загрузка видео.")
                "Уведомления" -> SimpleScreen("Уведомления", "Здесь будут лайки, комментарии и подписки.")
                else -> SimpleScreen("Профиль", "Твой профиль MD-TIKTOK")
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: String,
    onSelect: (String) -> Unit
) {
    NavigationBarItem(
        selected = selected == label,
        onClick = { onSelect(label) },
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, fontSize = 9.sp, maxLines = 1) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Red,
            selectedTextColor = Red,
            indicatorColor = Color(0xFF351018),
            unselectedIconColor = Muted,
            unselectedTextColor = Muted
        )
    )
}

@Composable
private fun FeedScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("MD-", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                Text("TIKTOK", color = Red, fontSize = 23.sp, fontWeight = FontWeight.Black)
            }
        }
        items(8) { index -> VideoPost(index + 1) }
    }
}

@Composable
private fun VideoPost(number: Int) {
    var liked by remember { mutableStateOf(false) }
    var likes by remember { mutableIntStateOf(120 + number * 17) }

    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Box(
                Modifier.size(38.dp).background(Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("M", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("creator_$number", fontWeight = FontWeight.Bold, color = Color.White)
                Text("Оригинальный звук · MD-TIKTOK", color = Muted, fontSize = 11.sp)
            }
            Text("Подписаться", color = Red, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { })
        }

        Box(
            Modifier.fillMaxWidth().height(390.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF351018), Color(0xFF151515), Color(0xFF300A12))
                    ),
                    RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("▶", color = Color.White, fontSize = 54.sp)
                Text("ВИДЕО #$number", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Здесь будет воспроизведение видео", color = Muted, fontSize = 12.sp)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                liked = !liked
                likes += if (liked) 1 else -1
            }) {
                Icon(Icons.Filled.Favorite, contentDescription = "Лайк", tint = if (liked) Red else Color.White)
            }
            Text(likes.toString(), color = Color.White)
            Spacer(Modifier.width(18.dp))
            Text("Комментарий", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            Text("Поделиться", color = Muted, fontSize = 13.sp)
        }
        Text("Короткое видео в MD-TIKTOK ✨", color = Color.White, modifier = Modifier.padding(start = 8.dp, bottom = 5.dp))
    }
}

@Composable
private fun SimpleScreen(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().background(Bg).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = Red, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(description, color = Color.White, fontSize = 15.sp)
    }
}
