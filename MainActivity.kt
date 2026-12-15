package com.zabanino.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val Page = Color(0xFFF4F7FF)
private val Blue = Color(0xFF2388EB)
private val Ink = Color(0xFF10131A)
private val Muted = Color(0xFF8A8D96)
private val Line = Color(0xFFE9ECF3)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ZabaninoApp() }
    }
}

@Composable
fun ZabaninoApp() {
    var selectedTab by remember { mutableStateOf("درس") }
    var selectedLevel by remember { mutableStateOf("یادگیری") }
    var message by remember { mutableStateOf("") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Blue,
                background = Page,
                surface = Color.White,
                onSurface = Ink
            )
        ) {
            Scaffold(
                containerColor = Page,
                bottomBar = {
                    BottomNavigation(selectedTab) { selectedTab = it }
                }
            ) { padding ->
                Column(
                    Modifier.fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    Header()
                    Spacer(Modifier.height(20.dp))
                    LevelSelector(selectedLevel) { selectedLevel = it }
                    Spacer(Modifier.height(24.dp))
                    when (selectedTab) {
                        "درس" -> {
                            FeaturePanel(onClick = { message = it })
                            Spacer(Modifier.height(14.dp))
                            LessonsPanel(onLesson = { message = it })
                        }
                        "لایتنر" -> SimplePage("لایتنر", "مرور هوشمند واژه‌هایی که یاد گرفته‌ای")
                        else -> SimplePage("پروفایل", "به زودی می‌توانی حساب کاربری و پیشرفتت را اینجا ببینی.")
                    }
                    if (message.isNotBlank()) {
                        AlertDialog(
                            onDismissRequest = { message = "" },
                            confirmButton = {
                                TextButton(onClick = { message = "" }) { Text("باشه") }
                            },
                            title = { Text(message, textAlign = TextAlign.Right) },
                            text = { Text("این بخش در نسخه اولیه نمایشی است و در مرحله بعد به قابلیت واقعی متصل می‌شود.", textAlign = TextAlign.Right) }
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.GridView, contentDescription = "منو", tint = Color.Black, modifier = Modifier.size(27.dp))
        Text("Zabanino", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Icon(Icons.Default.Notifications, contentDescription = "اعلان‌ها", tint = Color.Black, modifier = Modifier.size(27.dp))
    }
}

@Composable
private fun LevelSelector(selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp)
            .clip(RoundedCornerShape(32.dp)).background(Color.White)
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("سطح مقدماتی" to "＋", "دستیار" to "💬", "یادگیری" to "🎓").forEach { (name, icon) ->
            val active = selected == name
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(28.dp))
                    .background(if (active) Color(0xFFE2ECFF) else Color.Transparent)
                    .clickable { onSelect(name) }.padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("$name  $icon", color = if (active) Blue else Ink, fontSize = 16.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun FeaturePanel(onClick: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp)
            .clip(RoundedCornerShape(25.dp)).background(Color.White)
            .padding(horizontal = 15.dp)
    ) {
        FeatureRow("🌌", "Zabanino", "برای دسترسی کامل با تخفیف اشتراک تهیه کنید", "خرید", true) { onClick("خرید اشتراک") }
        Divider(color = Line)
        FeatureRow("🗓️", "چالش روزانه 🎯", "اهداف امروز رو انجام بده سکه بگیر") { onClick("چالش روزانه") }
        Divider(color = Line)
        FeatureRow("🎡", "گردونه شانس", "شانس‌تو امتحان کن جایزه بگیر") { onClick("گردونه شانس") }
        Divider(color = Line)
        FeatureRow("📢", "اعلان 🔵", "یک پیام خوانده نشده دارید") { onClick("اعلان‌ها") }
    }
}

@Composable
private fun FeatureRow(
    emoji: String, title: String, subtitle: String,
    action: String? = null, verified: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(78.dp).clip(CircleShape)
                .background(Color(0xFFE1F0FF)),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 37.sp) }
        Spacer(Modifier.width(15.dp))
        Column(Modifier.weight(1f)) {
            Text(title + if (verified) "  🔹" else "", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(7.dp))
            Text(subtitle, fontSize = 13.sp, color = Muted, lineHeight = 19.sp)
        }
        if (action != null) {
            Spacer(Modifier.width(8.dp))
            Surface(color = Blue, shape = RoundedCornerShape(22.dp), onClick = onClick) {
                Text(action, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 17.dp, vertical = 9.dp))
            }
        }
    }
}

@Composable
private fun LessonsPanel(onLesson: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp)
            .clip(RoundedCornerShape(25.dp)).background(Color.White)
            .padding(horizontal = 15.dp)
    ) {
        LessonRow("🦉", "Lesson 1", "سلام کردن و معرفی خودت به انگلیسی 👋", false) { onLesson("Lesson 1") }
        Divider(color = Line)
        LessonRow("🧳", "Lesson 2", "عبارات ضروری برای سفر و جابه‌جایی 🌍", false) { onLesson("Lesson 2") }
        Divider(color = Line)
        LessonRow("🍽️", "Lesson 3", "نام خوراکی‌ها و سفارش غذا را یاد بگیر 🍕", true) { onLesson("Lesson 3 قفل‌شده") }
    }
}

@Composable
private fun LessonRow(emoji: String, title: String, subtitle: String, locked: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(78.dp).clip(CircleShape).background(Color(0xFFE4F2FF)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 39.sp)
        }
        Spacer(Modifier.width(15.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(7.dp))
            Text(subtitle, fontSize = 13.sp, color = Muted, lineHeight = 19.sp)
        }
        if (locked) Icon(Icons.Default.Lock, contentDescription = "قفل", tint = Color.LightGray, modifier = Modifier.padding(start = 5.dp))
    }
}

@Composable
private fun BottomNavigation(selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color.White)
            .navigationBarsPadding().padding(horizontal = 22.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem("پروفایل", Icons.Default.Person, selected == "پروفایل", Modifier.weight(1f), onSelect)
        NavItem("لایتنر", Icons.Default.Bookmark, selected == "لایتنر", Modifier.weight(1f), onSelect)
        NavItem("درس", Icons.Default.MenuBook, selected == "درس", Modifier.weight(1.25f), onSelect)
    }
}

@Composable
private fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, modifier: Modifier, onSelect: (String) -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(30.dp))
            .background(if (active) Color(0xFFE3EDFF) else Color.Transparent)
            .clickable { onSelect(label) }.padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (active) Blue else Color.Black, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = if (active) Blue else Ink, fontSize = 14.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun SimplePage(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp)
            .clip(RoundedCornerShape(25.dp)).background(Color.White).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(subtitle, color = Muted, textAlign = TextAlign.Center)
    }
}
