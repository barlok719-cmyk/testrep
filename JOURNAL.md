# Журнал проекта — ZombiQ

**Последнее обновление:** 30 ноября 2026

## Цель

**ZombiQ** — Android + iOS, функции старого клиента 1-в-1, пакеты смайлов (`_define.ini`), новый сервер/крипто.

---

## Лог

### 2026-11-30 — Архив `Smiles for ICQ.zip`

- Пользователь загрузил zip (~1.8 MB) в корень репо.
- Содержимое: `Animated/_define.ini` + **210** gif (`aa.gif`…`ib.gif`).
- Сопоставление **210/210**: index `i` → letter-pair base-26 от `aa`.
- Обновлён `DefineIniParser` (`letterPairFileName`, `imageNameForIndex`).
- Документы: `assets/packs/SMILES_FOR_ICQ.md`, `docs/PACKS.md`.

### Ранее

- ZombiQ branding, atlas, KMP, PNG crop, анализ JAR/WIM/.res

---

## Статус

| Область | Статус |
|--------|--------|
| Пакет Smiles for ICQ (структура) | Разобран |
| Парсер ini + имена файлов | Готово |
| Runtime загрузка + пикер UI | Нет |
| GIF-анимация в Compose | Нет |
| Contacts / Chat / backend | Нет |
