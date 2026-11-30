# Kotlin Multiplatform integration

## Module `:composeApp`

| Target | Entry |
|--------|--------|
| Android | `icq.MainActivity` → `IcApp()` |
| iOS | `MainViewController()` → `IcApp()` |
| common | UI + `icq.theme` atlas API |

## Pipeline

```
JAR → extract_res → assets/theme → build_atlas → assets/atlas
    → sync_compose_resources → composeResources/drawable
```

## Run (Android)

```bash
gradle wrapper --gradle-version 8.11.1
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
python3 tools/build_atlas.py
python3 tools/sync_compose_resources.py
./gradlew :composeApp:installDebug
```

## Screens

1. SignIn — demo login shell
2. AtlasGallery — IcAtlas metadata

See `composeApp/README.md`.
