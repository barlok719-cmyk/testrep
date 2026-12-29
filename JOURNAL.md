# Журнал проекта — ZombiQ

> **Правило:** этот файл — долговременная память проекта.  
> Не очищать и не затирать прошлые записи. Только дописывать.  
> Сюда же — ошибки сборок, идеи, решения, откаты, долги по архитектуре.

---

## Текущее состояние (24 декабря 2026)

| Параметр | Значение |
|----------|----------|
| Продукт | ZombiQ (ICQ/Jimm-стиль, KMP + Compose) |
| Репозиторий | https://github.com/barlok719-cmyk/testrep |
| Рабочая ветка cleanup | `architecture/cleanup-0.2.0` |
| main | **не менять** до проверки cleanup |
| Последний cleanup-коммит | `1e252de` |
| APK CI | workflow `Build Android APK`, запуск на ветке cleanup |

**Ссылка на ветку:**  
https://github.com/barlok719-cmyk/testrep/tree/architecture/cleanup-0.2.0

**Ссылка на Actions (сборка APK):**  
https://github.com/barlok719-cmyk/testrep/actions

---

## 0.2.0 — Architecture Cleanup (в работе)

Цель ТЗ: стабилизировать основу, не переписывать UI, не ломать функции, подготовить Mock / Loopback / Real, сессии, сообщения, хранение, крипту, аккаунты.

### Сделано на ветке `architecture/cleanup-0.2.0`

#### Этап 1 — Аудит
- Зафиксированы модули: `composeApp` = актуальный код; `src/` = legacy theme skeleton
- Дубли: `ChatProtocol` (живой) vs `ChatTransport` (мёртвый)
- Глобальный `NetworkSession` object
- `WireText` на разделителе `|`
- `CryptoSession` глобальный + детерминированный ключ от UIN
- iOS crypto = XOR (не шифрование)
- `FakeRoster` зашит в UI и сеть
- `PersistentMessageStore` без синхронизации записи
- Нет статусов сообщений, нет Account-слоя

#### Этап 2 — Сетевой слой
- Единый контракт `ChatProtocol`
- `ProtocolFactory` — единственная точка создания реализаций
- `NetworkMode`: PlainMock / EncryptedLoopback / Real
- `RealChatProtocol` stub (`REAL_NOT_IMPLEMENTED`)
- `MockConfig` + лимиты: контакты 100, группы 20, задачи 2, очередь событий 100
- `MockChatProtocol`: отмена jobs на logout, bounded event queue
- `ChatTransport` → `@Deprecated`
- `ConnectionState`: + Authenticating, Authenticated, Reconnecting
- `NetworkSession` через фабрику; защита от duplicate connect

#### Этап 3 — Сессии
- `NetworkSession.signOut()`: disconnect + `CryptoSession.close` + сброс roster/seq/error
- Все пути выхода: `IcApp` (×2), `ContactsScreen`, `SettingsAccountScreen` → `signOut()`

#### Этап 4 — Сообщения и хранение
- `MessageStatus`: Queued, Sending, Sent, Delivered, Read, Failed
- `ChatMessage`: + `clientMsgId`, `serverMsgId`, `status`
- ACK обновляет существующее сообщение (не создаёт дубликат)
- Offline / ошибка отправки → `Failed`
- `PersistentMessageStore`: Mutex на запись (нет гонки во временный файл)
- `MessageJsonCodec`: сохраняет st/cmid/smid, старые файлы читаются

#### Этап 5 — Формат (частично)
- `WireModels.kt` + `WIRE_FORMAT_VERSION = 1` (заготовка под kotlinx.serialization)
- Документ `docs/architecture/STAGE5_WIRE.md`
- **Ещё не сделано:** замена `WireText` (`|`) в Loopback на структурированный JSON

#### Этап 6 — Криптография (частично)
- Явно помечено: **не E2EE**, provisional
- iOS XOR задокументирован как небезопасная заглушка
- Android AES-GCM только для demo Loopback
- **Ещё не сделано:** per-session keys, KEX, убрать глобальный CryptoSession, CryptoKit на iOS

#### Этап 7 — UI
- Дизайн/навигация не менялись
- UI ходит в сеть через `NetworkSession`, не создаёт Mock напрямую
- **Ещё не сделано:** иконки статусов доставки в пузырях, ViewModel-слой, отвязка FakeRoster

#### Этап 8 — Финальная проверка
- Ветка на GitHub ✅
- CI APK запущен (нужно смотреть результат Actions)
- Автотесты сетевого слоя — **нет**
- iOS в CI — **не проверялся**

