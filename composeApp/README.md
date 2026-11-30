# composeApp — Kotlin Multiplatform + Compose

Targets: **Android** + **iOS** (framework `ComposeApp`).

## Structure

```
composeApp/src/
  commonMain/kotlin/icq/
    app/IcApp.kt
    ui/SignInScreen.kt
    ui/AtlasGalleryScreen.kt
    theme/
  commonMain/composeResources/drawable/
  androidMain/   # MainActivity
  iosMain/       # MainViewController
```

## Setup assets

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
pip install Pillow && python3 tools/build_atlas.py
python3 tools/sync_compose_resources.py
```

## Build Android

```bash
gradle wrapper --gradle-version 8.11.1
./gradlew :composeApp:assembleDebug
```
