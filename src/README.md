# Source

Kotlin Multiplatform / Compose skeleton for the ICQ theme atlas.

```
src/commonMain/kotlin/icq/theme/
  IcAtlas.kt       # AtlasFrame, SpriteAtlas, IcAtlas
  IcStatus.kt      # presence enum
  IcEmoticon.kt    # emot0..28
  IcAtlasPaths.kt  # asset paths
```

Generate sprites:

```bash
python3 tools/extract_res.py ICQ_eng-spaces.im.jar -o assets
python3 tools/build_atlas.py
```

Then copy `assets/atlas/*.png` into `composeResources/drawable` (or load from files).