Документы cleanup:
- `docs/architecture/STAGE2_NETWORK.md`
- `docs/architecture/STAGE5_WIRE.md`
- `docs/architecture/CLEANUP_0.2.0_REPORT.md`
- `scripts/build-debug-apk.sh`

---

## ЧТО ЕЩЁ НАДО СДЕЛАТЬ (приоритетный backlog)

### A. Закрыть cleanup 0.2.0
1. **Дождаться / починить сборку APK** в Actions на ветке cleanup  
2. Smoke вручную: Splash → SignIn → Contacts → Chat → отправка → SignOut  
3. Если APK красный — разбор лога, фикс, повторный `workflow_dispatch`  
4. После зелёного APK и smoke — **не мержить в main** без явного решения

### B. Сеть / протокол (долг этапа 5)
5. Убрать `WireText` `|` → JSON (kotlinx.serialization) внутри Loopback  
6. Версионирование wire (`WIRE_FORMAT_VERSION`) на реальном кадре  
7. Тесты: Unicode, эмодзи, `|` внутри текста, длинные сообщения, битые данные

### C. Сообщения (долг этапа 4)
8. Очередь исходящих, переживающая рестарт приложения  
9. Повторная отправка Failed без дубликатов  
10. Иконки/текст статуса в `ChatScreen`  
11. Постраничная загрузка истории (не грузить всё при открытии чата)

### D. Криптография (долг этапа 6)
12. iOS: заменить XOR на CryptoKit AES-GCM  
13. Убрать глобальный `CryptoSession` → per-connection session  
14. Не использовать UIN как секрет; не password-заглушку `"anon"`  
15. Нигде в UI не писать «E2EE», пока нет KEX и аудита

### E. Контакты / roster
16. `RosterRepository` / единый источник контактов  
17. Mock roster через тот же контракт, что будущий Real  
18. Убрать прямые вызовы `FakeRoster` из `IcApp` / `NetworkSession` где возможно

### F. Аккаунты (ТЗ §17) — архитектура, не обязательно полный UI
19. Модель `Account`: internalId ≠ public UIN  
20. `AccountService` / `AccountRepository` интерфейс  
21. `MockAccountService` (тестовые аккаунты, без реальных паролей)  
22. User session отдельно от network session (токен, restore после рестарта)  
23. Экраны: регистрация / восстановление — можно заглушки навигации в стиле ZombiQ

### G. Тесты и CI
24. Unit-тесты: Mock limits, logout cancels jobs, message status, codec Unicode  
25. CI: не только APK, но и `test` / `check`  
26. Зафиксировать: iOS не в CI = открытый долг

### H. Продуктовые идеи (не блокеры архитектуры)
27. Звуки из JAR ICQ  
28. Свой смайлпак / парсер `.ini`  
29. Кастом PNG на splash  
30. TCP / реальный backend (только через `ChatProtocol` + `Real`)  
31. Темы, уведомления, вложения, поиск, группы

---

## Известные ошибки и ограничения (память)

| ID | Описание | Где | Статус |
|----|----------|-----|--------|
| E001 | Regex в SettingsJsonCodec ломал загрузку настроек | 0.1.9 | Исправлено (ручной парсер) |
| E002 | `WireText` ломает текст с символом `\|` | Loopback | Открыто |
| E003 | iOS PlatformCrypto = XOR | iosMain | Открыто (помечено) |
| E004 | Глобальный CryptoSession + salt от UIN | commonMain | Открыто (помечено) |
| E005 | ChatTransport мёртвый дубликат | net/ | Deprecated |
| E006 | SignOut раньше мог не звать disconnect | UI | Исправлено (signOut) |
| E007 | Нет автотестов сети/сообщений | CI | Открыто |
| E008 | APK в локальной песочнице Grok нестабилен (SDK /tmp) | devops | Обход: GitHub Actions |
| E009 | Fine-grained PAT без Contents:Write → 403 push | GitHub | Нужен classic `repo` или FG с Contents R/W |
| E010 | Delivery status в UI ещё не рисуется | ChatScreen | Модель есть, UI нет |

---

## Идеи и решения (не терять)

