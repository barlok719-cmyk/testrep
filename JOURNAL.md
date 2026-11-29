# Журнал проекта — ICQ Classic Mobile Remake

**Дата создания журнала:** 28 ноября 2026  
**Последнее обновление:** 29 ноября 2026 (extract_res)

## Цель

Создать современный **мобильный** ремейк клиента из `ICQ_eng-spaces.im.jar` с визуальным и функциональным паритетом. Платформы: Android + iOS. Сервер и шифрование — новые.

---

## Лог

### 2026-11-28 — Инициализация
- Структура репо, Issues #1–#5, инвентаризация JAR, workflow CFR.

### 2026-11-29 — Анализ
- WIM-протокол, DEEP_ANALYSIS, PNG catalog, UI map, audio notes.
- Формат .res: `analysis/RES_FORMAT.md` (F1 PNG, audio u32, settings).

### 2026-11-29 — extract_res
- Добавлен `tools/extract_res.py`.
- Запуск на JAR: **120 PNG + 4 MP3** → `assets/theme/`, 2 PNG → `assets/theme_generic/`, settings → `assets/settings/`.
- В репозиторий: скрипт, manifest.json, README ассетов (бинарники — через скрипт).

---

## Текущий статус

| Область | Статус |
|--------|--------|
| Формат .res | Описан |
| Скрипт извлечения | Готово |
| Manifest theme (124) | В git |
| PNG/MP3 в git | Генерировать скриптом |
| UI код клиента | Не начат |

## Следующие шаги

1. (Опционально) закоммитить бинарники theme.
2. Property-tree / цвета.
3. Compose UI-скелет на atlas emot* + статусы.
