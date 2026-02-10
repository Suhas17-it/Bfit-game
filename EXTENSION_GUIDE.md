# 🚀 Extension Guide - How to Add More Features

## Adding New Game Types

### Example: Adding a New Game Called "Number Master"

#### 1. Add New Screen Type

```kotlin
sealed class Screen {
    // ... existing screens ...
    object NumberMasterGame : Screen()
}
```

#### 2. Add Route to GameApp

```kotlin
@Composable
fun GameApp(context: Context = LocalContext.current) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.MainMenu) }
    
    when (currentScreen) {
        // ... existing cases ...
        Screen.NumberMasterGame -> NumberMasterGameScreen(
            onGameOver = { moves -> 
                currentScreen = Screen.GameOver(moves, "Number Master", leaderboardManager)
            },
            onBack = { currentScreen = Screen.GameSelection }
        )
    }
}
```

#### 3. Add to Game Selection Screen

```kotlin
@Composable
fun GameSelectionScreen(...) {
    GameSelectCard(
        title = "🔢 NUMBER MASTER",
        description = "Solve mathematical puzzles",
        emoji = "🧮",
        onClick = { currentScreen = Screen.NumberMasterGame }
    )
}
```

#### 4. Create the Game Screen

```kotlin
@Composable
fun NumberMasterGameScreen(
    onGameOver: (Int) -> Unit,
    onBack: () -> Unit
) {
    var moves by remember { mutableStateOf(0) }
    // ... game logic ...
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xFF0a0e27), Color(0xFF16213e))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Header with moves counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = onBack) {
                    Text("← BACK")
                }
                Card {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MOVES")
                        Text("$moves")
                    }
                }
            }
            
            // Game content here
            
            // When game ends:
            // onGameOver(moves)
        }
    }
}
```

## Customizing the Leaderboard

### Sorting by Different Criteria

**Current**: Sorted by moves (ascending)

**To change to other criteria**:

```kotlin
fun getScores(): List<LeaderboardEntry> {
    val scores = // ... get scores ...
    
    // Sort by timestamp (newest first)
    return scores.sortedByDescending { it.timestamp }
    
    // Sort by game type then moves
    return scores.sortedWith(compareBy({ it.gameName }, { it.moves }))
    
    // Sort by moves descending (higher is better)
    return scores.sortedByDescending { it.moves }
}
```

### Limit to Specific Game Type

```kotlin
fun getScoresForGame(gameName: String): List<LeaderboardEntry> {
    val data = sharedPref.getString("scores", "") ?: ""
    return data.split(";").mapNotNull { line ->
        val parts = line.split(",")
        if (parts.size >= 3 && parts[1] == gameName) {
            LeaderboardEntry(
                playerName = parts[0],
                gameName = parts[1],
                moves = parts[2].toInt()
            )
        } else null
    }.sortedBy { it.moves }.take(10)
}
```

### Display Game-Specific Leaderboards

```kotlin
@Composable
fun LeaderboardScreen(leaderboardManager: LeaderboardManager, onBack: () -> Unit) {
    var selectedGame by remember { mutableStateOf("All Games") }
    
    val scores = remember {
        mutableStateOf(
            if (selectedGame == "All Games") {
                leaderboardManager.getScores()
            } else {
                leaderboardManager.getScoresForGame(selectedGame)
            }
        )
    }
    
    Column {
        // Game filter tabs
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("All Games", "Memory Match", "Pattern Master").forEach { game ->
                Button(
                    onClick = { selectedGame = game },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedGame == game) 
                            Color(0xFF00d4ff) else Color(0xFF0f3460)
                    )
                ) {
                    Text(game)
                }
            }
        }
        
        // Leaderboard display
        LazyColumn {
            items(scores.value) { entry ->
                LeaderboardEntryCard(entry)
            }
        }
    }
}
```

## Adding Sound Effects

### 1. Add Sound Manager

```kotlin
class SoundManager(context: Context) {
    private val sounds = mutableMapOf<String, android.media.SoundPool>()
    
    fun playSound(soundName: String) {
        // Play sound logic
    }
}
```

### 2. Use in GameApp

```kotlin
@Composable
fun GameApp(context: Context = LocalContext.current) {
    val soundManager = remember { SoundManager(context) }
    
    // Play sounds on events:
    LaunchedEffect(matched) {
        if (matched.size == cards.size) {
            soundManager.playSound("victory")
        }
    }
}
```

## Adding Difficulty Levels

### 1. Extend LeaderboardEntry

```kotlin
data class LeaderboardEntry(
    val playerName: String,
    val gameName: String,
    val moves: Int,
    val difficulty: String = "Normal",  // NEW
    val timestamp: Long = System.currentTimeMillis()
)
```

### 2. Add Difficulty Selection Screen

```kotlin
@Composable
fun DifficultySelectionScreen(
    onSelectDifficulty: (String) -> Unit,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            listOf("Easy", "Normal", "Hard", "Expert").forEach { difficulty ->
                Button(
                    onClick = { onSelectDifficulty(difficulty) },
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .padding(8.dp)
                ) {
                    Text(difficulty)
                }
            }
        }
    }
}
```

