package icq.theme

/**
 * Classic ICQ emoticons emot0..emot28 (static 16×16 PNG).
 */
@JvmInline
value class IcEmoticon(val index: Int) {
    init {
        require(index in 0 until IcAtlas.EMOTICON_COUNT) {
            "emoticon index $index out of range"
        }
    }

    val resourceName: String get() = "emot$index"
    val frame: AtlasFrame get() = IcAtlas.emoticon(index)

    companion object {
        val All: List<IcEmoticon> =
            (0 until IcAtlas.EMOTICON_COUNT).map { IcEmoticon(it) }
    }
}
