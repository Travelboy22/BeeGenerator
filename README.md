# BeeGenerator (NeoForge 1.21.1)

Generates Forge Energy from bees: leash bees to a fence on top of the Bee Generator and they buzz around it, making power.

This is the **Minecraft 1.21.1 / NeoForge** version, on the `1.21.1` branch. The Forge 1.20.1 version is on the [`1.20.1` branch](../../tree/1.20.1).

## Features

- **Bee power:** each bee leashed to the fence on top of the generator (within 10 blocks) produces FE. Any mob whose id contains "bee" counts, so modded bees work too.
- **Pollen Processor:** upgrade that multiplies output (1.2x per processor).
- **Nectar Capacitor:** upgrade that adds 50,000 FE of storage each.
- **GUI:** bee count, stored energy and generation rate, with an energy bar.
- **Energy on every side:** cables and machines can pull power from any face.
- **Config:** `config/beegenconfig.toml`, `power_per_bee`.

## Requirements

- Minecraft 1.21.1 with NeoForge 21.1
- Requires: [Patchouli](https://modrinth.com/mod/patchouli) (for the in-game guide book)

## Building

You need Java 21 or newer. Gradle downloads a matching JDK automatically if none is installed.

```sh
./gradlew build
```

The mod jar is written to `build/libs/`. `./gradlew runClient` starts a development client with the mod.

## License

[MIT](LICENSE) © 2026 Travelboy22

## Guide book

Craft a Book together with any item from this mod to get the *Beekeeper's Ledger*, a Patchouli guide. The mod item stays in the crafting grid. Change the recipe with the item tag `beegenerator:guide_catalysts`.
