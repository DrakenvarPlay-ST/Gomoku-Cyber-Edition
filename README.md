# 🎮 Gomoku Cyber Edition

<p align="center">
  <strong>Classic strategy. Cyber atmosphere.</strong>
</p>

<p align="center">
  A modern Android Gomoku experience featuring artificial intelligence,
  multiple game modes, interactive statistics and a futuristic cyberpunk interface.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Tests-26%2F26-success?style=for-the-badge" alt="Tests">
</p>

---

## 📱 About the Project

**Gomoku Cyber Edition** is an Android application based on the classic Five in a Row strategy board game.

The project combines traditional Gomoku gameplay with a futuristic neon interface, multiple game modes, AI opponents, player statistics and an integrated music player.

Players can challenge computer opponents, compete with friends, observe AI battles and explore different tactical approaches.

The application also includes a Game Hub, GitHub API integration, local database storage, background synchronization and image management.

---

## ✨ Features

### 🎮 Gameplay

- 🎯 **Single Player** – Challenge AI opponents with adjustable difficulty levels.
- 🤖 **AI Arena** – Watch AI opponents compete in a series of matches.
- 🧠 **AI Showcase** – Compare Medium and Expert AI strategies.
- 👥 **Multiplayer** – Play against another human player on the same device.
- 🏆 **Win Detection** – Automatically detect winning combinations.
- ✨ **Winning Line Highlight** – Highlight the winning sequence on the board.
- ↩️ **Undo System** – Undo previous moves during a match.
- 🔄 **New Game** – Start a new match at any time.
- 📊 **Statistics** – Track player victories, bot victories and draws.
- 📖 **Game Rules** – Access a built-in gameplay guide.

### 📲 Application Features

- ⚙️ Customizable game settings.
- 📳 Native Android vibration feedback.
- 📤 Match result sharing.
- 🎵 Integrated music player.
- 🎨 Cyberpunk-inspired interface.
- 🎯 Interactive Game Hub.
- 💾 Persistent local data storage.
- 📈 Application lifecycle monitoring.

### 🌐 Online Features

- GitHub REST API integration.
- Dynamic project catalog.
- Manual catalog refresh.
- Favorite project management.
- Local image attachments.
- Offline access to cached projects.
- Automatic background synchronization.
- Network error handling.

---

## 🎮 Game Modes

### Single Player

Challenge an AI opponent and develop your own strategy.

Practice blocking enemy combinations, creating tactical threats and building winning sequences. Increase the difficulty as your skills improve.

### AI Arena

Watch two computer-controlled opponents compete against each other.

Observe attacking combinations, defensive decisions and tactical patterns throughout a series of matches.

Pause battles, start new matches and follow the results.

### AI Showcase

Compare the behavior of Medium and Expert AI opponents.

Observe how different difficulty levels influence decision-making, offensive pressure and defensive reactions.

### Multiplayer

Challenge another player in a local two-player match.

Take turns on the same device and compete to create the first winning combination.

---

## 📸 Screenshots

All screenshots below demonstrate the actual application interface.

### Main Menu & Gameplay

| Main Menu | Single Player Victory | Multiplayer |
|:---:|:---:|:---:|
| <img src="screenshots/01_main_menu.png" width="250" alt="Main Menu"> | <img src="screenshots/02_single_player_win.png" width="250" alt="Single Player Victory"> | <img src="screenshots/05_multiplayer.png" width="250" alt="Multiplayer"> |

### Artificial Intelligence

| AI Arena | AI Showcase |
|:---:|:---:|
| <img src="screenshots/04_ai_arena.png" width="280" alt="AI Arena"> | <img src="screenshots/03_ai_showcase.png" width="280" alt="AI Showcase"> |

### Statistics, Settings & Rules

| Statistics | Settings | Game Rules |
|:---:|:---:|:---:|
| <img src="screenshots/06_statistics.png" width="250" alt="Statistics"> | <img src="screenshots/07_settings.png" width="250" alt="Settings"> | <img src="screenshots/10_game_rules.png" width="250" alt="Game Rules"> |

