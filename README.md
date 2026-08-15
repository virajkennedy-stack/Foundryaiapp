# Foundry ⚡

> **Turn Ideas Into Reality.**  
> A high-performance, general-purpose AI workspace designed for ideating, prototyping, and executing complex projects, products, and businesses.

---

## 🌟 Overview

**Foundry** is a modern Android application built with Jetpack Compose and Kotlin. It combines state-of-the-art AI capabilities, persona-driven reasoning archetypes, real-time search & location grounding, and push notifications into a sleek, frosted-glass dark workspace.

---

## ✨ Features

- 🧠 **Multi-Persona Intelligence Engine**: Choose between specialized AI archetypes:
  - *Balanced & Pragmatic*: Clear, concise solutions with optimal brevity.
  - *Deep Technical Architect*: Rigorous system design, edge-case audits, and architecture deep-dives.
  - *Creative & Brainstorming*: Lateral thinking, narrative formulation, and product ideation.
- 🌐 **Real-time Grounding**: Integrated Google Search and Maps/Location tools for dynamic web data and geospatial queries.
- 🔔 **Push Notifications**: Integrated with **OneSignal SDK** for real-time alerts, reminders, and updates.
- 🔒 **Seamless Authentication**: Firebase Auth integration supporting Email/Password and Google Sign-In with Credential Manager.
- 🎨 **Luminous Modern Design System**:
  - Material 3 theming with custom glowing amber/purple gradients (`#FF6B2C` & `#9B51E0`).
  - Frosted glass containers, ambient radial glows, and responsive typography (Plus Jakarta Sans & JetBrains Mono).
- 🎙️ **Voice & Speech Input**: Live audio dictation integration for natural conversational prompts.

---

## 🛠️ Tech Stack & Architecture

- **Language:** [Kotlin](https://kotlinlang.org/) (100%)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material Design 3)
- **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture
- **State Management:** Kotlin Coroutines & `StateFlow`
- **Networking:** Retrofit 2 & OkHttp 3
- **Push Notifications:** [OneSignal Android SDK v5](https://onesignal.com/)
- **Authentication:** Jetpack Credential Manager + Firebase Auth
- **Build System:** Gradle (Kotlin DSL `.gradle.kts`) with Version Catalog (`libs.versions.toml`)

---

## 📁 Project Structure

```text
Foundry/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/
│   │   │   ├── FoundryApplication.kt   # Application class & OneSignal Init
│   │   │   ├── MainActivity.kt         # Single-activity Compose entry point
│   │   │   ├── data/                   # Models, Repositories, API Clients
│   │   │   ├── ui/
│   │   │   │   ├── screens/            # Home, Auth, Onboarding composables
│   │   │   │   ├── components/         # Glass cards, toolbars, buttons
│   │   │   │   └── theme/              # Color schemes, typography, shapes
│   │   │   └── util/                   # Speech recognition, helpers
│   │   └── res/                        # Vector drawables, strings, XML configs
│   └── build.gradle.kts                # App-level dependencies & build rules
├── gradle/
│   └── libs.versions.toml              # Version catalog
├── settings.gradle.kts
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** (Ladybug / Hedgehog or newer)
- **JDK 17** or higher
- **Android SDK** API Level 34+ (compileSdk: 35, minSdk: 26)

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/foundry.git
   cd foundry
   ```

2. **Configure Environment Variables / Secrets:**
   Create a `.env` file in the root directory (refer to `.env.example`):
   ```env
   GEMINI_API_KEY=your_gemini_api_key_here
   ```

3. **Configure OneSignal:**
   In `app/src/main/java/com/example/FoundryApplication.kt`, ensure your App ID is configured:
   ```kotlin
   const val ONESIGNAL_APP_ID = "YOUR_ONESIGNAL_APP_ID"
   ```

4. **Build and Run:**
   - Open the project in **Android Studio**.
   - Sync Gradle dependencies.
   - Select an emulator or connected physical device running Android 8.0 (API 26) or higher.
   - Click **Run (`Shift + F10`)**.

---

## 📱 Push Notifications Setup (OneSignal)

1. Create an account at [OneSignal.com](https://onesignal.com/).
2. Create a new Android App and obtain your **App ID**.
3. Enable Android Notification permission flow (`POST_NOTIFICATIONS`) within the app.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE) - see the LICENSE file for details.
