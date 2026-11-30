# Смайл-пакеты ZombiQ

## Подтверждённый формат: `_define.ini`

Образец: `assets/packs/samples/_define.ini` (**210** смайлов).

- Одна **непустая строка = один смайл** (index = 0, 1, 2…)
- В строке только **текстовые коды** через запятую (алиасы)
- **Имени файла в ini нет** — картинки по порядку в папке пакета

```
O:-),O=)
:-),:),=)
:-(,:(,;(
*ROFL*,*LOL*
*DASH*, *WALL*
```

Парсер: `composeApp/src/commonMain/kotlin/icq/packs/DefineIniParser.kt`

```kotlin
val def = DefineIniParser.parse(iniText)
def.size                    // 210
def.indexOf(":)")           // 1
def.entries[1].codes        // [":-)", ":)", "=)"]
DefineIniParser.candidateImageNames(1)  // 2.gif, 2.png, …
```

### Картинки

Индекс → файл. Типично `1.gif`…`N.gif` (1-based) или `0.gif`…  
При загрузке перебираем `candidateImageNames`.

### Встроенный fallback

`emot0…emot28` из JAR-темы, если user-pack не выбран.

## Статус

| Компонент | Статус |
|-----------|--------|
| Формат `_define.ini` | Подтверждён |
| `DefineIniParser` | Готово |
| Загрузка gif/png с диска | Следующий шаг |
| Пикер + подмена в чате | Позже |

Нужна папка с несколькими картинками рядом с ini — чтобы закрепить схему имён.