## Adding Statistics

### 1. Extend LeaderboardManager

```kotlin
class LeaderboardManager(context: Context) {
    fun getStatistics(): Map<String, Any> {
        val scores = getScores()
        return mapOf(
            "totalGames" to scores.size,
            "bestScore" to (scores.minByOrNull { it.moves }?.moves ?: 0),
            "averageScore" to (scores.map { it.moves }.average()),
            "gamesPerType" to scores.groupingBy { it.gameName }.eachCount()
        )
    }
}
```

### 2. Create Statistics Screen

```kotlin
@Composable
fun StatisticsScreen(leaderboardManager: LeaderboardManager) {
    val stats = remember { leaderboardManager.getStatistics() }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Total Games: ${stats["totalGames"]}")
        Text("Best Score: ${stats["bestScore"]} moves")
        Text("Average Score: ${"%.1f".format(stats["averageScore"])} moves")
    }
}
```

## Customizing Colors

### Create a Theme Configuration

```kotlin
object GameTheme {
    object Colors {
        val primary = Color(0xFF00d4ff)
        val success = Color(0xFF16c784)
        val warning = Color(0xFFFFE66D)
        val error = Color(0xFFFF6B6B)
        val backgroundDark = Color(0xFF0a0e27)
        val backgroundMedium = Color(0xFF16213e)
        val cardBackground = Color(0xFF0f3460)
        val textSecondary = Color(0xFF888888)
    }
    
    object Spacing {
        val small = 8.dp
        val medium = 16.dp
        val large = 24.dp
    }
    
    object Sizes {
        val cornerRadius = 12.dp
        val shadowElevation = 8.dp
    }
}
```

### Use Theme Throughout

```kotlin
@Composable
fun MainMenuScreen(...) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        GameTheme.Colors.backgroundDark,
                        GameTheme.Colors.backgroundMedium
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Use GameTheme.Colors.primary, GameTheme.Spacing.large, etc.
    }
}
```

## Adding Animations

### Global Screen Transition

```kotlin
@Composable
fun GameApp(...) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.MainMenu) }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.animation.AnimatedContent(currentScreen) { screen ->
            when (screen) {
                // ... screens ...
            }
        }
    }
}
```

### Button Press Animation

```kotlin
@Composable
fun AnimatedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateDpAsState(
        targetValue = if (isPressed) 0.95.dp else 1.dp
    )
    
    Button(
        onClick = {
            isPressed = true
            onClick()
            isPressed = false
        },
        modifier = modifier.scale(scale.value)
    ) {
        Text(text)
    }
}
```

## Implementing Local Multiplayer

### 1. Add Player Management

```kotlin
data class Player(
    val name: String,
    val moves: Int = 0
)

data class GameSession(
    val players: List<Player>,
    val currentPlayerIndex: Int = 0
)
```

### 2. Modify Game Screen

```kotlin
@Composable
fun MemoryGameScreenMultiplayer(
    gameSession: GameSession,
    onGameOver: (List<Player>) -> Unit
) {
    var session by remember { mutableStateOf(gameSession) }
    
    // Show current player
    Text("${session.players[session.currentPlayerIndex].name}'s Turn")
    
    // When move made:
    // session = session.copy(
    //     currentPlayerIndex = (currentPlayerIndex + 1) % players.size
    // )
}
```

## Database Integration (Future)

### Add Room Dependency

```kotlin
// In build.gradle.kts
dependencies {
    implementation("androidx.room:room-runtime:2.5.1")
    kapt("androidx.room:room-compiler:2.5.1")
}
```

### Create Entity and DAO

```kotlin
@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val gameName: String,
    val moves: Int,
    val timestamp: Long
)

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard ORDER BY moves ASC LIMIT 10")
    suspend fun getTopScores(): List<LeaderboardEntity>
}
```

## Testing Recommendations

```kotlin
// Test file: MainActivityTest.kt
@RunWith(AndroidJUnit4::class)
class GameTests {
    
    @Test
    fun testMoveCounterIncrement() {
        // Verify moves increment correctly
    }
    
    @Test
    fun testLeaderboardSaving() {
        // Verify scores save to leaderboard
    }
    
    @Test
    fun testDialogAppearance() {
        // Verify dialogs appear and disappear
    }
    
    @Test
    fun testGameWinCondition() {
        // Verify win conditions work
    }
}
```

## Performance Tips

1. **Use `LazyColumn` for long lists** - Already implemented for leaderboard
2. **Memoize expensive computations** - Use `remember`
3. **Avoid recompositions** - Use `key` in loops
4. **Optimize image loading** - Use appropriate image formats
5. **Profile with Android Profiler** - Check for memory leaks

## Deployment Checklist

- [ ] Update versionCode and versionName
- [ ] Test on multiple devices/emulators
- [ ] Check all dialogs and notifications
- [ ] Verify leaderboard persistence
- [ ] Test game win/loss conditions
- [ ] Check accessibility (text sizes, colors)
- [ ] Test on minimum SDK version
- [ ] Build release APK
- [ ] Sign APK with release key
- [ ] Upload to Play Store or distribute

---

Happy extending! 🚀
