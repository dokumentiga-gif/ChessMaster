package com.dokumentiga.chessmaster.ui

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.SystemClock
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext
import com.dokumentiga.chessmaster.chess.Square
import com.dokumentiga.chessmaster.chess.Side
import com.dokumentiga.chessmaster.chess.Position
import com.dokumentiga.chessmaster.chess.PieceType
import com.dokumentiga.chessmaster.chess.Move
import com.dokumentiga.chessmaster.chess.GameStatus
import com.dokumentiga.chessmaster.chess.ChessEngine
import com.dokumentiga.chessmaster.chess.ChessAi
import com.dokumentiga.chessmaster.chess.AiDifficulty
import com.dokumentiga.chessmaster.chess.Fen
import com.dokumentiga.chessmaster.chess.GameArchive
import com.dokumentiga.chessmaster.chess.GameArchiveRepository
import com.dokumentiga.chessmaster.chess.GameReplay
import com.dokumentiga.chessmaster.chess.GameAnalyzer
import com.dokumentiga.chessmaster.chess.GameAnalysisReport
import com.dokumentiga.chessmaster.chess.PgnExporter
import com.dokumentiga.chessmaster.chess.PgnMetadata
import com.dokumentiga.chessmaster.chess.ChessPuzzleCatalog
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.util.UUID

private enum class BoardPalette(val label: String, val light: Color, val dark: Color) {
    CLASSIC("Biru klasik", Color(0xFFF4F8FF), Color(0xFF6B91C8)),
    GREEN("Hijau", Color(0xFFEEEED2), Color(0xFF769656)),
    WOOD("Kayu", Color(0xFFF0D9B5), Color(0xFFB58863))
}

private enum class ClockPreset(val minutes: Int) {
    THREE(3), FIVE(5), TEN(10), FIFTEEN(15);
    val durationMs: Long get() = minutes * 60_000L
}

private fun formatClock(milliseconds: Long): String {
    val seconds = (milliseconds.coerceAtLeast(0L) + 999L) / 1000L
    return "%d:%02d".format(seconds / 60L, seconds % 60L)
}

private enum class AppDestination(val label: String) {
    HOME("Beranda"),
    PLAY("Main"),
    TRAINING("Latihan"),
    HISTORY("Riwayat"),
    SETTINGS("Pengaturan")
}

@Composable
fun ChessMasterApp() {
    val context = LocalContext.current
    val settings = remember(context) { context.getSharedPreferences("chessmaster_settings", Context.MODE_PRIVATE) }
    var settingsLoaded by remember { mutableStateOf(false) }
    var darkTheme by rememberSaveable { mutableStateOf(false) }
    var boardPalette by rememberSaveable { mutableStateOf(BoardPalette.CLASSIC) }
    var whiteAtBottom by rememberSaveable { mutableStateOf(true) }
    var preferredDifficulty by rememberSaveable { mutableStateOf(AiDifficulty.MEDIUM) }
    var moveSoundEnabled by rememberSaveable { mutableStateOf(true) }
    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    LaunchedEffect(Unit) {
        darkTheme = settings.getBoolean("dark_theme", false)
        boardPalette = BoardPalette.values().firstOrNull { it.name == settings.getString("board_palette", null) } ?: BoardPalette.CLASSIC
        whiteAtBottom = settings.getBoolean("white_at_bottom", true)
        preferredDifficulty = AiDifficulty.values().firstOrNull { it.name == settings.getString("preferred_difficulty", null) } ?: AiDifficulty.MEDIUM
        moveSoundEnabled = settings.getBoolean("move_sound_enabled", true)
        settingsLoaded = true
    }
    LaunchedEffect(darkTheme, boardPalette, whiteAtBottom, preferredDifficulty, moveSoundEnabled, settingsLoaded) {
        if (settingsLoaded) settings.edit()
            .putBoolean("dark_theme", darkTheme)
            .putString("board_palette", boardPalette.name)
            .putBoolean("white_at_bottom", whiteAtBottom)
            .putString("preferred_difficulty", preferredDifficulty.name)
            .putBoolean("move_sound_enabled", moveSoundEnabled)
            .apply()
    }

    BackHandler(enabled = destination != AppDestination.HOME) {
        destination = AppDestination.HOME
    }

    com.dokumentiga.chessmaster.ui.theme.ChessMasterTheme(darkTheme = darkTheme) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = destination == AppDestination.HOME,
                    onClick = { destination = AppDestination.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = destination == AppDestination.PLAY,
                    onClick = { destination = AppDestination.PLAY },
                    icon = { Icon(Icons.Default.SportsEsports, contentDescription = null) },
                    label = { Text("Main") }
                )
                NavigationBarItem(
                    selected = destination == AppDestination.TRAINING,
                    onClick = { destination = AppDestination.TRAINING },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                    label = { Text("Latihan") }
                )
                NavigationBarItem(
                    selected = destination == AppDestination.HISTORY,
                    onClick = { destination = AppDestination.HISTORY },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Riwayat") }
                )
                NavigationBarItem(
                    selected = destination == AppDestination.SETTINGS,
                    onClick = { destination = AppDestination.SETTINGS },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Setelan") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (destination) {
                AppDestination.HOME -> HomeScreen(
                    onPlay = { destination = AppDestination.PLAY },
                    onTraining = { destination = AppDestination.TRAINING }
                )
                AppDestination.PLAY -> PlayScreen(preferredDifficulty, boardPalette, whiteAtBottom, moveSoundEnabled)
                AppDestination.TRAINING -> TrainingScreen(boardPalette, whiteAtBottom)
                AppDestination.HISTORY -> HistoryScreen()
                AppDestination.SETTINGS -> SettingsScreen(
                    darkTheme, { darkTheme = it }, boardPalette, { boardPalette = it },
                    whiteAtBottom, { whiteAtBottom = it }, preferredDifficulty, { preferredDifficulty = it },
                    moveSoundEnabled, { moveSoundEnabled = it }
                )
            }
        }
    }
    }
}


