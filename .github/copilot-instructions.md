# ChessMaster — Instructions for GitHub Copilot

## Product boundaries
- This is an Android-native, single-player chess game. The player plays against the local computer.
- Core gameplay must remain fully offline. Do not add INTERNET permission, backend services, analytics, accounts, ads, telemetry uploads, or network-dependent gameplay.
- Keep the existing blue-and-white visual identity and Indonesian-first user experience.
- Do not add new product features during the compile-readiness task. Focus on build correctness, tests, and release engineering.

## Required engineering practices
- Read the relevant source files and existing documentation before editing.
- Preserve existing behavior and data compatibility, especially chess rules, Room archive schema/migrations, SharedPreferences session migration, PGN import/export, replay, and settings.
- Do not silently remove tests or weaken assertions to make CI green.
- Do not change Android Gradle Plugin, Kotlin, Gradle, Compose, Room, KSP, compileSdk, targetSdk, or minSdk versions unless a reproducible build failure requires it. Explain any necessary version change.
- Use JDK 17 and the repository's pinned Gradle version (9.9.3) unless verified incompatibility requires a documented adjustment.
- Keep secrets, signing keys, passwords, and tokens out of source control and workflow logs.
- Keep permissions minimal. The manifest currently intentionally has no INTERNET permission.
- Make focused changes, add regression tests for fixes, and document non-obvious decisions.

## Compile-readiness task
1. Inspect the entire repository and identify missing or inconsistent Android/Gradle build files.
2. Ensure the Gradle Wrapper is complete and committed: gradlew, gradlew.bat, gradle/wrapper/gradle-wrapper.jar, and gradle-wrapper.properties. Generate it using the pinned Gradle version 9.9.3; do not fabricate the wrapper JAR.
3. Verify plugin aliases, version catalog entries, KSP/Room configuration, Android namespace, manifest, SDK requirements, and Java/Kotlin JVM target compatibility.
4. Run, in order, Gradle configuration/sync, unit tests, and debug APK compilation. Prefer the wrapper commands:
   - ./gradlew --no-daemon tasks
   - ./gradlew --no-daemon testDebugUnitTest
   - ./gradlew --no-daemon assembleDebug
   - ./gradlew --no-daemon clean testDebugUnitTest assembleDebug
5. Fix genuine compile errors and failing tests without broad refactors or feature additions. For chess engine failures, preserve legal-move correctness and add focused regression tests.
6. Ensure GitHub Actions workflow `.github/workflows/android-ci.yml` runs on pushes, pull requests, and manual dispatch; builds with JDK 17 and the Android SDK Platform matching `compileSdk`; runs unit tests; and uploads the debug APK.
7. Once the wrapper is complete and verified, update the workflow to use `./gradlew` rather than a separately installed Gradle CLI.
8. Review the final diff for accidental generated files, secrets, permission changes, and unrelated edits.

## Reporting requirements
- Do not claim a build or test passed unless the command/workflow actually completed successfully.
- Report exact commands, pass/fail status, and relevant error excerpts.
- If a task cannot be completed in the available environment, state what remains and provide the exact next action.
- Do not start new feature development. Stop after a verified debug build and unit-test result, then summarize the artifact location and remaining device QA/release-signing work.
