# Журнал проекта — ICQ Classic Mobile Remake

**Последнее обновление:** 30 ноября 2026 (Compose atlas)

## Цель

Мобильный ремейк ICQ_eng-spaces.im.jar, UI 1-в-1, современный backend.

## Лог

### 2026-11-28 — Инициализация
Структура, Issues, CFR workflow.

### 2026-11-29 — Анализ и extract_res
WIM, RES_FORMAT, extract_res.py, theme resources.

### 2026-11-30 — Compose atlas
- `tools/build_atlas.py` — sprite sheets (Pillow).
- `assets/atlas/`: emoticons (29), statuses (18), icons16 + JSON frames.
- Kotlin: `src/commonMain/kotlin/icq/theme/` — IcAtlas, IcStatus, IcEmoticon, IcAtlasPaths.

## Команды

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
pip install Pillow
python3 tools/build_atlas.py
```
