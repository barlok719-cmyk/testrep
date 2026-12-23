package icq.i18n

enum class AppLocale(val code: String) {
    Ru("ru"),
    En("en"),
    ;

    companion object {
        fun fromCode(code: String?): AppLocale =
            when (code?.lowercase()) {
                "en", "eng", "english" -> En
                else -> Ru
            }
    }
}
