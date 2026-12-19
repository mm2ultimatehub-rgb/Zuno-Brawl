package com.zuno.brawl

import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Ink = Color(0xFF081416)
private val Panel = Color(0xFF102124)
private val PanelRaised = Color(0xFF172D30)
private val Accent = Color(0xFFA3F0F0)
private val AccentDeep = Color(0xFF4F9FA3)
private val MainText = Color(0xFFE6F2F2)
private val MutedText = Color(0xFF84A0A0)
private val Danger = Color(0xFFFF7B83)

private enum class AppTab(val label: String) {
    Home("Ana Sayfa"),
    Battle("Savaş"),
    Mods("Modlar"),
    Profile("Profil")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 20, 22)
        window.navigationBarColor = android.graphics.Color.rgb(8, 20, 22)
        window.decorView.systemUiVisibility = 0
        setContent {
            ZunoTheme {
                ZunoApp()
            }
        }
    }
}

@Composable
private fun ZunoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = Ink,
            secondary = AccentDeep,
            background = Ink,
            surface = Panel,
            onSurface = MainText,
            onBackground = MainText,
            error = Danger
        ),
        content = content
    )
}

@Composable
private fun ZunoApp() {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(AppTab.Home) }
    var mods by remember { mutableStateOf(ModConfigStore.load(context)) }
    val engine = remember { GameEngine() }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = { AppHeader() },
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = MainText) {
                AppTab.values().forEach { tab ->
                    val icon = when (tab) {
                        AppTab.Home -> Icons.Filled.Home
                        AppTab.Battle -> Icons.Filled.Gamepad
                        AppTab.Mods -> Icons.Filled.Tune
                        AppTab.Profile -> Icons.Filled.Person
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = selectedTab,
            modifier = Modifier.padding(padding),
            label = "main_tab"
        ) { tab ->
            when (tab) {
                AppTab.Home -> HomeScreen(
                    onPlay = { selectedTab = AppTab.Battle },
                    onMods = { selectedTab = AppTab.Mods }
                )
                AppTab.Battle -> BattleScreen(engine, mods)
                AppTab.Mods -> ModCenter(mods) { next ->
                    mods = next
                    ModConfigStore.save(context, next)
                }
                AppTab.Profile -> ProfileScreen()
            }
        }
    }
}

@Composable
private fun AppHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Accent, AccentDeep))),
                contentAlignment = Alignment.Center
            ) {
                Text("Z", color = Ink, fontWeight = FontWeight.Black, fontSize = 24.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("ZUNO BRAWL", color = MainText, fontWeight = FontWeight.Black, fontSize = 17.sp, letterSpacing = 1.2.sp)
                Text("ARENA PROTOTYPE", color = MutedText, fontSize = 9.sp, letterSpacing = 2.sp)
            }
        }
        Surface(shape = RoundedCornerShape(50), color = PanelRaised) {
            Text("ALPHA 0.1.0", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
        }
    }
}

