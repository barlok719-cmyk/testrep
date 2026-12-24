# Журнал проекта — ZombiQ

**Версия:** 0.1.9 · 23 декабря 2026

## 0.1.9 — фикс статуса + звук

**Причина сброса статуса:** баг Regex в `SettingsJsonCodec`  
(`Missing closing bracket in character class` → `SET_LOAD_FAIL` → всегда дефолт).

**Исправление:** парсер без Regex (ручной разбор `"key":"value"`).

**Звук:**
- громкость 0–100 (слайдер, прослушивание при отпускании)
- тап по варианту звука = **прослушать**
- вибрация: выкл / короткая / двойная / длинная (тап = попробовать)
- вкл/выкл: мастер, входящее, печать, отправка, вибро

Пока системные тоны; звуки из JAR ICQ — следующим этапом.

## 0.1.8
Splash, меню настроек, смайлы `[s:N]` в статусе, SharedPreferences.

## Дальше
1. Звуки из JAR  
2. Свой смайлпак  
3. Твой PNG на splash  
4. TCP  


## 0.2.0-stage2 — Network layer (architecture cleanup)

**Branch:** `architecture/cleanup-0.2.0`

- Unified `ChatProtocol` contract documented; single entry via `ProtocolFactory`
- Added `NetworkMode.Real` + `RealChatProtocol` stub
- `MockConfig` + bounded `MockChatProtocol` (task/event/roster limits, cancel on logout)
- `NetworkSession` uses factory; safer disconnect; no duplicate connect
- `ChatTransport` deprecated
- `ConnectionState` extended (Authenticating, Authenticated, Reconnecting)

UI / design / navigation unchanged.
