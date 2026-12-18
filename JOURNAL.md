# Журнал проекта — ZombiQ

**Последнее обновление:** 18 декабря 2026

## Цель

**ZombiQ** — Android + iOS, функции старого клиента 1-в-1, пакеты смайлов, новый сервер/крипто.

---

## Лог

### 2026-12-18 — История чата на диск (шаг 1)

**Зачем:** сообщения переживают закрытие приложения.

**Как:**
- `MessagePersistence` / `MessageJsonCodec`
- `PersistentMessageStore` (RAM + flush)
- `AndroidFileMessagePersistence` → `filesDir/chat_history.json`
- `MainActivity` → `ChatLocator.install(...)`
- Логи: `CHAT_LOAD_*`, `CHAT_SAVE_*`, `CHAT_DISK_READY`

**Проверка:** написать → убить приложение → открыть снова → история на месте. Экран Log: коды SAVE/LOAD.

### 2026-12-18 — AppLog + MessageStore (RAM)

### 2026-12-01 — Ads architecture

### Ранее

JAR, atlas, packs, contacts, chat UI

---

## Очередь

1. ~~История на диск~~
2. Настройки / свой статус
3. Стабильный CI/APK
4. Mock-сеть
5. GIF / реклама
