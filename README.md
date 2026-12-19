# TickSwap

Fabric client mod for Minecraft **1.21.11**. TickSwap automatically detects ordinary player attacks against living entities and performs a configurable, tick-delayed hotbar swap when a matching weapon is available.

## Automatic behavior

- **Axe → Mace:** after an entity attack with an axe, switches to a mace after the configured delay.
- **Mace → Axe:** after an entity attack with a mace, switches to an axe after the configured delay.
- **Spear → Mace:** after an entity attack with a spear, switches to a mace after the configured delay.
- Automatically returns to the original hotbar slot after the return delay.
- Scans the hotbar automatically; no slot numbers or TickSwap action keybinds are required.
- Only reacts to a fresh attack press while the crosshair is over a living entity.
- Uses normal client inventory selection on ordinary ticks. It does not spoof packets, perform attacks, aim, or bypass server cooldowns.

## Configuration

Settings are stored in `config/tickswap.properties` in the Minecraft game directory:

```properties
enabled=true
safeMode=true
autoDetect=true
showMessages=true
delayTicks=2
returnDelayTicks=2
```

Both delays accept values from 1 to 10 ticks. Restart the client after editing the file. The mod has no custom keybinds.

## Limitations

The client can identify axe, mace, and spear item types, but it cannot reliably identify server-specific combat combos. In particular, it does not distinguish Density from Breach based on enchantments. The mod only selects items; you still perform the attacks yourself, and server rules determine the actual combat result.

## Build

Requires Java 21. Run `gradle build`. The JAR is generated in `build/libs/`.
