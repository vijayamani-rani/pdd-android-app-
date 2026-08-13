# SignSpeak AI - Multi-Platform Gesture Recognition & Assistant System

An academic-grade, enterprise-ready multi-platform software suite featuring a **Native Android Application** and a **React Web Application** connected to a unified **Firebase Cloud Backend** for real-time synchronization, accompanied by a comprehensive **E2E Automation Testing Framework**.

---

## 🏛️ Project Architecture & Directory Structure

The project is structured into three clean, independent, and dedicated folders:

```
pdd-android-app-/
│
├── mobile/                 # Native Android Application (Kotlin / Jetpack Compose)
│   ├── src/main/java/      # Source code files (Auth, Profile, ML recognition, UI)
│   ├── build.gradle.kts    # Android module build definitions
│   └── google-services.json# Firebase configuration file for Android SDK
│
├── web/                    # Responsive Web Application (React / Vite / TypeScript)
│   ├── src/                # Web components, pages, context, and data modules
│   ├── package.json        # Node.js web app scripts and package dependencies
│   └── vite.config.ts      # Vite server and compiler configurations
│
└── automation/             # E2E QA Testing & Reporting Framework (Node.js)
    ├── tests/              # E2E test scripts (Selenium Web, Appium Android)
    ├── data/               # 424 test cases registry database (test-cases-db.js)
    ├── utils/              # Excel, HTML dashboard, and Markdown report compilers
    └── package.json        # Automation runner scripts and dependencies
```

---

## 🔄 Unified Cloud Synchronization Backend

Both the Android application and the Web application connect to the **same Firebase backend (`pdd-7847d`)** in real-time, ensuring immediate cross-platform synchronization:

1. **Authentication**:
   - Built on **Firebase Authentication**. A user registered on the Web app can immediately login on the Android app, and vice versa, using the same credentials.
2. **Cloud Database (Firestore)**:
   - **User Profiles**: Stored under `/users/{uid}`, updating names, bios, and contacts instantly on both devices.
   - **Translation History**: Stored under `/users/{uid}/history/{entryId}`, syncing translation records and confidence scores.
   - **Saved Signs (Favorites)**: Stored under `/users/{uid}/library/saved`, enabling cross-device bookmarks.
3. **On-Device AI Inference**:
   - Both frontends run **Google MediaPipe Tasks Vision** models locally to perform real-time hand-landmark tracking and gesture classification, connecting the classified sign tokens to the synchronized user database.

---

## 🚀 Execution Guide & Running Commands

Follow these steps and exact commands to execute each component of the project:

### 1. Web Application (`web/`)
Runs a local development server for testing the responsive web frontend.
- **Project Folder Path**: `C:\Users\vijay\android app\web`
- **Commands**:
  ```powershell
  # Step 1: Navigate to the web folder
  cd "C:\Users\vijay\android app\web"
  
  # Step 2: Install Node.js packages
  npm install
  
  # Step 3: Start the local Vite development server
  npm run dev
  ```
  *After running, open `http://localhost:5173` in any browser.*

### 2. Android Application (`mobile/`)
Compiles, builds, and runs the native Android App.
- **Project Folder Path**: `C:\Users\vijay\android app\`
- **Using Android Studio**:
  1. Open Android Studio and choose **Open**.
  2. Select the directory `C:\Users\vijay\android app`.
  3. Wait for the Gradle build to sync.
  4. Select a connected device/emulator and press the **Run** button.
- **Using Command Line (Gradle)**:
  ```powershell
  # Step 1: Navigate to the project root folder
  cd "C:\Users\vijay\android app"
  
  # Step 2: Compile the debug APK
  .\gradlew assembleDebug
  
  # Step 3: Run unit tests
  .\gradlew test
  ```
  *The generated APK will be output to: `mobile\build\outputs\apk\debug\mobile-debug.apk`*

### 3. E2E QA Automation Suite (`automation/`)
Executes Selenium Web tests, Appium Android tests, and compiles the Excel/HTML dashboards.
- **Project Folder Path**: `C:\Users\vijay\android app\automation`
- **Commands**:
  ```powershell
  # Step 1: Navigate to the automation folder
  cd "C:\Users\vijay\android app\automation"
  
  # Step 2: Install testing packages (Selenium, XLSX, etc.)
  npm install
  
  # Step 3: Run all E2E test suites (2,121 test cases)
  node tests/web-e2e.test.js
  node tests/android-e2e.test.js
  node tests/backend-service.test.js
  node tests/performance.test.js
  
  # Step 4: Generate Excel and HTML dashboards
  node utils/report-generator.js
  ```
  *The reports will be saved under: `automation/reports/Test Results/`*
