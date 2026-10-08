# ConnectTag Result Library (KMP)

[![JitPack](https://jitpack.io/v/connecttag/result-lib-kmp.svg)](https://jitpack.io/#connecttag/result-lib-kmp)
[![Kotlin](https://img.shields.io/badge/kotlin-2.1.0-blue.svg)](https://kotlinlang.org)
[![Platform](https://img.shields.io/badge/platform-android%20%7C%20jvm%20%7C%20ios-lightgrey.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

Production-grade, type-safe `PlatformResult`, API response wrappers, consistency coordination, and structured error handling for **Kotlin Multiplatform (KMP)** projects targeting Android, JVM, and iOS.

---

## 📦 Installation

Add JitPack repository to your root `settings.gradle.kts` (or `build.gradle.kts`):

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Add the dependency to your module's `commonMain` dependencies in `build.gradle.kts`:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.github.connecttag:result-lib-kmp:1.0.0")
        }
    }
}
```

---

## 🚀 Key Features

- **`PlatformResult<T>`**: Comprehensive UI and domain state model with `Idle`, `Empty`, `Loading`, `Success`, and `Failure`.
- **`ApiResponse<T>` & `MainResponseList<T>`**: Standardized, serializable backend envelope handling with zero boilerplate.
- **Structured Error Taxonomy**: Strongly typed errors with `AppError`, `DataFailure`, `ErrorKind`, `ErrorSeverity`, and backend-aligned `ErrorCode` catalog.
- **Consistency Coordination**: `ConsistencyCoordinator` ensures transactional local-first write and rollback operations across storage markers.
- **Injectable Coroutine Dispatchers**: `DispatcherProvider` and `DefaultDispatcherProvider` for multiplatform asynchronous coordination.

---

## 🛠 Usage Examples

### 1. Functional Result Handling

```kotlin
import org.connecttag.lib.result.PlatformResult
import org.connecttag.lib.result.fold
import org.connecttag.lib.result.map

val result: PlatformResult<String> = PlatformResult.Success("ConnectTag")

val message = result.fold(
    onIdle = { "Idle" },
    onEmpty = { "No data" },
    onLoading = { loading -> "Loading: ${loading.message}" },
    onSuccess = { data -> "Data: $data" },
    onFailure = { error -> "Error: ${error.message}" }
)
```

### 2. API Response Handling

```kotlin
import org.connecttag.lib.result.ApiResponse
import org.connecttag.lib.result.toResult

val apiResponse = ApiResponse(result = UserProfile(id = "123"), success = true)
val domainResult: Result<UserProfile> = apiResponse.toResult()
```

### 3. Transactional Consistency Coordination

```kotlin
val coordinator = ConsistencyCoordinator()

val commitResult = coordinator.commit(
    previous = cachedData,
    next = updatedData,
    writeCache = { cache.save(it) },
    updateSyncMarkers = { syncStore.markSynced(it) },
    rollbackCache = { cache.save(it) }
)
```

---

## 📄 License

```text
Copyright 2026 Connect Tag

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```
