# Журнал проекта — ZombiQ

**Последнее обновление:** 21 декабря 2026

## Цель

**ZombiQ** — Android + iOS клиент в стиле классического ICQ.

---

## Сделано

### Расширенный протокол (mock)
- `ProtocolEvent` / `ProtocolCommand` — кадры (auth, roster, presence, msg, ACK, error)
- `ChatProtocol` + `MockChatProtocol` — login, send+ACK, авто-ответ, presence ~8–15с
- `NetworkSession` — фасад; UI без ломающих правок
- Шифрование **позже** — обёртка над payload

### GIF-смайлы (Android)
- Coil + `PackAnimatedSmile`

### Mock-сеть / UI / диск / CI
- Как раньше: история, настройки, Log, APK, debug-ключ

---

## Что предстоит

| # | Задача |
|---|--------|
| 1 | Темы/оболочки |
| 2 | Реальный сокет + шифр (вместо MockChatProtocol) |
| 3 | GIF в пикере |
| 4 | applicationId / release-подпись |
| 5 | iOS |
| 6 | Yandex Ads |

---

## Заметки

- Log: `AUTH_OK`, `ACK`, `MSG_IN`, `PRESENCE`, иногда `502`
- Статусы контактов на списке меняются сами (presence)