@Composable
private fun HomeScreen(onPlay: () -> Unit, onMods: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ARENA'YA HOŞ GELDİN", color = MutedText, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF1D4447), Color(0xFF102124), Color(0xFF0D1B1E))))
                    .padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(color = Accent.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
                        Text("İLK SAHA • OFFLINE", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                    Text("Savaş alanı\nseni bekliyor.", color = MainText, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 34.sp)
                    Text("Botlara karşı savaş, kontrolleri öğren ve kendi oyun tarzını oluştur.", color = MutedText, fontSize = 13.sp, lineHeight = 19.sp)
                    Button(
                        onClick = onPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("SAVAŞA BAŞLA", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Text("HIZLI ERİŞİM", color = MutedText, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                title = "Mod Merkezi",
                subtitle = "Kontrolleri ayarla",
                icon = Icons.Filled.Tune,
                modifier = Modifier.weight(1f),
                onClick = onMods
            )
            FeatureCard(
                title = "Antrenman",
                subtitle = "Botlara karşı oyna",
                icon = Icons.Filled.Gamepad,
                modifier = Modifier.weight(1f),
                onClick = onPlay
            )
        }
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("YOL HARİTASI", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Şu an: Çevrimdışı arena prototipi", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Sonraki aşamalar: yeni karakterler, harita düzenleyici, kayıtlı profil ve güvenli çevrimiçi altyapı.", color = MutedText, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PanelRaised)
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(24.dp))
            Text(title, color = MainText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = MutedText, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BattleScreen(engine: GameEngine, mods: ModSettings) {
    val state by engine.state.collectAsState()
    LaunchedEffect(mods) { engine.configure(mods) }
    LaunchedEffect(engine) {
        while (true) {
            engine.update(0.033f)
            delay(33)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Ink)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / 1000f
            val scaleY = size.height / 1200f
            withTransform({ scale(scaleX, scaleY, Offset.Zero) }) {
                drawRect(Color(0xFF102326), size = Size(1000f, 1200f))
                for (x in 40..960 step 80) {
                    drawLine(Color(0xFF234044).copy(alpha = 0.38f), Offset(x.toFloat(), 0f), Offset(x.toFloat(), 1200f), 1.5f)
                }
                for (y in 40..1160 step 80) {
                    drawLine(Color(0xFF234044).copy(alpha = 0.38f), Offset(0f, y.toFloat()), Offset(1000f, y.toFloat()), 1.5f)
                }

                drawRoundRect(Color(0xFF1A393C), Offset(35f, 35f), Size(930f, 1130f), CornerRadius(34f), style = Stroke(8f))
                drawRoundRect(Color(0xFF31565A), Offset(185f, 245f), Size(145f, 80f), CornerRadius(18f))
                drawRoundRect(Color(0xFF31565A), Offset(670f, 390f), Size(145f, 80f), CornerRadius(18f))
                drawRoundRect(Color(0xFF31565A), Offset(375f, 690f), Size(250f, 75f), CornerRadius(18f))
                drawRoundRect(Color(0xFF1F5552).copy(alpha = 0.8f), Offset(70f, 520f), Size(115f, 185f), CornerRadius(28f))
                drawRoundRect(Color(0xFF1F5552).copy(alpha = 0.8f), Offset(815f, 850f), Size(115f, 185f), CornerRadius(28f))

                state.bullets.forEach { bullet ->
                    drawCircle(
                        color = if (bullet.playerOwned) Accent else Danger,
                        radius = if (bullet.playerOwned) 11f else 9f,
                        center = Offset(bullet.x, bullet.y)
                    )
                }

                state.bots.forEach { bot ->
                    if (mods.showHitboxes) {
                        drawCircle(Color(0xFFFFD166).copy(alpha = 0.2f), 34f, Offset(bot.x, bot.y))
                        drawCircle(Color(0xFFFFD166), 34f, Offset(bot.x, bot.y), style = Stroke(3f))
                    }
                    drawCircle(Color(0xFF8A4F5A), 29f, Offset(bot.x, bot.y))
                    drawCircle(Danger, 21f, Offset(bot.x, bot.y))
                    drawCircle(Color(0xFF381E27), 7f, Offset(bot.x - 7f, bot.y - 4f))
                    drawCircle(Color(0xFF381E27), 7f, Offset(bot.x + 7f, bot.y - 4f))
                    drawRoundRect(Color(0xFF4A2930), Offset(bot.x - 27f, bot.y - 43f), Size(54f, 7f), CornerRadius(4f))
                    drawRoundRect(Color(0xFF79D6A0), Offset(bot.x - 27f, bot.y - 43f), Size(54f * bot.hp / bot.maxHp, 7f), CornerRadius(4f))
                }

                if (mods.showHitboxes) {
                    drawCircle(Accent.copy(alpha = 0.2f), 35f, Offset(state.playerX, state.playerY))
                    drawCircle(Accent, 35f, Offset(state.playerX, state.playerY), style = Stroke(3f))
                }
                drawCircle(Color(0xFF1B5B60), 34f, Offset(state.playerX, state.playerY))
                drawCircle(if (mods.alternateSkin) Color(0xFFFFC078) else Accent, 25f, Offset(state.playerX, state.playerY))
                drawCircle(Ink, 8f, Offset(state.playerX - 8f, state.playerY - 5f))
                drawCircle(Ink, 8f, Offset(state.playerX + 8f, state.playerY - 5f))
                drawLine(Ink, Offset(state.playerX - 7f, state.playerY + 9f), Offset(state.playerX + 7f, state.playerY + 9f), 3f, StrokeCap.Round)
            }
        }

        Row(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatPill("HP", state.playerHp.toString(), if (state.playerHp > 35) Accent else Danger)
            StatPill("SKOR", state.score.toString(), MainText)
            StatPill("ELEME", state.kills.toString(), MainText)
        }

        if (mods.showFps) {
            Text("33 FPS TARGET", color = MutedText, fontSize = 9.sp, modifier = Modifier.align(Alignment.TopEnd).padding(top = 66.dp, end = 18.dp))
        }

        if (state.gameOver) {
            Surface(
                modifier = Modifier.align(Alignment.Center).padding(24.dp).fillMaxWidth(),
                color = Panel,
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 6.dp
            ) {
                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("OYUN BİTTİ", color = Danger, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("Skorun: " + state.score, color = MainText, fontSize = 15.sp)
                    Button(onClick = { engine.reset() }, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
                        Text("TEKRAR OYNA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Joystick(engine)
                FireButton(engine)
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, valueColor: Color) {
    Surface(color = Color(0xE6122528), shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = MutedText, fontSize = 8.sp, letterSpacing = 1.sp)
            Text(value, color = valueColor, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun Joystick(engine: GameEngine) {
    var stick by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier = Modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(Color(0xAA0A1719))
            .border(2.dp, Accent.copy(alpha = 0.4f), CircleShape)
            .pointerInput(engine) {
                fun update(position: Offset) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.width * 0.34f
                    val dx = (position.x - center.x) / radius
                    val dy = (position.y - center.y) / radius
                    val length = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                    val nx = dx / length
                    val ny = dy / length
                    engine.setMove(nx, ny)
                    stick = Offset(nx, ny)
                }
                detectDragGestures(
                    onDragStart = { update(it) },
                    onDrag = { change, _ -> update(change.position) },
                    onDragEnd = { engine.setMove(0f, 0f); stick = Offset.Zero },
                    onDragCancel = { engine.setMove(0f, 0f); stick = Offset.Zero }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.08f), size.minDimension * 0.34f)
            drawCircle(Accent.copy(alpha = 0.3f), size.minDimension * 0.34f, style = Stroke(2.dp.toPx()))
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(Accent.copy(alpha = 0.9f), size.minDimension * 0.16f, center + Offset(stick.x, stick.y) * (size.minDimension * 0.24f))
        }
    }
}

@Composable
private fun FireButton(engine: GameEngine) {
    Box(
        modifier = Modifier
            .size(86.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFF8BE8E5), Color(0xFF398C91))))
            .border(3.dp, Color.White.copy(alpha = 0.28f), CircleShape)
            .pointerInput(engine) {
                detectTapGestures(onPress = {
                    engine.setFiring(true)
                    tryAwaitRelease()
                    engine.setFiring(false)
                })
            },
        contentAlignment = Alignment.Center
    ) {
        Text("ATEŞ", color = Ink, fontWeight = FontWeight.Black, fontSize = 15.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun ModCenter(settings: ModSettings, onChange: (ModSettings) -> Unit) {
    val context = LocalContext.current
    var profileName by remember { mutableStateOf("") }
    var profiles by remember { mutableStateOf(ModConfigStore.listProfiles(context)) }
    var profileMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text("MOD CONTROL CENTER", color = MutedText, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("Oyununu özelleştir.", color = MainText, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text("Bu seçenekler yalnızca ZUNO BRAWL içindeki çevrimdışı antrenmanı etkiler.", color = MutedText, fontSize = 12.sp, lineHeight = 17.sp)
        ModGroup(title = "CONFIG STORE / PROFİLLER") {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { profileName = it.take(24) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Yeni profil adı") },
                    placeholder = { Text("Örn. Dengeli") }
                )
                Button(
                    onClick = {
                        val saved = ModConfigStore.saveProfile(context, profileName, settings)
                        profiles = ModConfigStore.listProfiles(context)
                        profileMessage = if (saved) {
                            profileName = ""
                            "Profil kaydedildi."
                        } else {
                            "Profil adı boş olamaz."
                        }
                    },
                    enabled = profileName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)
                ) {
                    Text("MEVCUT AYARLARI KAYDET", fontWeight = FontWeight.Bold)
                }
                profileMessage?.let {
                    Text(it, color = Accent, fontSize = 11.sp)
                }
                if (profiles.isEmpty()) {
                    Text("Henüz kayıtlı profil yok. Ayarlarını kaydederek ilk profilini oluştur.", color = MutedText, fontSize = 11.sp, lineHeight = 16.sp)
                } else {
                    profiles.forEach { profile ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PanelRaised, RoundedCornerShape(13.dp))
                                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                profile,
                                color = MainText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = {
                                    ModConfigStore.loadProfile(context, profile)?.let { loaded ->
                                        onChange(loaded)
                                        profileMessage = "Profil yüklendi: " + profile
                                    }
                                }) {
                                    Text("YÜKLE", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = {
                                    ModConfigStore.deleteProfile(context, profile)
                                    profiles = ModConfigStore.listProfiles(context)
                                    profileMessage = "Profil silindi: " + profile
                                }) {
                                    Text("SİL", color = Danger, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        ModGroup(title = "COMBAT / ANTRENMAN") {
            ModRow("Antrenman hedef yardımı", "En yakın botu hedef alır", settings.autoAim) { onChange(settings.copy(autoAim = it)) }
            ModRow("Hasar almama", "Sadece antrenman alanında", settings.trainingInvulnerable) { onChange(settings.copy(trainingInvulnerable = it)) }
        }
        ModGroup(title = "VISUALS / GÖRÜNÜM") {
            ModRow("Vuruş alanları", "Çarpışma yarıçaplarını göster", settings.showHitboxes) { onChange(settings.copy(showHitboxes = it)) }
            ModRow("FPS göstergesi", "Ekranda performans hedefini göster", settings.showFps) { onChange(settings.copy(showFps = it)) }
            ModRow("Alternatif karakter rengi", "Antrenman karakteri görünümü", settings.alternateSkin) { onChange(settings.copy(alternateSkin = it)) }
        }
        ModGroup(title = "BOT AYARLARI") {
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Bot zorluğu", color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(String.format("%.1fx", settings.botDifficulty), color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Slider(
                    value = settings.botDifficulty,
                    onValueChange = { onChange(settings.copy(botDifficulty = it)) },
                    valueRange = 0.5f..1.8f
                )
                Text("Daha yüksek değer botların hareket ve saldırı hızını artırır.", color = MutedText, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ModGroup(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
            Text(title, color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(7.dp))
            content()
        }
    }
}

@Composable
private fun ModRow(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MutedText, fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ink,
                checkedTrackColor = Accent,
                uncheckedThumbColor = MutedText,
                uncheckedTrackColor = PanelRaised
            )
        )
    }
}

@Composable
private fun ProfileScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(Ink).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("OYUNCU PROFİLİ", color = MutedText, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(Accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Text("Z", color = Accent, fontSize = 32.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Zuno Oyuncusu", color = MainText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Yerel profil • Çevrimdışı", color = MutedText, fontSize = 11.sp)
                }
            }
        }
        Text("İSTATİSTİKLER", color = MutedText, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileStat("Rütbe", "Başlangıç")
            ProfileStat("Sezon", "01")
            ProfileStat("Durum", "Yerel")
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("HESAP SİSTEMİ", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Bu ilk sürümde hesap açma veya çevrimiçi eşleştirme yoktur. İlerleyen aşamada güvenli, bağımsız profil ve sunucu altyapısı eklenecek.", color = MutedText, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun RowScope.ProfileStat(title: String, value: String) {
    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PanelRaised)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = MutedText, fontSize = 10.sp)
            Text(value, color = MainText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
