# Checkers for Android

A checkers game for Android, written in Java. This was my high school final project.

You can play against the computer, against a friend on the same phone, or online against another player.

## Features

- **Play against the computer** with 3 levels: easy, medium and hard
- **Two players** on the same device
- **Online games** through Firebase
- **Accounts** with sign up, login and password reset
- **Statistics**: total games, wins, losses, win percentage and win streaks

## How the computer player works

The easy level plays random moves.
The medium and hard levels use the **Minimax** algorithm with **alpha-beta pruning**: the computer looks at its possible moves
and your possible answers, and chooses the move with the best result. A king is worth more than a regular piece.

The code is in [`CheckersAI.java`](MODEL/src/main/java/com/example/modle/CheckersAI.java).

## Project structure

| Module | What is inside |
|--------|----------------|
| `app` | The screens and the game flow |
| `MODEL` | The board, the moves and the computer player |
| `VIEWMODEL` | Connects the screens to the user data |
| `REPOSITORY` | Works with Firebase |

## How to run

**The original Firebase database is closed**, so login, statistics and online games don't work as is.
The app opens with a login screen, so to play you need to connect your own Firebase project:

1. Create a project in the [Firebase console](https://console.firebase.google.com/) and add an Android app to it.
   The package name must match `applicationId` in `app/build.gradle.kts`.
2. Turn on Email/Password login and the databases the app uses (Firestore and Realtime Database).
3. Replace `app/google-services.json` with your own file.
4. Open the project in Android Studio and run it. It needs Android 5.0 or newer.

## Built with

Java, Android SDK, Firebase, Glide, Gradle
