# Сборка ZombiQ

## Требования

- JDK 17+
- Android SDK (compileSdk 35)
- Gradle 8.11.1

## Локально

```bash
gradle :composeApp:assembleDebug
# или
./gradlew :composeApp:assembleDebug
```

APK: `composeApp/build/outputs/apk/debug/composeApp-debug.apk`

## CI

`.github/workflows/android.yml` → артефакт **zombiq-debug-apk**.

iOS targets only on macOS.
