# Pocket Bot

Pocket Bot is a native Android AI companion with a floating robot that can open a full assistant workspace.

## Current UI milestone

- Native Android interface written in Kotlin.
- Dark navy visual system with electric-blue and violet accents.
- Friendly Tech floating mascot with a blue scarf and no wheels.
- Lightweight hover and blink animation for the floating companion.
- Home/chat, Activity, Library, Tools, and Settings navigation.
- Task details, approval preview, file manager, model/provider, and memory screens.
- Conversation drawer and model selection entry points.
- Existing double-tap behaviour is preserved: double-tap opens the workspace; double-tap while the workspace is visible starts a new chat in that same workspace.
- Interface-only preview: AI providers, persistent chat storage, real file operations, voice, and agent execution are not connected yet.

## Build

The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, and Java 17.

Build locally with:

```bash
gradle assembleDebug
```

GitHub Actions builds a debug APK on pushes and pull requests to `main` and `test`. It also supports manual runs from the Actions tab. The APK is uploaded as the `pocket-bot-debug` artifact.

## Branches

- `main`: stable versions.
- `test`: active development and UI review.

Every source and build-configuration file starts with a short comment describing its purpose and responsibility.
