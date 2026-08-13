# Backend Inventory - SignSpeak AI

## Technology Stack
- **Web App**: React, Vite, TypeScript, Lucide React icons, CSS, Mediapipe tasks-vision (for hand-gesture landmark detection).
- **Mobile App**: Kotlin, Jetpack Compose, CameraX (Camera2 integration), Mediapipe tasks-vision Android SDK, Firebase BOM.
- **Serverless/Database**: Firebase (Authentication, Firestore document database, Hosting, Storage).
- **Environment**: Node.js v20+ for local development and build runners; Gradle & JDK 17 for Android application compilations.

## Architecture
- **Layered Client-Server Architecture**:
  - The Android app and Web app function as client-side interfaces.
  - The application relies on Firebase services for authentication, user management, and user transaction history sync.
  - Machine learning models for gesture recognition (Mediapipe) run locally on the client devices (CPU/GPU) using WebGL or native Android shaders to process video stream frames instantly without server overhead.

## API Structure
- **Firebase SDK Client API**: Web app and Mobile app communicate directly with Google Firebase endpoints using native secure SDK calls.
- **PWA Asset Routes**: A client-side router maps pages (`/`, `/home`, `/library`, `/saved`, `/sign-ai`, `/history`, `/profile`) inside the app container.

## Authentication
- **Firebase Authentication**:
  - JWT Tokens managed automatically by the Firebase SDK.
  - Security rules on Firestore restrict access based on the request's token (`request.auth.uid`).

## Database & ORM
- **Cloud Firestore**: Document-based NoSQL database schema:
  - `/users/{uid}`: Profile details document.
  - `/users/{uid}/history/{entryId}`: User translation transaction logs.
  - `/users/{uid}/library/saved`: User favorites and dictionary stats.

## Additional Services
- **Mediapipe tasks-vision**: local asset `gesture_recognizer.task` loaded into device memory for on-device E2E machine learning.
