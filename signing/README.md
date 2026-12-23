# Debug signing (stable)

Same keystore for all CI APK builds so updates install over previous builds without uninstall.

- keystore: decode `zombiq-debug.keystore.b64` → `zombiq-debug.keystore`
- alias: `zombiqdebug`
- store/key password: `zombiqdebug`
