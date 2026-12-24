# Stage 2 — Network Layer (architecture/cleanup-0.2.0)

## Goal
Unify network contract, separate Mock / Loopback / Real, central factory, bounded Mock.

## Unified contract
`ChatProtocol` is the single interface:
- `login` / `logout` / `sendText` / `setListener`
- All implementations emit the same `ProtocolEvent` shapes
- UI never constructs protocols

## Implementations
| Mode | Class | Purpose |
|------|-------|---------|
| PlainMock | `MockChatProtocol` | Demo / dev; bounded by `MockConfig` |
| EncryptedLoopback | `EncryptedLoopbackProtocol` | In-process crypto + frames; not a real connection |
| Real | `RealChatProtocol` | Stub for future server; same interface |

## Factory
`ProtocolFactory.create(mode)` — only place that constructs protocols.
`ProtocolFactory.mockConfig` — tunable Mock limits.

## Mock limits (MockConfig.Default)
| Parameter | Value |
|-----------|------|
| maxContacts | 100 |
| maxGroups | 20 |
| maxDemoMessagesPerChat | 200 |
| maxConcurrentTasks | 2 |
| maxEventQueue | 100 |
| maxCachedMessages | 200 |

On limit: drop-oldest events; skip extra reply jobs; truncate roster. No hang / crash.

## Session
`NetworkSession` still global (Stage 3 will replace lifecycle), but now:
- Creates protocol only via `ProtocolFactory`
- `disconnect()` clears listener, calls `logout()`, drops protocol instance
- Rejects duplicate connect while Connecting/Connected
- Supports `NetworkMode.Real`

## Deprecated
`ChatTransport` — dead duplicate; marked `@Deprecated`.

## Not in Stage 2
- Full session state machine object removal (Stage 3)
- Message delivery statuses in model (Stage 4)
- Kotlinx Serialization for WireText (Stage 5)
- Crypto overhaul (Stage 6)
