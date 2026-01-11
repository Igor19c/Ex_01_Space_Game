# 🚀 Space Game - Intergalactic Adventure

**Space Game** is a dynamic Android arcade application that combines fast-paced gameplay with advanced mobile features like sensor integration and Google Maps API. Players pilot a spaceship through hazardous asteroid fields and alien encounters, collecting stars to achieve high scores and record their legendary journeys.

## 🔑 Google Maps API Configuration

To get the maps working in the project, you need to provide your own Google Maps API Key:

1.  Open the `local.properties` file in the root directory of the project.
2.  Add the following line at the end of the file:
    ```properties
    GOOGLE_MAPS_API_KEY=YOUR_API_KEY_HERE
    ```
3.  Replace `YOUR_API_KEY_HERE` with your actual valid API key from the [Google Cloud Console](https://console.cloud.google.com/).

The project is configured to read this key automatically and inject it into the `AndroidManifest.xml` during the build process.

## ✨ Key Features

### 🎮 Gameplay Experience
*   **Dual Control Modes:** 
    *   **Buttons Mode:** Traditional on-screen left/right controls.
    *   **Sensor Mode:** Immersive steering using the device's **Accelerometer** (Tilt to move).
*   **Dynamic Difficulty:** Choice between **Slow** and **Fast** speeds. Scoring and distance progression scale automatically with the chosen game speed.
*   **Life & Score System:** The player starts with 3 lives (Hearts). Colliding with asteroids or aliens costs a life, while collecting stars grants a **+10 point bonus**.
*   **Real-time Odometer:** Tracks the distance traveled during the flight in meters.

### 🏆 High Scores & Location Tracking
*   **Global Leaderboard:** Saves the top 10 scores locally using `SharedPreferences` and **GSON**.
*   **GPS Integration:** Utilizes `FusedLocationProviderClient` to capture the precise coordinates (Latitude/Longitude) where each high score was achieved.
*   **Interactive Maps:** The "Top 10" screen features an integrated **Google Map**. Clicking on any record automatically zooms the map to the specific location of that achievement.

### 🎨 UI/UX & Design
*   **Material 3 Design:** Built with modern components like `FilterChips` for settings, `MaterialCardView` for list items, and `MaterialButtons`.
*   **Rich Multimedia:** 
    *   Dynamic **Video Backgrounds** in the main menu and game screen.
    *   Smooth **Frame-by-Frame Animations** for the spaceship, aliens, and stars.
    *   Immersive **Sound Effects** and **Haptic Feedback (Vibration)** upon collisions and bonuses.
*   **Immersive Mode:** Automatically hides system bars and locks the orientation to **Portrait** for an uninterrupted gaming experience.

## 🛠️ Technical Implementation

*   **Clean Architecture:** Strict **Separation of Concerns**. The `GameManager` handles pure game logic (logical maps, timers, math), while the `GameActivity` manages the UI updates via a `GameListener` interface.
*   **Kotlin Coroutines:** Asynchronous management of object movement, score accumulation, and game loops for high performance and zero UI-lag.
*   **Pause-Aware Logic:** Custom logic that "freezes" game time when the app moves to the background, ensuring objects don't jump or double-spawn when the player returns.
*   **Runtime Permissions:** Robust handling of location permissions, ensuring the app requests access only when needed for saving scores.

## 📱 Requirements

*   **Android SDK:** API 24 (Nougat) or higher.
*   **Permissions:** 
    *   `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` (For score mapping).
    *   `VIBRATE` (For haptic feedback).
    *   `INTERNET` (For Google Maps data).
*   **Hardware:** Accelerometer required for Sensor Mode.

---
**Developed by Igor - Space Game Project** 🛸