---

## 🎯 Game Hub

Game Hub is an interactive catalog developed using Kotlin and Jetpack Compose.

It provides detailed information about every available game mode and allows players to launch matches directly from the selected card.

Each game mode includes:

- A unique graphical preview.
- Game mode title.
- Gameplay description.
- Player information.
- Difficulty information.
- Tactical recommendations.
- Direct game launch.
- Free access.

### Game Hub Interface

| Game Hub | Single Player Details |
|:---:|:---:|
| <img src="screenshots/01-Game-Hub.png" width="280" alt="Game Hub"> | <img src="screenshots/02-Single-Player.png" width="280" alt="Single Player Details"> |

### AI Game Modes

| AI Arena Details | AI Showcase Details |
|:---:|:---:|
| <img src="screenshots/03-AI-Arena.png" width="280" alt="AI Arena Details"> | <img src="screenshots/04-AI-Showcase.png" width="280" alt="AI Showcase Details"> |

### Multiplayer Details

<p align="center">
  <img src="screenshots/05-Multiplayer.png" width="280" alt="Multiplayer Details">
</p>

<details>
<summary>Previous Game Hub Design</summary>

<p align="center">
  <img src="screenshots/09_game_hub.png" width="280" alt="Original Game Hub">
</p>

The original Game Hub introduced three game modes with text descriptions.
The updated version adds graphical previews, detailed navigation,
multiplayer support and GitHub project integration.

</details>

---

## 🌐 GitHub Projects

The application integrates the GitHub REST API to provide access to public repositories.

Users can explore repositories returned by a search for Gomoku and Android across repository names, descriptions and README files.

### Available Features

- Dynamic loading of up to 20 repositories per request.
- Repository names and descriptions.
- GitHub star counters.
- Sorting by popularity.
- Manual data refresh.
- Favorite repository management.
- Image attachments.
- Offline access to previously loaded data.
- Background synchronization.

### Project Catalog & Favorites

| GitHub Projects | Favorite Projects |
|:---:|:---:|
| <img src="screenshots/06-Projects.png" width="280" alt="GitHub Projects"> | <img src="screenshots/07-Favorites.png" width="280" alt="Favorite Projects"> |

### API Endpoint

```text
https://api.github.com/search/repositories
```

The application processes JSON responses and stores repository information locally using Room.

---

## 💾 Local Database

Gomoku Cyber Edition uses Android Room to manage structured application data.

The database stores repository information, favorite project status and local image paths.

### Database Structure

| Table | Purpose |
|---|---|
| `projects` | Repository information received from GitHub |
| `marks` | Favorite status and image attachment paths |

### Stored Information

- Repository ID.
- Repository name.
- Repository description.
- GitHub star count.
- Last update timestamp.
- Favorite status.
- Local image path.

Favorite projects and image attachments remain available after restarting the application.

SharedPreferences is also used to store game settings and match statistics.

---

## 🖼️ Image Management

Users can attach gameplay screenshots and other images to individual projects.

The image management system supports:

- Selecting images from the device gallery.
- Saving images in internal application storage.
- Displaying image previews.
- Replacing attached images.
- Removing attachments.
- Restoring images after application restart.

Image files are stored locally, while their paths are saved in the Room database.

Attached images are not uploaded to GitHub.

---

## 🔄 Background Synchronization

The application uses Android WorkManager to perform periodic background updates.

### Synchronization Features

- Scheduled repository updates.
- Configurable background synchronization.
- Network availability constraints.
- Automatic retry after temporary network failures.
- Persistent background scheduling.
- Room database updates.
- Background execution logging.

### Configuration

| Parameter | Value |
|---|---|
| Worker | `HubWorker` |
| Unique work name | `tomoku-refresh` |
| Update interval | 60 minutes |
| Network requirement | Connected |
| Retry policy | Exponential backoff |
| Existing work policy | KEEP |
| Logcat tag | `TOMOKU_SYNC` |

