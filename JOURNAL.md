# Журнал проекта — ZombiQ

**Последнее обновление:** 21 декабря 2026

## Цель

**ZombiQ** — Android + iOS клиент в стиле классического ICQ.

---

## Сделано

### Сокет-стек + шифр (loopback)
- Android: **PBKDF2-HMAC-SHA256 + AES-GCM**
- `FrameCodec` — кадры length-prefix
- `BytePipe` — in-process duplex (заготовка под TCP)
- `EncryptedLoopbackProtocol` — AUTH/MSG/ACK в шифре
- Режим по умолчанию: `EncryptedLoopback` (можно `PlainMock`)
- Внешний TCP-host — без смены UI, замена pipe

### Темы / протокол-события / GIF / диск / CI
- Как раньше

---

## Что предстоит

| # | Задача |
|---|--------|
| 1 | TCP к реальному host:port |
| 2 | GIF в пикере |
| 3 | Полные .res-оболочки |
| 4 | iOS CryptoKit |
| 5 | Release / Ads |

## Log-коды

`CRYPTO_AUTH`, `CRYPTO_OK`, `CRYPTO_SEND`, `ACK`, `502`, `CRYPTO_DECRYPT`
