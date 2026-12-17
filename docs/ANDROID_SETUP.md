# ChessMaster — Android Studio Setup and Build

## Project status at handoff

The initial implementation through Stage 19 is present in the repository. Feature development is paused. The immediate next task is compile verification and build stabilization by GitHub Copilot.

**Important:** the project has not yet had a verified Android Studio Gradle Sync, unit-test run, debug APK build, or device QA. Do not treat source files being committed as proof that the app compiles.

## Toolchain currently configured

- Android Gradle Plugin: 9.6.0
- Gradle distribution: 9.9.3
- Kotlin / Compose compiler plugin: 2.5.0
- Compose BOM: 2026.12.00
- Room: 2.8.5
- KSP: 2.3.4
- JDK: 17
- compileSdk / targetSdk: 37
- minSdk: 24 (Android 7.0)
- Application ID: `com.dokumentiga.chessmaster`

These versions are the repository's current configuration, not a claim that compatibility has already been verified. Copilot must validate them in a real Gradle build and document any required change.

## Gradle Wrapper status

At handoff time, `gradle/wrapper/gradle-wrapper.properties` exists and points to Gradle 9.9.3, but these files are missing:
- `gradlew`
- `gradlew.bat`
- `gradle/wrapper/gradle-wrapper.jar`

GitHub Actions temporarily installs Gradle 9.9.3 directly and runs the Gradle CLI. Copilot's first build-readiness task is to generate and commit a genuine Gradle Wrapper using Gradle 9.9.3, verify it, and update CI to call `./gradlew`.

## Open in Android Studio

1. Clone or download this repository.
2. Open the repository root folder in Android Studio.
3. Set Gradle JDK to JDK 17.
4. Install Android SDK Platform 37 using SDK Manager.
5. Run Gradle Sync.
6. Select the `app` run configuration and use an emulator or Android device.

The first Gradle Sync requires internet access to download build plugins and dependencies. Once installed, the ChessMaster game itself is designed to work offline.

## Commands after the wrapper is generated

Linux/macOS:
```bash
./gradlew --no-daemon testDebugUnitTest
./gradlew --no-daemon assembleDebug
```

Windows:
```bat
gradlew.bat --no-daemon testDebugUnitTest
gradlew.bat --no-daemon assembleDebug
```

Combined CI verification:
```bash
./gradlew --no-daemon clean testDebugUnitTest assembleDebug
```

## GitHub Actions

Workflow: `.github/workflows/android-ci.yml`

Triggers: push, pull request, and manual dispatch.

Expected output: downloadable artifact named `chessmaster-debug-apk`, containing the debug APK when the workflow succeeds.

## Offline and privacy constraints

- The Android manifest intentionally does not declare `android.permission.INTERNET`.
- Do not add a server, account system, analytics, ads, or network-dependent gameplay.
- Build tools may use the network to download dependencies; this does not make the game online.

## Remaining verification

- Gradle Sync/configuration.
- Complete JUnit suite.
- Debug APK compilation and installation.
- Emulator and physical-device smoke tests.
- Performance, lifecycle, accessibility, and data-migration QA.
- Release signing and AAB generation are later release tasks, not part of this compile-readiness handoff.
