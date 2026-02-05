package com.example.humble_hackers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
                GameApp()
            }
        }
    }
}

@Composable
fun GameApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.MainMenu) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1a1a2e))
    ) {
        when (currentScreen) {
            Screen.MainMenu -> MainMenuScreen(
                onStartGame = { currentScreen = Screen.GameSelection },
                onSettings = { currentScreen = Screen.Settings }
            )
            Screen.GameSelection -> GameSelectionScreen(
                onSelectMemory = { currentScreen = Screen.MemoryGame },
                onSelectPattern = { currentScreen = Screen.PatternGame },
                onBack = { currentScreen = Screen.MainMenu }
            )
            Screen.MemoryGame -> MemoryGameScreen(
                onGameOver = { score -> currentScreen = Screen.GameOver(score, "Memory Match") },
                onBack = { currentScreen = Screen.GameSelection }
            )
            Screen.PatternGame -> PatternGameScreen(
                onGameOver = { score -> currentScreen = Screen.GameOver(score, "Pattern Master") },
                onBack = { currentScreen = Screen.GameSelection }
            )
            Screen.Settings -> SettingsScreen(
                onBack = { currentScreen = Screen.MainMenu }
            )
            is Screen.GameOver -> GameOverScreen(
                score = (currentScreen as Screen.GameOver).score,
                gameName = (currentScreen as Screen.GameOver).gameName,
                onPlayAgain = { currentScreen = Screen.GameSelection },
                onMainMenu = { currentScreen = Screen.MainMenu }
            )
        }
    }
}

sealed class Screen {
    object MainMenu : Screen()
    object GameSelection : Screen()
    object MemoryGame : Screen()
    object PatternGame : Screen()
    object Settings : Screen()
    data class GameOver(val score: Int, val gameName: String) : Screen()
}

@Composable
fun MainMenuScreen(
    onStartGame: () -> Unit,
    onSettings: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize(),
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
                        .width(120.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF888888))
                ) {
                    Text("⚙️ MENU", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(Color(0xFF0f3460))
                ) {
                    DropdownMenuItem(
                        text = { Text("SETTINGS", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00d4ff)) },
                        onClick = { 
                            showMenu = false
                            onSettings()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("ABOUT", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00d4ff)) },
                        onClick = { showMenu = false }
                    )
                }
            }

            Text(
                text = "🧠 BFIT",
                fontSize = 80.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00d4ff),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp, bottom = 32.dp)
            )

            Text(
                text = "Brain Fitness Training",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF16c784),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 80.dp)
            )

            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(80.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00d4ff))
            ) {
                Text("START GAME", fontSize = 32.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .height(60.dp)
                .padding(bottom = 32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF888888))
        ) {
            Text("← BACK", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Text(
            "SELECT GAME",
            fontSize = 48.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF00d4ff),
            modifier = Modifier.padding(bottom = 48.dp)
        )

        GameSelectCard(
            title = "🎴 MEMORY MATCH",
            description = "Match pairs of cards",
            onClick = onSelectMemory,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        GameSelectCard(
            title = "🎨 PATTERN MASTER",
            description = "Repeat the color pattern",
            onClick = onSelectPattern
        )
    }
}

