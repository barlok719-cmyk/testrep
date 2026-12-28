# Реклама ZombiQ (Яндекс Mobile Ads)

## Идея UI

- Узкий баннер **сверху**, сразу под safe-area / полоской приложения.
- Высота резерва **50 dp** (минимум sticky) — контент **не перекрывается**.
- При ads_enabled false слот **не рисуется** и **не занимает место**.
- Включается **удалённым JSON** (сервер/CDN), без пересборки APK.

## Статус

| Часть | Состояние |
|-------|-----------|
| AdsConfig / remote flag | Готово |
| AdBanner сверху + резерв 50dp | Готово |
| YandexAdsProvider | Заготовка (SDK не подключён) |
| Yandex Mobile Ads SDK | Не в зависимостях — нужен API key |

## Пакет icq.ads

AdsConfig, AdsConfigProvider, AdsManager, AdsProvider (NoOp + Yandex stub), AdBanner.

## Формат сервера

```json
{
  "ads_enabled": false,
  "ads_provider": "yandex",
  "ads_banner_enabled": true,
  "ads_show_in_chats": false
}
```

Образец: assets/config/ads.json

## Яндекс SDK (позже)

Только androidMain: Mobile Ads dependency, unit-id в secrets, BannerAdView вместо placeholder.
