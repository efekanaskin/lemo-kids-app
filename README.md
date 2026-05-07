# LEMO - Educational Android Game App

LEMO is an Android app that helps users practice basic English concepts through short interactive mini-games.  
The app includes authentication, user profiles, and a simple points/level system powered by Firebase.

## Features

- Email/password sign up and login with Firebase Authentication
- User profile with editable name and avatar
- Points and level progression stored in Firebase Realtime Database
- Daily points tracking for motivation
- Mini-games available from the Home screen:
  - Clock Game
  - Memory Game
  - Days Game
  - Seasons Game
  - Prepositions Game
  - Similar Images Game

## Tech Stack

- Java (Android)
- Android SDK (minSdk 23, targetSdk 35)
- Material Components
- Firebase Authentication
- Firebase Realtime Database
- Firebase Analytics
- Gradle Kotlin DSL

## Project Structure

- `app/src/main/java/com/example/lemo/` - Main app screens (welcome, login, signup, home, profile)
- `app/src/main/java/com/example/lemo/games/` - Game activities and shared game base logic
- `app/src/main/res/` - Layouts, drawables, strings, and other Android resources

## Getting Started

### Prerequisites

- Android Studio (latest stable recommended)
- JDK 11
- A Firebase project

### Setup

1. Clone the repository:
   ```bash
   git clone <your-repository-url>
   cd selam
   ```
2. Open the project in Android Studio.
3. Sync Gradle dependencies.
4. Create a Firebase project and register your Android app.
5. Download `google-services.json` and place it in:
   - `app/google-services.json`
6. Enable in Firebase:
   - Authentication (Email/Password)
   - Realtime Database
7. Build and run the app on an emulator or physical device.

## Firebase Data Model (Example)

Each user is stored under:

`users/{uid}`

Example fields:

```json
{
  "name": "User Name",
  "email": "user@example.com",
  "avatar": "avatar_1",
  "points": 0,
  "level": 0,
  "dailyPoints": 0,
  "lastUpdated": "2026-05-07"
}
```

## Build Commands

Use the Gradle wrapper from the project root:

- Windows:
  ```bash
  .\gradlew.bat assembleDebug
  ```
- macOS/Linux:
  ```bash
  ./gradlew assembleDebug
  ```

## Notes

- `google-services.json` is included for Firebase integration. For public/open-source sharing, consider using your own Firebase project configuration.
- If you distribute this repository publicly, review Firebase rules and credentials carefully.
