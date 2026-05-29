# Agri-Coop Mobile

Agri-Coop Mobile is the native Android companion application for the Şanlıurfa Agricultural Cooperative project, developed in Kotlin and Jetpack Compose with Material 3.

It connects to an AWS-hosted REST API to display key indicators (statistics, village metrics, crop prices, active alerts) and real-time soil moisture trends for field cooperative staff.

More info on the AWS Backend: [agri-coop-deployment](https://github.com/YKesX/agri-coop-deployment)
---

## Features

- **Dynamic Connection Settings**: Rebuilds the Retrofit connection pool dynamically when the user configures the API base URL.
- **Safe Network Integration**: Employs a custom `BlacklistManager` parsing high-performance host rules (supporting Hagezi Ultimate lists) with dynamic cleartext IP allowance. you can find the blacklist used [here](https://raw.githubusercontent.com/hagezi/dns-blocklists/main/hosts/ultimate.txt)

---

## Requirements

- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 35 (Android 15)
- **Gradle**: 9.1.0 (with Kotlin DSL)
- **Kotlin**: 2.0+

---

## Getting Started

### 1. Build Debug APK
To assemble a development debug build:
```bash
./gradlew :app:assembleDebug
```

### 2. Build Release APK
To assemble the highly optimized, minified, and R8-shrunk production APK (approx. **1.8 MB**):
```bash
./gradlew :app:assembleRelease
```
The compiled APK will be generated at `app/build/outputs/apk/release/app-release.apk`.
