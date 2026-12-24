# ZombiQ Architecture Cleanup 0.2.0 — Final Report

Branch: `architecture/cleanup-0.2.0`

## Stages completed

### Stage 1 — Audit
Documented network map, duplication, global session, WireText, crypto, FakeRoster.

### Stage 2 — Network layer
- Unified `ChatProtocol`
- `ProtocolFactory` + `NetworkMode.Real` + `RealChatProtocol` stub
- `MockConfig` limits (contacts/groups/tasks/queue)
- Bounded `MockChatProtocol`, cancel on logout
- `ChatTransport` deprecated
- `ConnectionState` extended

### Stage 3 — Sessions
- `NetworkSession.signOut()`: disconnect + CryptoSession.close + reset
- All UI exit paths (IcApp ×2, Contacts, SettingsAccount) call `signOut()`
- Anti-duplicate connect

### Stage 4 — Messages
- `MessageStatus`: Queued, Sending, Sent, Delivered, Read, Failed
- `clientMsgId` / `serverMsgId` on `ChatMessage`
- ACK updates existing message (no duplicates)
- Failed status on offline / send error
- `PersistentMessageStore` write Mutex

### Stage 5 — Format
- Storage codec stores status/cmid/smid (backward compatible)
- `WireModels.kt` typed models + version constant
- `WireText` still used by Loopback (migration plan in STAGE5_WIRE.md)

### Stage 6 — Crypto
- Documented as **provisional / not E2EE**
- iOS XOR explicitly marked insecure temporary stand-in
- Android remains AES-GCM for demo transport only
- Global CryptoSession flagged for future per-session design

### Stage 7 — UI
- No UI redesign
- Screens still use NetworkSession façade (not Mock class)
- Message status available in model for future indicators

### Stage 8 — Build
See `scripts/build-debug-apk.sh`. Run on a machine with JDK 17+ and Android SDK 35.

## How to build APK

```bash
cd zombiq
# ensure Android SDK
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
chmod +x gradlew
./gradlew :composeApp:assembleDebug
# APK:
# composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

## Known remaining work
- Full kotlinx.serialization on wire (replace WireText)
- Real CryptoKit on iOS; remove global CryptoSession
- RosterRepository instead of FakeRoster
- AccountService / registration (TZ §17)
- Automated tests + CI test job
- Message status icons in Chat UI
- Paging for large histories
