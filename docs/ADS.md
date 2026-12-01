# Реклама ZombiQ (подготовка к Яндекс Mobile Ads)

## Статус

Архитектура и удалённый флаг готовы. **Yandex Mobile Ads SDK не подключён.**

При `ads_enabled: false` UI не резервирует место под баннер.

## Пакет `icq.ads`

| Тип | Роль |
|-----|------|
| `AdsConfig` | Модель JSON |
| `AdsConfigJson` | Парсинг |
| `AdsConfigProvider` | Источник (`Static`, `Lambda`) |
| `AdsConfigStore` | Кэш последней валидной конфигурации |
| `AdsManager` | Показ баннера + TTL 15 мин |
| `AdsProvider` | `NoOp`, заготовка `YandexAdsProvider` |
| `AdBanner` | Compose: пусто, если реклама выкл. |

## Формат

```json
{
  "ads_enabled": false,
  "ads_provider": "yandex",
  "ads_banner_enabled": true,
  "ads_show_in_chats": false
}
```

Образец: `assets/config/ads.json`.

## Включение без APK

1. JSON на CDN.
2. `LambdaAdsConfigProvider { httpGet(url) }`.
3. `AdsManager.refreshIfNeeded()` (TTL 15 мин).
4. Позже — реальный `YandexAdsProvider` + `ads_enabled: true`.

Битый/отсутствующий конфиг → реклама выкл.

## Яндекс SDK (позже)

Только `androidMain`, ID в secrets, не в git. См. JOURNAL.