@Composable
private fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    boardPalette: BoardPalette,
    onBoardPaletteChange: (BoardPalette) -> Unit,
    whiteAtBottom: Boolean,
    onWhiteAtBottomChange: (Boolean) -> Unit,
    difficulty: AiDifficulty,
    onDifficultyChange: (AiDifficulty) -> Unit,
    moveSoundEnabled: Boolean,
    onMoveSoundChange: (Boolean) -> Unit
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tema aplikasi", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!darkTheme) Button(onClick = { onDarkThemeChange(false) }, modifier = Modifier.weight(1f)) { Text("Terang") } else OutlinedButton(onClick = { onDarkThemeChange(false) }, modifier = Modifier.weight(1f)) { Text("Terang") }
                    if (darkTheme) Button(onClick = { onDarkThemeChange(true) }, modifier = Modifier.weight(1f)) { Text("Gelap") } else OutlinedButton(onClick = { onDarkThemeChange(true) }, modifier = Modifier.weight(1f)) { Text("Gelap") }
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Warna papan", fontWeight = FontWeight.Bold)
                BoardPalette.values().forEach { palette ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { onBoardPaletteChange(palette) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.size(width = 48.dp, height = 24.dp).clip(RoundedCornerShape(4.dp))) {
                                Box(Modifier.weight(1f).fillMaxSize().background(palette.light))
                                Box(Modifier.weight(1f).fillMaxSize().background(palette.dark))
                            }
                            Text(palette.label)
                        }
                        if (boardPalette == palette) Text("Dipilih", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
                Text("Orientasi papan", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (whiteAtBottom) Button(onClick = { onWhiteAtBottomChange(true) }, modifier = Modifier.weight(1f)) { Text("Putih di bawah") } else OutlinedButton(onClick = { onWhiteAtBottomChange(true) }, modifier = Modifier.weight(1f)) { Text("Putih di bawah") }
                    if (!whiteAtBottom) Button(onClick = { onWhiteAtBottomChange(false) }, modifier = Modifier.weight(1f)) { Text("Hitam di bawah") } else OutlinedButton(onClick = { onWhiteAtBottomChange(false) }, modifier = Modifier.weight(1f)) { Text("Hitam di bawah") }
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Level komputer untuk permainan baru", fontWeight = FontWeight.Bold)
                AiDifficulty.values().forEach { level ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { onDifficultyChange(level) }.padding(vertical = 8.dp, horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(level.label)
                        if (difficulty == level) Text("Dipilih", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Suara permainan", fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (moveSoundEnabled) "Suara langkah aktif" else "Suara langkah nonaktif")
                    if (moveSoundEnabled) Button(onClick = { onMoveSoundChange(false) }) { Text("Matikan") }
                    else OutlinedButton(onClick = { onMoveSoundChange(true) }) { Text("Nyalakan") }
                }
            }
        }
        Text("Pengaturan tersimpan otomatis di perangkat.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HomeScreen(onPlay: () -> Unit, onTraining: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("♞", color = MaterialTheme.colorScheme.onPrimary, fontSize = 30.sp)
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text("CHESSMASTER", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("Catur offline • Asah strategi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Siap mengasah strategi?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Satu langkah cerdas bisa mengubah seluruh permainan.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("TANTANG KOMPUTER", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Main kapan saja.\nTanpa internet.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Latih kemampuanmu melawan lawan komputer langsung dari perangkat.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onPlay, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 15.dp)) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null)
                    Text("  Mulai bermain")
                }
            }
        }

        Text("JELAJAHI", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction(
                modifier = Modifier.weight(1f),
                title = "Belajar catur",
                subtitle = "Dasar dan strategi",
                symbol = "♟",
                onClick = onTraining
            )
            QuickAction(
                modifier = Modifier.weight(1f),
                title = "Mode offline",
                subtitle = "Siap tanpa jaringan",
                symbol = "◉",
                onClick = onPlay
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            "DIBUAT UNTUK PECINTA CATUR",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
            letterSpacing = 1.4.sp
        )
    }
}

@Composable
private fun ClockDisplay(label: String, remainingMs: Long, active: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                formatClock(remainingMs),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (remainingMs <= 10_000L) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QuickAction(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    symbol: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(symbol, fontSize = 26.sp, color = MaterialTheme.colorScheme.primary)
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PlayScreen(initialDifficulty: AiDifficulty, boardPalette: BoardPalette, whiteAtBottom: Boolean, moveSoundEnabled: Boolean) {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("chessmaster_session", Context.MODE_PRIVATE) }
    val archiveScope = rememberCoroutineScope()
    var position by remember { mutableStateOf(Position.initial()) }
    val history = remember { mutableStateListOf<Position>() }
    val redoTurns = remember { mutableStateListOf<List<String>>() }
    val toneGenerator = remember(context) { ToneGenerator(AudioManager.STREAM_MUSIC, 35) }
    DisposableEffect(toneGenerator) { onDispose { toneGenerator.release() } }
    var sessionRestored by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var promotionChoices by remember { mutableStateOf<List<Move>>(emptyList()) }
    var isThinking by remember { mutableStateOf(false) }
    var difficulty by rememberSaveable { mutableStateOf(initialDifficulty) }
    LaunchedEffect(initialDifficulty) { difficulty = initialDifficulty }
    var clockPreset by rememberSaveable { mutableStateOf(ClockPreset.FIVE) }
    var whiteTimeMs by rememberSaveable { mutableStateOf(ClockPreset.FIVE.durationMs) }
    var blackTimeMs by rememberSaveable { mutableStateOf(ClockPreset.FIVE.durationMs) }
    var clockStarted by rememberSaveable { mutableStateOf(false) }
    var clockExpired by rememberSaveable { mutableStateOf(false) }
    val playedMoves = remember { mutableStateListOf<String>() }
    var initialFen by remember { mutableStateOf(Fen.write(Position.initial())) }
    var gameId by rememberSaveable { mutableStateOf(System.currentTimeMillis().toString()) }
    var isAppForeground by remember { mutableStateOf(true) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> isAppForeground = true
                Lifecycle.Event.ON_STOP -> isAppForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        isAppForeground = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        val savedFen = preferences.getString("position_fen", null)
        initialFen = preferences.getString("initial_fen", Fen.write(Position.initial())) ?: Fen.write(Position.initial())
        gameId = preferences.getString("game_id", gameId) ?: gameId
        preferences.getString("moves_uci", "").orEmpty().split(",").filter { it.isNotBlank() }.forEach { playedMoves.add(it) }
        if (savedFen != null) {
            runCatching { com.dokumentiga.chessmaster.chess.Fen.parse(savedFen) }.onSuccess { position = it }
            preferences.getString("history_fen", "").orEmpty().split("\n").filter { it.isNotBlank() }.forEach { fen ->
                runCatching { com.dokumentiga.chessmaster.chess.Fen.parse(fen) }.onSuccess { history.add(it) }
            }
        }
        if (playedMoves.isNotEmpty()) {
            preferences.getString("difficulty", null)?.let { saved ->
                AiDifficulty.values().firstOrNull { it.name == saved }?.let { difficulty = it }
            }
        } else {
            difficulty = initialDifficulty
        }
        preferences.getString("clock_preset", null)?.let { saved ->
            ClockPreset.values().firstOrNull { it.name == saved }?.let { clockPreset = it }
        }
        whiteTimeMs = preferences.getLong("white_time_ms", clockPreset.durationMs)
        blackTimeMs = preferences.getLong("black_time_ms", clockPreset.durationMs)
        clockStarted = preferences.getBoolean("clock_started", false)
        clockExpired = preferences.getBoolean("clock_expired", false)
        sessionRestored = true
    }

    val historySnapshot = history.map { Fen.write(it) }
    val movesSnapshot = playedMoves.toList()
    LaunchedEffect(position, historySnapshot, movesSnapshot, initialFen, gameId, difficulty, clockPreset, whiteTimeMs, blackTimeMs, clockStarted, clockExpired, sessionRestored) {
        if (sessionRestored) {
            preferences.edit()
                .putString("position_fen", Fen.write(position))
                .putString("initial_fen", initialFen)
                .putString("moves_uci", movesSnapshot.joinToString(","))
                .putString("game_id", gameId)
                .putString("history_fen", historySnapshot.joinToString("\n"))
                .putString("difficulty", difficulty.name)
                .putString("clock_preset", clockPreset.name)
                .putLong("white_time_ms", whiteTimeMs)
                .putLong("black_time_ms", blackTimeMs)
                .putBoolean("clock_started", clockStarted)
                .putBoolean("clock_expired", clockExpired)
                .apply()
        }
    }
    val selectedSquare = selectedIndex?.let { Square(it) }
    val movesFromSelection = selectedSquare?.let { ChessEngine.legalMovesFrom(position, it) }.orEmpty()
    val legalTargets = movesFromSelection.map { it.to.index }.toSet()
    val status = remember(position) { ChessEngine.status(position) }
    val gameFinished = status !in listOf(GameStatus.PLAYING, GameStatus.CHECK)
    val lastMove = playedMoves.lastOrNull()?.let { uci ->
        runCatching { Square.parse(uci.substring(0, 2)) to Square.parse(uci.substring(2, 4)) }.getOrNull()
    }
    val checkedKingIndex = if (status == GameStatus.CHECK) position.board.indexOfFirst { it == com.dokumentiga.chessmaster.chess.Piece(position.sideToMove, PieceType.KING) } else -1

    LaunchedEffect(position.sideToMove, clockStarted, clockExpired, gameFinished, sessionRestored, isAppForeground) {
        if (sessionRestored && isAppForeground && clockStarted && !clockExpired && !gameFinished) {
            var lastTick = SystemClock.elapsedRealtime()
            while (true) {
                delay(200L)
                val now = SystemClock.elapsedRealtime()
                val elapsed = (now - lastTick).coerceAtLeast(0L)
                lastTick = now
                if (position.sideToMove == Side.WHITE) {
                    whiteTimeMs = (whiteTimeMs - elapsed).coerceAtLeast(0L)
                    if (whiteTimeMs == 0L) clockExpired = true
                } else {
                    blackTimeMs = (blackTimeMs - elapsed).coerceAtLeast(0L)
                    if (blackTimeMs == 0L) clockExpired = true
                }
                if (clockExpired) break
            }
        }
    }

    LaunchedEffect(position, difficulty) {
        if (sessionRestored && !clockExpired && position.sideToMove == Side.BLACK && status in listOf(GameStatus.PLAYING, GameStatus.CHECK)) {
            isThinking = true
            val snapshot = position
            val result = withContext(Dispatchers.Default) { ChessAi.chooseMove(snapshot, difficulty) }
            if (position == snapshot && !clockExpired && result.move != null) {
                history.add(position)
                playedMoves.add(result.move.toString())
                position = ChessEngine.play(position, result.move)
                if (moveSoundEnabled) toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 85)
            }
            isThinking = false
        }
    }

    LaunchedEffect(position, clockExpired, sessionRestored, movesSnapshot, gameId) {
        if (sessionRestored && movesSnapshot.isNotEmpty()) {
            val finalStatus = ChessEngine.status(position)
            val finished = clockExpired || finalStatus !in listOf(GameStatus.PLAYING, GameStatus.CHECK)
            val alreadyArchived = preferences.getString("archived_game_id", null) == gameId
            if (finished && !alreadyArchived) {
                val result = when {
                    clockExpired -> if (position.sideToMove == Side.WHITE) "0-1" else "1-0"
                    finalStatus == GameStatus.CHECKMATE -> if (position.sideToMove == Side.WHITE) "0-1" else "1-0"
                    else -> "1/2-1/2"
                }
                val termination = when {
                    clockExpired -> "time forfeit"
                    finalStatus == GameStatus.CHECKMATE -> "checkmate"
                    finalStatus == GameStatus.STALEMATE -> "stalemate"
                    finalStatus == GameStatus.DRAW_FIFTY_MOVE -> "draw by 50-move rule"
                    else -> "draw by insufficient material"
                }
                val playedAt = System.currentTimeMillis()
                val date = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date(playedAt))
                val pgn = runCatching {
                    PgnExporter.export(
                        Fen.parse(initialFen),
                        movesSnapshot,
                        PgnMetadata(date = date, result = result, termination = termination)
                    )
                }.getOrElse { "" }
                if (pgn.isNotBlank()) {
                    val completedArchive = GameArchive(
                        id = gameId,
                        playedAt = playedAt,
                        result = result,
                        termination = termination,
                        moveCount = movesSnapshot.size,
                        pgn = pgn,
                        finalFen = Fen.write(position),
                        initialFen = initialFen,
                        movesUci = movesSnapshot,
                        difficulty = difficulty.label,
                        clockMinutes = clockPreset.minutes
                    )
                    archiveScope.launch {
                        runCatching { GameArchiveRepository.add(context, completedArchive) }
                            .onSuccess { preferences.edit().putString("archived_game_id", completedArchive.id).apply() }
                    }
                }
            }
        }
    }

    fun applyMove(move: Move) {
        if (clockExpired) return
        if (!clockStarted) clockStarted = true
        history.add(position)
        playedMoves.add(move.toString())
        redoTurns.clear()
        position = ChessEngine.play(position, move)
        if (moveSoundEnabled) toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 85)
        selectedIndex = null
        promotionChoices = emptyList()
    }

    fun resetGame() {
        position = Position.initial()
        history.clear()
        redoTurns.clear()
        playedMoves.clear()
        initialFen = Fen.write(Position.initial())
        gameId = System.currentTimeMillis().toString()
        selectedIndex = null
        promotionChoices = emptyList()
        clockStarted = false
        clockExpired = false
        whiteTimeMs = clockPreset.durationMs
        blackTimeMs = clockPreset.durationMs
    }

    fun chooseClockPreset(preset: ClockPreset) {
        clockPreset = preset
        whiteTimeMs = preset.durationMs
        blackTimeMs = preset.durationMs
        clockStarted = false
        clockExpired = false
    }

    val statusText = if (clockExpired) {
        if (position.sideToMove == Side.WHITE) "Waktu habis! Hitam menang." else "Waktu habis! Putih menang."
    } else when (status) {
        GameStatus.PLAYING -> if (position.sideToMove == Side.WHITE) "Giliran Putih" else "Giliran Hitam"
        GameStatus.CHECK -> if (position.sideToMove == Side.WHITE) "Raja Putih sedang skak!" else "Raja Hitam sedang skak!"
        GameStatus.CHECKMATE -> if (position.sideToMove == Side.WHITE) "Skakmat! Hitam menang." else "Skakmat! Putih menang."
        GameStatus.STALEMATE -> "Remis — posisi pat."
        GameStatus.DRAW_FIFTY_MOVE -> "Remis — aturan 50 langkah."
        GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Remis — materi tidak cukup."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Permainan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Lawan komputer • Offline", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                if (clockExpired) statusText else if (isThinking) "Komputer berpikir…" else statusText,
                color = if (clockExpired || status == GameStatus.CHECK || status == GameStatus.CHECKMATE) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Komputer: ${difficulty.label}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            TextButton(onClick = { difficulty = AiDifficulty.values()[(difficulty.ordinal + 1) % AiDifficulty.values().size] }, enabled = !isThinking) { Text("Ganti level") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("WAKTU", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            ClockPreset.values().forEach { preset ->
                if (clockPreset == preset) {
                    Button(
                        onClick = { chooseClockPreset(preset) },
                        enabled = !clockStarted && !isThinking,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) { Text("${preset.minutes} mnt") }
                } else {
                    TextButton(
                        onClick = { chooseClockPreset(preset) },
                        enabled = !clockStarted && !isThinking
                    ) { Text("${preset.minutes}") }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClockDisplay("HITAM • KOMPUTER", blackTimeMs, position.sideToMove == Side.BLACK && clockStarted && !clockExpired)
            ClockDisplay("PUTIH • KAMU", whiteTimeMs, position.sideToMove == Side.WHITE && clockStarted && !clockExpired)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("HITAM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
        ) {
            for (rank in if (whiteAtBottom) 7 downTo 0 else 0..7) {
                Row(modifier = Modifier.weight(1f)) {
                    for (file in if (whiteAtBottom) 0..7 else 7 downTo 0) {
                        val square = Square(rank * 8 + file)
                        val piece = position[square]
                        val isLight = (rank + file) % 2 == 0
                        val isSelected = selectedIndex == square.index
                        val isTarget = square.index in legalTargets
                        val isLastMove = lastMove?.let { square == it.first || square == it.second } == true
                        val isCheckedKing = square.index == checkedKingIndex
                        val targetSquareColor = when {
                            isSelected -> Color(0xFFFFD66B)
                            isCheckedKing -> Color(0xFFE57373)
                            isLastMove -> Color(0xFFFFE082)
                            isLight -> boardPalette.light
                            else -> boardPalette.dark
                        }
                        val squareColor by animateColorAsState(targetValue = targetSquareColor, animationSpec = tween(180), label = "square-highlight")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(squareColor)
                                .clickable {
                                    if (promotionChoices.isNotEmpty() || isThinking || clockExpired || position.sideToMove != Side.WHITE || gameFinished) return@clickable
                                    val selected = selectedIndex
                                    val candidates = if (selected != null) {
                                        ChessEngine.legalMovesFrom(position, Square(selected))
                                            .filter { it.to == square }
                                    } else emptyList()

                                    if (candidates.isNotEmpty()) {
                                        if (candidates.any { it.promotion != null }) {
                                            promotionChoices = candidates
                                        } else {
                                            applyMove(candidates.first())
                                        }
                                    } else if (piece?.side == position.sideToMove && status !in listOf(
                                            GameStatus.CHECKMATE,
                                            GameStatus.STALEMATE,
                                            GameStatus.DRAW_FIFTY_MOVE,
                                            GameStatus.DRAW_INSUFFICIENT_MATERIAL
                                        )) {
                                        selectedIndex = square.index
                                    } else {
                                        selectedIndex = null
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTarget && piece == null) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF2766A8).copy(alpha = 0.55f))
                                )
                            }
                            if (isTarget && piece != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFF1B5EAA).copy(alpha = 0.22f))
                                )
                            }
                            if (piece != null) {
                                val symbol = when (piece.type) {
                                    PieceType.KING -> if (piece.side == Side.WHITE) "♔" else "♚"
                                    PieceType.QUEEN -> if (piece.side == Side.WHITE) "♕" else "♛"
                                    PieceType.ROOK -> if (piece.side == Side.WHITE) "♖" else "♜"
                                    PieceType.BISHOP -> if (piece.side == Side.WHITE) "♗" else "♝"
                                    PieceType.KNIGHT -> if (piece.side == Side.WHITE) "♘" else "♞"
                                    PieceType.PAWN -> if (piece.side == Side.WHITE) "♙" else "♟"
                                }
                                AnimatedContent(
                                    targetState = piece,
                                    transitionSpec = {
                                        (fadeIn(tween(130)) + scaleIn(initialScale = 0.82f, animationSpec = tween(130))) togetherWith fadeOut(tween(90))
                                    },
                                    label = "piece-transition"
                                ) { animatedPiece ->
                                    val animatedSymbol = when (animatedPiece.type) {
                                        PieceType.KING -> if (animatedPiece.side == Side.WHITE) "♔" else "♚"
                                        PieceType.QUEEN -> if (animatedPiece.side == Side.WHITE) "♕" else "♛"
                                        PieceType.ROOK -> if (animatedPiece.side == Side.WHITE) "♖" else "♜"
                                        PieceType.BISHOP -> if (animatedPiece.side == Side.WHITE) "♗" else "♝"
                                        PieceType.KNIGHT -> if (animatedPiece.side == Side.WHITE) "♘" else "♞"
                                        PieceType.PAWN -> if (animatedPiece.side == Side.WHITE) "♙" else "♟"
                                    }
                                    Text(animatedSymbol, fontSize = 30.sp, color = if (animatedPiece.side == Side.WHITE) Color(0xFF1565C0) else Color(0xFF17263A), fontWeight = FontWeight.Bold)
                                }
                            }
                            if (file == 0) {
                                Text(
                                    (rank + 1).toString(),
                                    modifier = Modifier.align(Alignment.TopStart).padding(2.dp),
                                    fontSize = 9.sp,
                                    color = if (isLight) Color(0xFF45617F) else Color.White
                                )
                            }
                            if (rank == 0) {
                                Text(
                                    ('a'.code + file).toChar().toString(),
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp),
                                    fontSize = 9.sp,
                                    color = if (isLight) Color(0xFF45617F) else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text("PUTIH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }

        Text(
            "Sesi tersimpan otomatis di perangkat • Ketuk bidak lalu kotak tujuan.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (history.isNotEmpty()) {
                        val count = if (history.size >= 2 && playedMoves.size >= 2) 2 else 1
                        val removed = playedMoves.takeLast(count)
                        redoTurns.add(removed)
                        repeat(count) {
                            position = history.removeAt(history.lastIndex)
                            if (playedMoves.isNotEmpty()) playedMoves.removeAt(playedMoves.lastIndex)
                        }
                        selectedIndex = null
                        promotionChoices = emptyList()
                        clockExpired = false
                    }
                },
                enabled = history.isNotEmpty() && !isThinking && !clockExpired,
                modifier = Modifier.weight(1f)
            ) { Text("Urungkan") }
            OutlinedButton(
                onClick = {
                    if (redoTurns.isNotEmpty()) {
                        val movesToRestore = redoTurns.removeAt(redoTurns.lastIndex)
                        movesToRestore.forEach { uci ->
                            val move = ChessEngine.legalMoves(position).firstOrNull { it.toString() == uci }
                            if (move != null) {
                                history.add(position)
                                playedMoves.add(uci)
                                position = ChessEngine.play(position, move)
                            }
                        }
                    }
                },
                enabled = redoTurns.isNotEmpty() && !isThinking && !clockExpired,
                modifier = Modifier.weight(1f)
            ) { Text("Ulangi") }
            Button(onClick = { resetGame() }, enabled = !isThinking, modifier = Modifier.weight(1f)) {
                Text("Permainan baru")
            }
        }
    }

    if (promotionChoices.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { promotionChoices = emptyList(); selectedIndex = null },
            title = { Text("Pilih promosi pion") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    promotionChoices.forEach { move ->
                        val symbol = when (move.promotion) {
                            PieceType.QUEEN -> "♕"
                            PieceType.ROOK -> "♖"
                            PieceType.BISHOP -> "♗"
                            PieceType.KNIGHT -> "♘"
                            else -> ""
                        }
                        TextButton(onClick = { applyMove(move) }) {
                            Text(symbol, fontSize = 28.sp)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun HistoryScreen() {
    val context = LocalContext.current
    var archives by remember { mutableStateOf<List<GameArchive>>(emptyList()) }
    LaunchedEffect(Unit) {
        runCatching { GameArchiveRepository.load(context) }.onSuccess { archives = it }
    }
    var selectedArchive by remember { mutableStateOf<GameArchive?>(null) }
    var deleteTarget by remember { mutableStateOf<GameArchive?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var archiveFilter by rememberSaveable { mutableStateOf("Semua") }
    var replayArchive by remember { mutableStateOf<GameArchive?>(null) }
    var analysisArchive by remember { mutableStateOf<GameArchive?>(null) }
    var pendingPgn by remember { mutableStateOf<String?>(null) }
    var importMessage by remember { mutableStateOf<String?>(null) }
    var importing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val visibleArchives = archives.filter { archive ->
        val matchesSearch = searchQuery.isBlank() ||
            listOf(archive.result, archive.termination, archive.difficulty, archive.pgn)
                .any { it.contains(searchQuery, ignoreCase = true) }
        val matchesFilter = when (archiveFilter) {
            "Komputer" -> archive.difficulty != "PGN"
            "Impor PGN" -> archive.difficulty == "PGN"
            else -> true
        }
        matchesSearch && matchesFilter
    }
    fun refreshArchives() {
        scope.launch {
            runCatching { GameArchiveRepository.load(context) }.onSuccess { archives = it }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                importing = true
                val outcome = withContext(Dispatchers.IO) {
                    runCatching {
                        val pgnText = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("File tidak dapat dibaca.")
                        require(pgnText.length <= 5 * 1024 * 1024) { "Ukuran PGN melebihi batas 5 MB." }
                        val parsed = withContext(Dispatchers.Default) { com.dokumentiga.chessmaster.chess.PgnImporter.import(pgnText) }
                        val dateText = parsed.tags["Date"].orEmpty()
                        val playedAt = runCatching { SimpleDateFormat("yyyy.MM.dd", Locale.US).parse(dateText)?.time }.getOrNull()
                            ?: System.currentTimeMillis()
                        val archive = GameArchive(
                            id = UUID.randomUUID().toString(),
                            playedAt = playedAt,
                            result = parsed.result,
                            termination = parsed.tags["Termination"] ?: "Diimpor dari file PGN",
                            moveCount = parsed.movesUci.size,
                            pgn = pgnText,
                            finalFen = Fen.write(parsed.finalPosition),
                            difficulty = "PGN",
                            initialFen = Fen.write(parsed.initialPosition),
                            movesUci = parsed.movesUci,
                            clockMinutes = 0
                        )
                        GameArchiveRepository.add(context, archive)
                        archive
                    }
                }
                outcome.onSuccess { archive ->
                    archives = GameArchiveRepository.load(context)
                    importMessage = "PGN berhasil diimpor: " + archive.movesUci.size + " setengah-langkah."
                }.onFailure { error ->
                    importMessage = "Impor gagal: " + (error.message ?: "Format PGN tidak valid.")
                }
                importing = false
            }
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/x-chess-pgn")
    ) { uri ->
        val content = pendingPgn
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(content.toByteArray(Charsets.UTF_8))
                }
            }
        }
        pendingPgn = null
    }

    if (analysisArchive != null) {
        AnalysisScreen(
            archive = analysisArchive!!,
            onBack = { analysisArchive = null }
        )
    } else if (replayArchive != null) {
        ReplayScreen(
            archive = replayArchive!!,
            onBack = { replayArchive = null }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Riwayat Pertandingan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { importLauncher.launch(arrayOf("application/x-chess-pgn", "application/octet-stream", "text/plain")) }, enabled = !importing) { Text(if (importing) "Mengimpor…" else "Impor PGN") }
            Text(
                "Hingga 5.000 pertandingan terbaru disimpan di database lokal. File PGN dapat diimpor tanpa internet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari hasil, level, atau notasi PGN") },
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Semua", "Komputer", "Impor PGN").forEach { filter ->
                    if (archiveFilter == filter) {
                        Button(onClick = { archiveFilter = filter }) { Text(filter) }
                    } else {
                        OutlinedButton(onClick = { archiveFilter = filter }) { Text(filter) }
                    }
                }
            }
            if (archives.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { confirmDeleteAll = true }) { Text("Hapus semua arsip") }
                }
            }
            if (archives.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("♟", fontSize = 42.sp, color = MaterialTheme.colorScheme.primary)
                        Text("Belum ada pertandingan selesai", fontWeight = FontWeight.Bold)
                        Text("Mainkan pertandingan atau impor file PGN untuk mengisi arsip.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                if (visibleArchives.isEmpty()) {
                    Text("Tidak ada pertandingan yang cocok dengan pencarian atau filter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(visibleArchives, key = { it.id }) { archive ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (archive.difficulty == "PGN") "Pertandingan impor" else "Pemain vs ChessMaster", fontWeight = FontWeight.Bold)
                                    Text(archive.result, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date(archive.playedAt)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    if (archive.difficulty == "PGN") "${archive.moveCount} setengah-langkah • Impor PGN" else "${archive.moveCount} langkah bidak • AI ${archive.difficulty} • ${archive.clockMinutes} menit",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(archive.termination, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val replayAvailable = archive.initialFen.isNotBlank() && archive.movesUci.size == archive.moveCount
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { selectedArchive = archive }) { Text("Detail") }
                                        Button(onClick = { replayArchive = archive }, enabled = replayAvailable) { Text("Replay") }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { analysisArchive = archive }, enabled = replayAvailable) { Text("Analisis") }
                                        OutlinedButton(onClick = {
                                            pendingPgn = archive.pgn
                                            exportLauncher.launch("ChessMaster-${archive.playedAt}.pgn")
                                        }) { Text("Ekspor PGN") }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, "ChessMaster PGN")
                                                putExtra(Intent.EXTRA_TEXT, archive.pgn)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan PGN"))
                                        }) { Text("Bagikan PGN") }
                                        TextButton(onClick = { deleteTarget = archive }) {
                                            Text("Hapus pertandingan", color = MaterialTheme.colorScheme.error)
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

    deleteTarget?.let { archive ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus pertandingan?") },
            text = { Text("Arsip tanggal ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(archive.playedAt))} akan dihapus dari perangkat.") },
            confirmButton = {
                TextButton(onClick = {
                    val id = archive.id
                    deleteTarget = null
                    scope.launch {
                        runCatching { GameArchiveRepository.delete(context, id) }
                            .onSuccess { refreshArchives() }
                            .onFailure { importMessage = "Gagal menghapus arsip: ${it.message}" }
                    }
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text("Hapus semua arsip?") },
            text = { Text("Semua pertandingan tersimpan di perangkat akan dihapus. Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDeleteAll = false
                    scope.launch {
                        runCatching { GameArchiveRepository.deleteAll(context) }
                            .onSuccess { archives = emptyList() }
                            .onFailure { importMessage = "Gagal menghapus arsip: ${it.message}" }
                    }
                }) { Text("Hapus semua", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteAll = false }) { Text("Batal") } }
        )
    }

    importMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { importMessage = null },
            title = { Text("Impor PGN") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { importMessage = null }) { Text("Tutup") } }
        )
    }

    selectedArchive?.let { archive ->
        AlertDialog(
            onDismissRequest = { selectedArchive = null },
            title = { Text("Detail pertandingan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Hasil: ${archive.result}")
                    Text("Jumlah setengah-langkah: ${archive.moveCount}")
                    Text("FEN akhir:", fontWeight = FontWeight.Bold)
                    Text(archive.finalFen, style = MaterialTheme.typography.bodySmall)
                    Text("PGN:", fontWeight = FontWeight.Bold)
                    Text(archive.pgn, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingPgn = archive.pgn
                    selectedArchive = null
                    exportLauncher.launch("ChessMaster-${archive.playedAt}.pgn")
                }) { Text("Ekspor PGN") }
            },
            dismissButton = {
                TextButton(onClick = { selectedArchive = null }) { Text("Tutup") }
            }
        )
    }
}