- **Один контракт сети** — UI никогда не знает Mock vs Real. Замена backend = новая реализация `ChatProtocol`.  
- **Лимиты Mock ≠ лимиты Real** — `MockConfig` только для демо.  
- **Loopback ≠ «в сети»** — в статус-баре уже пишется имя режима (`EncryptedLoopback` / `PlainMock`). Не выдавать за сервер.  
- **Сообщение: local id + clientMsgId + serverMsgId** — ACK только updateStatus, не новый bubble.  
- **Журнал = память** — ошибки CI, токены (не хранить секреты!), решения по merge писать сюда новыми секциями с датой.  
- **main священен** до зелёного APK + smoke на cleanup-ветке.

---

## История версий (хроника, не удалять)

### 0.2.0-stage2 — Network layer (architecture cleanup)
**Branch:** `architecture/cleanup-0.2.0`  
- Unified `ChatProtocol`; `ProtocolFactory`  
- `NetworkMode.Real` + `RealChatProtocol`  
- `MockConfig` + bounded Mock  
- safer disconnect; no duplicate connect  
- `ChatTransport` deprecated  
- `ConnectionState` extended  

### 0.2.0 stages 3–6 (сжато)
- signOut полный  
- MessageStatus + client/server ids + ACK update  
- PersistentMessageStore Mutex  
- WireModels + codec fields  
- crypto provisional docs  

### 0.1.9 — фикс статуса + звук
**Причина сброса статуса:** баг Regex в `SettingsJsonCodec`  
(`Missing closing bracket in character class` → `SET_LOAD_FAIL` → всегда дефолт).

**Исправление:** парсер без Regex (ручной разбор `"key":"value"`).

**Звук:**
- громкость 0–100 (слайдер, прослушивание при отпускании)
- тап по варианту звука = **прослушать**
- вибрация: выкл / короткая / двойная / длинная (тап = попробовать)
- вкл/выкл: мастер, входящее, печать, отправка, вибро

Пока системные тоны; звуки из JAR ICQ — следующим этапом.

### 0.1.8
Splash, меню настроек, смайлы `[s:N]` в статусе, SharedPreferences.

---

## Шаблон новой записи (копировать вниз)

```
### YYYY-MM-DD — краткий заголовок
- Что сделали:
- Ошибки:
- Идеи:
- Следующий шаг:
```

### 2026-12-24 — ветка cleanup на GitHub + журнал-память
- Что сделали: push `architecture/cleanup-0.2.0`; запуск Build Android APK; журнал расширен backlog/ошибками/идеями  
- Ошибки: fine-grained PAT без write (E009); локальная сборка APK в sandbox нестабильна (E008)  
- Идеи: держать JOURNAL как единственную долгую память; main не трогать  
- Следующий шаг: проверить результат Actions APK; при fail — лог в журнал; smoke после зелёного APK  

### 2026-12-24 — CI APK fail + fix
- Что сделали: разбор Actions run 51535980224
- Ошибки: `ContactsScreen.kt:75` — when по ConnectionState не exhaustive после добавления Authenticating/Authenticated/Reconnecting (E011)
- Идеи: любое расширение enum → искать все when без else
- Следующий шаг: фикс when → push → повторный workflow_dispatch

### 2026-12-24 — CI APK success
- Что сделали: после фикса E011 (exhaustive when) run 51536682889 = **success**
- Ошибки: первая сборка 51535980224 = failure (E011); вторая = OK
- Артефакт: смотреть Artifacts у run https://github.com/barlok719-cmyk/testrep/actions/runs/51536682889
- Следующий шаг: скачать APK, smoke (вход → чат → выход); дальше backlog из журнала

### 2026-12-25 — Smoke OK (пользователь)
- Что сделали: APK с ветки `architecture/cleanup-0.2.0` установлен и проверен вручную
- Результат: **всё работает** (вход / чат / базовый сценарий)
- Ошибки: нет по отчёту пользователя
- Следующий шаг (когда будет время): backlog из раздела «ЧТО ЕЩЁ НАДО» — WireText, iOS crypto, очередь сообщений, RosterRepository, тесты; merge в main только после явного решения

### 2026-12-25 — Stage 5 wire JSON (порядок backlog)
- Что сделали:
  - kotlinx.serialization в composeApp
  - `WireMessage` sealed + `WireCodec` (JSON v1)
  - `EncryptedLoopbackProtocol` больше не использует `WireText`/`|`
  - `WireText` deprecated
  - unit-тесты WireCodec (Unicode, emoji, `|`, long, empty, garbage)
- Ошибки: ожидание CI
- Следующий шаг по порядку: п.12–15 крипта (iOS XOR → пометка/план; убрать глобальный ключ по возможности)

