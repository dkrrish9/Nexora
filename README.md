<p align="center">
  <img src="docs/assets/app_icon.png" width="190" alt="Nexora Campus App Logo" />
</p>

<h1 align="center">Nexora — Next-Gen Campus Ecosystem App</h1>

<p align="center">
  <b>The Complete All-in-One University Platform for Students, Faculty & Administrators.</b><br>
  Built with 100% Kotlin, Jetpack Compose (Material 3), Clean Architecture + MVVM, Hilt, Room, Firebase, and Open APIs.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF.svg?style=flat&logo=kotlin" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat&logo=android" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Design-Material%203-757575.svg?style=flat" alt="Material 3">
  <img src="https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-3DDC84.svg?style=flat" alt="Clean Architecture">
  <img src="https://img.shields.io/badge/Database-Room%20%2B%20Firestore-FFCA28.svg?style=flat&logo=firebase" alt="Room + Firestore">
  <img src="https://img.shields.io/badge/DI-Hilt-000000.svg?style=flat" alt="Hilt">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow.svg?style=flat" alt="MIT License"></a>
</p>

---

## Table of Contents
- [About Nexora](#about-nexora)
- [Complete APIs & External Services Reference](#complete-apis--external-services-reference)
- [Complete Feature Breakdown](#complete-feature-breakdown)
  - [1. Universal Search](#1-universal-search)
  - [2. Weather Intelligence System](#2-weather-intelligence-system)
  - [3. Interactive Calendar & Personal Tasks](#3-interactive-calendar--personal-tasks)
  - [4. Notifications Center & Real-Time Alerts](#4-notifications-center--real-time-alerts)
  - [5. Timetable & Class Schedule](#5-timetable--class-schedule)
  - [6. Mess Menu & Dining Services](#6-mess-menu--dining-services)
  - [7. Study Resources & Offline File Viewer](#7-study-resources--offline-file-viewer)
  - [8. Assignments & Submissions](#8-assignments--submissions)
  - [9. Attendance Percentage & Goal Tracker](#9-attendance-percentage--goal-tracker)
  - [10. Exam Schedules & Grade Tracker](#10-exam-schedules--grade-tracker)
  - [11. App Settings & Dynamic Theme System](#11-app-settings--dynamic-theme-system)
  - [12. Student Community, Marketplace & Lost-Found](#12-student-community-marketplace--lost-found)
  - [13. Profile, Skills & Role Application Workflow](#13-profile-skills--role-application-workflow)
  - [14. Developer Dashboard & Admin Controls](#14-developer-dashboard--admin-controls)
  - [15. Campus Events & Organizer Hub](#15-campus-events--organizer-hub)
  - [16. Home Screen Widgets (Jetpack Glance)](#16-home-screen-widgets-jetpack-glance)
- [Architecture & Technical Stack](#architecture--technical-stack)
- [Project Directory Structure](#project-directory-structure)
- [Setup & Installation Guide](#setup--installation-guide)
- [Contributors](#contributors)
- [License](#license)

---

## About Nexora

**Nexora** is a unified university campus operating platform engineered to eliminate digital friction for students, representatives, event organizers, and campus developers. Instead of relying on multiple disconnected apps, websites, and chat groups, Nexora consolidates **academics, weather intelligence, dining menus, study materials, student community marketplace, role permissions, calendar management, home screen widgets, and notifications into one high-performance Android app.**

---

## Complete APIs & External Services Reference

Nexora integrates with leading open APIs, cloud infrastructure, and device services:

| API / Service | Endpoint / SDK | Function & Purpose |
| :--- | :--- | :--- |
| **Open-Meteo REST Weather API** | `https://api.open-meteo.com/v1/forecast` | Fetches live current weather, 24-hour hourly forecast, 7-day daily forecast, UV index, precipitation, wind speed, surface pressure, and rain probability without requiring API keys. |
| **Google Fused Location Provider API** | `com.google.android.gms.location` | High-accuracy GPS device location provider used by `WeatherLocationProvider` to retrieve latitude & longitude. |
| **Android Geocoder API** | `android.location.Geocoder` | Reverse-geocodes GPS coordinates into human-readable city and locality names (e.g. *Lucknow*, *Delhi*). |
| **Firebase Cloud Firestore API** | `com.google.firebase.firestore` | Real-time database snapshot listeners (`addSnapshotListener`) for student role requests, user profiles, community forums, marketplace listings, event registrations, and announcements. |
| **Firebase Authentication API** | `com.google.firebase.auth` | User identity management supporting Email/Password and Google OAuth Single-Sign-On. |
| **Cloudinary REST API** | `https://api.cloudinary.com/v1_1/` (via OkHttp) | Secure media storage for high-resolution image uploads, including student profile pictures, study resources, and event banners. |
| **Google Classroom REST API** | `https://classroom.googleapis.com/` | Course roster integration, assignment synchronization, and classroom material access. |
| **Android WorkManager API** | `androidx.work` | Asynchronous background task schedulers (`BackgroundSyncWorker` for class reminders/deadlines and `SyncWorker` for offline queue sync). |
| **Android AlarmManager API** | `android.app.AlarmManager` | Delivers exact timing triggers for timetable alarms and class notifications. |
| **Android FileProvider API** | `androidx.core.content.FileProvider` | Grants secure, temporary Uri access to downloaded PDFs, lecture notes, and lab manuals for external viewers (Google PDF Viewer, Google Drive, WPS Office). |
| **Google Docs Viewer API** | `https://docs.google.com/gview` | Embedded online document viewer to render PDFs and text files directly in the browser without downloading. |
| **Microsoft Office Web Viewer API** | `https://view.officeapps.live.com/op/view.aspx` | Renders Microsoft Office documents (Excel, PowerPoint) in the browser without requiring local MS Office installation. |
| **Firebase Analytics & Crashlytics** | `com.google.firebase.crashlytics` | Real-time crash logging, stability metrics, and usage telemetry. |

---

## Complete Feature Breakdown

### 1. Universal Search
- **Cross-Module Search Indexing**: Instantly searches across courses, timetable subjects, campus events, downloadable study resources, mess menu meals, lost & found items, and community discussions.
- **Real-Time Filtering**: Filter results by category (Academics, Events, Mess, Community, Files).
- **Search History Tracking**: Stores query history locally in Room database (`SearchHistoryEntity`) with single-tap query clearing.

---

### 2. Weather Intelligence System
- **GPS Location Detection**: Obtains real-time latitude & longitude using `FusedLocationProviderClient`.
- **Reverse Geocoding**: Converts coordinates to human-readable city names (e.g., *Lucknow*) via `android.location.Geocoder`.
- **Home Weather Card**: Header card with weather condition vector icons, current temperature (`28°C`), and city name. Clickable with ripple feedback to open `WeatherScreen`.
- **Detailed Weather Screen (`WeatherScreen.kt`)**:
  - **Weather Hero Card**: Condition icon, large temperature, feels-like metrics (`Feels like 30°C`), and location tag.
  - **Campus Weather Indicators**:
    - **Outdoor Activity Rating**: `GOOD` / `MODERATE` / `POOR` (Color-coded pills).
    - **Rain Alert Level**: `LOW` / `MODERATE` / `HIGH`.
    - **Heat Alert Level**: `LOW` / `MODERATE` / `HIGH`.
  - **Today's Weather Advice**: Contextual recommendation generated from real metrics (e.g. *"Rain is likely today. Consider carrying an umbrella."*, *"It's warm today. Stay hydrated."*).
  - **Weather Details Grid**: Humidity (%), Wind Speed (km/h), Rain (mm), UV Index, Visibility (km), Pressure (hPa).
  - **24-Hour Hourly Forecast**: Horizontal scrollable timeline displaying upcoming weather changes.
  - **7-Day Daily Forecast**: Min/Max temperatures and precipitation probability badges.
  - **Offline Room Caching**: Saves payloads to `WeatherCacheEntity` so weather remains accessible offline with exact timestamps (*"Updated 15 mins ago"*).

---

### 3. Interactive Calendar & Personal Tasks
- **Unified Academic Calendar**: Displays academic holidays, exam schedules, sports tournaments, and college events on an interactive calendar grid.
- **Personal Tasks & To-Dos**: Add, edit, and check off personal academic tasks and study goals.
- **Holiday Directory**: Built-in directory of gazetted and institutional holidays.

---

### 4. Notifications Center & Real-Time Alerts
- **Categorized Alerts**: Dedicated streams for **System**, **Academics**, **Events**, and **Mess Announcements**.
- **Unread Badge Counters**: Badge counts on the Home top bar.
- **Notification Preferences**: Customizable notification settings per category.

---

### 5. Timetable & Class Schedule
- **Day-Wise Schedule**: Interactive day tabs (Monday to Saturday) showing current and upcoming classes.
- **Class Details**: Course title, code, instructor name, room number, building, and exact time slots.
- **Active Class Highlight**: Automatically highlights the current running class based on device system time.

---

### 6. Mess Menu & Dining Services
- **4-Meal Tabs**: Organized menu views for **Breakfast**, **Lunch**, **Evening Snacks**, and **Dinner**.
- **Special Meals & Updates**: Highlights special holiday menus or dietary tags (Vegetarian/Non-Vegetarian).
- **Mess Timings & Announcements**: Real-time notifications from the Mess Committee regarding schedule shifts.
- **Feedback System**: Rate meal quality and submit feedback.

---

### 7. Study Resources & Offline File Viewer
- **Categorized Material**: Lecture slides, hand-written notes, lab manuals, and previous year question papers.
- **Direct HTTP Stream Downloading**: Reliable stream downloader downloading files to `DIRECTORY_DOWNLOADS/Nexora`.
- **Universal External Document Viewer**: Configured with secure `FileProvider` URI permissions so downloaded files open seamlessly in external PDF viewers (Google PDF Viewer, Google Drive, Google Sheets, WPS Office).

---

### 8. Assignments & Submissions
- **Assignment Manager**: View pending, submitted, and overdue assignments with deadline countdowns.
- **Google Classroom Integration**: Syncs coursework directly with Google Classroom via Retrofit APIs.
- **Attachment Links & Documents**: Upload or attach submission links.

---

### 9. Attendance Percentage & Goal Tracker
- **Subject-Wise Tracker**: Visual circular and horizontal progress bars indicating present/absent class counts.
- **75% Threshold Warnings**: Automated alerts if attendance dips below university minimum requirements.
- **Attendance Calculator**: Simulates how many future classes must be attended to achieve a desired target percentage (e.g. 75% or 80%).
- **Personal Attendance Logs**: Log duty leaves, medical leaves, or extra classes manually.

---

### 10. Exam Schedules & Grade Tracker
- **Exam Timetable**: Dates, times, seating arrangements, and syllabus links for mid-term and end-term exams.
- **Grade & CGPA Tracker**: Log subject marks, semester credits, and calculate CGPA/SGPA progression graphs.

---

### 11. App Settings & Dynamic Theme System
- **Theme Modes**: Supports **Light Mode**, **Dark Mode**, and **System Default**.
- **DataStore Persistence**: Theme preference persisted seamlessly across app launches via `ThemeViewModel` and DataStore Preferences.
- **Developer Shortcut**: Direct navigation to Developer Dashboard for authorized admin users.

---

### 12. Student Community, Marketplace & Lost-Found
- **Discussion Forums**: Ask academic questions, share project ideas, and upvote helpful answers.
- **Campus Marketplace**: Buy, sell, or rent used textbooks, hostel appliances, cycles, and electronics.
- **Lost & Found Portal**: Upload lost/found items with photos, descriptions, and contact info.
- **Team Finder**: Post team openings for hackathons, sports leagues, and group projects.
- **Content Moderation**: Flag objectionable posts for moderation review.

---

### 13. Profile, Skills & Role Application Workflow
- **Student Profile**: Displays photo, full name, roll number, department, year, hostel room, and verified badges.
- **Skill Badges**: Add technical skills (e.g., *Kotlin*, *Python*, *Figma*) and achievements.
- **Student Role Applications**:
  - Apply for student leadership roles (*Class Representative*, *Mess Committee*, *Event Manager*).
  - Stores application documents in Firestore `roleRequests` collection with student roll number, reason, and `status = PENDING`.
  - Filters out disallowed roles and roles already assigned.

---

### 14. Developer Dashboard & Admin Controls
- **Access Control**: Gated behind `isDeveloper` verification (`Developer`, `developer`, `super_admin`, `admin`).
- **Role Requests Approval**:
  - **Real-Time Snapshot Listener**: Listens to Firestore `roleRequests` (`status = PENDING`). Applications populate automatically without restarting the app.
  - **Atomic Approval**: Updates Firestore document `roleRequests/{id}` (`status = APPROVED`, `reviewedBy`, `reviewedAt`) and updates student document `users/{userId}.roles`.
  - **Rejection Dialog**: Prompts confirmation modal before marking request `REJECTED`.
- **Content Moderation Panel**: Approve, reject, or delete flagged community posts to maintain a healthy campus environment.
- **App Bug Reports & Feedback**: View, track, and manage incoming bug reports and feature requests directly from the dashboard.
- **Manual Role Assignment**: Assign or revoke roles manually across all registered student profiles.

---

### 15. Campus Events & Organizer Hub
- **Event Discovery**: Filter events by Technical, Cultural, Sports, and Workshops.
- **Registration & Bookmarks**: Single-tap RSVP and bookmark saved events.
- **Organizer Dashboard**: Event managers can create events, upload Cloudinary banners, and track attendee check-in counts.

---

### 16. Home Screen Widgets (Jetpack Glance)
- **Glance App Widgets**: Material 3 home screen widgets built with Jetpack Glance for at-a-glance campus updates without opening the app.
- **Supported Modules**: Dedicated widgets for **Classes**, **Mess Menu**, **Attendance**, and **Assignments**.
- **Configurable Display**: Per-widget configuration support (`WidgetConfigureActivity`) with theme-aware rendering and automatic background refresh.

---

## Architecture & Technical Stack

Nexora strictly follows Google's **Clean Architecture** recommendations:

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

- **Persistence**: Room Database (`NexoraDatabase`, Schema Version 28) + DataStore Preferences.
- **Dependency Injection**: Hilt (Dagger + KSP).
- **Asynchronous Flow**: Kotlin Coroutines & Flow (`callbackFlow`, `stateIn`).
- **Authentication**: Google Credential Manager API (Google ID) & Firebase Authentication.
- **Home Screen Widgets**: Jetpack Glance (`GlanceAppWidget` + Material 3) for Classes, Mess, Attendance, and Assignments widgets.
- **Image Loading**: Coil for seamless, memory-efficient Compose image rendering.
- **Performance Optimizations**: Kotlinx Collections Immutable for Recomposition stability, and Android Core Splashscreen API for cold start optimizations.

---

## Project Directory Structure

```text
com.example.nexora/
├── core/                        # Core utilities, theme system, App Widgets
│   ├── theme/                   # Material 3 color palettes, typography, ThemeViewModel
│   ├── ui/                      # Base composables, background themes, shimmer effect
│   └── widget/                  # Jetpack Glance Home Widgets (Classes, Mess, Attendance, Assignments)
├── data/                        # Core models, Room database, shared repositories
│   ├── local/                   # NexoraDatabase (v28), UserDao, PendingSyncDao
│   └── repository/              # AuthRepositoryImpl, UserRepositoryImpl
├── di/                          # Hilt Modules (DatabaseModule, NetworkModule, WeatherModule)
├── features/                    # Feature Domain Modules
│   ├── academics/               # Timetable, Attendance, Assignments, Exam Schedule
│   ├── calendar/                # Calendar views, Personal Tasks, Holidays
│   ├── community/               # Discussions, Marketplace, Lost & Found, Team Finder
│   ├── dashboard/               # Home screen, Profile, Role requests, Developer Dashboard
│   ├── events/                  # Campus events discovery & Organizer hub
│   ├── mess/                    # Mess menu, meal timings, mess announcements
│   ├── notifications/           # In-app notification center & receivers
│   ├── resources/               # Study materials, download manager, document viewer
│   ├── search/                  # Universal search & search history
│   └── weather/                 # Open-Meteo REST API, FusedLocation, Weather screen
└── ui/                          # Navigation & App Entry
    ├── auth/                    # Login, Register, Forgot Password, Splash screens
    ├── navigation/              # NavGraph, Routes constants
    ├── onboarding/              # Onboarding flow
    └── settings/                # Settings screen & Developer settings
```

---

## Setup & Installation Guide

### Prerequisites
- **Android Studio**: Ladybug / Jellyfish (2024.1+) or newer.
- **JDK**: Java 17.
- **Android SDK**: API 34+ (Target SDK 37, Min SDK 26).

### Step-by-Step Instructions

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/dkrrish9/Nexora.git
   cd Nexora
   ```

2. **Add `google-services.json`**:
   - Download `google-services.json` from your Firebase Console.
   - Place it inside the `app/` directory:
     ```text
     Nexora/app/google-services.json
     ```

3. **Configure API Secrets**:
   - Edit `local.properties` in the project root:
     ```properties
     CLOUDINARY_API_KEY=your_cloudinary_key
     CLOUDINARY_API_SECRET=your_cloudinary_secret
     ```

4. **Build & Install on a Device**:
   - Connect a physical Android device with **USB Debugging** enabled to your workstation (recommended) and run:
     ```bash
     ./gradlew installDebug
     ```
   - To run the app on an Android Emulator instead, open the project in Android Studio and use the built-in **Run** button.

---

## Contributors

Nexora is designed and built by:
- **Krrish Dixit**
- **Ayushi Gupta**

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

Copyright (c) 2026 **Krrish Dixit** and **Ayushi Gupta**.
