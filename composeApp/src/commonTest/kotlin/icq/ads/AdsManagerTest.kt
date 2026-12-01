package icq.ads

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AdsManagerTest {

    @Test
    fun defaultIsDisabledAndNoBanner() {
        val manager = AdsManager(StaticAdsConfigProvider(null))
        assertFalse(manager.shouldShowBanner(AdPlacement.MainBottom))
        assertFalse(manager.shouldShowBanner(AdPlacement.Chat))
        assertEquals(AdsConfig.Disabled, manager.currentConfig)
    }

    @Test
    fun nullFetchKeepsAdsOff() {
        val manager = AdsManager(StaticAdsConfigProvider(null))
        manager.refreshIfNeeded(force = true)
        assertFalse(manager.currentConfig.adsEnabled)
        assertFalse(manager.shouldShowBanner(AdPlacement.MainBottom))
    }

    @Test
    fun enabledConfigShowsMainBannerNotChatByDefault() {
        val remote = AdsConfig(
            adsEnabled = true,
            adsProvider = "yandex",
            adsBannerEnabled = true,
            adsShowInChats = false,
        )
        val manager = AdsManager(StaticAdsConfigProvider(remote))
        manager.refreshIfNeeded(force = true)
        assertTrue(manager.shouldShowBanner(AdPlacement.MainBottom))
        assertFalse(manager.shouldShowBanner(AdPlacement.Chat))
    }

    @Test
    fun chatBannerRequiresFlag() {
        val remote = AdsConfig(
            adsEnabled = true,
            adsProvider = "yandex",
            adsBannerEnabled = true,
            adsShowInChats = true,
        )
        val manager = AdsManager(StaticAdsConfigProvider(remote))
        manager.refreshIfNeeded(force = true)
        assertTrue(manager.shouldShowBanner(AdPlacement.Chat))
    }

    @Test
    fun adsEnabledFalseHidesEverything() {
        val remote = AdsConfig(
            adsEnabled = false,
            adsProvider = "yandex",
            adsBannerEnabled = true,
            adsShowInChats = true,
        )
        val manager = AdsManager(StaticAdsConfigProvider(remote))
        manager.refreshIfNeeded(force = true)
        assertFalse(manager.shouldShowBanner(AdPlacement.MainBottom))
        assertFalse(manager.shouldShowBanner(AdPlacement.Chat))
    }

    @Test
    fun bannerFlagOffHidesBanner() {
        val remote = AdsConfig(
            adsEnabled = true,
            adsProvider = "yandex",
            adsBannerEnabled = false,
            adsShowInChats = true,
        )
        val manager = AdsManager(StaticAdsConfigProvider(remote))
        manager.refreshIfNeeded(force = true)
        assertFalse(manager.shouldShowBanner(AdPlacement.MainBottom))
    }

    @Test
    fun corruptJsonMeansDisabled() {
        assertNull(AdsConfigJson.parse("{not json"))
        assertNull(AdsConfigJson.parse(""))
        assertNull(AdsConfigJson.parse("""{\"ads_banner_enabled\":true}"""))
    }

    @Test
    fun parseValidJson() {
        val c = AdsConfigJson.parse(
            """
            {
              "ads_enabled": true,
              "ads_provider": "yandex",
              "ads_banner_enabled": true,
              "ads_show_in_chats": false
            }
            """.trimIndent(),
        )
        assertEquals(true, c?.adsEnabled)
        assertEquals("yandex", c?.adsProvider)
        assertEquals(true, c?.adsBannerEnabled)
        assertEquals(false, c?.adsShowInChats)
    }

    @Test
    fun cacheTtlSkipsRefetch() {
        var fetches = 0
        val provider = object : AdsConfigProvider {
            override fun fetch(): AdsConfig? {
                fetches++
                return AdsConfig.Disabled
            }
        }
        var now = 1000L
        val manager = AdsManager(
            configProvider = provider,
            clockMs = { now },
            cacheTtlMs = 10_000L,
        )
        manager.refreshIfNeeded(force = false)
        manager.refreshIfNeeded(force = false)
        assertEquals(1, fetches)
        now = 20_000L
        manager.refreshIfNeeded(force = false)
        assertEquals(2, fetches)
    }

    @Test
    fun failedFetchAfterEnableKeepsLastGood() {
        var phase = 0
        val provider = object : AdsConfigProvider {
            override fun fetch(): AdsConfig? {
                phase++
                return if (phase == 1) {
                    AdsConfig(
                        adsEnabled = true,
                        adsProvider = "yandex",
                        adsBannerEnabled = true,
                        adsShowInChats = false,
                    )
                } else {
                    null
                }
            }
        }
        val manager = AdsManager(provider, cacheTtlMs = 0L, clockMs = { phase * 1000L })
        manager.refreshIfNeeded(force = true)
        assertTrue(manager.shouldShowBanner(AdPlacement.MainBottom))
        manager.refreshIfNeeded(force = true)
        assertTrue(manager.shouldShowBanner(AdPlacement.MainBottom))
    }
}
