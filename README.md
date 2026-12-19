# TickSwap

Fabric client mod for Minecraft **1.21.11**. TickSwap is a tick-delayed hotbar swap assistant with automatic hotbar item detection and an in-game settings screen.

## Features
- Stun-slam, lunge, density, breach and shield-stun swap assists.
- Automatically scans the hotbar for an axe, mace and spear; no manual slot numbers are needed.
- Configurable action and return delays (1–10 ticks).
- Safe mode prevents overlapping sequences.
- Enable/disable, auto-detect and action-message toggles.
- Settings persist in `config/tickswap.properties`.

## Keys
G: stun slam · H: lunge · J: density · K: breach · L: shield stun · O: settings. Change bindings in Options → Controls → Key Binds → TickSwap.

## Honest/legit behaviour
This is an assistance mod, not an autonomous combat bot. It only changes your selected hotbar slot on ordinary client ticks after you press an action key. It does not click attack/use, aim, spoof packets, bypass cooldowns, or force a stun. You perform the actual attacks yourself. Automatic detection identifies item types in the hotbar; it cannot reliably infer every server-specific combo or distinguish a Density mace from a Breach mace by name alone. Check server rules before use.

## Build
Requires Java 21. Run `gradle build` or `./gradlew build`. The jar is in `build/libs/`.
