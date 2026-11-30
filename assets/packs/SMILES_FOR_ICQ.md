# Pack: Smiles for ICQ

Архив в корне репо: **`Smiles for ICQ.zip`** (~1.8 MB).

## Структура

```
Smiles for ICQ/
  Animated/
    _define.ini      # 210 строк кодов
    aa.gif … ib.gif  # 210 анимированных GIF
    Animated.zip     # вложенный дубль — не нужен
```

## Соответствие index → файл

Проверено **210/210**.

| Index | Файл | Коды |
|------:|------|------|
| 0 | `aa.gif` | `O:-),O=)` |
| 1 | `ab.gif` | `:-),:),=)` |
| 2 | `ac.gif` | `:-(,:(,;(` |
| … | … | … |
| 209 | `ib.gif` | `*POOH_GO*` |

Правило: `index` → две латинские буквы (base-26 от `aa`).

```kotlin
DefineIniParser.letterPairFileName(0)  // aa.gif
DefineIniParser.letterPairFileName(1)  // ab.gif
def.indexOf(":)") // 1 → ab.gif
```

## Статус в ZombiQ

- Парсер ini + имена файлов — готовы
- Распаковка в runtime / пикер — следующий шаг
- Анимация GIF в Compose — отдельная задача (пока можно первый кадр)