Background execution depends on Android system restrictions and network availability.

The synchronization mechanism has been tested during network disconnection, network recovery and after removing the application from the recent apps screen.

---

## 🎵 Gomoku Radio

Gomoku Radio is an integrated music player designed to complement the cyberpunk atmosphere of the application.

### Music Player Features

- Integrated playlist.
- Play and pause controls.
- Previous and next track navigation.
- Playback progress indicator.
- Volume control.
- Track information.
- Custom neon music player interface.

<p align="center">
  <img src="screenshots/08_gomoku_radio.png" width="300" alt="Gomoku Radio">
</p>

---

## 🧩 Game Rules

The objective is to create an uninterrupted line of at least five symbols before your opponent.

### Basic Rules

- The game is played on a 10 × 10 board.
- Two players use X and O symbols.
- Player X makes the first move.
- Players alternate turns.
- Only empty cells can be selected.
- Each turn allows one symbol placement.

### Winning Conditions

Winning combinations can be formed:

- Horizontally.
- Vertically.
- Diagonally from left to right.
- Diagonally from right to left.

If the entire board is filled without a winning combination, the match ends in a draw.

### Game Controls

| Control | Description |
|---|---|
| `UNDO` | Undo previous moves |
| `NEW GAME` | Start a new match |
| `SHARE RESULT` | Share a completed match result |
| `BACK TO MENU` | Return to the main menu |
| `PAUSE` | Pause an AI battle |
| `NEXT MATCH` | Start the next AI match |

---

## 🛠️ Technologies

### Development

| Technology | Purpose |
|---|---|
| Java | Game engine and application logic |
| Kotlin | Modern Android development |
| Android SDK | Native Android functionality |
| Android Studio | Development environment |
| Gradle | Build automation |
| Git | Version control |
| GitHub | Source code hosting |

### User Interface

| Technology | Purpose |
|---|---|
| Jetpack Compose | Declarative user interface |
| Material 3 | Interface components |
| XML Layouts | Traditional Android screens |
| Canvas API | Custom game board rendering |

### Data & Networking

| Technology | Purpose |
|---|---|
| Room Database | Persistent local database |
| SQLite | Local relational storage |
| SharedPreferences | Settings and statistics |
| GitHub REST API | External repository data |
| JSON | Network data processing |
| LiveData | Database observation |
| Kotlin Coroutines | Asynchronous operations |
| WorkManager | Background synchronization |

### Multimedia & Testing

| Technology | Purpose |
|---|---|
| AndroidX Media3 | Media playback |
| ExoPlayer | Audio player implementation |
| JUnit 4 | Automated unit testing |
| Logcat | Application diagnostics |

---

## 🧪 Automated Testing

The project includes 26 automated unit tests covering the core game mechanics.

### Test Coverage

- Board initialization.
- Valid and invalid moves.
- Occupied cell validation.
- Board boundary validation.
- Player turn management.
- Move history.
- Horizontal win detection.
- Vertical win detection.
- Diagonal win detection.
- Invalid winning combinations.
- Draw detection.
- Undo operations.
- Game reset.
- Game state management.
- Move restrictions after victory.

### Test Results

| Metric | Result |
|---|---:|
| Total tests | 26 |
| Passed | 26 |
| Failed | 0 |
| Skipped | 0 |
| Test run duration | 1.123 s |
| Success rate | **100%** |

The recorded Gradle test run successfully passed all 26 unit tests.

### Run Tests

#### Windows

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.game.game.GameChecksTest"
```

#### Linux / macOS

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.game.game.GameChecksTest"
```

### Test Report

The generated HTML test report is available after running the tests.

```text
app/build/reports/tests/testDebugUnitTest/index.html
```

---

## 📊 Application Lifecycle Monitoring

Application lifecycle monitoring is implemented using Android ActivityLifecycleCallbacks.

