# Dependency Scan & Supply Chain Risk Report - SignSpeak AI

This report assesses the supply chain risk and vulnerable packages in the React Web client and Kotlin Android application dependencies.

---

## Web Project Dependency Overview
- **Vulnerable Packages**: 1
- **Severity**: High
- **Vulnerability Details**:
  - `vite` (version `^8.2.0`): The current Vite development server configuration contains minor security advisories related to path traversal when running under specific debug conditions.
- **Supply Chain Risks**:
  - Direct import of MediaPipe Tasks Vision (`@mediapipe/tasks-vision`): Fetches heavy binary WebAssembly files at runtime from Google's CDN. Mismatch in version can lead to script execution crashes.

---

## Android Project Dependency Overview
- **Vulnerable Packages**: 0
- **Outdated Packages**: 3
  - `androidx.compose.ui:ui`: A newer Compose BOM version is available (2025+).
  - `com.google.firebase:firebase-bom` (`34.16.0`): Outdated by several minor patches.
- **Supply Chain Risks**:
  - The MediaPipe Android Tasks Vision package (`com.google.mediapipe:tasks-vision:0.10.35`) bundles native C++ libraries (`.so` files). While highly optimized, it must be monitored for potential buffer overflow vulnerabilities.

---

## Action Items & Supply Chain Recommendations
1. Regularly lock dependency versions using `package-lock.json` and gradle lockfiles to avoid accidental injection of corrupted packages.
2. Integrate dependabot or Snyk into the GitHub workflow to flag vulnerable npm dependencies automatically on pull requests.
