# WanderingStructures

Forge mod for Minecraft 26.3. Adds procedurally assembled points of interest, configurable world-generation data, loot tables and six hostile guardian archetypes.

## Build
- Java 25
- Gradle 9.3+
- Minecraft 26.3 / Forge 66.1.14

Run `gradle build`. The distributable JAR is created in `build/libs/`.

## World generation
Eight distinct procedural locations can generate in the Overworld: watchtower, manor, shrine, hunter camp, observatory, crypt, quarry and roadside ruin. Each has separate configured/placed-feature data and a rarity setting. The layouts use different footprints, materials and interior details. They are currently implemented as configured world-generation features, not vanilla `StructurePiece`/jigsaw structures.

## Install
Copy the built `WanderingStructures-*.jar` from `build/libs` into the Minecraft instance's `mods` folder. Use Forge 66.1.14 for Minecraft 26.3.

## Configure
World-generation feature placement and loot are data-driven under `src/main/resources/data/wanderingstructures`. Existing worlds only generate new content in newly generated chunks.
