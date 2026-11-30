# Журнал проекта — ZombiQ

**Последнее обновление:** 30 ноября 2026

## Цель

**ZombiQ** — мобильный клиент (Android + iOS) с **полным функциональным и визуальным паритетом** старого ICQ/Jimm-клиента (`ICQ_eng-spaces.im.jar` + привычный кастом):

- функции старого клиента 1-в-1;
- **замена тем и смайл-пакетов** (в т.ч. паки ~200 смайлов с **`.ini`**);
- сервер и шифры — новые.

---

## Лог

### 2026-11-30 — Продуктовые требования и имя

- Официальное имя клиента: **ZombiQ**.
- Зафиксировано: не «урезанный мессенджер», а повтор функций старого клиента.
- Обязательна подмена смайлов/тем; пользовательские пакеты с ini — first-class.
- Документы: README, `docs/PROJECT.md`, `docs/PACKS.md`.

### 2026-11-30 — Отрисовка PNG-кадров атласа

- `AtlasSprite` / `EmoticonSprite` / `StatusSprite`, `FilterQuality.None`.
- Gallery + превью на SignIn.
- `compose.resources` → `icq.resources`.

### 2026-11-30 — KMP + atlas

- Модуль `:composeApp`, Android/iOS entry points.
- `extract_res` / `build_atlas` / `sync_compose_resources`.

### 2026-11-29 — Анализ JAR, WIM, формат .res

- ICQ Java ME 2.0.11, WIM API; 120 PNG, emot0–28, 4 MP3.
- `analysis/RES_FORMAT.md`, `DEEP_ANALYSIS.md`.

### 2026-11-28 — Инициализация репо, Issues, CFR workflow

---

## Текущий статус

| Область | Статус |
|--------|--------|
| Имя ZombiQ | Зафиксировано |
| Требование 1-в-1 + ini-паки | Зафиксировано в docs |
| Анализ / atlas / KMP / crop спрайтов | Готово |
| Парсер user `.ini` пакетов | **Не начат** (нужен образец пака) |
| Contacts / Chat / оболочки | Нет |
| Backend | Нет |

---

## Следующие шаги

1. Получить образец пакета смайлов (ini + картинки) → `PackIniParser`.
2. Contacts + StatusSprite.
3. Пикер смайлов из активного пакета.
4. Сборка на устройстве.

## Команды

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
python3 tools/build_atlas.py && python3 tools/sync_compose_resources.py
./gradlew :composeApp:installDebug
```
