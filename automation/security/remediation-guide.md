# Remediation Guide - SignSpeak AI Vulnerability Resolution

This document provides actionable remediation guidelines for security issues identified during the code audit.

---

## 1. Firebase API Key Exposure (SEC-001)

### Solution
Move credentials from the source files to a secure environment variables configuration.

### Implementation Steps
1. Create a `.env` file in the `web` folder:
   ```env
   VITE_FIREBASE_API_KEY=AIzaSyDa7BXB8s55-LJ-tYVqAs5KrlINSasv2Us
   VITE_FIREBASE_PROJECT_ID=pdd-7847d
   VITE_FIREBASE_APP_ID=1:679552468110:web:d2bc795ebceb6932f1b5df
   ```
2. Modify `firebase.ts` to retrieve values from environment variables:
   ```typescript
   const firebaseConfig = {
     apiKey: import.meta.env.VITE_FIREBASE_API_KEY,
     authDomain: `${import.meta.env.VITE_FIREBASE_PROJECT_ID}.firebaseapp.com`,
     projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID,
     storageBucket: `${import.meta.env.VITE_FIREBASE_PROJECT_ID}.firebasestorage.app`,
     messagingSenderId: "679552468110",
     appId: import.meta.env.VITE_FIREBASE_APP_ID
   };
   ```
3. Exclude the `.env` file in `.gitignore`.

---

## 2. API Throttling & Abuse Prevention (SEC-002)

### Solution
Implement client-side debounce/throttle functions to restrict database write frequencies.

### Implementation Steps
1. Install lodash-es or write a custom throttle function.
2. Update database calls in `App.tsx` using the throttle pattern:
   ```typescript
   import { throttle } from "lodash-es";

   const throttledSaveLibraryState = throttle(async (uid, updated) => {
     await saveLibraryState(uid, updated);
   }, 3000, { trailing: true }); // Maximum one write request every 3 seconds
   ```

---

## 3. Missing Security Headers (SEC-003)

### Solution
Define custom security headers in the Hosting properties inside the deployment configuration.

### Implementation Steps
1. Open the project configuration `firebase.json`.
2. Add a `headers` object inside the `hosting` section:
   ```json
   "hosting": {
     "headers": [
       {
         "source": "/**",
         "headers": [
           { "key": "X-Frame-Options", "value": "DENY" },
           { "key": "X-Content-Type-Options", "value": "nosniff" },
           { "key": "Referrer-Policy", "value": "strict-origin-when-cross-origin" },
           { "key": "Content-Security-Policy", "value": "default-src 'self' https://*.firebaseapp.com https://*.googleapis.com;" }
         ]
       }
     ]
   }
   ```