### 2026-12-25 — Stage 5 CI green + Stage 6 crypto start
- Stage 5: run success https://github.com/barlok719-cmyk/testrep/actions/runs/51776053094
- Stage 6 progress:
  - CryptoSession = class per connection (not global object)
  - random salt; UIN not used as key material
  - blank password rejected (no "anon")
  - key zeroed on close
  - iOS XOR still present — NOT secure (E003 open)
- Next: keep order — message queue / status UI later; iOS CryptoKit when ready

### 2026-12-25 — Outgoing queue + status UI
- Что сделали:
  - `pendingOutgoing()` / `findByClientMsgId` в MessageStore
  - Offline → статус Queued (не Failed); после connect — `flushOutgoingQueue()`
  - `retryMessage` тем же clientMsgId (без дубликата пузыря)
  - ChatScreen: подпись статуса; Failed — тап «повторить»
  - тесты OutgoingQueueTest
- Ошибки: ожидание CI
- Следующий шаг: RosterRepository

### 2026-12-25 — RosterRepository
- Что сделали:
  - `RosterRepository` + `InMemoryRosterRepository` + `RosterLocator`
  - `FakeRoster` только как seed demo
  - NetworkSession / Mock / Loopback / IcApp через репозиторий
  - presence обновляет repo; applyRoster синхронизирует repo
  - RosterRepositoryTest
- Следующий шаг: unit-тесты в CI workflow

### 2026-12-25 — Unit tests in CI
- Что сделали:
  - workflow `Build Android APK` теперь гоняет `:composeApp:testDebugUnitTest` до APK
  - артефакт `unit-test-results` (reports)
  - trigger на `architecture/**` (не только main) + workflow_dispatch
- Следующий шаг: смотреть зелёный CI; дальше по желанию аккаунты (п.17)

### 2026-12-25 — CI tests fix
- Ошибка: PersistentMessageStoreTest NPE — async save не успевал до assert (E012)
- Фикс: `flushBlocking()` + вызов в тесте
- 38/39 были OK; после фикса ожидаем 39/39

### 2026-12-25 — §17 Accounts + final cleanup package
- Что сделали:
  - Account / AuthToken / UserSession / AccountService / MockAccountService / TokenStore
  - AccountSession отдельно от NetworkSession
  - SignIn: login account → connect network; fail network → logout account
  - SignOut: оба слоя; Settings показывает publicUin + internalId
  - messages(limit) для пагинации истории
  - docs STAGE17 + обновлён CLEANUP report
  - MockAccountServiceTest
- Demo: 123456 / demo
- Долг: iOS CryptoKit, Real TCP, secure TokenStore

### 2026-12-26 — Дорожная карта «что потом» + ассеты в main

#### Решение по долгам (не делать всё сразу)
Cleanup 0.2.0 считаем **закрытой архитектурной базой**. Остальное — по необходимости, не ломая контракты.

| Задача | Когда | Заметки |
|--------|-------|---------|
| Merge `architecture/cleanup-0.2.0` → `main` | Когда пользователь явно ОК | main пока не трогаем без OK |
| Secure TokenStore (Keychain / EncryptedPrefs) | Когда нужен «остаться в аккаунте» после закрытия app | интерфейс `TokenStore` уже есть |
| UI пагинации истории | Если чаты станут тяжёлыми | API `messages(limit)` уже есть |
| Реальный TCP / backend | Когда есть сервер + ТЗ на протокол | `RealChatProtocol` stub + `ChatProtocol` |
| CryptoKit на iOS | Когда реально целим iOS-сборку | Android AES-GCM ок; iOS XOR = E003 |
| Отдельный экран регистрации | Продукт, не блокер | Mock сам заводит UIN при первом входе |
| Настоящий E2EE | Отдельный большой проект | сейчас demo, не позиционировать как E2EE |

**Обычный продукт** (звуки, смайлы, UX, темы) — надстройка, основу не переписывать.

#### Ассеты в `main` (иконки / лого / статусы)
Пользователь закинул в **main** (корень репо и связанные пути):

**Бренд / лаунчер**
- `logo.png` (~2.2 MB) — логотип
- `icon.png` (~2.0 MB) — иконка приложения (сырьё)
- `iconZMQ/` — папка под набор ZMQ-иконок (сейчас `.gitkeep`, можно наполнять)

**Статусы / UI-кнопки (корень, `ic_status_*.png`)** — уже много, можно мапить на статусы и кнопки:
- online / on / offline / off / away / na / dnd
- free_for_chat, invisible, privat, lock
- typing, wait, unknown, network
- lunch, coffee, sleeping, gaming, music, play
- love, angry, settings, restart

