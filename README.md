<p align="center">
  <img src="docs/assets/app_icon.png" width="180" alt="Nexora Campus App Logo" />
</p>

<h1 align="center">🎓 Nexora — The Ultimate Campus Ecosystem App</h1>

<p align="center">
  <b>A modern, production-grade Android application transforming the university campus experience.</b><br>
  Built with 100% Kotlin, Jetpack Compose, Clean Architecture, MVVM, Hilt, Room, and Firebase.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF.svg?style=flat&logo=kotlin" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat&logo=android" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Design-Material%203-757575.svg?style=flat" alt="Material 3">
  <img src="https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-3DDC84.svg?style=flat" alt="Clean Architecture">
  <img src="https://img.shields.io/badge/Database-Room%20%2B%20Firestore-FFCA28.svg?style=flat&logo=firebase" alt="Room + Firestore">
  <img src="https://img.shields.io/badge/DI-Hilt-000000.svg?style=flat" alt="Hilt">
</p>

---

## 📌 Table of Contents
- [About Nexora](#-about-nexora)
- [Comprehensive Feature Guide](#-comprehensive-feature-guide)
  - [1. Real-Time Campus Weather Intelligence](#1-real-time-campus-weather-intelligence)
  - [2. Student Role & Developer Approval System](#2-student-role--developer-approval-system)
  - [3. Academics, Attendance & Exam Management](#3-academics-attendance--exam-management)
  - [4. Mess Dining & Daily Menus](#4-mess-dining--daily-menus)
  - [5. Campus Events & Organizer Hub](#5-campus-events--organizer-hub)
  - [6. Student Community & Campus Marketplace](#6-student-community--campus-marketplace)
  - [7. Study Material Vault & Offline Viewer](#7-study-material-vault--offline-viewer)
  - [8. Universal Search & Notification Center](#8-universal-search--notification-center)
  - [9. Dark Mode & Material 3 Theming](#9-dark-mode--material-3-theming)
- [Architecture & Technical Infrastructure](#-architecture--technical-infrastructure)
- [Project Directory Structure](#-project-directory-structure)
- [Getting Started & Installation](#-getting-started--installation)
- [Verification & Build Commands](#-verification--build-commands)
- [License](#-license)

---

## 📖 About Nexora

**Nexora** is designed to solve the fragmented digital experience faced by university students. Instead of juggling separate apps for timetables, attendance, mess menus, event registrations, campus notices, and study notes, **Nexora brings everything into a single, cohesive, beautifully crafted Android experience.**

Engineered following Google's recommended Modern Android Development (MAD) practices, Nexora delivers real-time synchronization, offline support, atomic database state management, and modern fluid animations.

---

## 🌟 Comprehensive Feature Guide

### 1. 🌤️ Real-Time Campus Weather Intelligence
Nexora features a dynamic, location-aware weather engine powered by **Open-Meteo REST API** and Android **FusedLocationProviderClient**:

- **Location Autodetection**: Accurately fetches the device's latitude and longitude via `WeatherLocationProvider`.
- **Reverse Geocoding**: Converts GPS coordinates into human-readable city/locality names (e.g. *Lucknow*, *Delhi*) via `android.location.Geocoder`.
- **Home Weather Card**: Clickable header widget showing current condition vector icon, temperature (`28°C`), and city name.
- **Detailed Weather Screen (`WeatherScreen.kt`)**:
  - **Hero Card**: Weather condition icon, large temperature, feels-like metrics (`Feels like 30°C`), and location badge.
  - **Campus Weather Indicators**:
    - 🏃 **Outdoor Activity Rating**: `GOOD` / `MODERATE` / `POOR` (Color-coded pills).
    - 🌧️ **Rain Alert Level**: `LOW` / `MODERATE` / `HIGH`.
    - ☀️ **Heat Alert Level**: `LOW` / `MODERATE` / `HIGH`.
  - **Today's Weather Advice**: Contextual recommendations (e.g., *"Rain is likely today. Consider carrying an umbrella."*, *"It's warm today. Stay hydrated."*).
  - **Weather Details Grid**: Humidity (%), Wind Speed (km/h), Rain (mm), UV Index, Visibility (km), Pressure (hPa).
  - **24-Hour Hourly Forecast**: Horizontal scrollable timeline displaying upcoming weather changes.
  - **7-Day Daily Forecast**: Min/Max temperatures and precipitation probability badges.
  - **Offline Room Caching**: Saves payloads to `WeatherCacheEntity` so weather remains accessible offline with exact timestamps (*"Updated 15 mins ago"*).

---

### 2. 🔐 Student Role & Developer Approval System
A real-time, Firestore-backed role application and review pipeline:

- **Student Submission (`Profile -> Role Requests`)**:
  - Students can apply for verified campus roles (e.g. *Class Representative (CR)*, *Mess Committee*, *Senior Event Manager*).
  - Automatically captures Auth UID, student full name, roll number, organization, reason, and `status = PENDING`.
  - Filters out disallowed roles (*Placement Volunteer*, *Coordinator*, *Member*) and hides roles the student already possesses or has a pending request for.
- **Developer Review Dashboard (`Settings -> Developer -> Role Requests`)**:
  - Restricted to users with developer permissions (`isDeveloper`).
  - **Real-Time Snapshot Listener**: Listens to Firestore collection `roleRequests` using `addSnapshotListener`. Pending requests populate instantly **without restarting the app**.
  - Displays student profile photo, full name, roll number, branch, year, requested role, and submission date.
- **Atomic Approval & Rejection**:
  - **Approve**: Updates Firestore document `roleRequests/{requestId}` (`status = APPROVED`, `reviewedBy`, `reviewedAt`) and atomically appends the role to `users/{userId}.roles`. Updates local Room database and notifies the student.
  - **Reject**: Prompts a confirmation dialog (*"Are you sure you want to reject this role request?"*). On confirmation, sets `status = REJECTED`.

---

### 3. 📚 Academics, Attendance & Exam Management
- **Interactive Timetable**: Schedule view organized by days of the week, displaying course titles, faculty names, time slots, and room locations.
- **Attendance Percentage Tracker**:
  - Visual circular & horizontal progress bars for subject attendance percentages.
  - Highlights minimum criteria threshold warnings (e.g., alert if attendance drops below 75%).
  - Personal activity logging for logging medical leaves or extra classes.
- **Assignments & Exams**: Track upcoming assignment submission deadlines, attachment links, and exam dates.
- **WorkManager Alarms**: `BackgroundSyncWorker` runs background tasks to trigger local notifications for upcoming classes and assignment deadlines.

---

### 4. 🍽️ Mess Dining & Daily Menus
- **Daily Meal Tabs**: Organized sections for **Breakfast**, **Lunch**, **Evening Snacks**, and **Dinner**.
- **Real-Time Announcements**: Important mess notices (e.g., special festival menus, revised meal timings).
- **Mess Feedback**: Rate meals and submit feedback to the Mess Committee.

---

### 5. 🎪 Campus Events & Organizer Hub
- **Student Event Discovery**: Browse technical hackathons, cultural festivals, sports tournaments, and guest lectures.
- **Single-Tap Registration**: Register for events, bookmark saved events, and receive push reminders.
- **Organizer Dashboard**: Authorized event managers can create new events, upload banners via Cloudinary, monitor registration counts, and verify student check-ins.

---

### 6. 💬 Student Community & Campus Marketplace
- **Discussion Forums**: Ask questions, share campus updates, and participate in threaded discussions with upvoting.
- **Campus Marketplace**: Buy, sell, or trade textbooks, lab coats, electronics, and hostel gear.
- **Lost & Found Portal**: Post lost or found items with photo attachments and contact details.
- **Team Finder**: Form teams for hackathons, academic projects, and sports leagues.
- **Content Moderation**: Flag inappropriate posts or comments with automated reporting channels.

---

### 7. 📁 Study Material Vault & Offline Viewer
- **Downloadable Resources**: Access subject-wise lecture notes, lab manuals, and previous year question papers.
- **Direct HTTP Stream Download**: Downloads files directly to external app downloads storage (`DIRECTORY_DOWNLOADS/Nexora`).
- **Universal FileProvider Intent**: Grants temporary URI read permissions so PDFs and documents open reliably in external viewers (Google PDF Viewer, Google Drive, Google Sheets, WPS Office).

---

### 8. 🔍 Universal Search & Notification Center
- **Global Search Indexing**: Instant search across courses, events, study resources, mess menus, and community posts.
- **Search History**: Tracks recent searches with single-tap query clearing.
- **In-App Notification Center**: Categorized notifications (**System**, **Academics**, **Events**, **Mess**) with unread indicators.

---

### 9. 🎨 Dark Mode & Material 3 Theming
- Fully compliant with Material Design 3 guidelines.
- **Theme Modes**: Supports **Light Mode**, **Dark Mode**, and **System Default**.
- Managed via `ThemeViewModel` and persisted in Jetpack DataStore.

---

## 🏗️ Architecture & Technical Infrastructure

Nexora is built adhering to **Clean Architecture** principles separated into distinct layers:

```text
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                   │
│   Jetpack Compose UI  │  ViewModels  │  UI State Flow   │
└────────────────────────────┬────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────┐
│                       Domain Layer                      │
│     Use Cases  │  Domain Models  │  Repository Interfaces │
└────────────────────────────┬────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────┐
│                       Data Layer                        │
│   Room DAO  │  Firestore Data Source  │  Retrofit API    │
└─────────────────────────────────────────────────────────┘
```

- **Dependency Injection**: Hilt scopes singletons, repositories, and ViewModels cleanly.
- **Database Schema**: Room Database (`NexoraDatabase`, Version 27) caches users, timetable, attendance, resources, mess menus, events, calendar tasks, search history, and weather.

---

## 📁 Project Directory Structure

```text
com.example.nexora/
├── core/                        # Shared UI components, theme system, App Widgets
│   ├── theme/                   # Material 3 colors, typography, ThemeViewModel
│   ├── ui/                      # Base composables, background gradient, shimmer
│   └── widget/                  # Android Home Screen Widgets (Classes, Mess, Attendance)
├── data/                        # User entities, room converters, core repositories
│   ├── local/                   # NexoraDatabase (v27), UserDao
│   └── repository/              # AuthRepositoryImpl, UserRepositoryImpl
├── di/                          # Hilt Modules (DatabaseModule, NetworkModule, WeatherModule)
├── features/                    # Modular Feature Domain Architecture
│   ├── academics/               # Timetable, Attendance, Assignments, Exam Schedule
│   ├── calendar/                # Academic Calendar, Personal Tasks, Holidays
│   ├── community/               # Forums, Marketplace, Lost & Found, Team Finder
│   ├── dashboard/               # Home overview, Profile, Role requests, Developer dashboard
│   ├── document/                # Vault & Document Storage
│   ├── events/                  # Campus events discovery & Organizer management
│   ├── mess/                    # Mess menu, meal timings, mess announcements
│   ├── notifications/           # In-app notification center & receivers
│   ├── resources/               # Study materials, download manager, document viewer
│   ├── search/                  # Universal search & history
│   └── weather/                 # Open-Meteo REST API, FusedLocation, Weather screen
└── ui/                          # Navigation & App Entry
    ├── auth/                    # Login, Register, Forgot Password, Splash screens
    ├── navigation/              # NavGraph, Routes definition
    ├── onboarding/              # Onboarding flow
    └── settings/                # Settings screen & Developer settings
```

---

## 🚀 Getting Started & Installation

### Prerequisites
- **Android Studio**: Ladybug / Jellyfish (2024.1+) or newer.
- **Java Development Kit**: JDK 17.
- **Android SDK**: Target SDK 37 (Min SDK 24).

### Step-by-Step Setup

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/krrish2025/Nexora.git
   cd Nexora
   ```

2. **Add `google-services.json`**:
   - Download `google-services.json` from your Firebase Console.
   - Copy it into the `app/` module directory:
     ```text
     Nexora/app/google-services.json
     ```

3. **Configure Local Credentials**:
   - Create a `local.properties` file in the root project folder:
     ```properties
     CLOUDINARY_API_KEY=your_cloudinary_key
     CLOUDINARY_API_SECRET=your_cloudinary_secret
     ```

4. **Build & Run**:
   - Sync project with Gradle files in Android Studio.
   - Run the app on an emulator or physical device (`Shift + F10`):
     ```bash
     ./gradlew assembleDebug
     ```

---

## 🧪 Verification & Build Commands

You can execute Gradle build tasks directly via terminal:

```bash
# Verify Kotlin compilation across all modules
./gradlew compileDebugKotlin

# Run unit tests
./gradlew testDebugUnitTest

# Assemble Debug APK
./gradlew assembleDebug
```

---

## 📄 License

Developed and maintained for the **Nexora Campus Ecosystem**. All rights reserved.
