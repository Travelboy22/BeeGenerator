# BeeGenerator (Forge 1.20.1)

Generates Forge Energy from bees: leash bees to a fence on top of the Bee Generator and they buzz around it, making power.

This repository is the **Minecraft 1.20.1 / Forge** version. The NeoForge 1.21.1 version lives in its own repository (`bee-generator-neoforge-1.21.1`).

## Features

- **Bee power:** each bee leashed to the fence on top of the generator (within 10 blocks) produces FE. Any mob whose id contains "bee" counts, so modded bees work too.
- **Pollen Processor:** upgrade that multiplies output (1.2x per processor).
- **Nectar Capacitor:** upgrade that adds 50,000 FE of storage each.
- **GUI:** bee count, stored energy and generation rate, with an energy bar.
- **Energy on every side:** cables and machines can pull power from any face.
- **Config:** `config/beegenconfig.toml`, `power_per_bee`.

## Requirements

- Minecraft 1.20.1 with Forge 47.x
- Requires: nothing else

## Building

You need Java 17 or newer. Gradle downloads a matching JDK automatically if none is installed.

```sh
./gradlew build
```

The mod jar is written to `build/libs/`. `./gradlew runClient` starts a development client with the mod.

## License

[MIT](LICENSE) © 2026 Travelboy22
