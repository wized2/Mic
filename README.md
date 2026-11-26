# Mic

Material You press-to-talk for Android (`com.endroid.mic`).

Hold the big microphone button to capture audio and hear it **live on the device speaker** (or the active audio route). Release to stop.

## Features

- Real-time mic → speaker loopback
- Material 3 UI
- Theme: Dark / Light / System
- Color palettes (Purple uses dynamic color on Android 12+)
- Settings + About

## Build

```bash
./gradlew assembleDebug
```

Release builds use signing secrets when present:

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_PASSWORD`
- `RELEASE_KEY_ALIAS`

## License

MIT
