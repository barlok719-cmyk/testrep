# Журнал проекта — ICQ Classic Mobile Remake

**Последнее обновление:** 30 ноября 2026

## Цель

Создать современный **мобильный** клиент (Android + iOS) по мотивам `ICQ_eng-spaces.im.jar`:
- визуал и поведение 1-в-1 (экраны, статусы, смайлы, тема);
- сервер и шифрование — новые, не legacy OSCAR/WIM.

---

## Лог

### 2026-11-28 — Инициализация

- Репозиторий: структура `docs/`, `analysis/`, `assets/`, `src/`, `tasks/`.
- Issues #1–#5 (декомпиляция, карта классов, ресурсы, смайлы, UI).
- Инвентаризация JAR: 228 записей, 219 классов, точка входа `icq.ICQMidlet`.
- Workflow GitHub Actions + CFR: артефакт `icq-jar-analysis`.

### 2026-11-29 — Глубокий анализ и формат .res

- Клиент = ICQ Java ME **2.0.11**, протокол **WIM** (`api.login.icq.net`, `api.icq.net/aim/*`), не OSCAR.
- Документы: `analysis/DEEP_ANALYSIS.md`, `ARCHIVE_INVENTORY.md`, `UI_SCREEN_MAP.md`, `AUDIO_NOTES.md`, `PNG_CATALOG.md`.
- **Формат `.res`** (`analysis/RES_FORMAT.md`):
  - заголовок: `top_count`, `0xFF`, const 6, `root_type`, UTF-имя;
  - PNG: UTF-имя + тег `0xF1` + u32 size + данные;
  - Audio: UTF-имя + u32 size + MP3/ID3 (SignIn, ContactSignIn, IncomingIM, OutgoingIM);
  - 120 PNG, в т.ч. **emot0…emot28**, статусы, табы.
- Скрипт `tools/extract_res.py` → `assets/theme/` (120 PNG + 4 MP3).

### 2026-11-30 — Compose atlas

- `tools/build_atlas.py` (Pillow): sprite sheets
  - `emoticons.png` (29×16×16),
  - `statuses.png` (18 иконок),
  - `icons16.png` + JSON frames + `catalog.json`.
- Kotlin API (позже перенесён в `composeApp`): `IcAtlas`, `IcStatus`, `IcEmoticon`, `IcAtlasPaths`.

### 2026-11-30 — Kotlin Multiplatform

- Модуль `:composeApp` — Compose Multiplatform 1.7.3, Kotlin 2.1.10.
- Targets: **Android** (`MainActivity`) + **iOS** (`MainViewController` → framework ComposeApp).
- Экраны-заглушки: `SignInScreen`, `AtlasGalleryScreen`, навигация в `IcApp`.
- `tools/sync_compose_resources.py` — копирование atlas в `composeResources/drawable`.
- Документация: `docs/KMP.md`, `composeApp/README.md`.
- Gradle Wrapper JAR в репо не закоммичен — генерировать локально.

### 2026-11-30 — Отрисовка PNG-кадров атласа

- `AtlasSprite` / `drawAtlasFrame`: crop `ImageBitmap` по `AtlasFrame` (`srcOffset` / `srcSize`), **`FilterQuality.None`** (чёткие пиксели).
- `AtlasBitmaps` + `EmoticonSprite` / `StatusSprite` — загрузка через `imageResource(Res.drawable.*)`.
- `compose.resources { publicResClass = true; packageOfResClass = "icq.resources" }`.
- **AtlasGalleryScreen** показывает реальные смайлы, статусы и icons16 (не только подписи).
- **SignInScreen**: превью emot0–4 и статусы Available / Away / Busy.

---

## Текущий статус

| Область | Статус |
|--------|--------|
| Анализ JAR / WIM / .res | Готово |
| extract_res + build_atlas | Готово |
| KMP skeleton (Android/iOS) | Готово |
| Отрисовка кадров атласа | Готово (код) |
| Gradle wrapper в git | Нет (локально) |
| iosApp Xcode-проект | Нет |
| Экран Contacts 1-в-1 | Нет |
| Backend / E2EE | Нет |

---

## Команды

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
pip install Pillow
python3 tools/build_atlas.py
python3 tools/sync_compose_resources.py

gradle wrapper --gradle-version 8.11.1
./gradlew :composeApp:installDebug
```

---

## Следующие шаги

1. Собрать и прогнать на устройстве/эмуляторе (проверить Res.drawable и пиксели).
2. Экран **Contacts** с `StatusSprite` и фейковым списком.
3. Фон SignIn из `LoginBackground.png`.
4. По желанию — `iosApp` и wrapper в репозиторий.

Журнал обновляется только по фактам.
