package com.lastlife.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF101014)
private val Panel = Color(0xFF1B1B22)
private val Red = Color(0xFFE53945)
private val White = Color(0xFFF5F5F7)
private val Muted = Color(0xFFAAAAB4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LastLifeApp() }
    }
}

@Composable
fun LastLifeApp() {
    var tab by remember { mutableStateOf("خانه") }
    var lives by remember { mutableIntStateOf(5) }
    var completed by remember { mutableStateOf(false) }
    var gameOpen by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red, background = Bg, surface = Panel,
            onPrimary = White, onBackground = White, onSurface = White
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(Modifier.fillMaxSize()) {
                Header(lives)
                if (gameOpen) {
                    MiniGame(onBack = { gameOpen = false }, onWin = {
                        completed = true
                        if (lives < 10) lives += 1
                    })
                } else {
                    when (tab) {
                        "خانه" -> HomeScreen(lives, completed, onPlay = { gameOpen = true }, onMission = {
                            if (!completed && lives < 10) { lives += 1; completed = true }
                        })
                        "مسابقات" -> CompetitionsScreen(onPlay = { gameOpen = true })
                        "مأموریت‌ها" -> MissionsScreen(completed, onClaim = {
                            if (!completed && lives < 10) { lives += 1; completed = true }
                        })
                        else -> ProfileScreen()
                    }
                }
                Spacer(Modifier.weight(1f))
                if (!gameOpen) BottomNav(tab) { tab = it }
            }
        }
    }
}

@Composable
private fun Header(lives: Int) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF17171D)).padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("LAST LIFE", color = White, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("بازی کن؛ مهارتت را ثابت کن", color = Muted, fontSize = 11.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("♥  $lives / 10", color = Red, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("جان‌های شما", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun HomeScreen(lives: Int, completed: Boolean, onPlay: () -> Unit, onMission: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(20.dp)) {
                Text("آماده‌ای برای چالش؟", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("در این رقابت آزمایشی، برنده کسی است که با تمرکز و مهارت از مراحل عبور کند.", color = Muted, lineHeight = 23.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onPlay, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text("شروع بازی آزمایشی", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { SectionTitle("وضعیت شما") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("جان باقی‌مانده", "$lives", Modifier.weight(1f))
                StatCard("مرحله‌های برده‌شده", if (completed) "۱" else "۰", Modifier.weight(1f))
            }
        }
        item { SectionTitle("چالش امروز") }
        item {
            MissionCard(
                title = "تمرین تمرکز",
                detail = "یک چالش کوتاه را کامل کن و یک جان آزمایشی بگیر.",
                time = "مهلت نمونه: ۲۳:۵۹ امروز",
                action = "دریافت جان",
                enabled = !completed && lives < 10,
                onClick = onMission
            )
        }
        item {
            Text("نسخه آزمایشی: جان‌ها و مأموریت‌ها فعلاً فقط روی همین گوشی و برای نمایش عملکرد ذخیره می‌شوند.",
                color = Muted, fontSize = 11.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun CompetitionsScreen(onPlay: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("مسابقات", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold) }
        item {
            MissionCard("مرحله مقدماتی", "بازی مهارتی آزمایشی؛ ورود رایگان", "زمان باقی‌مانده: نمونه", "ورود به بازی", true, onPlay)
        }
        item {
            Text("در این نسخه هیچ پرداخت، شرط‌بندی یا جایزه نقدی فعال نیست. مسابقات جایزه‌دار فقط پس از بررسی حقوقی و تأمین مالی شفاف اضافه می‌شوند.",
                color = Muted, fontSize = 12.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun MissionsScreen(completed: Boolean, onClaim: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("مأموریت‌ها", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold) }
        item {
            MissionCard("ورود و تمرین روزانه", "یک فعالیت ساده برای آشنایی با بازی انجام بده.", "پایان نمونه: امروز ساعت ۲۳:۵۹",
                if (completed) "انجام شد" else "تکمیل مأموریت", !completed, onClaim)
        }
        item { Text("زمان‌بندی واقعی و شمارش معکوس در نسخه متصل به سرور فعال می‌شود؛ ساعت گوشی به‌تنهایی مبنای معتبر مسابقه نیست.",
            color = Muted, fontSize = 12.sp, lineHeight = 20.sp) }
    }
}

@Composable
private fun ProfileScreen() {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("حساب کاربری", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        StatCard("وضعیت حساب", "مهمان آزمایشی", Modifier.fillMaxWidth())
        Text("در نسخه بعدی: ثبت‌نام، امنیت حساب، سوابق بازی و پشتیبانی اضافه می‌شود.", color = Muted, lineHeight = 22.sp)
    }
}

@Composable
private fun MiniGame(onBack: () -> Unit, onWin: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val sequence = listOf("دایره", "مثلث", "مربع")
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("چالش حافظه", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text("ترتیب شکل‌ها را به خاطر بسپار و به همان ترتیب انتخاب کن.", color = Muted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(26.dp))
        Text(if (finished) "چالش با موفقیت انجام شد!" else "مرحله ${step + 1} از ۳", color = Red, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        if (!finished) {
            sequence.forEachIndexed { index, shape ->
                Button(
                    onClick = {
                        if (index == step) {
                            if (step == 2) { finished = true; onWin() } else step++
                        } else { step = 0 }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (index == step) Red else Panel)
                ) { Text(shape, fontSize = 18.sp) }
            }
        } else {
            Text("آفرین! یک جان آزمایشی به حساب تو اضافه شد.", color = White, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onBack) { Text("بازگشت") }
    }
}

@Composable
private fun MissionCard(title: String, detail: String, time: String, action: String, enabled: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(17.dp)) {
        Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(detail, color = Muted, lineHeight = 21.sp)
        Spacer(Modifier.height(9.dp))
        Text(time, color = Red, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text(action) }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(14.dp)).padding(16.dp)) {
        Text(title, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun BottomNav(selected: String, onSelect: (String) -> Unit) {
    val items = listOf("خانه", "مسابقات", "مأموریت‌ها", "حساب")
    Row(Modifier.fillMaxWidth().background(Color(0xFF17171D)).padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly) {
        items.forEach { item ->
            Column(Modifier.clickable { onSelect(item) }.padding(horizontal = 7.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(item, color = if (selected == item) Red else Muted, fontSize = 12.sp,
                    fontWeight = if (selected == item) FontWeight.Bold else FontWeight.Normal)
                if (selected == item) Text("●", color = Red, fontSize = 8.sp)
            }
        }
    }
}