**Уже в проекте (не только upload):**
- `assets/brand/status_*.png.b64` — часть статусов в brand pipeline
- `assets/atlas/` + каталог PNG из ICQ theme (~120 кадров, см. `analysis/PNG_CATALOG.md`)
- tools: `generate_launcher_icon.py`, `generate_status_icons.py`, `sync_brand_assets.py`

**Идея на потом (не срочно):**
1. Свести `ic_status_*.png` + atlas 16×16 в единый `StatusIcon` / drawable map (Compose resources).
2. `logo.png` → Splash / SignIn header (не обязательно native density pack сразу).
3. `icon.png` → через `generate_launcher_icon.py` во все mipmap.
4. Запас иконок (settings, restart, network, typing…) — на кнопки тулбара, индикатор набора, меню, а не только статус контакта.
5. При merge cleanup ↔ main **не потерять** эти файлы в корне (либо перенести в `composeApp/.../composeResources` / `assets/brand`).

#### Напоминание
Журнал не очищать. Новые идеи/ошибки — дописывать блоками с датой.

### 2026-12-27 — Merge в main
- Пользователь подтвердил APK OK
- `main` обновлён fast-forward: `e25cc57` → `d31f928` (вся ветка `architecture/cleanup-0.2.0`)
- Architecture Cleanup 0.2.0 теперь на main
- Ветка `architecture/cleanup-0.2.0` сохранена на remote (можно оставить как историческую)

### 2026-12-27 — Лого, launcher, звуки JAR, вибро-превью
- Лого/иконка: очистка серой матовой каймы (alpha), `zombiq_logo` на Splash + SignIn; mipmap ic_launcher из icon.png
- Звуки: MP3 из Themes/ICQTheme.res → assets/sounds + res/raw (incoming/contact/signin/outgoing); MediaPlayer в AndroidSoundPlayer
- Вибрация: `VIBRATE` permission; preview без жёсткой зависимости от «включено заранее»

### 2026-12-27 — ICQ original sounds, launcher, status bitmaps
- Звуки из JAR по ID3: Incoming IM (ооу), Outgoing IM, Contact Sign In, I Sign In
- Дефолт входящего = Incoming IM; в настройках выбор из списка оригинальных клипов
- generate_launcher_icon.py берёт brand icon.png (больше не рисует зелёную Z)
- Статусы: ic_status_* → android drawable + StatusSprite actual

### 2026-12-27 — Jimm typing + звук в открытом чате
- Из Jimm (GitHub): `jimm_typing.mp3`, `jimm_message.mp3` (короткий)
- Дефолт typing = jimm_typing; в открытом чате = jimm_message (не полный ооу)
- ActiveChat.contactId; IncomingMessage → playActiveChat vs playIncoming
- В Jimm файлы: message.mp3 / online.mp3 / typing.mp3 (Notify.java)

### 2026-12-28 — UX backlog (user)
- [x] В открытом чате входящий = vista_5 (зафиксирован дефолт)
- [x] Исходящий playSent при отправке
- [x] Сохранение SoundSettings (SharedPreferences zombiq_sound_settings)
- [x] Статусы/шестерёнка крупнее
- [ ] Звук «печатает» — добавить точечно когда найдём клип
- [ ] Системные уведомления SMS вне приложения
- [ ] В списке чатов/контактов — индикатор в каком чате новое сообщение (unread badge)
- [ ] Анимация отправки и входящих в чате
- [ ] Кнопка отправки вместо текста (частично: ➤)

### 2026-12-28 — Yandex / RuStore / уведомления
**Проверка SDK:**
- **Yandex SDK (AppMetrica / Ads) — НЕТ в проекте** (ни зависимостей, ни init). Если нужен для аналитики/рекламы RuStore — подключать отдельно (API key).
- **RuStore Push SDK — НЕТ**. Для магазина обычно нужен `ru.rustore.sdk:pushclient` + project_id из RuStore Console + серверная отправка пушей.
- **Локальные уведомления** — добавлены: канал `zombiq_messages`, при IncomingMessage если UI не на переднем плане; `POST_NOTIFICATIONS` + запрос на Android 13+.

**Ограничение:** локальные уведомления работают, пока процесс жив (свернули приложение). Если систему убила процесс — нужен фоновый сервис/пуш с сервера (RuStore Push / FCM).

