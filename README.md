# Snack Game (Android Studio / Java)

This project is now set up in a more standard **Android Studio** style and the game logic is implemented in **Java**.

## Features
- One snake (snack) moving inside four walls.
- Food appears randomly inside the board.
- Snake length increases after eating food.
- Food respawns at a random empty location.
- Game over on wall collision or self collision.
- On-screen controls: Up, Down, Left, Right, Restart.

## Tech stack
- Language: **Java**
- UI: Android XML layout + custom `View`
- Build: Gradle (Android application module)

## Open in Android Studio
1. Open Android Studio.
2. Choose **Open** and select this project folder.
3. Let Gradle sync complete.
4. Run on emulator/device.

## Build from terminal
```bash
gradle assembleDebug
```

> In this execution environment, dependency downloads may be blocked by network policy.
