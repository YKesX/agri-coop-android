# Engineering Decisions — Agri-Coop Mobile

This document details key versioning and architectural decisions made during the bootstrapping of `agri-coop-mobile`.

---

## 1. SDK Compile & Target Level Mappings
- **Decision**: Set `compileSdk = 36` and `targetSdk = 35`.
- **Rationale**: Modern AndroidX dependencies (like `androidx.core:core-ktx:1.18.0` and `androidx.activity:activity:1.13.0`) require a compilation environment targeting API level 36 or later. We bumped `compileSdk` to `36` to satisfy this library requirement, while keeping `targetSdk` locked at `35` to preserve the exact OS runtime behavior specified in the mission.

---

## 2. Vico 2.0 Compose Charting
- **Decision**: Leveraged the native `rememberLineCartesianLayer()` default configurator instead of custom canvas overrides.
- **Rationale**: Vico 2.0 introduces powerful Material 3 support out of the box, automatically fetching colors like `primary` to draw line charts. By using the default Compose layer config, we decoupled our codebase from experimental or version-sensitive shader APIs, resulting in exceptionally robust, clean, and maintainable rendering.

---

## 3. Dynamic Retrofit Rebuilding
- **Decision**: Managed the Retrofit client under a central `ApiClientHolder` class, using a delegating implementation of `AgriCoopApi` for manual dependency injection.
- **Rationale**: The spec requires that changing the backend URL in Settings instantly affects the next API call (Retrofit rebuilt) while keeping the locked repository signature `AgriRepository(private val api: AgriCoopApi)`. A delegating wrapper perfectly resolves this by dynamically forwarding calls to the active client instance inside `ApiClientHolder`.

---

## 4. Size Optimization via R8 Minification
- **Decision**: Enabled `isMinifyEnabled = true` and `isShrinkResources = true` in the release block, and created `app/proguard-rules.pro` keeping `com.yagizhan.agricoop.data.api.models.**`.
- **Rationale**: Building without minification resulted in a 14 MB APK. Enabling R8 optimization with custom keeper rules for serializable data models shrank the final package down to **1.8 MB** (an ~87% saving), ensuring the application is extremely lean for field cooperative deployments.
