# Журнал проекта — ZombiQ

**Последнее обновление:** 18 декабря 2026

## Цель

**ZombiQ** — Android + iOS, функции старого клиента 1-в-1, пакеты смайлов, новый сервер/крипто.

---

## Лог

### 2026-12-18 — Локальная история чата (MessageStore)

**Зачем:** сообщения не пропадают при выходе из чата и возврате к контакту.

**Как (отдельные файлы, без ломки UI):**
- `MessageStore` — интерфейс: `messages`, `sendOutgoing`, `ensureSeed`
- `InMemoryMessageStore` — реализация в памяти процесса (Compose `SnapshotStateList`)
- `ChatLocator` — одна точка доступа к стору (как AdsLocator)
- `ChatScreen` — читает/пишет через стор; seed только если тред пустой
- Тесты: `MessageStoreTest`

**Что ещё не сделано:** сохранение на диск после закрытия приложения; сеть.

### 2026-12-01 — Подготовка к рекламе (Яндекс, без SDK)

- Пакет `icq.ads`: AdsConfig, AdsManager, AdsConfigProvider, AdsProvider, AdBanner.
- Дефолт `ads_enabled: false` — нет пустой полосы под рекламу.
- Образец `assets/config/ads.json`, документация `docs/ADS.md`.
- Тесты: `AdsManagerTest`.
- Yandex Mobile Ads SDK не подключался.

### 2026-11-30 — Распаковка пака + Pack Preview UI

- Pак 210 gif, atlas preview, PackPreviewScreen.

### Ранее

- JAR / .res / KMP / theme atlas / ads / contacts / chat UI

---

## Статус

| Область | Статус |
|--------|--------|
| Локальная история чата | В памяти процесса |
| История на диск | Нет |
| GIF в чате | Нет |
| Сеть | Нет |
