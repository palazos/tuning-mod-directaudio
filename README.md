# Direct Audio

Bannerlator's audio driver for Proton 11. Game sound goes through AAudio, and the game can use the microphone when that switch is on.

Open the shortcut, or the container, and go to General. Set Audio Driver to Direct Audio. The shortcut wins if both are set. The microphone switch is on that same card. The gear next to the driver picks the buffer.

![Audio driver set to Direct Audio, microphone on](docs/shortcut-audio.png)

- Low latency, about 25 ms.
- Auto, about 33 ms. This is the one it starts with.
- Balanced, about 47 ms.
- Stable, about 84 ms.
- Custom, from 4 to 80 ms.

It only shows up on Proton 11 arm64ec. The driver you already had stays until you pick Direct Audio.

In a game the sidebar has Audio. Pick a preset and tap Apply. The game keeps running, and the shortcut remembers it.

![Buffer set to Auto](docs/ingame-buffer.jpg)
