# Stage 5 — Wire / serialization (done on cleanup branch)

## Status
Loopback uses **JSON wire v1** via [WireCodec] + [WireMessage] (kotlinx.serialization).

Legacy `WireText` (`|` separators) is **deprecated** and no longer used by EncryptedLoopbackProtocol.

## Why
Pipe format corrupted any message text containing `|` (and was fragile for Unicode edge cases).

## Format
- Framed binary (length prefix) + AES-GCM (demo) + UTF-8 JSON body
- Polymorphic JSON with `type` discriminator: `auth`, `auth_ok`, `msg`, `msg_in`, `ack`, …
- `v` field = `WIRE_FORMAT_VERSION` (currently 1)
- `ignoreUnknownKeys = true` for forward compatibility

## Tests
`composeApp/src/commonTest/kotlin/icq/net/WireCodecTest.kt`:
- Unicode (ru)
- Emoji
- `|` and special chars
- Long messages
- Empty text
- Garbage / legacy pipe → null
