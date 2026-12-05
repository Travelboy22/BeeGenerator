# Bee Generator (Forge 1.20.1)

Bees as a power source. Leash bees to a fence on top of the Bee Generator and they fly in circles around it, making Forge Energy (FE) as they go. Pollen Processors raise the output, Nectar Capacitors the storage.

This is the **Minecraft 1.20.1 / Forge** version, on the `1.20.1` branch. The NeoForge 1.21.1 version is on the [`1.21.1` branch](../../tree/1.21.1).

## How it works

1. Place a **Bee Generator**.
2. Put any **fence** directly on top of it. This is the post.
3. Use a **lead** to tie bees to that fence.

Every bee tied to the post and within 10 blocks of the generator makes **1 FE per tick**. The bees are steered into a steady circle around the post and small yellow sparks show which ones are working. Bees tied to other fences do not count.

The generator stores what the bees make and sends it on:

- it **pushes** up to 1,000 FE per tick into every neighbouring block that accepts energy (machines, cables, batteries), and
- cables and machines can **pull** from any side.

It does not accept energy from outside by default, so it never fills up from a cable network.

## Blocks and items

| Thing | What it does | Recipe |
|---|---|---|
| Bee Generator | Turns leashed bees into FE. Stores 50,000 FE on its own. Mine it with a stone pickaxe or better. | Honeycomb, fence, honeycomb / emerald, block of redstone, emerald / three furnaces |
| Pollen Processor | Left slot. Each one raises output by 20 percent, compounding (4 give about 2.07x). Up to 8. | Gold ingot, orange wool, gold ingot / block of redstone, diamond, block of redstone / gold ingot, orange wool, gold ingot |
| Nectar Capacitor | Right slot. Each one adds 50,000 FE of storage. Up to 8 (450,000 FE in total). | Gold ingot, blue wool, gold ingot / block of redstone, emerald, block of redstone / gold ingot, blue wool, gold ingot |
| Beekeeper's Ledger | The in-game guide (Patchouli). | A Book plus a Bee Generator, Pollen Processor or Nectar Capacitor; the mod item stays in the grid |

All numbers above are defaults; modpacks can change them (see below). Recipes are normal JSON files in `data/beegenerator/recipes/`.

## The generator menu

Right-click the generator:

- three rows show the bees working, the FE per tick they make, and the stored energy (large numbers are shortened, like 250k);
- when nothing happens the top row says why: "Put a fence on top" or "Leash bees here";
- the honey tank on the right fills with the stored energy and bubbles while the generator works; hover for the exact amount;
- a small strip shows one flying bee per working bee (up to six);
- the left slot takes Pollen Processors, the right slot Nectar Capacitors; hover over an empty slot to see which.

Hoppers and pipes can insert upgrades too; only the right item goes in each slot.

## Bees from other mods

Vanilla bees work, and so do bees from most other mods (Productive Bees, Resourceful Bees and similar): by default any creature whose registry id contains `bee` counts. Modpacks can switch this to a tag-only rule.

## Guide book

Craft a Book together with any item from this mod to get the *Beekeeper's Ledger*, a Patchouli guide. The mod item stays in the crafting grid. Later chapters unlock with the mod's advancements (get a generator, place it, get an upgrade).

## For modpack makers

### Config

Gameplay settings are in `config/beegenconfig.toml` (a common config: one file for the whole game or server). Forge 1.20.1 has no built-in config screen; edit the file (it reloads while the game runs). Values are read on every generator update, so changes apply at once. Files from 1.0.1 keep working: `power_per_bee` is still at the top level and the other options are added with their defaults.

