package icq.net

/**
 * @deprecated Legacy pipe (`|`) wire format. Corrupts text that contains `|`.
 * Use [WireCodec] + [WireMessage] instead. Kept only for reference / migration notes.
 */
@Deprecated(
    message = "Use WireCodec with WireMessage JSON (v1). Pipe format corrupts '|' in text.",
    replaceWith = ReplaceWith("WireCodec"),
    level = DeprecationLevel.WARNING,
)
object WireText {
    fun auth(uin: String, password: String) = "AUTH|$uin|$password"
    fun authOk(uin: String) = "AUTH_OK|$uin"
    fun authFail(code: String, msg: String) = "AUTH_FAIL|$code|$msg"
    fun msg(contactId: String, clientMsgId: String, text: String) =
        "MSG|$contactId|$clientMsgId|${text.replace("|", "/")}"
    fun msgIn(contactId: String, serverId: String, text: String) =
        "MSG_IN|$contactId|$serverId|${text.replace("|", "/")}"
    fun ack(contactId: String, clientMsgId: String) = "ACK|$contactId|$clientMsgId"
    fun presence(contactId: String, status: String, text: String) =
        "PRESENCE|$contactId|$status|${text.replace("|", "/")}"
    fun err(code: String, msg: String) = "ERR|$code|$msg"

    fun parse(line: String): List<String> = line.split("|")
}
