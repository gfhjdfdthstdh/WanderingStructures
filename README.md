# WanderingStructures

Forge mod for Minecraft 26.3. Adds procedurally assembled points of interest, configurable world-generation data, loot tables and six hostile guardian archetypes with custom rounded 3D models and individual textures. Guardians are placed as site defenders rather than naturally spawning throughout the Overworld.

## Build
- Java 25
- Gradle 9.3+
- Minecraft 26.3 / Forge 66.1.8

Run `gradle build`. The distributable JAR is created in `build/libs/`.

## World generation
Eight distinct procedural locations can generate in the Overworld: watchtower, manor, shrine, hunter camp, observatory, crypt, quarry and roadside ruin. Each has a separate 26.3 worldgen-feature entry, placed-feature entry and rarity setting. Site frequency has been reduced, and themed guardians now defend selected locations. The layouts use different footprints, materials and interior details. They are implemented as custom world-generation features rather than vanilla `Structure`/`StructurePiece` or jigsaw structures.

## Install
Copy the built `WanderingStructures-*.jar` from `build/libs` into the Minecraft instance's `mods` folder. Use Forge 66.1.8 for Minecraft 26.3.

## Configure
World-generation feature placement and loot are data-driven under `src/main/resources/data/wanderingstructures`. Existing worlds only generate new content in newly generated chunks.

## Passive animal retaliation
When a player hits a cow, sheep, pig, chicken or horse, that individual animal targets and chases the attacker, dealing damage at close range. Other nearby animals remain passive.