**Бэклог:**
- [ ] Иконки навигации (новые)
- [ ] RuStore Push SDK + project_id
- [ ] Yandex AppMetrica (если требуется магазином/аналитикой)
- [ ] Unread badge в списке контактов
- [ ] Анимации сообщений

### 2026-12-28 — Баннер сверху + портрет (сделано)
- AdBanner: placement MainTop, резерв 50 dp только если `ads_enabled=true`
- При выкл. — слота нет, контент не сдвигается и не перекрывается
- Activity: `screenOrientation=portrait` (поворот не ломает UI)
- docs/ADS.md обновлён
- Yandex Mobile Ads SDK по-прежнему **не подключён** (только архитектура + placeholder «Реклама»)

---

## Яндекс кабинет vs RuStore — что делать и в каком порядке

### 1) Яндекс (реклама / AppMetrica)

**Идея в приложении (уже заложена):**
- Узкий баннер сверху, место резервируется только когда сервер включил рекламу JSON-ом.
- Пока `ads_enabled: false` — пользователь ничего не видит.
- Когда будет ключ и SDK — в слот встанет реальный BannerAdView.

**Про кабинет Яндекса:**
- Для **показа рекламы** обычно нужны: приложение в кабинете, **Block/Unit ID** баннера, часто — приложение **опубликовано или хотя бы заведено** в магазине (RuStore / Google Play) с тем же `applicationId` (`icq.classic.remake`).
- Точный чеклист зависит от продукта (Yandex Mobile Ads vs AppMetrica): без публикации иногда можно тестировать на debug/test unit, но **боевой** трафик почти всегда завязан на store listing.
- **Сейчас не блокирует разработку:** архитектура готова; SDK + unit id подключаем, когда есть ID из кабинета и/или публикация.

**Что нужно от пользователя, когда будет готово:**
- [ ] Тип: только Ads / только AppMetrica / оба
- [ ] Application ID в кабинете совпадает с `icq.classic.remake`
- [ ] Banner unit id (и API key если нужен)
- [ ] Test mode на время отладки

### 2) RuStore и Push — почему «сразу» и что это значит

**Частая практика модерации RuStore:**
- Если приложение **заявляет** уведомления о сообщениях / мессенджер — модерация ожидает **рабочие** уведомления, не «пустую» кнопку.
- Для доставки, когда процесс убит, на устройствах **без Google Services** RuStore рекомендует **RuStore Push SDK** (VK Push), не FCM-only.
- **Локальные уведомления** (уже в ZombiQ) ≠ Push: работают только пока процесс жив после сворачивания. Этого **может не хватить** модерации для «настоящих» push.

**Что нужно для RuStore Push (по доке RuStore):**
1. Аккаунт **RuStore Console** (VK ID)
2. Создать приложение, загрузить **APK/AAB** (можно без публичного релиза, но часто нужна **модерация**)
3. Раздел **Push-уведомления → Проекты** → скопировать **Project ID** + **сервисный токен**
4. В приложении: dependency `ru.rustore.sdk:pushclient` (или Universal Push), init с project id
5. Подпись APK на устройстве **та же**, что в Console
6. На тестовом телефоне: установлен **RuStore**, уведомления RuStore разрешены
7. **Сервер** (или хотя бы тестовый скрипт) шлёт push через API RuStore на device token

**Без сервера:** SDK можно встроить и получить token, но **проверить доставку** «как у пользователя» без backend/API вызова нельзя. Для модерации обычно показывают: сообщение приходит → уведомление в шторке при свёрнутом/убитом процессе.

### 3) Рекомендуемый порядок работ (чтобы не застрять)

| Шаг | Действие | Зачем |
|-----|----------|--------|
| A | Завести приложение в **RuStore Console**, загрузить debug/release APK | База для Push project id и для Яндекса (package name) |
| B | Включить **RuStore Push SDK** + экран/лог token | Требование модерации / реальные уведомления |
| C | Минимальный backend или скрипт «отправить test push» | Доказать модератору и себе, что push живой |
| D | Яндекс: завести приложение + banner unit → вставить SDK в AdBanner | Монетизация после/параллельно с store |
| E | Unread badge, иконки навигации, анимации | UX, не блокер магазина |

**Вывод для ZombiQ:**
- Яндекс **не обязан** быть первым: без unit id SDK не к чему привязать; кабинет можно готовить параллельно.
- RuStore Push **логично делать раньше Яндекса**, если цель — пройти модерацию RuStore как мессенджер с уведомлениями.
- Локальные уведомления оставляем как fallback, когда процесс ещё жив.

### 4) Открытые вопросы (нужны ответы пользователя)

