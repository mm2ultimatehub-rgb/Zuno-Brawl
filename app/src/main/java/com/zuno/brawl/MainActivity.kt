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
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.DisposableEffect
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
    Brawlers("Karakterler"),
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
                        AppTab.Brawlers -> Icons.Filled.Star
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
                    settings = mods,
                    onSettingsChange = { next ->
                        mods = next
                        ModConfigStore.save(context, next)
                    },
                    onPlay = { selectedTab = AppTab.Battle },
                    onMods = { selectedTab = AppTab.Mods },
                    onBrawlers = { selectedTab = AppTab.Brawlers }
                )
                AppTab.Battle -> BattleScreen(engine, mods) { next ->
                    mods = next
                    ModConfigStore.save(context, next)
                }
                AppTab.Mods -> ModCenter(mods) { next ->
                    mods = next
                    ModConfigStore.save(context, next)
                }
                AppTab.Brawlers -> BrawlerScreen(mods) { next ->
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
                Text("OFFLINE PLAYTEST", color = MutedText, fontSize = 9.sp, letterSpacing = 2.sp)
            }
        }
        Surface(shape = RoundedCornerShape(50), color = PanelRaised) {
            Text("ALPHA 0.2.0", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
        }
    }
}

@Composable
private fun HomeScreen(
    settings: ModSettings,
    onSettingsChange: (ModSettings) -> Unit,
    onPlay: () -> Unit,
    onMods: () -> Unit,
    onBrawlers: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ARENA'YA HOŞ GELDİN", color = MutedText, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("OYUN MODLARI", color = MutedText, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameModeCatalog.all.forEach { mode ->
                val selected = settings.selectedMode == mode.id
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, if (selected) Accent else PanelRaised, RoundedCornerShape(16.dp))
                        .clickable { onSettingsChange(settings.copy(selectedMode = mode.id)) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (selected) PanelRaised else Panel)
                ) {
                    Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(mode.label, color = if (selected) Accent else MutedText, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        Text(mode.name, color = MainText, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(if (selected) "SEÇİLİ" else "SEÇ", color = if (selected) Accent else MutedText, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Text(GameModeCatalog.byId(settings.selectedMode).description, color = MutedText, fontSize = 11.sp, lineHeight = 16.sp)
        Text("ARENA HARİTASI", color = MutedText, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ArenaMapCatalog.all.forEach { arena ->
                val selected = settings.selectedMap == arena.id
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, if (selected) Accent else PanelRaised, RoundedCornerShape(14.dp))
                        .clickable { onSettingsChange(settings.copy(selectedMap = arena.id)) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = if (selected) PanelRaised else Panel)
                ) {
                    Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(arena.name, color = MainText, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(if (selected) "SEÇİLİ" else "SEÇ", color = if (selected) Accent else MutedText, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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
        FeatureCard(
            title = "Karakterler",
            subtitle = "Savaşçını seç",
            icon = Icons.Filled.Star,
            modifier = Modifier.fillMaxWidth(),
            onClick = onBrawlers
        )
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("YOL HARİTASI", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Şu an: Çevrimdışı arena prototipi", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Karakter kataloğu, özel yetenekler, savaş içi hızlı menü ve yerel profil sistemi hazır. Büyük eksik: bağımsız çevrimiçi sunucu ve gerçek çok oyunculu maçlar.", color = MutedText, fontSize = 12.sp, lineHeight = 18.sp)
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
private fun BattleScreen(engine: GameEngine, mods: ModSettings, onChange: (ModSettings) -> Unit) {
    val state by engine.state.collectAsState()
    var quickMenuOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val profiles = remember(quickMenuOpen) { ModConfigStore.listProfiles(context) }
    DisposableEffect(engine) {
        onDispose { engine.setPaused(false) }
    }
    LaunchedEffect(mods) { engine.configure(mods) }
    var currentFps by remember { mutableStateOf(0) }
    LaunchedEffect(engine) {
        var lastFrame = System.nanoTime()
        var fpsWindowStart = lastFrame
        var frameCount = 0
        while (true) {
            val now = System.nanoTime()
            val delta = ((now - lastFrame).toDouble() / 1_000_000_000.0).toFloat()
            lastFrame = now
            engine.update(delta)
            frameCount += 1
            if (now - fpsWindowStart >= 1_000_000_000L) {
                currentFps = frameCount
                frameCount = 0
                fpsWindowStart = now
            }
            delay(16)
        }
    }
    LaunchedEffect(state.gameOver, state.matchId) {
        if (state.gameOver) {
            MatchHistoryStore.record(
                context = context,
                matchId = state.matchId,
                score = state.score,
                eliminations = state.kills,
                seconds = state.elapsedSeconds.toInt()
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Ink)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val selectedBrawler = BrawlerCatalog.byId(mods.selectedBrawler)
            val selectedMap = ArenaMapCatalog.byId(mods.selectedMap)
            val scaleX = size.width / 1000f
            val scaleY = size.height / 1200f
            withTransform({ scale(scaleX, scaleY, Offset.Zero) }) {
                drawRect(Color(selectedMap.floorArgb), size = Size(1000f, 1200f))
                for (x in 40..960 step 80) {
                    drawLine(Color(selectedMap.gridArgb).copy(alpha = 0.38f), Offset(x.toFloat(), 0f), Offset(x.toFloat(), 1200f), 1.5f)
                }
                for (y in 40..1160 step 80) {
                    drawLine(Color(selectedMap.gridArgb).copy(alpha = 0.38f), Offset(0f, y.toFloat()), Offset(1000f, y.toFloat()), 1.5f)
                }

                drawRoundRect(Color(selectedMap.gridArgb).copy(alpha = 0.72f), Offset(35f, 35f), Size(930f, 1130f), CornerRadius(34f), style = Stroke(8f))
                selectedMap.obstacles.forEach { obstacle ->
                    drawRoundRect(
                        Color(obstacle.colorArgb),
                        Offset(obstacle.x, obstacle.y),
                        Size(obstacle.width, obstacle.height),
                        CornerRadius(18f)
                    )
                }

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
                if (state.abilityActive) {
                    drawCircle(selectedBrawler.accentArgb.let { Color(it) }.copy(alpha = 0.32f), 48f, Offset(state.playerX, state.playerY))
                    drawCircle(Color(selectedBrawler.accentArgb), 48f, Offset(state.playerX, state.playerY), style = Stroke(3f))
                }
                drawCircle(Color(0xFF1B5B60), 34f, Offset(state.playerX, state.playerY))
                drawCircle(if (mods.alternateSkin) Color(0xFFFFC078) else Color(selectedBrawler.accentArgb), 25f, Offset(state.playerX, state.playerY))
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
            StatPill("SÜRE", String.format("%02d:%02d", state.elapsedSeconds.toInt() / 60, state.elapsedSeconds.toInt() % 60), Accent)
        }

        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 66.dp, end = 12.dp),
            color = PanelRaised,
            shape = RoundedCornerShape(50)
        ) {
            TextButton(onClick = {
                engine.setPaused(true)
                quickMenuOpen = true
            }) {
                Icon(Icons.Filled.Tune, contentDescription = null, tint = Accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("QUICK MENU", color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Black)
            }
        }

        if (mods.showFps) {
            Text("$currentFps FPS", color = MutedText, fontSize = 9.sp, modifier = Modifier.align(Alignment.TopStart).padding(top = 66.dp, start = 18.dp))
        }

        if (state.gameOver) {
            Surface(
                modifier = Modifier.align(Alignment.Center).padding(24.dp).fillMaxWidth(),
                color = Panel,
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 6.dp
            ) {
                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (state.matchWon) "SÜRE TAMAMLANDI" else "OYUN BİTTİ", color = if (state.matchWon) Accent else Danger, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text(GameModeCatalog.byId(mods.selectedMode).name, color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Skorun: " + state.score, color = MainText, fontSize = 15.sp)
                    Text(
                        "Eleme: " + state.kills + "  •  Süre: " +
                            String.format("%02d:%02d", state.elapsedSeconds.toInt() / 60, state.elapsedSeconds.toInt() % 60),
                        color = MutedText,
                        fontSize = 12.sp
                    )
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
                AbilityButton(engine, BrawlerCatalog.byId(mods.selectedBrawler).abilityName, state.abilityCooldown, state.gameOver)
                FireButton(engine)
            }
        }
    }

    if (quickMenuOpen) {
        QuickMenuDialog(
            settings = mods,
            profiles = profiles,
            onChange = onChange,
            onClose = {
                quickMenuOpen = false
                engine.setPaused(false)
            },
            onLoadProfile = { profile ->
                ModConfigStore.loadProfile(context, profile)?.let(onChange)
            }
        )
    }
}

@Composable
private fun QuickMenuDialog(
    settings: ModSettings,
    profiles: List<String>,
    onChange: (ModSettings) -> Unit,
    onClose: () -> Unit,
    onLoadProfile: (String) -> Unit
) {
    Dialog(onDismissRequest = onClose) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Panel,
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ZUNO QUICK MENU", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text("Antrenman kontrolleri", color = MainText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    TextButton(onClick = onClose) { Text("KAPAT", color = Accent, fontWeight = FontWeight.Bold) }
                }
                Text(
                    "Mod: " + GameModeCatalog.byId(settings.selectedMode).name +
                        " • Arena: " + ArenaMapCatalog.byId(settings.selectedMap).name +
                        " • Yalnızca Zuno Brawl içindir.",
                    color = MutedText,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
                ModGroup(title = "HIZLI KONTROLLER") {
                    ModRow("Antrenman hedef yardımı", "En yakın botu otomatik hedefler", settings.autoAim) { onChange(settings.copy(autoAim = it)) }
                    ModRow("Hasar almama", "Yalnızca çevrimdışı antrenman", settings.trainingInvulnerable) { onChange(settings.copy(trainingInvulnerable = it)) }
                    ModRow("Vuruş alanları", "Karakter ve bot çarpışma alanları", settings.showHitboxes) { onChange(settings.copy(showHitboxes = it)) }
                    ModRow("Alternatif görünüm", "Seçili karakter rengini değiştirir", settings.alternateSkin) { onChange(settings.copy(alternateSkin = it)) }
                    ModRow("FPS göstergesi", "Performans bilgisini gösterir", settings.showFps) { onChange(settings.copy(showFps = it)) }
                }
                ModGroup(title = "BOT ZORLUĞU") {
                    Text(String.format("Çarpan: %.1fx", settings.botDifficulty), color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Slider(value = settings.botDifficulty, onValueChange = { onChange(settings.copy(botDifficulty = it)) }, valueRange = 0.5f..1.8f)
                }
                if (profiles.isNotEmpty()) {
                    ModGroup(title = "KAYITLI PROFİLLER") {
                        profiles.forEach { profile ->
                            TextButton(onClick = { onLoadProfile(profile) }, modifier = Modifier.fillMaxWidth()) {
                                Text(profile, color = MainText, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
                Button(onClick = onClose, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
                    Text("SAVAŞA DÖN", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun AbilityButton(engine: GameEngine, abilityName: String, cooldown: Float, gameOver: Boolean) {
    val ready = cooldown <= 0f && !gameOver
    Column(
        modifier = Modifier
            .size(width = 78.dp, height = 78.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (ready) Accent.copy(alpha = 0.95f) else PanelRaised)
            .border(1.dp, Accent.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
            .clickable(enabled = ready) { engine.triggerAbility() }
            .padding(5.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ÖZEL", color = if (ready) Ink else MutedText, fontSize = 9.sp, fontWeight = FontWeight.Black)
        Text(if (ready) "HAZIR" else String.format("%.1fs", cooldown), color = if (ready) Ink else MainText, fontSize = 14.sp, fontWeight = FontWeight.Black)
        Text(abilityName, color = if (ready) Ink else MutedText, fontSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun BrawlerScreen(settings: ModSettings, onChange: (ModSettings) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ZUNO ROSTER", color = MutedText, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("Savaşçını seç.", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text("Her karakterin kendine ait can, hız, saldırı ve özel yetenek değerleri var.", color = MutedText, fontSize = 12.sp, lineHeight = 18.sp)
        BrawlerCatalog.all.forEach { spec ->
            val selected = settings.selectedBrawler == spec.id
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, if (selected) Color(spec.accentArgb) else PanelRaised, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(56.dp).clip(CircleShape).background(Color(spec.accentArgb).copy(alpha = 0.18f)).border(2.dp, Color(spec.accentArgb), CircleShape), contentAlignment = Alignment.Center) {
                            Text(spec.name.take(1), color = Color(spec.accentArgb), fontSize = 26.sp, fontWeight = FontWeight.Black)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(spec.name, color = MainText, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(spec.role, color = Color(spec.accentArgb), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text(spec.description, color = MutedText, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        if (selected) Text("SEÇİLİ", color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrawlerStat("CAN", spec.maxHealth.toString())
                        BrawlerStat("HIZ", spec.moveSpeed.toInt().toString())
                        BrawlerStat("HASAR", spec.projectileDamage.toString())
                        BrawlerStat("ATIŞ", String.format("%.2fs", spec.fireInterval))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(spec.abilityName, color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Text(spec.abilityDescription, color = MutedText, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    Button(
                        onClick = { onChange(settings.copy(selectedBrawler = spec.id)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !selected,
                        colors = ButtonDefaults.buttonColors(containerColor = if (selected) PanelRaised else Accent, contentColor = if (selected) MutedText else Ink)
                    ) {
                        Text(if (selected) "SEÇİLİ KARAKTER" else "BU KARAKTERİ SEÇ", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.BrawlerStat(label: String, value: String) {
    Column(
        modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(PanelRaised).padding(horizontal = 7.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(label, color = MutedText, fontSize = 7.sp, fontWeight = FontWeight.Bold)
        Text(value, color = MainText, fontSize = 12.sp, fontWeight = FontWeight.Black)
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
        Text("Aktif oyun modu: " + GameModeCatalog.byId(settings.selectedMode).name, color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Aktif arena: " + ArenaMapCatalog.byId(settings.selectedMap).name, color = MutedText, fontSize = 11.sp)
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
        TextButton(
            onClick = {
                val defaults = ModConfigStore.reset(context)
                onChange(defaults)
                profileMessage = "Aktif ayarlar varsayılana döndürüldü; kayıtlı profiller korundu."
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("AKTİF AYARLARI SIFIRLA", color = Danger, fontWeight = FontWeight.Bold)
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
    val context = LocalContext.current
    val stats = remember(context) { MatchHistoryStore.load(context) }
    val selectedBrawler = BrawlerCatalog.byId(ModConfigStore.load(context).selectedBrawler)
    Column(
        modifier = Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(20.dp),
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
                    Text("Seçili: " + selectedBrawler.name + " / " + selectedBrawler.role, color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Mod: " + GameModeCatalog.byId(ModConfigStore.load(context).selectedMode).name, color = MutedText, fontSize = 10.sp)
                    Text("Arena: " + ArenaMapCatalog.byId(ModConfigStore.load(context).selectedMap).name, color = MutedText, fontSize = 10.sp)
                }
            }
        }
        Text("MAÇ İSTATİSTİKLERİ", color = MutedText, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileStat("Maç", stats.matchesPlayed.toString())
            ProfileStat("En iyi skor", stats.bestScore.toString())
            ProfileStat("Eleme", stats.totalEliminations.toString())
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("TOPLAM ANTRENMAN", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                val hours = stats.totalSeconds / 3600
                val minutes = (stats.totalSeconds % 3600) / 60
                Text(hours.toString() + "s " + minutes.toString() + "dk", color = MainText, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("Kaydedilen maç süresi. İstatistikler bu cihazda saklanır.", color = MutedText, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("HESAP VE ÇEVRİMİÇİ SİSTEM", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Bu sürümde çevrimiçi hesap, eşleştirme veya çok oyunculu sunucu henüz yok. Bunlar bağımsız sunucu, güvenli oturum ve sunucu taraflı oyun doğrulamasıyla tamamlanmalı.", color = MutedText, fontSize = 12.sp, lineHeight = 18.sp)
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
