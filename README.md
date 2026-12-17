# Maya AI Android Starter

A native Kotlin + Jetpack Compose starter based on the supplied Maya UI references.

## Included
- Maya-style home dashboard and side drawer
- Home / Scanner / Voice / Yaadein / Chat / Notifications / Settings navigation
- Tap-to-talk using Android speech recognition (requires microphone permission and a speech service)
- Scanner permission flow (camera preview and OCR are not implemented yet)
- Local demo chat and task/memory screen
- GitHub Actions workflow that builds a debug APK

## Important limitations
This is a starter MVP, not a complete AI assistant. Chat replies are demo text until an AI backend is connected. Scanner currently requests camera permission but does not yet show a live preview or perform OCR. Memory is currently in UI state only and is not persisted. Always-on wake-word detection and automatic phone control are intentionally not enabled. Android restricts background microphone use; a production wake-word feature needs an explicit foreground microphone service, persistent notification, battery-policy handling, and clear user opt-in. Calls, SMS, contacts, and other sensitive actions should require confirmation and the relevant Android permissions.

## Build APK with GitHub (recommended from Android / Termux)
1. Create a new empty GitHub repository, for example `MayaAI`.
2. Extract this ZIP and put the project files in the repository root.
3. In Termux:
   ```bash
   pkg update -y
   pkg install git gh -y
   cd ~/MayaAI
   git init
   git add .
   git commit -m "Initial Maya AI Android app"
   gh auth login
   gh repo create MayaAI --public --source=. --remote=origin --push
   ```
   If you already created the repository on GitHub, use:
   ```bash
   git remote add origin https://github.com/YOUR_USERNAME/MayaAI.git
   git branch -M main
   git push -u origin main
   ```
4. Open the repository on GitHub → **Actions** → **Build Maya AI APK**.
5. Wait for the workflow to finish, open the successful run, and download the `MayaAI-debug-apk` artifact. Extract it to get `app-debug.apk`.

## Local build
Requires JDK 17 and Gradle 8.9 or compatible. From the project root:
```bash
gradle assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Next production steps
Connect a secure backend for AI chat (do not hardcode API secrets in the APK), implement CameraX + ML Kit OCR, persist memories with Room, and add opt-in foreground wake-word service plus explicit confirmation for phone actions.
