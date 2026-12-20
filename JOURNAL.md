# Журнал проекта — ZombiQ

**Последнее обновление:** 20 декабря 2026

## Цель

**ZombiQ** — Android + iOS клиент в стиле классического ICQ: контакты, чат, смайлы, статусы.
Сервер/крипто — новые; UI и кастом — как у старого клиента.

---

## Сделано

### Mock-сеть (2026-12-20)
- Слой `icq/net/`: `NetResult`, `ConnectionState`, `NetworkSession`, `ChatTransport`
- Sign In → mock connect (пароль `fail` = 401)
- Contacts: полоска статуса сети
- Chat: локальный send + mock доставка; ~12% **502**; авто-ответ ~1с
- История на диске не зависит от сети

### Инфраструктура и сборка
- KMP + Compose, GitHub Actions APK, общий debug-ключ
- safeDrawing + тёмные system bars (HyperOS)

### Данные
- История чата и настройки на диск; Log на устройстве

### UI
- SignIn, Contacts, Chat, Settings, Theme, Pack, Log
- Системная «Назад»; атлас статусов

### Реклама
- Заготовка AdsManager без Yandex SDK

---

## Что предстоит

| # | Задача |
|---|--------|
| 1 | Одна переустановка после смены debug-ключа (если ещё старая подпись) |
| 2 | GIF-смайлы в чате |
| 3 | Реальный/расширенный протокол вместо mock |
| 4 | Полноценные темы/оболочки |
| 5 | applicationId / брендинг |
| 6 | Release-подпись |
| 7 | iOS |
| 8 | Yandex Ads |

---

## Заметки

- `applicationId`: `icq.classic.remake`
- versionName 0.1.1 / versionCode 2
- Mock: пароль `fail` → 401; иногда 502 при send