- [ ] Есть ли уже запись приложения в **RuStore Console**?
- [ ] Есть ли **Project ID** Push (если раздел уже открывался)?
- [ ] Подпись: будем грузить в RuStore **тот же** keystore, что CI debug (`signing/zombiq-debug.keystore`) или отдельный release?
- [ ] Яндекс: нужен **Ads**, **AppMetrica**, или оба?
- [ ] Backend для push: свой сервер позже / пока только ручной test send из Console?

### 5) Техдолг в коде (не забыть)

- [ ] `ru.rustore.sdk:pushclient` + maven RuStore + init в Application/MainActivity
- [ ] Сохранять push token, отображать в настройках/логах для отладки
- [ ] Связка: входящее с сервера → если app killed → push; если foreground → текущий sound/local path
- [ ] Yandex Mobile Ads: dependency + BannerAdView в android actual вместо placeholder
- [ ] Unread badge в списке контактов
- [ ] Новые иконки навигации
- [ ] Звук «печатает» точечно
- [ ] Анимации сообщений


---

## Аудит готовности (2026-12-28) — «только подключить сервер»

Цель: понять, что уже готово как каркас, что блокирует RuStore, что нужно до сервера.

### A. Архитектура клиента (ТЗ 0.2.0) — в основном ГОТОВО

| Область | Статус | Комментарий |
|---------|--------|-------------|
| Единый `ChatProtocol` + `ProtocolFactory` | ✅ | Mock / Loopback / Real не смешаны |
| `RealChatProtocol` | ⚠️ stub | Возвращает `REAL_NOT_IMPLEMENTED` — **сюда воткнётся сервер** |
| Wire JSON v1 | ✅ | Loopback на JSON, не pipe |
| Статусы сообщений + clientMsgId | ✅ | Queued→…→Delivered/Failed |
| Очередь исходящих + retry | ✅ | |
| `NetworkSession.signOut` cleanup | ✅ | |
| Crypto per-connection (demo) | ⚠️ | Не E2EE; iOS XOR — долг |
| `RosterRepository` | ✅ | |
| `AccountService` + Mock | ✅ | internalId ≠ public UIN; тот же контракт для Real |
| Токены без пароля в storage | ⚠️ | Mock/in-memory; нужен EncryptedSharedPreferences |
| UI / навигация / back stack | ✅ | |
| Звуки, иконки, статусы, лого | ✅ | |
| Портрет only | ✅ | |
| Реклама: слот + remote flag | ✅ | SDK Яндекса нет — не блокер сервера |
| Локальные уведомления | ✅ | Пока процесс жив |
| Persistent settings + sound prefs | ✅ | |

**Вывод по клиенту:** каркас под сервер есть. Подключение сервера = реализация `ChatProtocol` (Real) + при необходимости `AccountService` (Real), без переписывания UI.

### B. Что именно «подключить сервер» значит в коде

1. **Хост/порт/TLS** → в `RealChatProtocol` (сейчас stub).
2. **Логин/пароль или token** → `login` / события `AuthOk`/`AuthFail`.
3. **Сообщения** → `sendText` + события `IncomingMessage` / `DeliveryAck`.
4. **Ростер/presence** → события `RosterSnapshot` / `Presence` (контракт уже есть).
5. **Аккаунты** → `RealAccountService` implements `AccountService` (регистрация/restore).
6. Режим по умолчанию: `NetworkMode.Real` вместо Mock/Loopback в фабрике/настройках.

Без работающего backend пункты 1–5 остаются заглушками — **приложение как demo на Mock уже собирается и работает**.

### C. RuStore / магазин — НЕ готово «под ключ»

| Требование магазина | Статус | Нужно |
|---------------------|--------|-------|
| APK/AAB собирается | ✅ CI | Release-подпись (не только debug keystore) |
| applicationId / version | ✅ `icq.classic.remake` 0.1.9 (10) | Поднимать versionCode при каждой заливке |
| Иконка 512 + скриншоты | ⚠️ иконка есть | Скриншоты, описание, категория — вручную в Console |
| Политика конфиденциальности | ❌ | URL страницы (обязательно при сборе данных/аккаунтах) |
| RuStore Push SDK | ❌ | **Критично для модерации мессенджера** |
| Project ID Push + test send | ❌ | Console + сервер/скрипт |
| Без Google-only push | ⚠️ | Local notif ≠ store push |
| Яндекс Ads в проде | ❌ | Не обязателен для первой модерации |
| Платежи RuStore | — | Не нужны, если нет IAP |

