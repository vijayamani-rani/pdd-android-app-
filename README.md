# SignSpeak AI

A native Android sign-language assistant with Firebase authentication and a
warm glassmorphism visual system inspired by the supplied references.

## Firebase setup

1. Create or open a project in the [Firebase console](https://console.firebase.google.com/).
2. Add an Android app using package name `com.example.amberhome`.
3. Download `google-services.json` and place it at `app/google-services.json`.
4. In **Authentication → Sign-in method**, enable **Email/Password**.
5. Create a **Cloud Firestore** database.
6. Deploy the included owner-only rules with `firebase deploy --only firestore:rules`,
   or paste `firestore.rules` into the Firestore Rules editor and publish it.

If `app/google-services.json` is not present, the project now builds in an
offline demo mode. Registration and sign-in are stored only on the device in
that mode. Adding the Firebase file and syncing Gradle automatically switches
the same UI to Firebase Authentication and Cloud Firestore.

## Run

Open the project in Android Studio with JDK 17, allow Gradle to sync, and run
the `app` configuration on an Android 7.0+ device or emulator with Google Play
services.

The app now provides:

- Firebase email/password registration and persistent sessions
- Password-reset emails
- Cloud Firestore user profiles under `users/{uid}`
- Cloud-synced profile preferences, favorites, recent signs, usage counts, and downloaded packs
- Per-user Firestore security rules
- Sign-out by tapping the profile avatar
- Responsive recognition home screen and capability grid
