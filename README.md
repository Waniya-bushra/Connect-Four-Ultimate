<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0a0c14,50:1a1a3e,100:3c78ff&height=200&section=header&text=🔴%20Connect%20Four%20Ultimate&fontSize=42&fontColor=ffffff&animation=fadeIn&fontAlignY=38&desc=A%20Feature-Rich%20Java%20Swing%20Game%20with%20AI%20%7C%20Themes%20%7C%20Series%20Mode&descAlignY=56&descColor=a8b2d8"/>

[![Language](https://img.shields.io/badge/Language-Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)]()
[![UI](https://img.shields.io/badge/UI-Java%20Swing-5C2D91?style=for-the-badge&logo=java&logoColor=white)]()
[![AI](https://img.shields.io/badge/AI-Minimax%20Alpha--Beta-e94560?style=for-the-badge&logo=openai&logoColor=white)]()
[![Pattern](https://img.shields.io/badge/Pattern-MVC-43A047?style=for-the-badge&logo=blueprint&logoColor=white)]()
[![Developer](https://img.shields.io/badge/Developer-Waniya%20Bushra-blueviolet?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Waniya-bushra)

</div>

---

## 📌 Project Overview

> **Connect Four Ultimate** is a fully-featured desktop implementation of the classic Connect Four game, built in **Java** using **Java Swing** for the GUI. It goes beyond the basic game with an intelligent AI opponent, multiple visual themes, series play, turn timers, animations, and sound effects — all structured with clean **MVC architecture**.

Drop your disc. Outsmart your opponent. Connect Four! 🔴🟡

---

## 🗂️ Project Structure

```
ConnectFourUltimate/
├── src/
│   ├── main/
│   │   └── Main.java                  # Entry point
│   ├── model/
│   │   ├── Board.java                 # Game board logic
│   │   ├── Cell.java                  # Individual cell
│   │   ├── Player.java                # Player base class
│   │   ├── HumanPlayer.java           # Human player
│   │   └── AIPlayer.java              # AI with Minimax
│   ├── controller/
│   │   ├── GameController.java        # Core game logic & state
│   │   ├── GameListener.java          # Event listener interface
│   │   └── SoundManager.java          # Sound effects
│   ├── gui/
│   │   ├── GameFrame.java             # Main window
│   │   ├── MainMenu.java              # Main menu screen
│   │   ├── GameScreen.java            # Game screen container
│   │   ├── GamePanel.java             # Board rendering
│   │   ├── ScorePanel.java            # Score display
│   │   ├── NameEntryPanel.java        # Player name entry
│   │   ├── InstructionsPanel.java     # How to play
│   │   ├── SettingsPanel.java         # Settings UI
│   │   ├── RoundedButton.java         # Custom button component
│   │   └── UIHelper.java              # UI utility methods
│   └── utils/
│       ├── Constants.java             # All constants & colors
│       ├── GameSettings.java          # Singleton settings manager
│       ├── ThemeManager.java          # Theme switching logic
│       └── ThemeColors.java           # Theme color definitions
```

---

## 🔑 Features

| Feature | Details |
|---------|---------|
| 🤖 **AI Opponent** | Minimax algorithm with Alpha-Beta pruning |
| 🎯 **3 Difficulty Levels** | Easy · Medium · Hard |
| 🎮 **Game Modes** | Player vs Player · Player vs AI |
| 🎨 **3 Visual Themes** | Dark · Neon · Classic |
| 🏆 **Series Mode** | Single Game · Best of 3 · Best of 5 |
| ⏱️ **Turn Timer** | Configurable countdown per turn |
| ↩️ **Undo Move** | Take back the last move |
| 🎵 **Sound Effects** | Audio feedback via SoundManager |
| 🎬 **Disc Animation** | Smooth bounce drop animation |
| 📊 **Score Tracking** | Live score panel per player |
| 🔢 **Column Numbers** | Toggle column number display |
| 📝 **Move Counter** | Track total moves made |
| ✏️ **Custom Names** | Enter player names before the game |

---

## 🤖 AI — How It Works

The AI uses the **Minimax algorithm with Alpha-Beta pruning**:

```java
// Depth based on difficulty
AI_EASY   = 1   // mostly random with occasional smart moves
AI_MEDIUM = 4   // looks 4 moves ahead
AI_HARD   = 7   // looks 7 moves ahead
```

- Evaluates all possible moves recursively
- **Alpha-Beta pruning** cuts off branches that won't affect the result — making it fast
- Scores positions based on potential winning sequences
- On **Easy**, the AI plays randomly 70% of the time to feel beatable

---

## 🎨 Themes

| Theme | Background | Player 1 | Player 2 | Accent |
|-------|-----------|---------|---------|--------|
| 🌑 **Dark** | `#0A0C14` | Red `#FF465A` | Yellow `#FFD232` | Blue `#3C78FF` |
| 💜 **Neon** | `#03030C` | Cyan `#00FFB4` | Pink `#FF0080` | Purple `#8250FF` |
| 🔵 **Classic** | `#143266` | Red `#DC2828` | Yellow `#F5E11E` | White |

---

## ⚙️ Game Settings

All settings managed via a **Singleton** `GameSettings` class:

- 🎨 Theme selection (Dark / Neon / Classic)
- 🤖 AI difficulty (Easy / Medium / Hard)
- 🔊 Sound on/off
- ✏️ Player 1 & Player 2 names
- ⏱️ Turn timer (on/off + seconds)
- 🏆 Series mode (Single / Best of 3 / Best of 5)
- 🔢 Show/hide column numbers
- 🎬 Bounce animation toggle
- 📊 Show/hide move counter

---

## 🚀 How to Run

### Prerequisites
- Java **JDK 11+** installed
- Any Java IDE (IntelliJ IDEA / Eclipse / VS Code) **OR** terminal

### Option 1 — Run via IDE
```
1. Open the project folder in your IDE
2. Navigate to src/main/Main.java
3. Click ▶️ Run
```

### Option 2 — Run via Terminal
```bash
# Compile all files
javac -d out src/main/*.java src/model/*.java src/controller/*.java src/gui/*.java src/utils/*.java

# Run the game
java -cp out main.Main
```

---

## 🏗️ Architecture — MVC Pattern

```
┌─────────────────────────────────────────────────┐
│                    VIEW (GUI)                   │
│  GameFrame · GamePanel · ScorePanel · MainMenu  │
└──────────────────┬──────────────────────────────┘
                   │ events / updates
┌──────────────────▼──────────────────────────────┐
│               CONTROLLER                        │
│      GameController · SoundManager              │
└──────────────────┬──────────────────────────────┘
                   │ reads / writes
┌──────────────────▼──────────────────────────────┐
│                  MODEL                          │
│      Board · Player · HumanPlayer · AIPlayer   │
└─────────────────────────────────────────────────┘
```

---

## 🎮 How to Play

1. Launch the game — you'll land on the **Main Menu**
2. Enter player names and choose **PvP** or **PvA** mode
3. Configure settings — theme, difficulty, timer, series mode
4. Click a **column** to drop your disc
5. First to connect **4 in a row** (horizontal, vertical, diagonal) wins!
6. In Series Mode — play multiple rounds to win the series 🏆

---


⭐ **If you like this project, feel free to star the repository!** ⭐

*Connect Four Ultimate — Developed by Waniya Bushra*

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:3c78ff,50:1a1a3e,100:0a0c14&height=120&section=footer"/>

</div>
