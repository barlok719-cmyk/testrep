# Assets

Ресурсы из `ICQ_eng-spaces.im.jar` / `.res`.

## Как получить бинарники

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
```

Создаст:

- `assets/theme/` — 120 PNG + 4 MP3 из `ICQTheme.res` + `manifest.json`
- `assets/theme_generic/` — 2 PNG из `GenericTheme.res`
- `assets/settings/` — `ICQSettings.res` + `ICQSettings_strings.json`

В git: скрипт, manifest, README. PNG/MP3 генерируются локально скриптом.

## Важные имена (theme)

| Группа | Имена |
|--------|--------|
| Смайлы | emot0 … emot28 |
| Статусы | StatusAvail, StatusAway, StatusBusy, aimStatus_*, Facebook_* |
| Звуки | SignIn.mp3, ContactSignIn.mp3, IncomingIM.mp3, OutgoingIM.mp3 |
| Логин | LoginBackground, LoginFaliure |
| Табы | tabTop/Bottom/Left/Right + _Rollover/_Selected |

Формат: `analysis/RES_FORMAT.md`.