| Option | Default | Range | What it does |
|---|---|---|---|
| `power_per_bee` | 1.0 | 0 to 1,000,000 | FE per tick each bee makes, before upgrades |
| `generation.update_interval` | 4 | 1 to 40 | Ticks between generator updates. Each update pays out the energy for all ticks since the last, so this changes smoothness (and how often bees are steered), not the amount |
| `generation.bee_search_radius` | 10 | 1 to 64 | How far from the generator a leashed bee may be. Vanilla leads break beyond 10 blocks |
| `generation.max_bees` | 0 | 0 to 1024 | Most bees one generator uses; extra bees are ignored. 0 means no limit |
| `bees.match_bees_by_name` | true | true / false | Also count any creature whose registry id contains `bee_name_match` |
| `bees.bee_name_match` | "bee" | text | The text for the name rule |
| `upgrades.pollen_multiplier` | 1.2 | 1.0 to 100 | Output multiplier per Pollen Processor |
| `upgrades.pollen_stacking` | COMPOUND | COMPOUND / ADDITIVE | COMPOUND: multiplier ^ count. ADDITIVE: 1 + (multiplier - 1) * count |
| `upgrades.max_pollen_processors` | 8 | 1 to 64 | Most Pollen Processors in the slot |
| `upgrades.base_capacity` | 50000 | 1 to 1,000,000,000 | Storage with no Nectar Capacitors, in FE |
| `upgrades.capacity_per_nectar_capacitor` | 50000 | 0 to 1,000,000,000 | Extra storage per Nectar Capacitor, in FE |
| `upgrades.max_nectar_capacitors` | 8 | 1 to 64 | Most Nectar Capacitors in the slot |
| `energy.output_per_side` | 1000 | 0 to 2,147,483,647 | FE per tick pushed into each neighbour that accepts energy. 0 turns pushing off. Other Bee Generators are never pushed into |
| `energy.max_extract` | 2147483647 | 0 to 2,147,483,647 | Most FE per tick cables and machines may pull out |
| `energy.max_input` | 0 | 0 to 2,147,483,647 | Most FE per tick other blocks may push in. 0 means the generator only stores what its bees make |
| `orbit.orbit_enabled` | true | true / false | Steer working bees into a circle around the post |
| `orbit.orbit_speed` | 0.15 | 0 to 2 | Sideways push per update that keeps them circling |
| `orbit.orbit_radius` | 3.0 | 0.5 to 10 | Bees further than this from the post are pulled back in |
| `orbit.orbit_pull` | 0.05 | 0 to 1 | Strength of that pull |
| `orbit.orbit_height` | 1.5 | 0 to 10 | Height above the generator block that the bees circle at |
| `effects.particles_enabled` | true | true / false | Yellow sparks around working bees |
| `effects.particle_chance` | 0.25 | 0 to 1 | Chance per bee per update of a spark |

Menu visuals are in `config/beegenerator-client.toml` (per player, client only):

| Option | Default | Range | What it does |
|---|---|---|---|
| `menu.menu_animations` | true | true / false | Easing honey tank, bubbles and flying bees. Off: a still picture |
| `menu.menu_bees_shown` | 6 | 0 to 6 | Most little bees drawn in the menu strip |

The menu always shows the server's numbers (bee count, FE per tick, capacity are synced from the server), so a client with a different config still sees the truth.

### Tags

Default contents are in `data/beegenerator/tags/`. Add to them with a datapack or KubeJS.

| Tag | Type | Default | Meaning |
|---|---|---|---|
| `beegenerator:power_bees` | entity type (`tags/entity_types`) | `minecraft:bee` | Always count as bees |
| `beegenerator:not_power_bees` | entity type | empty | Never count, even if the name rule matches (for example a "beetle" or "beefalo") |
| `beegenerator:bee_posts` | block (`tags/blocks`) | `#minecraft:fences` | Blocks that work as the post on top. Vanilla leads only tie to fences, so other blocks only help if another mod lets leads attach to them |
| `beegenerator:generation_upgrades` | item (`tags/items`) | Pollen Processor | Items accepted in the left slot; each one counts as a Pollen Processor |
| `beegenerator:capacity_upgrades` | item | Nectar Capacitor | Items accepted in the right slot; each one counts as a Nectar Capacitor |
| `beegenerator:guide_catalysts` | item | the three mod items | Items that, with a Book, craft the guide (and stay in the grid) |

A creature counts as a bee when it is leashed to the post and: it is in `power_bees`; or it is not in `not_power_bees`, `match_bees_by_name` is on and its id contains `bee_name_match`. A KubeJS script can then overrule the answer (see `isPowerBee`).

### Data files

- Recipes: `data/beegenerator/recipes/beepowerrecip.json`, `pollengeneratorrecip.json`, `nectarcapacitrecip.json` (normal shaped recipes) and `guide_book.json` (custom type `beegenerator:guide_book`: a Book plus one item from `guide_catalysts`). Override or remove them with a datapack.
- Advancements: `data/beegenerator/advancements/guide/` (root, place, upgrade); the book uses them to unlock entries.
- Loot table: `data/beegenerator/loot_tables/blocks/beepower.json` (the generator drops itself; the upgrades inside are dropped separately when it is broken).

### KubeJS

Optional. With KubeJS 2001 (KubeJS 6) for 1.20.1, with Rhino and Architectury installed, the mod adds the event group `BeeGeneratorEvents` and the binding `BeeGenerator`. Without KubeJS none of this is loaded and the mod works the same. All three events are **server** events (put them in `kubejs/server_scripts/`), posted during each generator update in this order:

