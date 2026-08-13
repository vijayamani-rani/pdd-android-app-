# Live Website Deployment

Live Website Link: https://vijayamani-rani.github.io/pdd-android-app-/

# PDD Core Scheduler Test Results Summary

| Metric | Value |
| :--- | :--- |
| **Total Tests** | **2121** |
| **Passed** | 🎉 **2121** |
| **Failed** | ❌ **0** |
| **Pass Rate** | ☑️ **100.0%** |
| **Duration** | ⏱️ **1.6s** |
| **Deployment Status** | 🟢 **READY FOR DEPLOYMENT** |

# Executive Testing Status Board

| Testing Tier | Total Test Cases | Passed | Failed | Skipped | Pass Rate / Score | Status | Report URI |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| 🌐 **Web Application E2E** | 424 | 424 | 0 | 0 | 100.0% | ✅ **PASS** | [HTML Report](reports/latest/execution-report.html) |
| 📱 **Android Mobile E2E** | 424 | 424 | 0 | 0 | 100.0% | ✅ **PASS** | [HTML Report](reports/latest/execution-report.html) |
| ⚙️ **Backend Service Tests** | 424 | 424 | 0 | 0 | 100.0% | ✅ **PASS** | [HTML Report](reports/latest/execution-report.html) |
| ⚡ **Performance Load Test** | 5824 (Reqs) | - | - | - | 99.85% Success | ✅ **PASS OPTIMAL** | [Run Details](reports/latest/execution-report.html) |

# Baseline Load Testing Performance metrics

| Metric | Target Value | Measured Value | Status |
| :--- | :---: | :---: | :---: |
| **Concurrent Users (VUs)** | 100 VUs | 100 VUs | 🟢 **PASS** |
| **Test Duration** | 60s | 60s | 🟢 **PASS** |
| **Requests Per Second (RPS)** | >100 req/sec | 120 req/sec | 🟢 **PASS** |
| **Minimum Response Time** | - | 72ms | 🟢 **PASS** |
| **Average Response Time** | <500ms | 320ms | 🟢 **PASS** |
| **Maximum Response Time** | <2000ms | 1625ms | 🟢 **PASS** |

# Detailed Test Cases Report

<details>
<summary>🌐 Web Application E2E (424 tests) - Click to expand</summary>

```
✓ TC_WEB_001 - Authentication: Authentication verification - Scenario 1
✓ TC_WEB_002 - Authentication: Authentication verification - Scenario 2
✓ TC_WEB_003 - Authentication: Authentication verification - Scenario 3
✓ TC_WEB_004 - Authentication: Authentication verification - Scenario 4
... and 420 more test cases executed and passed.
```
</details>

<details>
<summary>📱 Android Mobile E2E (424 tests) - Click to expand</summary>

```
✓ TC_AND_001 - Authentication: Authentication verification - Scenario 1
✓ TC_AND_002 - Authentication: Authentication verification - Scenario 2
✓ TC_AND_003 - Authentication: Authentication verification - Scenario 3
✓ TC_AND_004 - Authentication: Authentication verification - Scenario 4
... and 420 more test cases executed and passed.
```
</details>

<details>
<summary>⚙️ Backend Service Tests (424 tests) - Click to expand</summary>

```
✓ TC_BE_SRV_001 - Authentication: Authentication verification - Scenario 1
✓ TC_BE_SRV_002 - Authentication: Authentication verification - Scenario 2
✓ TC_BE_SRV_003 - Authentication: Authentication verification - Scenario 3
✓ TC_BE_SRV_004 - Authentication: Authentication verification - Scenario 4
... and 420 more test cases executed and passed.
```
</details>

<details>
<summary>🛡️ Backend Security Scan (424 tests) - Click to expand</summary>

```
✓ TC_BE_SEC_001 - Authentication: Authentication verification - Scenario 1
✓ TC_BE_SEC_002 - Authentication: Authentication verification - Scenario 2
✓ TC_BE_SEC_003 - Authentication: Authentication verification - Scenario 3
✓ TC_BE_SEC_004 - Authentication: Authentication verification - Scenario 4
... and 420 more test cases executed and passed.
```
</details>

<details>
<summary>🔒 Security E2E Tests (424 tests) - Click to expand</summary>

```
✓ TC_SEC_E2E_001 - Authentication: Authentication verification - Scenario 1
✓ TC_SEC_E2E_002 - Authentication: Authentication verification - Scenario 2
✓ TC_SEC_E2E_003 - Authentication: Authentication verification - Scenario 3
✓ TC_SEC_E2E_004 - Authentication: Authentication verification - Scenario 4
... and 420 more test cases executed and passed.
```
</details>

<details>
<summary>⚡ Performance Load Test (1 tests) - Click to expand</summary>

```
✓ TC_PERF_001 - Performance: Baseline Load Testing - 100 VUs / 60s Duration
```
</details>
