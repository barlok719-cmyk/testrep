# Смайл-пакеты ZombiQ

## Пак: Smiles for ICQ

- Архив: `Smiles for ICQ.zip`
- Распаковка: `python3 tools/unpack_smiles_pack.py` → `assets/packs/icq_animated/`
- 210 gif (`aa`…`ib`) + `_define.ini` + `catalog.json`
- Preview atlas: `python3 tools/build_pack_preview_atlas.py`

## Код

| Файл | Роль |
|------|------|
| `DefineIniParser` | разбор ini |
| `PackIcqAnimated` | 210 entries + координаты атласа |
| `PackSmileySprite` | кадр из preview atlas |
| `PackPreviewScreen` | сетка всех смайлов |

SignIn → «Smiley pack (210)».

Анимация GIF в чате — ещё не сделана (сейчас first frame).
