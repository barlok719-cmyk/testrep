# Compose resource atlas

Sprite sheets built from `assets/theme/` (extracted from ICQTheme.res).

## Files

| File | Content |
|------|---------|
| emoticons.png | emot0..emot28 (8×4 cells, 16×16) |
| statuses.png | presence icons (6 columns) |
| icons16.png | other 16×16 chrome |
| *.json | frame coordinates for each sprite |
| catalog.json | paths + standalone assets |

## Regenerate

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
pip install Pillow
python3 tools/build_atlas.py
```

## Kotlin API

`src/commonMain/kotlin/icq/theme/`:

- `IcAtlas` — frame maps
- `IcStatus` — status enum
- `IcEmoticon` — emot0..28
- `IcAtlasPaths` — file paths

Load PNG as ImageBitmap, crop with AtlasFrame (x,y,w,h).
