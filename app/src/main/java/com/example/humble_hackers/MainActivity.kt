package com.example.humble_hackers

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.humble_hackers.ui.theme.Humble_hackersTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Humble_hackersTheme {
                GameApp(this)
            }
        }
    }
}

// Leaderboard Data Model
data class LeaderboardEntry(
    val playerName: String,
    val gameName: String,
    val moves: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// Leaderboard Manager
class LeaderboardManager(context: Context) {
    private val sharedPref = context.getSharedPreferences("leaderboard", Context.MODE_PRIVATE)

    fun saveScore(entry: LeaderboardEntry) {
        val currentScores = getScores()
        val updated = (currentScores + entry)
            .sortedBy { it.moves }
            .take(10) // Keep top 10
        
        sharedPref.edit().apply {
            putString("scores", updated.joinToString(";") { "${it.playerName},${it.gameName},${it.moves},${it.timestamp}" })
        }.apply()
    }

    fun getScores(): List<LeaderboardEntry> {
        val data = sharedPref.getString("scores", "") ?: ""
        if (data.isEmpty()) return emptyList()
        
        return data.split(";").mapNotNull { line ->
            try {
                val parts = line.split(",")
                if (parts.size >= 3) {
                    LeaderboardEntry(
                        playerName = parts[0],
                        gameName = parts[1],
                        moves = parts[2].toInt(),
                        timestamp = parts.getOrNull(3)?.toLong() ?: System.currentTimeMillis()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    fun clearScores() {
        sharedPref.edit().clear().apply()
    }
}

@Composable
fun GameApp(context: Context = LocalContext.current) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.MainMenu) }
    val leaderboardManager = remember { LeaderboardManager(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0a0e27))
    ) {
        when (currentScreen) {
            Screen.MainMenu -> MainMenuScreen(
                onStartGame = { currentScreen = Screen.GameSelection },
                onSettings = { currentScreen = Screen.Settings },
                onLeaderboard = { currentScreen = Screen.Leaderboard }
            )
            Screen.GameSelection -> GameSelectionScreen(
                onSelectMemory = { currentScreen = Screen.MemoryGame },
                onSelectPattern = { currentScreen = Screen.PatternGame },
                onBack = { currentScreen = Screen.MainMenu }
            )
            Screen.MemoryGame -> MemoryGameScreen(
                onGameOver = { moves -> 
                    currentScreen = Screen.GameOver(moves, "Memory Match", leaderboardManager)
                },
                onBack = { currentScreen = Screen.GameSelection }
            )
            Screen.PatternGame -> PatternGameScreen(
                onGameOver = { moves -> 
                    currentScreen = Screen.GameOver(moves, "Pattern Master", leaderboardManager)
                },
                onBack = { currentScreen = Screen.GameSelection }
            )
            Screen.Settings -> SettingsScreen(
                leaderboardManager = leaderboardManager,
                onBack = { currentScreen = Screen.MainMenu }
            )
            Screen.Leaderboard -> LeaderboardScreen(
                leaderboardManager = leaderboardManager,
                onBack = { currentScreen = Screen.MainMenu }
            )
            is Screen.GameOver -> {
                val gameOverScreen = currentScreen as Screen.GameOver
                GameOverScreen(
                    moves = gameOverScreen.moves,
                    gameName = gameOverScreen.gameName,
                    leaderboardManager = gameOverScreen.leaderboardManager,
                    onPlayAgain = { currentScreen = Screen.GameSelection },
                    onMainMenu = { currentScreen = Screen.MainMenu }
                )
            }
        }
    }
}

sealed class Screen {
    object MainMenu : Screen()
    object GameSelection : Screen()
    object MemoryGame : Screen()
    object PatternGame : Screen()
    object Settings : Screen()
    object Leaderboard : Screen()
    data class GameOver(val moves: Int, val gameName: String, val leaderboardManager: LeaderboardManager) : Screen()
}

@Composable
fun MainMenuScreen(
    onStartGame: () -> Unit,
    onSettings: () -> Unit,
    onLeaderboard: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Button(
                    onClick = { showMenu = true },
                    modifier = Modifier
                        .height(50.dp)
                        .width(120.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00d4ff)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("⚙️ MENU", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(Color(0xFF0f3460))
                ) {
                    DropdownMenuItem(
                        text = { Text("SETTINGS", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00d4ff)) },
                        onClick = { 
                            showMenu = false
                            onSettings()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("LEADERBOARD", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16c784)) },
                        onClick = { 
                            showMenu = false
                            onLeaderboard()
                        }
                    )
                }
            }

            Text(
                text = "🧠 BFIT",
                fontSize = 88.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00d4ff),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp, bottom = 16.dp)
            )

            Text(
                text = "Brain Fitness Training",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF16c784),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 60.dp)
            )

            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(70.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00d4ff)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("▶ START GAME", fontSize = 24.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }

            Button(
                onClick = onLeaderboard,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(60.dp)
                    .padding(top = 16.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🏆 LEADERBOARD", fontSize = 18.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun GameSelectionScreen(
    onSelectMemory: () -> Unit,
    onSelectPattern: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth(0.25f)
                    .height(50.dp)
                    .padding(bottom = 32.dp)
                    .shadow(6.dp, RoundedCornerShape(10.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("← BACK", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Text(
                "🎮 SELECT GAME",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00d4ff),
                modifier = Modifier.padding(bottom = 40.dp)
            )

            GameSelectCard(
                title = "🎴 MEMORY MATCH",
                description = "Match pairs of cards with minimum moves",
                emoji = "🎯",
                onClick = onSelectMemory,
                modifier = Modifier.padding(bottom = 24.dp),
                gradientColors = listOf(Color(0xFF00d4ff), Color(0xFF0f3460))
            )

            GameSelectCard(
                title = "🎨 PATTERN MASTER",
                description = "Repeat the color patterns",
                emoji = "🌈",
                onClick = onSelectPattern,
                gradientColors = listOf(Color(0xFF16c784), Color(0xFF0f3460))
            )
        }
    }
}

@Composable
fun GameSelectCard(
    title: String,
    description: String,
    emoji: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = listOf(Color(0xFF00d4ff), Color(0xFF0f3460))
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0f3460)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00d4ff))
                Text(
                    description,
                    fontSize = 14.sp,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (emoji.isNotEmpty()) {
                Text(emoji, fontSize = 48.sp, modifier = Modifier.padding(start = 16.dp))
            }
        }
    }
}

