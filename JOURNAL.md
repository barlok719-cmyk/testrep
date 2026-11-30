# Журнал проекта — ICQ Classic Mobile Remake

**Последнее обновление:** 30 ноября 2026 (KMP integration)

## Цель

Мобильный ремейк ICQ_eng-spaces.im.jar (Android + iOS), UI 1-в-1, новый backend.

## Лог

### 2026-11-28 — Инициализация
### 2026-11-29 — Анализ, .res, extract_res
### 2026-11-30 — Atlas + Kotlin Multiplatform
- Модуль `:composeApp` (CMP 1.7.3, Kotlin 2.1.10)
- Android MainActivity + iOS MainViewController
- SignInScreen, AtlasGalleryScreen, theme API
- tools/sync_compose_resources.py, docs/KMP.md

## Команды

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
python3 tools/build_atlas.py
python3 tools/sync_compose_resources.py
gradle wrapper --gradle-version 8.11.1
./gradlew :composeApp:assembleDebug
```
