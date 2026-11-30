# tuning-mod-directaudio

Winlator Tuning **Direct Audio** module.

## Dual purpose

1. **Development / sync** — Kotlin that installs Bannerlator's in-process Wine 11 driver.
2. **On-demand install** — users install `directaudio-module.zip` from GitHub Releases via **Tuning Modules**.

## Installable package (`directaudio-module.zip`)

```
module.json
runtime.jar
SOURCE.txt
lib/arm64-v8a/libdirectaudiorelay.so
wine/aarch64-unix/winedirectaudio.so
wine/aarch64-windows/winedirectaudio.drv
wine/i386-windows/winedirectaudio.drv
```

The driver is Bannerlator's in-process Wine 11 build (`SOURCE.txt`). This Proton's ntdll is bionic, so Wine opens AAudio itself. Proton 11 arm64ec only. The microphone switch is off until the user turns it on. Buffer presets are Low latency, Auto, Balanced, Stable, and Custom, and the in-game audio panel can change the buffer while a game is running.

The description in `module.json` is the sentence shown on the Modules screen.

## Product wiring

- Catalog id: `directaudio`
- Install path: `files/tuning-modules/directaudio/`
- APK keeps SPI (`directaudio-api`) and `DirectAudioBridge` only
