# Глубокий анализ ICQ_eng-spaces.im.jar

**Дата:** 29 ноября 2026

## 1. Что это за клиент

Это **официальный (или близкий к официальному) ICQ Java ME клиент** ~2010 года, а не классический Jimm/OSCAR-мод.

### Манифест (META-INF/MANIFEST.MF)
```
MIDlet-Name: ICQ
MIDlet-Version: 2.0.11
MIDlet-Vendor: ICQ
MIDlet-1: ICQ, /Images/icq.png, icq.ICQMidlet
MicroEdition-Configuration: CLDC-1.1
MicroEdition-Profile: MIDP-2.0
Build-Number: 2000
Created-By: 1.6.0_01-b06 (Sun Microsystems Inc.)
Ant-Version: Apache Ant 1.7.0
ICQ-Default-Language: en
ICQ-Upgrade-URL: http://www.icq.com/cb/mobile/j2me/upgrade.php
```

- Точка входа: `icq.ICQMidlet`
- Разрешения: HTTP, HTTPS, socket
- В настройках (`ICQSettings.res`) встречаются Snoog / SRP URL’ы и developer key — клиент связан с линейкой ICQ Mobile / Snoog MIM

## 2. Протокол — WIM, не OSCAR

Код использует **WIM (Web Instant Messaging) API** AOL/ICQ:

| Endpoint | Назначение |
|----------|------------|
| `https://api.login.icq.net/auth/clientLogin` | Логин (JSON, longterm token, idType=ICQ) |
| `http://api.icq.net/aim/startSession` | Старт сессии (aimsid, presence, buddylist, im, offlineIM) |
| `http://api.icq.net/aim/endSession` | Завершение сессии |

Ключевые наблюдения из декомпиляции (`bd.java` и др.):
- `WimCommand::ClientLogin` — логин по username/password + devId
- Ответ содержит `sessionSecret`, `token`, `hostTime`
- Сессия: `aimsid`, события presence/buddylist/im
- Есть поддержка Facebook-статусов (`Facebook_available`, `Facebook_offline`, `Facebook_idle`, SignInToFacebook)

**Вывод для ремейка:** классический OSCAR не нужен. Под капотом можно ставить любой современный backend; UI и поведение копируем с этого клиента.

## 3. Структура кода

- **219 class-файлов** (199 в корне + 20 в `icq/`)
- Сильная обфускация: короткие имена `a`, `aa`, `bd`, `cn`…
- Пакет `icq/` содержит `ICQMidlet` и вспомогательные классы `a`–`s`
- `ICQMidlet` минимален: в `startApp()` создаёт экземпляр `icq.s` и передаёт управление
- Крупные классы (по размеру декомпилята): `cn`, `cd`, `bp`, `dk`, `cx`, `bd` (логин/WIM), `bq`, `ci` (ресурсы/статусы)
- HTTP-слой: класс `bb` (`CHTTP` — SimpleGet/Get/Post/GetUsingSocket, gzip)

Полная читаемая карта классов потребует ручного разбора крупных файлов и переименования по смысловым строкам в логах.

## 4. Ресурсы и темы

### Файлы вне классов
| Путь | Размер | Содержание |
|------|--------|------------|
| META-INF/MANIFEST.MF | 628 B | Манифест MIDlet |
| ICQSettings.res | 519 B | Настройки, URL SRP/Snoog, флаги |
| Images/icq.png | 3.7 KB | Иконка приложения |
| Themes/GenericTheme.res | 8.5 KB | Базовая тема (2 PNG) |
| Themes/ICQTheme.res | **200.5 KB** | Основная тема UI |

### ICQTheme.res — главное хранилище UI
Из бинарника извлечено **120 встроенных PNG** (сигнатура `\x89PNG` … `IEND`):

- Фоновые/полноэкранные (например 240×320)
- Длинные «ленты» (ширина 3000–4400, высота 14–16) — вероятно спрайты/табы
- Иконки 16×16, 48×48, 80×80, **120×120**
- Имена/ключи внутри темы (строки):  
  `aimStatus_avail`, `aimStatus_away`, `aimStatus_off`, `aimStatus_unk`,  
  `Status_availoff`, `StatusAvail`, `StatusAway`, `StatusBusy`, `StatusNA`,  
  `tabTop/Bottom/Left/Right` (+ Rollover/Selected),  
  `MsgIcon`, `SearchIcon`, `IconX`, `IconQuestion`,  
  `Emoticons`, `SoftButton`, `Menu.*`, `Button.*`

Также внутри темы есть **MP3** (LAME 3.82) — звуки входа/алертов (`ContactSignIn` и др.).

Мультиязычные строки (EN/DE/CS и др.): статусы, контакты, сообщения об ошибках, настройки звуков, Facebook, блокировка и т.д.

**Отдельных GIF-смайлов в корне JAR нет.** Эмодзи/смайлы либо:
- упакованы внутри `ICQTheme.res` (часть из 120 PNG),
- либо подгружаются по сети (`Resource_Download` / snoog-ICQ-MIM res URL в ICQSettings).

## 5. UI / фичи (по строкам темы и коду)

Наблюдаемые возможности оригинала:
- Контакт-лист, группы, online-only, sort by status
- Статусы: Online, Away, Busy, NA, Offline, Invisible (+ Facebook variants)
- Чаты / All Conversations, New Message
- Add contact, authorization request, block
- Профиль / personal message
- Auto-connect, play sounds, share status
- Soft buttons, tabs, меню с rollover/selected states
- Emoticons (раздел в теме)

Это ближе к «официальной мобильной ICQ 2010», чем к тяжёлым Jimm-модам с сотнями анимированных смайлов. Кастом (скины/пакеты смайлов) в этом конкретном JAR ограничен встроенной темой; внешние пакеты, если были, шли через download URL.

## 6. Выводы для ремейка

1. **Визуал 1-в-1** — реалистичен: все ключевые картинки уже извлечены (120 PNG + иконка). Нужно каталогизировать их по ключам темы и воссоздать layout (табы, soft buttons, список, чат).
2. **Смайлы** — сначала инвентаризировать PNG из темы; при необходимости добавить свою систему пакетов (как в Jimm), т.к. в этом JAR полноценных анимированных пакетов нет.
3. **Протокол** — не OSCAR. Для нового клиента спокойно делаем современный backend + E2EE; логику экранов и статусов копируем.
4. **Обфускация** — сильная. Полный «перевод» всех 219 классов не обязателен; достаточно понять потоки UI и данные, которые уже видны по строкам и WIM-вызовам.
5. **Звуки** — вытащить MP3 из `ICQTheme.res` (LAME-фреймы) для паритета.

## 7. Что сделано в этой сессии

- JAR скачан и разобран локально
- Прочитан манифест и ICQSettings.res
- Из `ICQTheme.res` извлечено 120 PNG
- Из `GenericTheme.res` — 2 PNG
- Декомпилирован `icq.ICQMidlet` и связанные классы (CFR); подтверждён WIM-логин
- Зафиксированы endpoints, статусы, UI-ключи

## 8. Следующие конкретные шаги

1. Каталог 120 PNG: размеры → назначение (status / tab / icon / background)
2. Парсер формата `.res` (заголовки, ключи → оффсеты картинок/строк/звуков)
3. Извлечение MP3 из темы
4. Черновик карты экранов (Sign-in → Contact list → Chat → Settings)
5. Issues на систему тем и смайл-пакетов уже по фактам этого анализа
