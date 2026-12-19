# TickSwap

Fabric client mod for Minecraft **1.21.11**. TickSwap provides user-triggered, tick-delayed hotbar selection sequences for PvP practice:

- Stun slam
- Lunge swap
- Density swap
- Breach swap
- Shield-stun swap (switches to your configured axe slot; you still perform the attack yourself)

## Important / fair-play behaviour

TickSwap does **not** attack, use items, spoof packets, bypass cooldowns, alter server state, or automate combat clicks. It only changes the selected hotbar slot on normal client ticks after you press a key. It is not an exploit and cannot guarantee a stun, slam, lunge, or hit. Check the rules of the server you play on; some servers disallow any macro-like hotbar sequencing.

## Default keys

| Action | Key |
|---|---|
| Stun slam | G |
| Lunge swap | H |
| Density swap | J |
| Breach swap | K |
| Shield stun swap | L |
| Safe mode toggle | O |

Configure keys in Options → Controls → Key Binds → TickSwap. Current defaults use hotbar slots 1 and 2 (zero-based slots 0 and 1) and a 2-tick delay. The starter build exposes these defaults in source; an in-game config screen/slot editor is planned.

## Build

Requires Java 21. Run `./gradlew build` (Windows: `gradlew.bat build`). The jar is in `build/libs/`.
