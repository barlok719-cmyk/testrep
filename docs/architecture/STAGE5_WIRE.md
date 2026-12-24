# Stage 5 — Wire / serialization

## Current
- Loopback still uses `WireText` with `|` separators (legacy).
- Storage uses improved `MessageJsonCodec` with status/cmid/smid fields (backward compatible).
- Typed models in `WireModels.kt` ready for kotlinx.serialization.

## Why WireText remains temporarily
Replacing Loopback framing requires coordinated change of client reader + in-process server.
Done in a follow-up once kotlinx.serialization is added to the Gradle plugins.

## Migration plan
1. Add `org.jetbrains.kotlin.plugin.serialization` + dependency
2. Annotate `WireModels` with `@Serializable`
3. Switch EncryptedLoopbackProtocol to JSON frames inside AES-GCM
4. Keep `WIRE_FORMAT_VERSION` for forward compatibility
5. Remove `WireText` after both ends speak v1 JSON

Unicode / emoji are already safe in MessageJsonCodec escape path for storage.
