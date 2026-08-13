# Security Review & Source Code Audit Report - SignSpeak AI

This audit report identifies critical security risks based on a static source code analysis of the React web and Android mobile applications.

---

## Executive Summary of Findings

- **Total Findings**: 4
- **Critical**: 0
- **High**: 1
- **Medium**: 2
- **Low**: 1

---

## Detailed Vulnerability Report

### Finding 1: Unrestricted Firebase API Key & Config Exposure in Source Repository
- **Finding ID**: SEC-001
- **Severity**: Medium
- **Vulnerability Type**: Insecure Storage of Sensitive Configuration Data
- **CWE Mapping**: CWE-522 (Insufficiently Protected Credentials)
- **OWASP Mapping**: OWASP Top 10:2021-A05 (Security Misconfiguration)
- **File Path**: [firebase.ts](file:///C:/Users/vijay/android%20app/web/src/data/firebase.ts#L18-L25)
- **Endpoint**: Google Firebase SDK initialization
- **Description**: The Firebase Web Configuration containing the API Key, Project ID, and App ID is hardcoded directly inside the source code repository.
- **Evidence**:
  ```typescript
  const firebaseConfig = {
    apiKey: "AIzaSyDa7BXB8s55-LJ-tYVqAs5KrlINSasv2Us",
    authDomain: "pdd-7847d.firebaseapp.com",
    projectId: "pdd-7847d",
    ...
  ```
- **Exploitation Scenario**: An external attacker discovers the public GitHub repository, extracts the Firebase configuration, and uses these credentials to programmatically query/modify user endpoints or abuse billing quotas.
- **Impact**: unauthorized consumption of cloud resources, potential target for billing fraud or DoS.
- **Remediation**: Use environment variables (`import.meta.env.VITE_FIREBASE_API_KEY`) to load keys dynamically.
- **Verification Steps**: Confirm that no production credentials exist in plaintext inside any file committed to git.

---

### Finding 2: Missing Server-Side Rate Limiting on Client Sync Triggers
- **Finding ID**: SEC-002
- **Severity**: High
- **Vulnerability Type**: API Throttling & Abuse Prevention
- **CWE Mapping**: CWE-770 (Allocation of Resources Without Limits or Throttling)
- **OWASP Mapping**: OWASP Top 10:2021-A04 (Insecure Design)
- **File Path**: [App.tsx](file:///C:/Users/vijay/android%20app/web/src/App.tsx#L134-L147)
- **Endpoint**: `saveLibraryState()` Firestore sync calls
- **Description**: The application invokes Firestore document update requests immediately upon client changes (like marking a favorite sign or recording history) without any debounce, rate limiting, or request throttling.
- **Evidence**:
  ```typescript
  const handleRecordUse = async (signId: string) => {
    ...
    await saveLibraryState(user.uid, updated);
  }
  ```
- **Exploitation Scenario**: A malicious user intercepts local calls or scripts a loop that invokes the `saveLibraryState` handler 10,000 times per minute, hitting the daily Firebase read/write limits in minutes, triggering a Denial of Service (DoS) for all active users.
- **Impact**: Denial of service due to database quota exhaustion, cost spike in cloud resource billing.
- **Remediation**: Implement client-side debounce/throttle middleware (e.g. lodash throttle) and server-side Cloud Function rate limits on Firestore collections.
- **Verification Steps**: Verify that rapid clicks do not trigger immediate database writes.

---

### Finding 3: Missing Security Headers on Static Assets
- **Finding ID**: SEC-003
- **Severity**: Low
- **Vulnerability Type**: Missing Security Headers
- **CWE Mapping**: CWE-693 (Protection Mechanism Failure)
- **OWASP Mapping**: OWASP Top 10:2021-A05 (Security Misconfiguration)
- **File Path**: [vite.config.ts](file:///C:/Users/vijay/android%20app/web/vite.config.ts)
- **Endpoint**: Static Website server configuration
- **Description**: The static files are served without critical browser-hardening headers such as Content-Security-Policy (CSP), Strict-Transport-Security (HSTS), and X-Frame-Options.
- **Evidence**: No headers block defined in hosting configs.
- **Exploitation Scenario**: Attacker wraps the site inside an iframe on a malicious landing page to perform a clickjacking attack, tricking the user into clicking a login link.
- **Impact**: Risk of session hijack, clickjacking, or cross-site scripting (XSS) in vulnerable browsers.
- **Remediation**: Add response headers configurations in `firebase.json` under the hosting configuration block or via HTTP proxies.
- **Verification Steps**: Inspect server response headers via browser developer tools.
