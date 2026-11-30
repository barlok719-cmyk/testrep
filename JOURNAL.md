# Журнал проекта — ICQ Classic Mobile Remake

**Последнее обновление:** 30 ноября 2026 (PNG frame rendering)

## Цель

Мобильный ремейк ICQ_eng-spaces.im.jar (Android + iOS), UI 1-в-1, новый backend.

## Лог

### 2026-11-30 — PNG frame rendering
- `AtlasSprite` / `drawAtlasFrame` — crop ImageBitmap по AtlasFrame, FilterQuality.None
- `AtlasBitmaps`, `EmoticonSprite`, `StatusSprite` через `icq.resources.Res.drawable.*`
- AtlasGalleryScreen рисует смайлы, статусы, icons16
- SignIn: превью emot0–4 + Available/Away/Busy
- `compose.resources { packageOfResClass = "icq.resources" }`

### 2026-11-30 — KMP + Atlas
### 2026-11-29 — Анализ, .res, extract_res
### 2026-11-28 — Инициализация

## Команды

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
python3 tools/build_atlas.py
python3 tools/sync_compose_resources.py
gradle wrapper --gradle-version 8.11.1
./gradlew :composeApp:installDebug
```
