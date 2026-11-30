# ZombiQ

Современный мобильный клиент в духе классического ICQ / Jimm.

Ориентир по виду и функциям — `ICQ_eng-spaces.im.jar` и привычный кастом той эпохи: **оболочки, статусы, смайл-пакеты** (в том числе большие наборы ~200 смайлов с `.ini`).

**Название продукта: ZombiQ.**

## Требования (жёсткие)

| Требование | Смысл |
|------------|--------|
| Только мобилки | Android + iOS |
| Функции 1-в-1 | Всё, что умел старый клиент в повседневном использовании: контакты, чат, статусы, настройки, звуки, блокировка, поиск и т.д. |
| Визуал 1-в-1 | Экраны, иконки, поведение списков — как у оригинала/кастомных модов |
| Смайл-пакеты | Подмена и добавление пакетов; формат с **картинками + `.ini`** (как в старых паках) |
| Оболочки / темы | Кастом внешнего вида |
| Сервер и крипто | **Можно и нужно заменить** на современные (пользователю не видно) |

Источник визуала и встроенной темы: разбор JAR в `analysis/`, ассеты в `assets/`.

## Стек

- Kotlin Multiplatform + Compose Multiplatform (`composeApp/`)
- Ресурсы темы: `tools/extract_res.py`, `tools/build_atlas.py`

## Структура

```
composeApp/     # приложение ZombiQ
analysis/       # разбор JAR и .res
assets/         # theme, atlas
tools/          # extract / atlas / sync
docs/           # PROJECT, KMP, PACKS
JOURNAL.md      # лог
```

## Статус

См. [JOURNAL.md](JOURNAL.md). Сейчас: анализ, atlas, KMP-скелет, отрисовка emot/status.  
Ещё нет: полный UI, парсер пользовательских `.ini`-паков, backend.

## Быстрый старт (Android)

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
python3 tools/build_atlas.py && python3 tools/sync_compose_resources.py
gradle wrapper --gradle-version 8.11.1
./gradlew :composeApp:installDebug
```
