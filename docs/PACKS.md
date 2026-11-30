# Смайл-пакеты ZombiQ

## Реальный пак: `Smiles for ICQ.zip`

Лежит в **корне репозитория**. Разбор: `assets/packs/SMILES_FOR_ICQ.md`.

| | |
|--|--|
| Коды | `_define.ini`, 210 строк |
| Картинки | `aa.gif` … `ib.gif` (анимация) |
| Связь | index строки = letter-pair имя файла |

```kotlin
val def = DefineIniParser.parse(iniText)
def.size                         // 210
def.imageNameForIndex(1)         // "ab.gif"
def.indexOf("*ROFL*")            // index → файл
```

## Формат `_define.ini`

- 1 строка = 1 смайл
- коды через запятую, без имён файлов
- образец также: `assets/packs/samples/_define.ini`

## Дальше

1. Распаковка zip при выборе пака (или assets)
2. Пикер 210 смайлов
3. Подстановка кодов в тексте сообщений
4. GIF animation (или static first frame)
