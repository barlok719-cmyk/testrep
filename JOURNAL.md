# Журнал проекта — ZombiQ

**Последнее обновление:** 20 декабря 2026

## Цель

**ZombiQ** — Android + iOS клиент в стиле классического ICQ.

---

## Сделано

### GIF-смайлы в чате (Android)
- Coil + GIF из `androidMain/assets/smiles/` (210, sync из пакета)
- `PackAnimatedSmile` expect/actual; иначе статический атлас
- `MessageContent` — анимация; пикер пока на превью-атласе

### Mock-сеть
- `NetworkSession`: connect, send, ~12% 502, авто-ответ

### Инфра / данные / UI
- KMP, CI APK, общий debug-ключ, safeDrawing, диск, Log, экраны

### Реклама
- Заготовка без Yandex SDK

---

## Что предстоит

| # | Задача |
|---|--------|
| 1 | Переустановка один раз при смене debug-ключа |
| 2 | Реальный/расширенный протокол |
| 3 | Полноценные темы/оболочки |
| 4 | GIF и в пикере (опционально) |
| 5 | applicationId / брендинг |
| 6 | Release-подпись |
| 7 | iOS GIF / сборка |
| 8 | Yandex Ads |

---

## Заметки

- GIF в git не коммитим — CI: unpack zip → sync_smile_gifs_android.py
- version 0.1.1 / code 2
