# Журнал проекта — ZombiQ

**Последнее обновление:** 19 декабря 2026

## Цель

**ZombiQ** — Android + iOS, функции старого клиента 1-в-1, пакеты смайлов, новый сервер/крипто.

---

## Лог

### 2026-12-19 — CI зелёный, APK собран

**Причина падений:** `import androidx.compose.foundation.layout.weight` (internal API).

**Исправление:** import убран; `Modifier.weight` только внутри Column.

**Результат:** Build Android APK = success. Артефакт `zombiq-debug-apk` → `composeApp-debug.apk` (~8.7 MB).

Run: https://github.com/barlok719-cmyk/testrep/actions/runs/50556237315

### 2026-12-19 — Шаги 1–3

1. История чата на диск
2. Настройки / свой статус
3. CI/APK

---

## Очередь дальше

4. Mock-сеть
5. GIF / реклама
