# ZombiQ Architecture Cleanup 0.2.0 — Report

Branch: `architecture/cleanup-0.2.0`

## Acceptance checklist (ТЗ)

| Area | Status |
|------|--------|
| Single network contract `ChatProtocol` + `ProtocolFactory` | Done |
| Mock / Loopback / Real not mixed | Done |
| Message statuses + clientMsgId/serverMsgId | Done |
| Outgoing queue + retry without duplicates | Done |
| Wire JSON v1 (no `|` corruption) | Done |
| Session signOut cleans protocol + crypto | Done |
| CryptoSession per-connection; no UIN key; no anon password | Done |
| iOS XOR marked provisional (not E2EE) | Documented debt |
| RosterRepository (FakeRoster = seed only) | Done |
| AccountService + Mock + internalId ≠ UIN | Done |
| Auth independent of Mock network layer | Done |
| Tokens not storing passwords | Done |
| Session restore API | Done |
| Multi-account list/switch API | Done |
| Unit tests in CI before APK | Done |
| main untouched until explicit merge | Yes |

## Remaining intentional debt
1. iOS CryptoKit (replace XOR)
2. Real TCP backend (`RealChatProtocol` stub)
3. Platform secure TokenStore (Keychain / EncryptedSharedPreferences)
4. Full message history pagination UI (API limit exists)
5. Registration dedicated screen (login auto-provisions in Mock)

## Default demo login
- UIN: `123456`
- Password: `demo`