@Composable
fun MemoryGameScreen(
    onGameOver: (Int) -> Unit,
    onBack: () -> Unit
) {
    var cards by remember { mutableStateOf(generateCards()) }
    var moves by remember { mutableStateOf(0) }
    var flipped by remember { mutableStateOf(setOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var canClick by remember { mutableStateOf(true) }
    var showNotification by remember { mutableStateOf("") }
    var showGameWonDialog by remember { mutableStateOf(false) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            canClick = false
            moves++
            delay(800)
            val indices = flipped.toList()
            val card1 = cards[indices[0]]
            val card2 = cards[indices[1]]

            if (card1.emoji == card2.emoji) {
                matched = matched + indices
                showNotification = "✓ Match found!"
                if (matched.size == cards.size) {
                    delay(500)
                    showGameWonDialog = true
                }
            } else {
                showNotification = "✗ No match! Moves: $moves"
            }
            
            delay(500)
            showNotification = ""
            flipped = emptySet()
            canClick = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .height(50.dp)
                        .width(90.dp)
                        .shadow(6.dp, RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("← BACK", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                
                Card(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0f3460)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("MOVES", fontSize = 12.sp, color = Color(0xFF888888), fontWeight = FontWeight.Bold)
                        Text("$moves", fontSize = 32.sp, color = Color(0xFF16c784), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            if (showNotification.isNotEmpty()) {
                NotificationBox(showNotification)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 3) {
                            val index = row * 3 + col
                            MemoryCardUI(
                                emoji = cards[index].emoji,
                                isFlipped = flipped.contains(index) || matched.contains(index),
                                isMatched = matched.contains(index),
                                onClick = {
                                    if (canClick && !matched.contains(index) && !flipped.contains(index)) {
                                        flipped = flipped + index
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (showGameWonDialog) {
            GameWonDialog(
                moves = moves,
                onDismiss = {
                    showGameWonDialog = false
                    onGameOver(moves)
                }
            )
        }
    }
}

@Composable
fun NotificationBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .background(Color(0xFF0f3460), RoundedCornerShape(12.dp))
            .border(2.dp, Color(0xFF00d4ff), RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            message,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF00d4ff),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun GameWonDialog(moves: Int, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "🎉 CONGRATULATIONS! 🎉",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF16c784),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "You won!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00d4ff),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    "Moves: $moves",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFE66D)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784))
            ) {
                Text("CONTINUE", fontWeight = FontWeight.Bold)
            }
        },
        modifier = Modifier
            .background(Color(0xFF0f3460), RoundedCornerShape(16.dp))
    )
}

@Composable
fun MemoryCardUI(
    emoji: String,
    isFlipped: Boolean,
    isMatched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isMatched -> Color(0xFF16c784)
            isFlipped -> Color(0xFF00d4ff)
            else -> Color(0xFF0f3460)
        }
    )

    val scale by animateDpAsState(
        targetValue = if (isFlipped || isMatched) 1.dp else 0.95.dp
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale.value)
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clickable(enabled = !isMatched && !isFlipped, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isFlipped || isMatched) {
            Text(emoji, fontSize = 40.sp)
        } else {
            Text("?", fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

data class CardData(val emoji: String)

fun generateCards(): List<CardData> {
    val emojis = listOf("🌟", "🎯", "🎪", "🎭", "🎨", "🎬")
    val cards = emojis.flatMap { listOf(CardData(it), CardData(it)) }
    return cards.shuffled()
}

@Composable
fun PatternGameScreen(
    onGameOver: (Int) -> Unit,
    onBack: () -> Unit
) {
    var pattern by remember { mutableStateOf(listOf(Random.nextInt(0, 4))) }
    var userPattern by remember { mutableStateOf(listOf<Int>()) }
    var moves by remember { mutableStateOf(0) }
    var canClick by remember { mutableStateOf(false) }
    var level by remember { mutableStateOf(1) }
    var showLevelUpDialog by remember { mutableStateOf(false) }

    val colors = listOf(
        Color(0xFFFF6B6B),
        Color(0xFF4ECDC4),
        Color(0xFFFFE66D),
        Color(0xFF95E1D3)
    )

    LaunchedEffect(userPattern) {
        if (userPattern.isNotEmpty()) {
            if (userPattern.last() != pattern.getOrNull(userPattern.size - 1)) {
                onGameOver(moves)
            } else if (userPattern.size == pattern.size) {
                moves++
                level = pattern.size
                userPattern = emptyList()
                delay(800)
                showLevelUpDialog = true
                pattern = pattern + Random.nextInt(0, 4)
                delay(500)
                showLevelUpDialog = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .height(50.dp)
                        .width(100.dp)
                        .shadow(6.dp, RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("← BACK", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Card(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0f3460)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("MOVES", fontSize = 12.sp, color = Color(0xFF888888), fontWeight = FontWeight.Bold)
                        Text("$moves", fontSize = 28.sp, color = Color(0xFF16c784), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Text(
                "Level: $level",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00d4ff),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .aspectRatio(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (row in 0 until 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (col in 0 until 2) {
                            val index = row * 2 + col
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(colors[index], RoundedCornerShape(16.dp))
                                    .shadow(8.dp, RoundedCornerShape(16.dp))
                                    .clickable(enabled = canClick) {
                                        userPattern = userPattern + index
                                    }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    pattern = listOf(Random.nextInt(0, 4))
                    userPattern = emptyList()
                    moves = 0
                    level = 1
                    canClick = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp)
                    .height(60.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("NEW GAME", fontSize = 18.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        }

        if (showLevelUpDialog) {
            LevelUpDialog(level = level)
        }
    }
}

@Composable
fun LevelUpDialog(level: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .shadow(12.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0f3460)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Text(
                    "🎉 LEVEL UP! 🎉",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFE66D),
                    textAlign = TextAlign.Center
                )
                Text(
                    "Level $level",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF16c784),
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
fun GameOverScreen(
    moves: Int,
    gameName: String,
    leaderboardManager: LeaderboardManager,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    var playerName by remember { mutableStateOf("Player") }
    var showNameDialog by remember { mutableStateOf(true) }

    if (showNameDialog) {
        PlayerNameDialog(
            onConfirm = { name ->
                playerName = name
                leaderboardManager.saveScore(LeaderboardEntry(name, gameName, moves))
                showNameDialog = false
            }
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🎉 GAME OVER! 🎉",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFE66D),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .shadow(12.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0f3460)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text("PLAYER", fontSize = 16.sp, color = Color(0xFF888888), fontWeight = FontWeight.Bold)
                        Text(playerName, fontSize = 24.sp, color = Color(0xFF00d4ff), fontWeight = FontWeight.ExtraBold)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text("GAME", fontSize = 16.sp, color = Color(0xFF888888), fontWeight = FontWeight.Bold)
                        Text(gameName, fontSize = 20.sp, color = Color(0xFF16c784), fontWeight = FontWeight.ExtraBold)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text("MOVES", fontSize = 16.sp, color = Color(0xFF888888), fontWeight = FontWeight.Bold)
                        Text(
                            "$moves",
                            fontSize = 56.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFE66D)
                        )
                    }
                }

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(70.dp)
                        .padding(top = 32.dp)
                        .shadow(8.dp, RoundedCornerShape(14.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00d4ff)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("PLAY AGAIN", fontSize = 22.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
                }

                Button(
                    onClick = onMainMenu,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(60.dp)
                        .padding(top = 12.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("MAIN MENU", fontSize = 18.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun PlayerNameDialog(onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf("Player") }

    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(
                "Enter Your Name",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00d4ff)
            )
        },
        text = {
            androidx.compose.material3.TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Player Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0f3460), RoundedCornerShape(8.dp)),
                textStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 18.sp)
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.ifEmpty { "Player" }) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784))
            ) {
                Text("OK", fontWeight = FontWeight.Bold)
            }
        },
        modifier = Modifier.background(Color(0xFF0f3460), RoundedCornerShape(16.dp))
    )
}

@Composable
fun SettingsScreen(leaderboardManager: LeaderboardManager, onBack: () -> Unit) {
    var showClearDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .height(50.dp)
                        .width(100.dp)
                        .shadow(6.dp, RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("← BACK", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text("⚙️ SETTINGS", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00d4ff), modifier = Modifier.padding(start = 16.dp))
            }

            SettingItem(title = "🔊 SOUND", description = "Sound: ON", value = true)
            SettingItem(title = "🎵 MUSIC", description = "Music: ON", value = true)
            SettingItem(title = "💾 AUTO-SAVE", description = "Auto-save progress", value = true)

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { showClearDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp))
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🗑️ CLEAR LEADERBOARD", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
            }

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("BACK TO MENU", fontSize = 18.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        }

        if (showClearDialog) {
            ConfirmDialog(
                title = "Clear Leaderboard?",
                message = "This action cannot be undone.",
                onConfirm = {
                    leaderboardManager.clearScores()
                    showClearDialog = false
                },
                onDismiss = { showClearDialog = false }
            )
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                title,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFF6B6B)
            )
        },
        text = {
            Text(
                message,
                fontSize = 16.sp,
                color = Color(0xFF888888)
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B))
            ) {
                Text("YES", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784))
            ) {
                Text("NO", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        },
        modifier = Modifier.background(Color(0xFF0f3460), RoundedCornerShape(16.dp))
    )
}

@Composable
fun SettingItem(
    title: String,
    description: String = "",
    value: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .shadow(6.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0f3460)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00d4ff))
                if (description.isNotEmpty()) {
                    Text(description, fontSize = 14.sp, color = Color(0xFF888888), modifier = Modifier.padding(top = 4.dp))
                }
            }
            if (value) {
                Text("✓", fontSize = 28.sp, color = Color(0xFF16c784), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun LeaderboardScreen(leaderboardManager: LeaderboardManager, onBack: () -> Unit) {
    val scores = remember { mutableStateOf(leaderboardManager.getScores()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .height(50.dp)
                        .width(100.dp)
                        .shadow(6.dp, RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("← BACK", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text(
                    "🏆 LEADERBOARD",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFE66D),
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            if (scores.value.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No scores yet!\nStart playing to add to leaderboard.",
                        fontSize = 20.sp,
                        color = Color(0xFF888888),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(scores.value) { entry ->
                        LeaderboardEntryCard(entry)
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardEntryCard(entry: LeaderboardEntry) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0f3460)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    entry.playerName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00d4ff)
                )
                Text(
                    entry.gameName,
                    fontSize = 14.sp,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            Card(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF16213e)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text("Moves", fontSize = 11.sp, color = Color(0xFF888888), fontWeight = FontWeight.Bold)
                    Text(
                        "${entry.moves}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFE66D)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainMenuPreview() {
    Humble_hackersTheme {
        MainMenuScreen(onStartGame = {}, onSettings = {}, onLeaderboard = {})
    }
}
