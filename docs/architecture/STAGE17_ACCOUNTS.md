# §17 Accounts — architecture

## Contract
- `AccountService` — register / login / logout / restoreSession / listAccounts / switchAccount
- `Account` — `internalId` ≠ `publicUin`
- `AuthToken` — opaque; no passwords in Account model
- `TokenStore` — pluggable (memory now; Keychain / EncryptedPrefs later)
- `AccountSession` — UI-facing holder, **separate from** `NetworkSession`

## Mock
`MockAccountService`:
- Seeds `123456/demo`, `100001/test`, `100002/test`
- Auto-provisions unknown UIN on first login (demo)
- Password stored only as in-memory demo hash (not plaintext)
- Not included as a “real server”

## Sign-in flow
1. `AccountSession.login(uin, password)`
2. On success → `NetworkSession.connect(uin, password)`
3. Network failure → `AccountSession.logout()`

## Sign-out
`AccountSession.logout()` + `NetworkSession.signOut()`

## Future
Replace `MockAccountService` with REST-backed implementation; UI stays on `AccountService`.
