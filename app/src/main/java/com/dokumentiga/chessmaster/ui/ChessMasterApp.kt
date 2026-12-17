package com.dokumentiga.chessmaster.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookOpen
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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

private enum class AppDestination(val label: String) {
    HOME("Beranda"),
    PLAY("Main"),
    TRAINING("Latihan"),
    HISTORY("Riwayat"),
    SETTINGS("Pengaturan")
}

@Composable
fun ChessMasterApp() {
    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var gameStarted by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = destination != AppDestination.HOME) {
        destination = AppDestination.HOME
    }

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
                    icon = { Icon(Icons.Default.BookOpen, contentDescription = null) },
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
                    onPlay = {
                        gameStarted = false
                        destination = AppDestination.PLAY
                    },
                    onTraining = { destination = AppDestination.TRAINING }
                )
                AppDestination.PLAY -> PlayScreen(
                    gameStarted = gameStarted,
                    onStart = { gameStarted = true },
                    onNewGame = { gameStarted = false }
                )
                AppDestination.TRAINING -> SimpleInfoScreen(
                    title = "Ruang Latihan",
                    subtitle = "Tempat belajar strategi dan memahami gerakan setiap bidak.",
                    detail = "Materi latihan dan petunjuk langkah akan dibuat pada tahap fitur permainan."
                )
                AppDestination.HISTORY -> SimpleInfoScreen(
                    title = "Riwayat Permainan",
                    subtitle = "Semua pertandinganmu akan tersimpan di perangkat.",
                    detail = "Penyimpanan lokal dan daftar PGN akan dibuat pada tahap fitur pendukung."
                )
                AppDestination.SETTINGS -> SimpleInfoScreen(
                    title = "Pengaturan",
                    subtitle = "Atur pengalaman bermain ChessMaster.",
                    detail = "Pilihan tema, suara, orientasi papan, dan tingkat komputer akan ditambahkan bertahap."
                )
            }
        }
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
                Text("Main kapan saja.
Tanpa internet.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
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
private fun PlayScreen(gameStarted: Boolean, onStart: () -> Unit, onNewGame: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Permainan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            if (gameStarted) "Papan awal siap. Mesin aturan catur dibuat pada tahap berikutnya." else "Pratinjau papan ChessMaster",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ChessBoardPreview(modifier = Modifier.fillMaxWidth())
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onStart, modifier = Modifier.weight(1f)) {
                Text(if (gameStarted) "Siap" else "Mulai baru")
            }
            OutlinedButton(onClick = onNewGame, modifier = Modifier.weight(1f)) {
                Text("Atur ulang")
            }
        }
        Text(
            "Catatan: pada tahap ini papan masih berupa pratinjau visual. Langkah legal dan lawan komputer akan diimplementasikan setelah fondasi aplikasi selesai.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChessBoardPreview(modifier: Modifier = Modifier) {
    val whitePieces = listOf("♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜")
    val blackPieces = listOf("♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖")
    LazyVerticalGrid(
        columns = GridCells.Fixed(8),
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp)),
        userScrollEnabled = false
    ) {
        items(64) { index ->
            val row = index / 8
            val col = index % 8
            val isLight = (row + col) % 2 == 0
            val piece = when (row) {
                0 -> whitePieces[col]
                1 -> "♟"
                6 -> "♙"
                7 -> blackPieces[col]
                else -> ""
            }
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .background(if (isLight) Color(0xFFF4F8FF) else Color(0xFF6B91C8)),
                contentAlignment = Alignment.Center
            ) {
                if (piece.isNotEmpty()) {
                    Text(
                        piece,
                        fontSize = 26.sp,
                        color = if (row < 2) Color(0xFF292929) else Color(0xFFFFFAF0)
                    )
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
