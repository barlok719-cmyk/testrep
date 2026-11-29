# Формат файлов .res (ICQ / Snoog Java ME)

Разобраны три файла из `ICQ_eng-spaces.im.jar`:

| Файл | Размер | Роль |
|------|-------:|------|
| ICQSettings.res | 519 | Ключ-значение настроек (SnoogSettings) |
| Themes/GenericTheme.res | 8571 | Базовая тема (2 PNG) |
| Themes/ICQTheme.res | 200508 | Основная тема: 120 PNG + 4 MP3 + строки UI |

Endianness: **big-endian**. Строки: UTF-8 с u16 длиной (как Java DataOutput.writeUTF для ASCII).

## 1. Общий заголовок

```
offset  size  field
0       u16   top_count          // Settings=2, Generic=4, ICQTheme=127
2       u8    0xFF               // маркер
3       u32   6                  // константа
7       u16   1
9       u16   2
11      u16   0                  // padding
13      u8    root_type
14      u16   root_name_len
16      bytes root_name
```

root_type:
- `0xF9` = SnoogSettings (ICQSettings.res)
- `0xF2` = GenericTheme
- `0xFA` = ICQTheme (первый объект — ContactSignIn)

## 2. Бинарные ресурсы

### PNG — тег 0xF1

```
[u16 name_len][name][u8 0xF1][u32 data_size][png bytes]
```

Иногда перед именем есть префикс `0xFD`.
Все 120 PNG в ICQTheme закодированы так. `data_size` включает полный PNG от сигнатуры до IEND+CRC.

### Audio (MP3/ID3) — без 0xF1

```
[u16 name_len][name][u32 data_size][mp3 bytes]
```

4 звука в ICQTheme:
- ContactSignIn (~6486)
- IncomingIM (~6019)
- OutgoingIM (~5420)
- SignIn (~18417)

## 3. ICQSettings.res

После корня SnoogSettings:
- u16 key_count = 15
- 15 ключей (UTF)
- затем values (UTF): URL, флаги 0/1, developer key и т.д.

Ключи: Resource_Download, APN_Test, Trace_Enabled, Proxy_Address, Phone_Contact,
addContact, Proxy, DeveloperKey, SRP_Test_Base_Url, APN_Test_URL, autocontact,
SRP_Base_Url, SMS, Trace_Level, Version_Check.

Это runtime-конфиг, не UI-тема.

## 4. Именованные ресурсы ICQTheme

120 PNG (F1) + 4 AUDIO.

**Эмоции:** emot0 .. emot28 (29 статичных PNG).

**Статусы:** StatusAvail/Away/Busy/NA/Off/Undefined, aimStatus_*, Facebook_*, phoneStatusavail.

**Табы:** tabTop/Bottom/Left/Right + _Rollover/_Selected, tabcenter, tableft, tabright...

**Прочее:** LoginBackground, MsgIcon, SearchIcon, IconI/X/Question, checkbox, dropdown,
GroupOpen/Close, BlockedUser, flower1-8, IncomingLeft/Center/Right, footer, icq...

**Style-ключи (строки):** Button.fgColor, Menu.sel#bgColor, SoftButton.font, Title.bgImage и т.д.

## 5. Алгоритм извлечения

1. Прочитать заголовок и root name.
2. Скан файла:
   - байт 0xF1 -> u32 size -> PNG; имя = UTF перед тегом
   - UTF-имя + u32 size + данные ID3/0xFFE -> AUDIO
3. Settings: u16 count, count ключей, затем values.

## 6. Выводы для ремейка

1. Формат простой — парсер ~100 строк.
2. Смайлы = emot0-emot28; пакеты можно расширять.
3. Тема = словарь name->bytes + style-строки.
4. 4 системных звука.
5. Property-tree (цвета/шрифты) — строки есть; точный TLV связи key->value ещё TODO.

## 7. Статус

| Часть | Статус |
|-------|--------|
| Заголовок | Описан |
| PNG F1+u32 | Подтверждён (120) |
| Audio name+u32 | Подтверждён (4) |
| Имена ресурсов | Полный список |
| Settings keys | Полные |
| Property-tree TLV | Частично |
