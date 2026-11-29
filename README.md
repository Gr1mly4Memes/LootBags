# LootBags

A Minecraft mod that adds loot bags dropping from mobs and chests, plus helper blocks for storing, opening, and recycling them. Available for **Fabric** and **NeoForge** on Minecraft **26.3**.

## Features

- **8 loot bag rarities** — Common, Uncommon, Rare, Epic, Legendary, Patient, Artificial, and Bacon. Each generates loot from vanilla loot tables with rarity-scaled luck.
- **Natural drops** — bags drop from mobs (and can be added to chest loot) with per-rarity chances.
- **Helper blocks**
  - **Bag Storage** — insert bags to compress them into a single stack.
  - **Bag Opener** — automatically opens bags and outputs the loot.
  - **Loot Recycler** — recycles opened bags back into stored bags.
- **`/lootbags give <player> <type> [count]`** command (requires op level 2).
- **JEI integration** (optional) — a "Loot Bags" category shows sampled possible drops for each bag in-game.
- **Configurable** — NeoForge synced config for enabling drops and a drop-chance multiplier.

## Installation

Drop the loader-specific jar into your `mods` folder alongside Fabric API (Fabric) or NeoForge (NeoForge). JEI is optional.

## Building

Requires JDK 25.

```bash
./gradlew build
```

Outputs:

- `fabric/build/libs/lootbags-fabric-26.3-<version>.jar`
- `neoforge/build/libs/lootbags-neoforge-26.3-<version>.jar`

Run a client with `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`.

## License

[MIT](LICENSE)