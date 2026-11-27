# English Speaking Coach (Java)

Android 12+ friendly English practice app. Built in Java and designed to build an APK with GitHub Actions; Android Studio is not required.

## Included
- English speaking prompts and microphone speech recognition (en-IN)
- Text-to-speech for questions and recognised answers
- 10 useful words with Hindi meanings and example sentences
- Short grammar/vocabulary quiz
- Local count of completed speaking sessions

## Build APK using GitHub
1. Create a GitHub repository named `EnglishSpeakingCoach`.
2. Upload all files and folders from this project ZIP to the repository root. Keep the `.github/workflows/android.yml` path exactly.
3. Open the repository's **Actions** tab.
4. Select **Build Android APK** and click **Run workflow** (or push a commit to `main`).
5. Open the completed workflow run, scroll to **Artifacts**, and download `EnglishSpeakingCoach-debug-apk`.
6. Extract the downloaded artifact. Install `app-debug.apk` on your Android phone. You may need to allow installation from your browser/file manager.

## Important
- The microphone is used only when you tap the speaking button. Android will ask for microphone permission.
- Speech recognition availability and offline operation depend on the speech service installed on the phone; some devices require internet.
- Text-to-speech uses the phone's installed English voice.
- This starter app does not call a paid AI API and does not require an API key.
- The app is a learning/practice coach, not an automated grammar-scoring AI. It displays the recognised speech so you can review and repeat it.

## Project settings
- Java
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- compile/target SDK 35, minimum SDK 23