| Event | When | Read | Change |
|---|---|---|---|
| `BeeGeneratorEvents.capacity` | Storage size is worked out | `level`, `pos`, `nectarCapacitors`, `baseCapacity`, `capacity` | `setCapacity(fe)` |
| `BeeGeneratorEvents.isPowerBee` | Once per creature leashed to the post | `level`, `pos`, `entity`, `powerBee` (the tag and name rules' answer) | `setPowerBee(true/false)`, or `event.cancel()` to reject |
| `BeeGeneratorEvents.power` | FE per tick is worked out | `level`, `pos`, `beeCount`, `bees` (list of entities), `pollenProcessors`, `nectarCapacitors`, `basePowerPerBee`, `multiplier`, `powerPerBee`, `total` | `setPowerPerBee(fe)` scales every bee; `setTotal(fe)` replaces the result; `event.cancel()` makes nothing this update |

`total` is FE per tick (the menu shows it); the generator pays out `total * update_interval` FE per update and keeps fractions for later. `pos` is the generator block; the post is `pos.above()`.

The `BeeGenerator` binding has static helpers. They return 0 or false for a position that is not a generator:

| Method | Returns |
|---|---|
| `BeeGenerator.isGenerator(level, pos)` | true if the block is a Bee Generator |
| `BeeGenerator.getEnergy(level, pos)` / `getCapacity(level, pos)` | stored FE / storage size |
| `BeeGenerator.addEnergy(level, pos, fe)` / `removeEnergy(level, pos, fe)` | how much went in / came out (server only) |
| `BeeGenerator.getBeeCount(level, pos)` / `getGeneration(level, pos)` | bees and FE per tick at the last update |
| `BeeGenerator.isPowerBee(entity)` | whether the tag and name rules accept this creature |
| `BeeGenerator.getPollenMultiplier(count)` | the multiplier for that many processors under the current config |

Example, `kubejs/server_scripts/bee_generator.js`:

```js
// Bees make double power at night, and nothing while it rains.
BeeGeneratorEvents.power(event => {
  if (event.level.isRaining()) {
    event.cancel()
    return
  }
  if (!event.level.isDay()) {
    event.setPowerPerBee(event.getPowerPerBee() * 2)
  }
})

// Baby bees do not count, and nothing named "Lazy" does either.
BeeGeneratorEvents.isPowerBee(event => {
  if (event.entity.isBaby() || event.entity.getName().getString() == 'Lazy') {
    event.setPowerBee(false)
  }
})

// Generators below y = 0 store twice as much.
BeeGeneratorEvents.capacity(event => {
  if (event.pos.y < 0) {
    event.setCapacity(event.getCapacity() * 2)
  }
})
```

And with tags (`kubejs/server_scripts/bee_tags.js`):

```js
ServerEvents.tags('entity_type', event => {
  event.add('beegenerator:power_bees', 'minecraft:allay')
  event.add('beegenerator:not_power_bees', 'somemod:beetle')
})
ServerEvents.tags('item', event => {
  event.add('beegenerator:generation_upgrades', 'minecraft:honey_bottle')
})
```

### For Java mods

The plain Java hooks in `net.mcreator.beegenerator.api.BeeGeneratorHooks` (`addCapacityListener`, `addBeeCheckListener`, `addPowerListener`) work the same way as the KubeJS events and need no other mod. `BeeGeneratorApi` holds the same helpers as the KubeJS binding.

## Compatibility

- Standard Forge Energy on every side, so any FE cable, machine or battery works.
- Any bee mod that uses "bee" in its creature ids works out of the box; others can be added with the `power_bees` tag.
- Optional KubeJS integration (KubeJS 2001 (KubeJS 6) for 1.20.1, with Rhino and Architectury).

## Requirements

- Minecraft 1.20.1 with Forge 47
- Required: [Patchouli](https://modrinth.com/mod/patchouli) (the guide book). It is not bundled; the CurseForge app installs it.
- Optional: KubeJS.

## Building from source

You need Java 17 or newer. Gradle downloads a matching JDK automatically if none is installed.

```sh
./gradlew build
```

The mod jar is written to `build/libs/`. (this is the reobfuscated jar for normal Forge installs). `./gradlew runClient` starts a development client; add `-PwithKubeJS` to include KubeJS for trying scripts.

KubeJS is a compile-only dependency from `https://maven.latvian.dev/releases`; versions are in `gradle.properties`.

## Branches

- `1.21.1`: NeoForge 1.21.1
- `1.20.1`: Forge 1.20.1 (usually checked out as a git worktree in a sibling folder)

Both branches have the same features, config, tags and events. Code layout: `block` (generator block and block entity), `logic` (each generator update), `configuration`, `init` (registries and tags), `api` (hooks and helpers), `compat/kubejs` (the optional plugin), `client` (menu screen and particle), `guide` (book recipe).

## License and credit

[MIT](LICENSE). Made by Travelboy22. You are welcome to include Bee Generator in modpacks.