@Composable
private fun AnalysisScreen(archive: GameArchive, onBack: () -> Unit) {
    var report by remember(archive.id) { mutableStateOf<GameAnalysisReport?>(null) }
    var error by remember(archive.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(archive.id) {
        val result = withContext(Dispatchers.Default) {
            runCatching { GameAnalyzer.analyze(archive.initialFen, archive.movesUci) }
        }
        result.onSuccess { report = it }
            .onFailure { error = it.message ?: "Data pertandingan tidak dapat dianalisis." }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Analisis pertandingan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("Kembali") }
        }
        Text("Pemain vs ChessMaster • ${archive.result}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        when {
            error != null -> Text("Analisis gagal: $error", color = MaterialTheme.colorScheme.error)
            report == null -> {
                Text("Komputer sedang menilai setiap langkah…", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Proses berlangsung di perangkat dan mungkin memerlukan waktu untuk pertandingan panjang.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> {
                val result = report!!
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Ringkasan", fontWeight = FontWeight.Bold)
                        Text("Langkah dianalisis: ${result.analyzedPlies} / ${result.totalPlies}")
                        Text("Terbaik / sangat bagus: ${result.bestMoves}")
                        Text("Kurang tepat: ${result.inaccuracies} • Kesalahan: ${result.mistakes} • Blunder: ${result.blunders}")
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(result.moves, key = { it.plyIndex }) { move ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${move.moveNumber}. ${if (move.side == Side.WHITE) "Putih" else "Hitam"} • ${move.playedUci}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(move.quality.label, color = when (move.quality) {
                                        com.dokumentiga.chessmaster.chess.MoveQuality.BEST,
                                        com.dokumentiga.chessmaster.chess.MoveQuality.EXCELLENT,
                                        com.dokumentiga.chessmaster.chess.MoveQuality.GOOD -> MaterialTheme.colorScheme.primary
                                        com.dokumentiga.chessmaster.chess.MoveQuality.INACCURACY -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.error
                                    }, fontWeight = FontWeight.Bold)
                                }
                                if (move.bestUci != move.playedUci) {
                                    Text("Saran komputer: ${move.bestUci}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Kehilangan evaluasi: ${move.centipawnLoss} cp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun TrainingScreen(boardPalette: BoardPalette, whiteAtBottom: Boolean) {
    var puzzleIndex by rememberSaveable { mutableStateOf(0) }
    var position by remember { mutableStateOf(Fen.parse(ChessPuzzleCatalog.puzzles[0].fen)) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var solved by remember { mutableStateOf(false) }
    var wrongMove by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    val puzzle = ChessPuzzleCatalog.puzzles[puzzleIndex]
    val selected = selectedIndex?.let { Square(it) }
    val legalMoves = selected?.let { ChessEngine.legalMovesFrom(position, it) }.orEmpty()
    val targets = legalMoves.map { it.to.index }.toSet()

    fun loadPuzzle(index: Int) {
        puzzleIndex = index.coerceIn(0, ChessPuzzleCatalog.puzzles.lastIndex)
        position = Fen.parse(ChessPuzzleCatalog.puzzles[puzzleIndex].fen)
        selectedIndex = null
        solved = false
        wrongMove = false
        showHint = false
    }

    fun tapSquare(square: Square) {
        if (solved) return
        val piece = position[square]
        val candidates = selected?.let { from ->
            ChessEngine.legalMovesFrom(position, from).filter { it.to == square }
        }.orEmpty()
        if (candidates.isNotEmpty()) {
            val move = candidates.firstOrNull { it.promotion == null } ?: candidates.first()
            if (move.toString() == puzzle.solutionUci) {
                position = ChessEngine.play(position, move)
                solved = ChessEngine.status(position) == GameStatus.CHECKMATE
                wrongMove = !solved
            } else {
                wrongMove = true
            }
            selectedIndex = null
        } else if (piece?.side == position.sideToMove) {
            selectedIndex = square.index
            wrongMove = false
        } else {
            selectedIndex = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Latihan taktik", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Puzzle offline • ${puzzleIndex + 1}/${ChessPuzzleCatalog.puzzles.size}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = { loadPuzzle((puzzleIndex + 1) % ChessPuzzleCatalog.puzzles.size) }) { Text("Lewati") }
        }
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(puzzle.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(puzzle.category, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                Text(puzzle.instruction, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(
            when { solved -> "Benar! Skakmat ditemukan."; wrongMove -> "Belum tepat. Coba langkah lain."; else -> "Giliran Putih — pilih bidak, lalu kotak tujuan." },
            color = if (solved) MaterialTheme.colorScheme.primary else if (wrongMove) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp))) {
            for (rank in if (whiteAtBottom) 7 downTo 0 else 0..7) {
                Row(modifier = Modifier.weight(1f)) {
                    for (file in if (whiteAtBottom) 0..7 else 7 downTo 0) {
                        val square = Square(rank * 8 + file)
                        val piece = position[square]
                        val light = (rank + file) % 2 == 0
                        val isSelected = selectedIndex == square.index
                        val isTarget = square.index in targets
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize()
                                .background(when { isSelected -> Color(0xFFFFD66B); light -> boardPalette.light; else -> boardPalette.dark })
                                .clickable { tapSquare(square) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTarget && piece == null) {
                                Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color(0xFF2766A8).copy(alpha = 0.55f)))
                            }
                            if (piece != null) {
                                val symbol = when (piece.type) {
                                    PieceType.KING -> if (piece.side == Side.WHITE) "♔" else "♚"
                                    PieceType.QUEEN -> if (piece.side == Side.WHITE) "♕" else "♛"
                                    PieceType.ROOK -> if (piece.side == Side.WHITE) "♖" else "♜"
                                    PieceType.BISHOP -> if (piece.side == Side.WHITE) "♗" else "♝"
                                    PieceType.KNIGHT -> if (piece.side == Side.WHITE) "♘" else "♞"
                                    PieceType.PAWN -> if (piece.side == Side.WHITE) "♙" else "♟"
                                }
                                Text(symbol, fontSize = 30.sp, color = if (piece.side == Side.WHITE) Color(0xFF1565C0) else Color(0xFF17263A), fontWeight = FontWeight.Bold)
                            }
                            if (file == 0) Text((rank + 1).toString(), modifier = Modifier.align(Alignment.TopStart).padding(2.dp), fontSize = 9.sp, color = if (light) Color(0xFF45617F) else Color.White)
                            if (rank == 0) Text(('a'.code + file).toChar().toString(), modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp), fontSize = 9.sp, color = if (light) Color(0xFF45617F) else Color.White)
                        }
                    }
                }
            }
        }
        if (showHint) Text("Petunjuk: ${puzzle.hint}", modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
        if (solved) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Penjelasan", fontWeight = FontWeight.Bold)
                    Text(puzzle.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showHint = true }, enabled = !showHint && !solved, modifier = Modifier.weight(1f)) { Text("Petunjuk") }
            Button(onClick = { loadPuzzle((puzzleIndex + 1) % ChessPuzzleCatalog.puzzles.size) }, enabled = solved || puzzleIndex < ChessPuzzleCatalog.puzzles.lastIndex, modifier = Modifier.weight(1f)) { Text("Puzzle berikutnya") }
        }
        Text("Semua puzzle diproses di perangkat. Tidak perlu koneksi internet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ReplayScreen(archive: GameArchive, onBack: () -> Unit) {
    var ply by remember(archive.id) { mutableStateOf(0) }
    val positions = remember(archive.id) {
        runCatching { GameReplay.positions(archive.initialFen, archive.movesUci) }
    }
    val position = positions.getOrNull()?.getOrNull(ply)
    val total = archive.movesUci.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Replay pertandingan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("Kembali") }
        }
        Text(
            "Pemain vs ChessMaster • ${archive.result}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (position == null) {
            Text(
                "Replay tidak dapat dibuka. Data langkah arsip ini tidak lengkap atau tidak valid.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text(
                if (ply == 0) "Posisi awal" else "Setelah langkah ${(ply + 1) / 2}" +
                    if (ply % 2 == 1) " • Putih" else " • Hitam",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            ReplayBoard(position)
            Text("${ply} / ${total} setengah-langkah", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = { ply = 0 }, enabled = ply > 0, modifier = Modifier.weight(1f)) { Text("Awal") }
                OutlinedButton(onClick = { ply = (ply - 1).coerceAtLeast(0) }, enabled = ply > 0, modifier = Modifier.weight(1f)) { Text("‹ Sebelumnya") }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { ply = (ply + 1).coerceAtMost(total) }, enabled = ply < total, modifier = Modifier.weight(1f)) { Text("Berikutnya ›") }
                Button(onClick = { ply = total }, enabled = ply < total, modifier = Modifier.weight(1f)) { Text("Akhir") }
            }
        }
    }
}

@Composable
private fun ReplayBoard(position: Position) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
    ) {
        for (rank in 7 downTo 0) {
            Row(modifier = Modifier.weight(1f)) {
                for (file in 0..7) {
                    val square = Square(rank * 8 + file)
                    val piece = position[square]
                    val isLight = (rank + file) % 2 == 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(if (isLight) Color(0xFFF4F8FF) else Color(0xFF6B91C8)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (piece != null) {
                            val symbol = when (piece.type) {
                                PieceType.KING -> if (piece.side == Side.WHITE) "♔" else "♚"
                                PieceType.QUEEN -> if (piece.side == Side.WHITE) "♕" else "♛"
                                PieceType.ROOK -> if (piece.side == Side.WHITE) "♖" else "♜"
                                PieceType.BISHOP -> if (piece.side == Side.WHITE) "♗" else "♝"
                                PieceType.KNIGHT -> if (piece.side == Side.WHITE) "♘" else "♞"
                                PieceType.PAWN -> if (piece.side == Side.WHITE) "♙" else "♟"
                            }
                            Text(
                                symbol,
                                fontSize = 30.sp,
                                color = if (piece.side == Side.WHITE) Color(0xFF1565C0) else Color(0xFF17263A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleInfoScreen(title: String, subtitle: String, detail: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text("♞", fontSize = 40.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
