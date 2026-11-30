package icq.theme

/**
 * Paths to atlas and theme assets (relative to assets/).
 *
 * Load PNG as ImageBitmap, then crop using [AtlasFrame].
 * Prefer composeResources/drawable in a full CMP project.
 */
object IcAtlasPaths {
    const val ATLAS_DIR = "atlas"
    const val THEME_DIR = "theme"

    const val EMOTICONS = "atlas/emoticons.png"
    const val STATUSES = "atlas/statuses.png"
    const val ICONS16 = "atlas/icons16.png"

    const val LOGIN_BACKGROUND = "theme/LoginBackground.png"
    const val APP_ICON = "theme/icq.png"

    const val SOUND_SIGN_IN = "theme/SignIn.mp3"
    const val SOUND_CONTACT_SIGN_IN = "theme/ContactSignIn.mp3"
    const val SOUND_INCOMING = "theme/IncomingIM.mp3"
    const val SOUND_OUTGOING = "theme/OutgoingIM.mp3"
}
