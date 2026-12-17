# Handoff to GitHub Copilot — Compile Readiness

## Objective

Development of new ChessMaster features is paused. The next owner of implementation work is GitHub Copilot. Its first and only assignment is to make the existing Android project compile, run its automated unit tests, and produce a debug APK through GitHub Actions.

Repository: https://github.com/dokumentiga-gif/ChessMaster

## Current project snapshot

- Android application written in Kotlin with Jetpack Compose and Material 3.
- Application ID / namespace: `com.dokumentiga.chessmaster`.
- minSdk 24, compileSdk 37, targetSdk 37.
- Java and Kotlin bytecode target: 17.
- Gradle distribution configured as 9.9.3.
- Android Gradle Plugin 9.6.0; Kotlin 2.5.0; Compose BOM 2026.12.00; Room 2.8.5; KSP 2.3.4.
- Room database is used for local game archives.
- No INTERNET permission is intentionally declared in the app manifest.
- The repository currently contains `gradle/wrapper/gradle-wrapper.properties`, but the wrapper scripts and JAR were not present at handoff time. Copilot must generate and commit a real wrapper, not create placeholder binaries.
- Automated Android build and tests have not yet been verified on this project.

## Work already prepared in this repository

- `.github/workflows/android-ci.yml`: CI workflow that installs JDK 17 and Android SDK Platform 37, uses Gradle 9.9.3 directly while the wrapper is incomplete, runs unit tests plus debug APK compilation, and uploads the APK.
- `.github/copilot-instructions.md`: repository-wide Copilot instructions and task boundaries.
- This document: handoff checklist and acceptance criteria.

## Copilot assignment

1. Inspect all Gradle and Android project files.
2. Generate and commit a complete Gradle Wrapper pinned to 9.9.3.
3. Run Gradle configuration, all local unit tests, and debug APK build.
4. Fix actual compile/test failures with minimal changes and regression tests.
5. Change CI to use the verified wrapper.
6. Push the changes and confirm the GitHub Actions workflow is green.
7. Do not add features, backend/network functionality, INTERNET permission, or unrelated refactors.

Follow `.github/copilot-instructions.md` as the detailed engineering contract.

## Acceptance criteria

- [ ] Complete Gradle Wrapper is committed and executable.
- [ ] Gradle project configuration succeeds with JDK 17.
- [ ] `testDebugUnitTest` passes.
- [ ] `assembleDebug` succeeds.
- [ ] GitHub Actions runs on push, pull request, and manual dispatch.
- [ ] CI uses the committed wrapper after it is verified.
- [ ] CI uploads `app/build/outputs/apk/debug/*.apk`.
- [ ] No secrets are committed and no INTERNET permission is introduced.
- [ ] Copilot reports actual workflow run URL, commit, commands, test result, APK artifact, and any remaining device QA.

## What is not part of this handoff

- New gameplay features or AI enhancements.
- Play Store release, production signing, or publishing.
- Claims of device compatibility without emulator/physical-device testing.
- Enabling online play or adding a server.

## How the maintainer should start Copilot

Open this repository in GitHub, open the issue **“[Copilot] Compile and verify ChessMaster Android project”**, and assign it to the Copilot coding agent if that option is available. Ask Copilot to follow this document and the repository-wide instructions. Review its pull request and the Actions run before merging.
