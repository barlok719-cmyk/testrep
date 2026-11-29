# Карта экранов и UI (черновик по ICQTheme + код)

Источник: строки `Themes/ICQTheme.res`, ключи стилей, WIM-логика.

## Основной поток

```
[Splash / App start]
        │
        ▼
[SignIn / Login]  ← LoginBackground, LoginSavePass, LoginAutoConnect, LoginRegister
        │          ContactSignIn (звук)
        │  Connect / ConnectingAs
        ▼
[Contacts]  ← список, группы, online-only, sort by status
        │
        ├──► [Chat / Conversations]  ← AllConversations, New Message
        │         └── soft buttons, MsgIcon, Emoticons
        │
        ├──► [Add Contact]  ← AddICQContact, AuthorizationRequest
        │
        ├──► [Profile]  ← DisplayName, First/Last, Nick, ICQnum, PersonalMessage
        │
        ├──► [My Status]  ← StatusAvail/Away/Busy/NA, Invisible, Facebook_*
        │
        ├──► [Search]
        │
        ├──► [Settings]
        │         AutoConnect, PlaySounds 1–4, SaveHistory,
        │         ShareStatus, ViewOnlineOnly, NotifyMin
        │
        └──► [Block list]  ← Block, UnBlock, BlockedUser
```

## Статусы (визуал + ключи)

| Ключ | Смысл |
|------|--------|
| aimStatus_avail / StatusAvail | Online |
| aimStatus_away / StatusAway | Away |
| StatusBusy | Busy |
| StatusNA | N/A |
| aimStatus_off | Offline |
| aimStatus_unk / StatusUndefined | Unknown |
| Status_availoff | variant |
| Invisible | Invisible |
| Facebook_available / idle / offline / medium | FB presence |

Иконки статусов с высокой вероятностью среди **51× (16×16)** PNG.

## Хромиум UI (тема)

- **Tabs:** tabTop/Bottom/Left/Right + Rollover/Selected
- **SoftButton** + soft key bar
- **Menu.*** / **Button.*** / **CheckBox.*** / **ComboBox.*** / **Label.*** / **Form.*** — цвета, шрифты, transparency, selected state
- **Title.*** / DialogTitle
- **Emoticons** — раздел в теме (не отдельный GIF-пак в JAR)

## Звуки (настройки)

- SettingPlaySounds, SettingPlaySounds1..4
- ContactSignIn и другие алерты — MP3 внутри ICQTheme.res

## Замечания для ремейка

1. Экраны классические MIDP: один «стек» форм, soft keys внизу.
2. Для Compose Multiplatform: BottomBar/soft-keys + один Navigation host.
3. Тему можно воспроизвести как design tokens (цвета/шрифты из ключей) + atlas иконок 16×16.
4. Смайлы: начать с того, что есть в теме; систему пакетов добавить как расширение.
