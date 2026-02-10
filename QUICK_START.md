# 🎮 Quick Start Guide - New Features

## 🎯 Game Changes

### Memory Match - Now Uses MOVES Instead of SCORE
**How it works:**
- Each card flip attempt = 1 move
- Match a pair = moves counter increments
- Win when all pairs are matched with MINIMUM moves
- **Lower moves = Better score!**

Example: If you match all 12 cards in 15 moves, you get 15 points on the leaderboard.

### Pattern Master - Level-Based MOVES System
**How it works:**
- Each level completion = 1 move counted
- Pattern gets longer each level
- Game ends when you make a mistake
- Your final score = number of levels completed

### Both Games Now Save Results!

## 🏆 Leaderboard System

### How to View Leaderboard:
1. From Main Menu → Click "⚙️ MENU" 
2. Select "LEADERBOARD"
3. View top 10 players ranked by moves (lowest first)

### Leaderboard Shows:
- 🎮 Player Name
- 🎯 Game Name (Memory Match or Pattern Master)
- 📊 Number of Moves
- Sorted by lowest moves = best performance

### After Each Game:
1. Game Over screen appears
2. **NAME DIALOG** pops up - Enter your name
3. Your score is automatically saved
4. Your name appears on leaderboard

### Clear Leaderboard:
1. Settings → "🗑️ CLEAR LEADERBOARD"
2. Confirm deletion
3. All scores removed

## 💬 New Notifications & Dialogs

### In-Game Notifications (Memory Match):
- **"✓ Match found!"** - Cards matched successfully
- **"✗ No match! Moves: X"** - Cards didn't match, shows move count

### In-Game Dialogs:
- **GAME WON** - 🎉 Congratulations dialog shows your final move count
- **NAME ENTRY** - Enter your name to save your score
- **LEVEL UP** (Pattern Master) - Celebration when advancing levels

## 🎨 Beautiful New UI Features

### Main Menu:
- Gradient background (dark blue to darker blue)
- "⚙️ MENU" button for Settings/Leaderboard
- Large "🧠 BFIT" title
- "▶ START GAME" button
- "🏆 LEADERBOARD" button

### Game Screen:
- Gradient background
- MOVES counter card at top
- In-game notifications box
- Smooth card animations
- Professional shadows on all elements

### Leaderboard Screen:
- 🏆 Trophy icon in title
- Card-based score display
- Shows player rankings
- Color-coded information
- Yellow move counts highlight top performers

### Settings Screen:
- Sound/Music/Auto-save toggles
- "🗑️ CLEAR LEADERBOARD" button in red
- Professional card layout

## 📊 Scoring System

### Memory Match:
```
Moves needed = Score
12 moves = 12 points (excellent!)
20 moves = 20 points (good)
30 moves = 30 points (okay)
```
**Goal: Lower moves = Better score on leaderboard**

### Pattern Master:
```
Levels completed = Score
10 levels = 10 moves (excellent!)
5 levels = 5 moves (good)
2 levels = 2 moves (beginner)
```
**Goal: Complete more levels to get lower score!**

## 🎮 Playing the Games

### Memory Match - Win Condition:
- ✅ Match all 12 cards (6 pairs)
- ✅ In the fewest possible moves
- ✅ Watch for notifications

### Pattern Master - Win Condition:
- ✅ Successfully complete each level
- ✅ Each level has one more color pattern
- ✅ Game ends on first mistake

## 🎯 Tips for Best Scores

### Memory Match:
1. Pay attention to card positions
2. Try to match pairs in fewer attempts
3. Remember card locations
4. Lower move count = better leaderboard ranking

### Pattern Master:
1. Watch the pattern carefully
2. Repeat it exactly
3. Each level adds one more color
4. Reach higher levels for better scores

## 📱 User Interface Overview

```
┌─────────────────────────────────┐
│ MAIN MENU                       │
│ ⚙️ MENU (Settings/Leaderboard) │
│ ┌─────────────────────────────┐ │
│ │  🧠 BFIT                    │ │
│ │  Brain Fitness Training     │ │
│ └─────────────────────────────┘ │
│ ┌─ ▶ START GAME ──────────────┐ │
│ ├─ 🏆 LEADERBOARD ────────────┤ │
│ └─────────────────────────────┘ │
└─────────────────────────────────┘

┌─────────────────────────────────┐
│ LEADERBOARD                     │
│ 🏆 LEADERBOARD                  │
│ ┌─────────────────────────────┐ │
│ │ John     Memory Match  12   │ │
│ │ Sarah    Pattern Master 8   │ │
│ │ Alex     Memory Match  18   │ │
│ └─────────────────────────────┘ │
└─────────────────────────────────┘
```

## 🔄 Game Flow

```
START
  ↓
MAIN MENU
  ├─→ START GAME
  │     ↓
  │   SELECT GAME (Memory or Pattern)
  │     ↓
  │   PLAY GAME (with move counter)
  │     ↓
  │   GAME WON/LOST
  │     ↓
  │   ENTER NAME (dialog)
  │     ↓
  │   SAVE TO LEADERBOARD
  │     ↓
  │   GAME OVER SCREEN
  │     ├─→ PLAY AGAIN
  │     └─→ MAIN MENU
  │
  ├─→ LEADERBOARD
  │     ↓
  │   VIEW TOP 10 SCORES
  │     ↓
  │   BACK TO MAIN MENU
  │
  └─→ SETTINGS
        ↓
      VIEW OPTIONS
      CLEAR LEADERBOARD (with confirmation)
        ↓
      BACK TO MAIN MENU
```

## 🎨 Color Reference

- **Cyan (#00d4ff)** - Main titles, headings
- **Green (#16c784)** - Success, leaderboard highlights
- **Yellow (#FFE66D)** - Important numbers, highlights
- **Red (#FF6B6B)** - Back button, danger actions
- **Dark Background** - Professional gaming aesthetic

## ⚙️ Settings Available

- 🔊 Sound: ON/OFF
- 🎵 Music: ON/OFF
- 💾 Auto-save: ON/OFF
- 🗑️ Clear Leaderboard: Delete all scores

## 🚀 Technical Info

- **Minimum Android Version**: Android 7.0 (API 24)
- **Target Android Version**: Android 14 (API 34)
- **Data Storage**: Local device storage (SharedPreferences)
- **Framework**: Jetpack Compose with Material Design 3

## 📞 Need Help?

If the leaderboard doesn't appear:
1. Make sure you've completed at least one game
2. Enter a player name in the dialog
3. Go to Leaderboard to see your score

If scores reset:
- Clearing app cache will reset the leaderboard
- Use Settings to manually clear if needed

Enjoy the game! 🎮