@Composable
fun GameSelectCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0f3460))
            .clickable(onClick = onClick)
            .padding(24.dp)
    ) {
        Column {
            Text(title, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00d4ff))
            Text(description, fontSize = 24.sp, color = Color(0xFF888888), modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
fun MemoryGameScreen(
    onGameOver: (Int) -> Unit,
    onBack: () -> Unit
) {
    var cards by remember { mutableStateOf(generateCards()) }
    var score by remember { mutableStateOf(0) }
    var flipped by remember { mutableStateOf(setOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var canClick by remember { mutableStateOf(true) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            canClick = false
            delay(800)
            val indices = flipped.toList()
            val card1 = cards[indices[0]]
            val card2 = cards[indices[1]]

            if (card1.emoji == card2.emoji) {
                matched = matched + indices
                score += 10
                if (matched.size == cards.size) {
                    delay(500)
                    onGameOver(score)
                }
            }
            flipped = emptySet()
            canClick = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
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
                    .height(60.dp)
                    .padding(end = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF888888))
            ) {
                Text("← BACK", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Text("SCORE: $score", fontSize = 28.sp, color = Color(0xFF16c784), fontWeight = FontWeight.ExtraBold)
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
}

@Composable
fun MemoryCardUI(
    emoji: String,
    isFlipped: Boolean,
    isMatched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(
                when {
                    isMatched -> Color(0xFF16c784)
                    isFlipped -> Color(0xFF0f3460)
                    else -> Color(0xFF00d4ff)
                }
            )
            .clickable(enabled = !isMatched && !isFlipped, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isFlipped || isMatched) {
            Text(emoji, fontSize = 40.sp)
        } else {
            Text("?", fontSize = 36.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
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
    var score by remember { mutableStateOf(0) }
    var canClick by remember { mutableStateOf(false) }

    val colors = listOf(
        Color(0xFFFF6B6B),
        Color(0xFF4ECDC4),
        Color(0xFFFFE66D),
        Color(0xFF95E1D3)
    )

    LaunchedEffect(userPattern) {
        if (userPattern.isNotEmpty()) {
            if (userPattern.last() != pattern.getOrNull(userPattern.size - 1)) {
                onGameOver(score)
            } else if (userPattern.size == pattern.size) {
                score += 10
                userPattern = emptyList()
                delay(500)
                pattern = pattern + Random.nextInt(0, 4)
            }
        }
    }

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
            Button(onClick = onBack) {
                Text("← Back")
            }
            Text("Score: $score", fontSize = 20.sp, color = Color(0xFF16c784), fontWeight = FontWeight.Bold)
        }

        Text(
            "Level: ${pattern.size}",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF00d4ff),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth(0.7f)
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
                                .background(colors[index])
                                .clickable {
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
                score = 0
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784))
        ) {
            Text("New Game", fontSize = 16.sp, color = Color.Black)
        }
    }
}

@Composable
fun GameOverScreen(
    score: Int,
    gameName: String,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "GAME OVER!",
            fontSize = 64.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFFF6B6B),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(Color(0xFF0f3460))
                .padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("FINAL SCORE", fontSize = 28.sp, color = Color(0xFF888888), fontWeight = FontWeight.Bold)
                Text(
                    "$score",
                    fontSize = 80.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF16c784)
                )
            }
        }

        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(80.dp)
                .padding(top = 40.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00d4ff))
        ) {
            Text("PLAY AGAIN", fontSize = 32.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
        }

        Button(
            onClick = onMainMenu,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(80.dp)
                .padding(top = 20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784))
        ) {
            Text("MAIN MENU", fontSize = 32.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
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
                    .height(60.dp)
                    .padding(end = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF888888))
            ) {
                Text("← BACK", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Text("SETTINGS", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00d4ff))
        }

        SettingItem(title = "🔊 SOUND", description = "Sound: ON", value = true)
        SettingItem(title = "🎵 MUSIC", description = "Music: ON", value = true)
        SettingItem(title = "💾 SAVE DATA", description = "Auto-save progress", value = true)
        SettingItem(title = "👤 PROFILE", description = "View your stats")

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(top = 24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16c784))
        ) {
            Text("BACK TO MENU", fontSize = 28.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    description: String = "",
    value: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0f3460))
            .padding(20.dp)
            .padding(bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00d4ff))
                if (description.isNotEmpty()) {
                    Text(description, fontSize = 18.sp, color = Color(0xFF888888), modifier = Modifier.padding(top = 8.dp))
                }
            }
            if (value) {
                Text("✓", fontSize = 32.sp, color = Color(0xFF16c784), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainMenuPreview() {
    Humble_hackersTheme {
        MainMenuScreen(onStartGame = {}, onSettings = {})
    }
}
