# Kitabim.AI for Android

Native Kotlin and Jetpack Compose project. Open this directory in Android Studio and select the app debug configuration. Use the bundled JDK 21, Android SDK 35 and Build Tools 35.0.1. Minimum device version is Android 9 (API 28).

Run the local checks with the Gradle wrapper.

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The debug APK is in `app/build/outputs/apk/debug/app-debug.apk`. The debug application ID is `com.ktabimai.mobileapp.debug` and release uses `com.ktabimai.mobileapp`.

## Current scope

The offline starter includes the branded launch screen, Uyghur RTL home, theme switch, seven menu destinations, eleven search modes and query validation. Entering a question opens a local chat preview. The Join Us introduction uses bundled Uyghur copy. Other destinations are starting screens. No requests are sent.

Live data, authentication, the reading experience and interactive graph are pending. Confirm the Android verification and authentication contracts with the FastAPI service before adding network access. Keep signing keys, local properties and Google configuration out of Git. Never embed server secrets in the app.

## Assets

Brand artwork, ALKATIP Basma typography and translations come from the Kitabim iOS project. Confirm font redistribution rights before publication. The vector icons are adapted from Lucide. See [the bundled license](app/src/main/assets/Lucide-LICENSE.txt).
