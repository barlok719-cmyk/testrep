package icq.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import icq.theme.IcStatus

data class Strings(
    val locale: AppLocale,
    val appTagline: String,
    val uinLabel: String,
    val passwordLabel: String,
    val signIn: String,
    val connecting: String,
    val signInError: String,
    val smileyPack: String,
    val themeAtlas: String,
    val loopbackHint: String,
    val settings: String,
    val language: String,
    val shellTheme: String,
    val name: String,
    val saveName: String,
    val statusText: String,
    val saveStatusText: String,
    val status: String,
    val statusClassicNote: String,
    val contactsOut: String,
    val contactsLog: String,
    val contactsSmileys: String,
    val contactsTheme: String,
    val messageHint: String,
    val send: String,
    val logTitle: String,
    val logClear: String,
    val logEmpty: String,
    val atlasTitle: String,
    val atlasHint: String,
    val pickStatus: String,
    val themeSmileys: String,
    val packGifNote: String,
    val notInNetwork: String,
) {
    fun statusLabel(status: IcStatus): String = when (locale) {
        AppLocale.Ru -> status.labelRu
        AppLocale.En -> status.labelEn
    }

    companion object {
        fun forLocale(locale: AppLocale): Strings = when (locale) {
            AppLocale.Ru -> Ru
            AppLocale.En -> En
        }

        val Ru = Strings(
            locale = AppLocale.Ru,
            appTagline = "Дух классического ICQ",
            uinLabel = "UIN / email",
            passwordLabel = "Пароль (пусто ок, fail = ошибка)",
            signIn = "Войти",
            connecting = "Подключение…",
            signInError = "Ошибка входа",
            smileyPack = "Пакет смайлов",
            themeAtlas = "Атлас темы",
            loopbackHint = "AES-GCM loopback · fail = 401",
            settings = "Настройки",
            language = "Язык",
            shellTheme = "Оболочка (тема)",
            name = "Имя",
            saveName = "Сохранить имя",
            statusText = "Текст статуса",
            saveStatusText = "Сохранить текст",
            status = "Статус",
            statusClassicNote = "Только классические статусы.",
            contactsOut = "Выход",
            contactsLog = "Лог",
            contactsSmileys = "Смайлы",
            contactsTheme = "Тема",
            messageHint = "Сообщение…",
            send = "Отпр.",
            logTitle = "Лог",
            logClear = "Очистить",
            logEmpty = "Пока пусто. Действия появятся здесь.",
            atlasTitle = "Статусы и смайлы",
            atlasHint = "Нажми статус — станет твоим.",
            pickStatus = "Выбери свой статус",
            themeSmileys = "Смайлы темы (превью)",
            packGifNote = "GIF · анимация как в чате",
            notInNetwork = "Не в сети",
        )

        val En = Strings(
            locale = AppLocale.En,
            appTagline = "Classic ICQ spirit",
            uinLabel = "UIN / email",
            passwordLabel = "Password (empty ok, fail = error)",
            signIn = "Sign In",
            connecting = "Connecting…",
            signInError = "Sign-in failed",
            smileyPack = "Smiley pack",
            themeAtlas = "Theme atlas",
            loopbackHint = "AES-GCM loopback · fail = 401",
            settings = "Settings",
            language = "Language",
            shellTheme = "Shell (theme)",
            name = "Name",
            saveName = "Save name",
            statusText = "Status text",
            saveStatusText = "Save text",
            status = "Status",
            statusClassicNote = "Classic statuses only.",
            contactsOut = "Out",
            contactsLog = "Log",
            contactsSmileys = "Smileys",
            contactsTheme = "Theme",
            messageHint = "Message…",
            send = "Send",
            logTitle = "Log",
            logClear = "Clear",
            logEmpty = "Empty. Actions will appear here.",
            atlasTitle = "Statuses & smileys",
            atlasHint = "Tap a status to set it as yours.",
            pickStatus = "Pick your status",
            themeSmileys = "Theme smileys (preview)",
            packGifNote = "GIF · same animation as in chat",
            notInNetwork = "Offline",
        )
    }
}

val LocalStrings = staticCompositionLocalOf { Strings.Ru }

val appStrings: Strings
    @Composable
    @ReadOnlyComposable
    get() = LocalStrings.current
