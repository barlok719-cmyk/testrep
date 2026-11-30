package icq.theme

/**
 * Sprite frame inside a packed atlas image.
 * Coordinates are in pixels relative to the atlas bitmap.
 */
data class AtlasFrame(
    val x: Int,
    val y: Int,
    val w: Int,
    val h: Int,
    val srcW: Int,
    val srcH: Int,
    val index: Int,
)

/**
 * Metadata for one sprite sheet (emoticons / statuses / icons16).
 * Load the PNG yourself (Compose resources, file path, or asset manager),
 * then crop with [frame].
 */
data class SpriteAtlas(
    val imageFile: String,
    val cell: Int,
    val columns: Int,
    val rows: Int,
    val frames: Map<String, AtlasFrame>,
) {
    operator fun get(name: String): AtlasFrame? = frames[name]
    fun require(name: String): AtlasFrame =
        frames[name] ?: error("Frame not found: $name in $imageFile")
}

/**
 * ICQ classic theme atlas — generated from Themes/ICQTheme.res.
 *
 * Emoticons: emot0..emot28 (16×16)
 * Statuses: Status* / aimStatus_* / Facebook_*
 * Icons16: misc 16×16 chrome
 *
 * Regenerate: python3 tools/build_atlas.py
 */
object IcAtlas {
    val emoticons = SpriteAtlas(
        imageFile = "emoticons.png",
        cell = 16,
        columns = 8,
        rows = 4,
        frames = mapOf(
            "emot0" to AtlasFrame(0, 0, 16, 16, 16, 16, 0),
            "emot1" to AtlasFrame(16, 0, 16, 16, 16, 16, 1),
            "emot2" to AtlasFrame(32, 0, 16, 16, 16, 16, 2),
            "emot3" to AtlasFrame(48, 0, 16, 16, 16, 16, 3),
            "emot4" to AtlasFrame(64, 0, 16, 16, 16, 16, 4),
            "emot5" to AtlasFrame(80, 0, 16, 16, 16, 16, 5),
            "emot6" to AtlasFrame(96, 0, 16, 16, 16, 16, 6),
            "emot7" to AtlasFrame(112, 0, 16, 16, 16, 16, 7),
            "emot8" to AtlasFrame(0, 16, 16, 16, 16, 16, 8),
            "emot9" to AtlasFrame(16, 16, 16, 16, 16, 16, 9),
            "emot10" to AtlasFrame(32, 16, 16, 16, 16, 16, 10),
            "emot11" to AtlasFrame(48, 16, 16, 16, 16, 16, 11),
            "emot12" to AtlasFrame(64, 16, 16, 16, 16, 16, 12),
            "emot13" to AtlasFrame(80, 16, 16, 16, 16, 16, 13),
            "emot14" to AtlasFrame(96, 16, 16, 16, 16, 16, 14),
            "emot15" to AtlasFrame(112, 16, 16, 16, 16, 16, 15),
            "emot16" to AtlasFrame(0, 32, 16, 16, 16, 16, 16),
            "emot17" to AtlasFrame(16, 32, 16, 16, 16, 16, 17),
            "emot18" to AtlasFrame(32, 32, 16, 16, 16, 16, 18),
            "emot19" to AtlasFrame(48, 32, 16, 16, 16, 16, 19),
            "emot20" to AtlasFrame(64, 32, 16, 16, 16, 16, 20),
            "emot21" to AtlasFrame(80, 32, 16, 16, 16, 16, 21),
            "emot22" to AtlasFrame(96, 32, 16, 16, 16, 16, 22),
            "emot23" to AtlasFrame(112, 32, 16, 16, 16, 16, 23),
            "emot24" to AtlasFrame(0, 48, 16, 16, 16, 16, 24),
            "emot25" to AtlasFrame(16, 48, 16, 16, 16, 16, 25),
            "emot26" to AtlasFrame(32, 48, 16, 16, 16, 16, 26),
            "emot27" to AtlasFrame(48, 48, 16, 16, 16, 16, 27),
            "emot28" to AtlasFrame(64, 48, 16, 16, 16, 16, 28),
        ),
    )

    val statuses = SpriteAtlas(
        imageFile = "statuses.png",
        cell = 16,
        columns = 6,
        rows = 3,
        frames = mapOf(
            "StatusAvail" to AtlasFrame(0, 0, 16, 16, 16, 16, 0),
            "StatusAway" to AtlasFrame(16, 0, 16, 16, 16, 16, 1),
            "StatusBusy" to AtlasFrame(32, 0, 16, 16, 16, 16, 2),
            "StatusNA" to AtlasFrame(48, 0, 16, 16, 16, 16, 3),
            "StatusOff" to AtlasFrame(64, 0, 16, 16, 16, 16, 4),
            "StatusUndefined" to AtlasFrame(80, 0, 16, 16, 16, 16, 5),
            "Status_availoff" to AtlasFrame(0, 16, 16, 16, 16, 16, 6),
            "aimStatus_avail" to AtlasFrame(16, 16, 16, 16, 16, 16, 7),
            "aimStatus_away" to AtlasFrame(32, 16, 16, 16, 16, 16, 8),
            "aimStatus_off" to AtlasFrame(48, 16, 16, 16, 16, 16, 9),
            "aimStatus_unk" to AtlasFrame(64, 16, 16, 16, 16, 16, 10),
            "phoneStatusavail" to AtlasFrame(80, 16, 16, 16, 16, 16, 11),
            "Facebook_available" to AtlasFrame(0, 32, 16, 16, 16, 16, 12),
            "Facebook_idle" to AtlasFrame(16, 32, 16, 16, 16, 16, 13),
            "Facebook_medium" to AtlasFrame(32, 32, 16, 16, 16, 16, 14),
            "Facebook_offline" to AtlasFrame(48, 32, 16, 16, 16, 16, 15),
            "Twitter_medium" to AtlasFrame(64, 32, 16, 16, 16, 16, 16),
            "ICQ_medium" to AtlasFrame(80, 32, 16, 16, 16, 16, 17),
        ),
    )

    val icons16 = SpriteAtlas(
        imageFile = "icons16.png",
        cell = 16,
        columns = 7,
        rows = 1,
        frames = mapOf(
            "GrayArrow" to AtlasFrame(0, 0, 16, 16, 16, 16, 0),
            "GroupClose" to AtlasFrame(16, 0, 16, 16, 16, 16, 1),
            "GroupOpen" to AtlasFrame(32, 0, 16, 16, 16, 16, 2),
            "IconX" to AtlasFrame(48, 0, 16, 16, 16, 16, 3),
            "MsgIcon2" to AtlasFrame(64, 0, 16, 16, 16, 16, 4),
            "PhoneCont" to AtlasFrame(80, 0, 16, 16, 16, 16, 5),
            "SMS" to AtlasFrame(96, 0, 16, 16, 16, 16, 6),
        ),
    )

    const val EMOTICON_COUNT: Int = 29

    fun emoticon(index: Int): AtlasFrame {
        require(index in 0 until EMOTICON_COUNT) { "emot index $index" }
        return emoticons.require("emot$index")
    }

    fun emoticonName(index: Int): String = "emot$index"
}
