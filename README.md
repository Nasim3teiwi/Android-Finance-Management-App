# Android Finance Management App

A native Android application for tracking personal income, expenses, budgets, and financial reports. Built with Java and SQLite, the app provides a clean Material Design interface for day-to-day money management.

## Overview

Android Finance Management App helps users register accounts, log transactions, set category-based budgets, and review spending patterns over customizable time periods. All data is stored locally on the device using SQLite, with per-user isolation for categories, transactions, and budgets.

## Features

- **User Authentication** — Register, sign in, and manage profile details with password validation and SHA-256 hashing
- **Dashboard** — Financial summary, recent activity, quick actions, and budget alerts
- **Income & Expenses** — Add, edit, and delete transactions with category assignment
- **Budgets & Goals** — Set daily, weekly, or monthly limits per expense category with on-track / warning / over-budget status
- **Reports** — Income vs. expenses charts, expense breakdown by category, and monthly comparisons across multiple periods
- **Settings** — Light/dark theme toggle, default reporting period, and custom category management
- **Profile** — Update name and change password

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 11 |
| UI | Android XML layouts, Material Components |
| Architecture | Activities, Fragments, Navigation Drawer |
| Database | SQLite via `SQLiteOpenHelper` |
| Build | Gradle (Kotlin DSL), Android Gradle Plugin 8.12 |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 36 |

## Prerequisites

- [Android Studio](https://developer.android.com/studio) (latest stable recommended)
- JDK 11 or higher
- Android SDK with API level 36
- An Android emulator or physical device running Android 8.0+

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd AndroidFinanceManagementApp
```

### 2. Open in Android Studio

1. Launch Android Studio
2. Select **File → Open** and choose the project root directory
3. Wait for Gradle sync to complete

### 3. Run the app

1. Connect a device or start an emulator
2. Click **Run** (▶) or press `Shift + F10`
3. The login screen will appear on first launch — use **Sign Up** to create an account

## Project Structure

```
app/
├── src/main/
│   ├── java/com/example/a1210654_1210442_courseproject/
│   │   ├── MainActivity.java          # Login screen
│   │   ├── SignUpActivity.java        # Registration
│   │   ├── HomeActivity.java          # Main navigation host
│   │   ├── DatabaseHelper.java        # SQLite data layer
│   │   ├── *Fragment.java             # Feature screens
│   │   └── *Dialog.java               # Add/edit dialogs
│   ├── res/
│   │   ├── layout/                    # UI layouts
│   │   ├── values/                    # Strings, colors, themes
│   │   └── menu/                      # Navigation drawer menu
│   └── AndroidManifest.xml
├── build.gradle.kts
DATABASE_REFERENCE.md                  # Database API reference
```

## Database

The app uses a local SQLite database (`FinanceApp.db`) with four tables:

- **users** — Account credentials and profile info
- **categories** — Income and expense categories (13 defaults seeded on registration)
- **transactions** — Income and expense records
- **budgets** — Category spending limits by period

See [DATABASE_REFERENCE.md](DATABASE_REFERENCE.md) for full API documentation.

## Authors

| Student ID | Role |
|------------|------|
| 1210654 | Developer |
| 1210442 | Developer |

## License

This project was developed as a university course project. All rights reserved by the authors.
