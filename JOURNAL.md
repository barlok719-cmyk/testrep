# Журнал проекта — ZombiQ

**Последнее обновление:** 1 декабря 2026

## Цель

**ZombiQ** — Android + iOS, паритет классического ICQ, пакеты смайлов, новый backend. Подготовка к удалённо управляемой рекламе (Яндекс) без SDK на ранней стадии.

## Лог

### 2026-12-01 — Подготовка к рекламе (Яндекс, без SDK)

- Пакет `icq.ads`: AdsConfig, AdsManager, AdsConfigProvider, AdsProvider, AdBanner, AdsLocator.
- Дефолт `ads_enabled: false` — нет пустой полосы (`AdBanner` early return).
- `assets/config/ads.json`, `docs/ADS.md`.
- Тесты `AdsManagerTest` (вкл/выкл, чат, JSON, TTL, last-good).
- `IcApp`: слот снизу; при выкл. конфиге высота 0.
- Yandex Mobile Ads SDK **не** подключался.

### 2026-11-30 — Пак Smiles for ICQ, PackPreview, KMP, atlas

### 2026-11-29 — JAR / .res / extract_res

### 2026-11-28 — Init

## Команды

```bash
# тесты (после gradle wrapper)
./gradlew :composeApp:testDebugUnitTest
# или commonTest когда настроен
```