The following lifecycle events are tracked:

- `onCreate()`
- `onStart()`
- `onResume()`
- `onPause()`
- `onStop()`
- `onDestroy()`
- `onSaveInstanceState()`

### Logcat Filters

Application lifecycle events:

```text
tag:TOMOKU_LIFE
```

Background synchronization:

```text
tag:TOMOKU_SYNC
```

Performance monitoring:

```text
tag:GOMOKU_PERFORMANCE
```

These logs help analyze screen navigation, application behavior, configuration changes and background task execution.

---

## 🎨 Design

Gomoku Cyber Edition features a futuristic dark interface inspired by cyberpunk aesthetics.

The visual design includes:

- Dark backgrounds.
- Neon cyan and purple accents.
- Gradient buttons.
- Custom game board rendering.
- Animated interface elements.
- Minimalist futuristic typography.
- Interactive game mode cards.
- Consistent visual styling.

### Color Palette

| Color | HEX | Usage |
|---|---|---|
| Cyber Cyan | `#22D3EE` | Primary accents |
| Cyber Violet | `#B098FF` | Secondary accents |
| Deep Space | `#080B16` | Background |
| Dark Navy | `#111D35` | Cards |
| White | `#FFFFFF` | Main text |

---

## 📂 Project Structure

```text
Gomoku-Cyber-Edition/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/example/game/
│   │   │   │       ├── ai/
│   │   │   │       ├── game/
│   │   │   │       ├── labs/
│   │   │   │       ├── nativefeatures/
│   │   │   │       ├── performance/
│   │   │   │       ├── storage/
│   │   │   │       └── ui/
│   │   │   │
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/
│   │   └── androidTest/
│   │
│   └── build.gradle.kts
│
├── gradle/
│
├── screenshots/
│   ├── 01_main_menu.png
│   ├── 02_single_player_win.png
│   ├── 03_ai_showcase.png
│   ├── 04_ai_arena.png
│   ├── 05_multiplayer.png
│   ├── 06_statistics.png
│   ├── 07_settings.png
│   ├── 08_gomoku_radio.png
│   ├── 09_game_hub.png
│   ├── 10_game_rules.png
│   ├── 01-Game-Hub.png
│   ├── 02-Single-Player.png
│   ├── 03-AI-Arena.png
│   ├── 04-AI-Showcase.png
│   ├── 05-Multiplayer.png
│   ├── 06-Projects.png
│   └── 07-Favorites.png
│
├── .gitignore
├── README.md
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

---

## 🚀 Installation

### 1. Clone the Repository

```bash
git clone https://github.com/DrakenvarPlay-ST/Gomoku-Cyber-Edition.git
```

### 2. Open the Project

Open the cloned repository in Android Studio.

### 3. Synchronize Gradle

Wait for Android Studio to download the required dependencies and complete Gradle synchronization.

### 4. Select a Device

Connect a physical Android device or start an Android emulator.

### 5. Run the Application

Select the `app` configuration and press the Run button.

### Build Debug APK

#### Windows

```powershell
.\gradlew.bat :app:assembleDebug
```

#### Linux / macOS

```bash
./gradlew :app:assembleDebug
```

The generated APK can be found in:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📦 Download

APK builds will be published in the [GitHub Releases](https://github.com/DrakenvarPlay-ST/Gomoku-Cyber-Edition/releases) section when available.

---

## 👨‍💻 Developer

**DrakenvarPlay-ST**

- [GitHub Profile](https://github.com/DrakenvarPlay-ST)
- [Project Repository](https://github.com/DrakenvarPlay-ST/Gomoku-Cyber-Edition)

---

<p align="center">
  <strong>🎮 Gomoku Cyber Edition</strong>
</p>

<p align="center">
  <em>Classic strategy. Cyber atmosphere.</em>
</p>

<p align="center">
  ⭐ If you enjoy this project, consider giving it a star!
</p>