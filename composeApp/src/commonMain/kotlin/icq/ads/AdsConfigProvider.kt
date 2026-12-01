package icq.ads

/** Loads ads config from a remote source. Failures must not enable ads. */
interface AdsConfigProvider {
    fun fetch(): AdsConfig?
}

object AdsConfigJson {
    fun parse(json: String): AdsConfig? {
        val t = json.trim()
        if (t.isEmpty()) return null
        fun bool(key: String): Boolean? {
            val re = Regex("\"$key\"\\s*:\\s*(true|false)", RegexOption.IGNORE_CASE)
            val m = re.find(t) ?: return null
            return m.groupValues[1].equals("true", ignoreCase = true)
        }
        fun str(key: String): String? {
            val re = Regex("\"$key\"\\s*:\\s*\"([^\"]*)\"")
            return re.find(t)?.groupValues?.get(1)
        }
        val enabled = bool("ads_enabled") ?: return null
        val banner = bool("ads_banner_enabled") ?: false
        val chats = bool("ads_show_in_chats") ?: false
        val provider = str("ads_provider") ?: "none"
        return AdsConfig(
            adsEnabled = enabled,
            adsProvider = provider,
            adsBannerEnabled = banner,
            adsShowInChats = chats,
        )
    }

    fun toJson(config: AdsConfig): String = buildString {
        append("{\n")
        append("""  "ads_enabled": ${config.adsEnabled},""")
        append('\n')
        append("""  "ads_provider": "${config.adsProvider}",""")
        append('\n')
        append("""  "ads_banner_enabled": ${config.adsBannerEnabled},""")
        append('\n')
        append("""  "ads_show_in_chats": ${config.adsShowInChats}""")
        append("\n}")
    }
}

class StaticAdsConfigProvider(
    private val config: AdsConfig?,
) : AdsConfigProvider {
    override fun fetch(): AdsConfig? = config
}

class LambdaAdsConfigProvider(
    private val load: () -> String?,
) : AdsConfigProvider {
    override fun fetch(): AdsConfig? {
        val body = runCatching { load() }.getOrNull() ?: return null
        return AdsConfigJson.parse(body)
    }
}