**Блокер модерации (по вашей информации):** Push. Локальные уведомления уже есть, но **RuStore Push SDK + доставка при убитом процессе — нет**.

### D. Минимальный чеклист «готовы заливать в RuStore после Push»

- [ ] Release keystore (не debug) и тот же fingerprint в Console
- [ ] `versionCode` / `versionName` для релиза
- [ ] RuStore Push SDK init + сохранение token
- [ ] Способ отправить test push (Console API или backend)
- [ ] POST_NOTIFICATIONS уже есть + runtime request
- [ ] Privacy policy URL
- [ ] Скриншоты 3–5 шт., краткое/полное описание
- [ ] Не обещать в описании функции, которых нет (реальный ICQ-сервер, пока Mock)

### E. Чеклист «готовы только подключить сервер» (продукт)

Уже можно:
- UI, чаты, контакты, звуки, настройки, аккаунт-контракт, wire, статусы сообщений

Нужно с сервером (или сразу перед ним):
- [ ] Реализация `RealChatProtocol` под ваш протокол (HTTP/WebSocket/OSCAR/…)
- [ ] `RealAccountService` или login через тот же ChatProtocol
- [ ] Secure TokenStore
- [ ] Переключение `NetworkMode.Real` + адрес сервера (build config / remote config)
- [ ] (Опционально) RuStore Push: сервер шлёт push при Incoming, если клиент offline

### F. Оценка «всё ли есть»

| Вопрос | Ответ |
|--------|-------|
| Каркас клиента под сервер без переписывания UI? | **Да** |
| Можно ли сегодня ходить на боевой сервер? | **Нет** — Real = stub |
| Можно ли сегодня пройти RuStore как мессенджер с push? | **Нет** — нет RuStore Push SDK |
| Можно ли крутить демо на Mock и собирать APK? | **Да** |
| Яндекс мешает? | **Нет** — слот выключен, SDK не обязателен для первой модерации |

**Итог:** для сценария «подключили сервер — заработало» клиентская **заготовка правильная**.  
Для сценария «сдали в RuStore» не хватает в первую очередь **Push + store listing (policy, скрины, release-подпись)**, не архитектуры чата.

### G. Следующий практический шаг (рекомендация)

1. **Сейчас:** RuStore Push SDK (каркас + token в логах), privacy URL-заготовка, release signing.  
2. **Параллельно:** спецификация API сервера (login, send, events) под `ChatProtocol`.  
3. **Потом:** `RealChatProtocol` + backend.  
4. **Яндекс:** после package в магазине / unit id.


### 2026-12-28 — Регистрация / вход / аккаунт (как в нормальных приложениях)
- Регистрация: email + пароль + имя → Mock выдаёт public UIN
- Вход: email **или** UIN + пароль
- Настройки → Аккаунт: UIN (read-only), email, смена имени, смена пароля, выход
- Профиль: UIN + email под именем
- `Account.email`; `AccountService.register(email,…)`; login by email/uin
- Письмо на почту пока нет (Mock); на сервере — тот же UI + verification

### 2026-12-28 — Автологин после перезапуска + confirm logout
- SessionStore (Android SharedPreferences): token + UIN/email/name, **без пароля**
- Splash: restore → сеть → Contacts; иначе SignIn
- Выход: диалог «Выйти из профиля? Да / Нет»
- Network resume: synthetic `session:<token>` для Loopback crypto (не пароль пользователя)

### 2026-12-28 — Контакты / первое сообщение / ЧС / очистка
Признание: «каркас под сервер» ≠ полный UX мессенджера. Добавлено на клиенте (Mock):
- **+** добавить контакт по UIN, имя (lookup/ручное), группа (Общие/Работа/…)
- Новый контакт = PendingOutgoing: только **первое** исходящее, пока не «примут»
- Входящий неизвестный → PendingIncoming + баннер «пишет впервые» → Продолжить / В ЧС
- Пока PendingIncoming — исходящие с нашей стороны блокируются
- **ЧС**: список, разблокировка; блок из меню чата
- Меню чата ⋮: очистить историю, удалить чат, блок/разблок
- clearThread / deleteThread в MessageStore

### 2026-12-28 — Fix AddContact + UIN vs email
- CI: `Unresolved reference ExposedDropdownMenu` → диалог без ExposedDropdown (простой выбор группы)
- Пояснение в UI: **регистрация = email**, **поиск людей = публичный UIN**
- Кнопка **+** внизу списка контактов → диалог «UIN собеседника»
