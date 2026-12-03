# Pocket Bot

Pocket Bot is a lightweight Android floating companion. The first milestone focuses on a reliable overlay that can be dragged above other apps.

## Current milestone
- Native Android app written in Kotlin.
- Requests Android display-over-other-apps permission.
- Starts a foreground service and displays a draggable robot.
- Keeps the robot inside screen bounds.
- Tapping the robot opens and closes a small status panel.

Quick Notes, Quick Timer, autonomous movement, saved position, and richer animation are planned for later milestones.

## Build
The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, and Java 17. Build with `gradle assembleDebug`.

GitHub Actions builds a debug APK on pushes and pull requests to `main` and `test`. The APK is uploaded as the `pocket-bot-debug` workflow artifact. For a stable installable version, use the artifact from a successful run on `main`.

## Branches
- `main`: stable versions; only merge tested changes here.
- `test`: active development.

Every source and build-configuration file starts with a short comment describing its purpose and responsibility.
