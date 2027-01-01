# WanderingStructures

Forge mod for Minecraft 26.3. Adds procedurally assembled points of interest, configurable world-generation data, loot tables and six hostile guardian archetypes.

## Build
- Java 25
- Gradle 9.1+
- Minecraft 26.3 / Forge 66.1.14

Run `gradle build`. The distributable JAR is created in `build/libs/`.

## Current implementation scope
This repository starts with the mod bootstrap, six registered guardian archetypes, distance-based scaling, a procedural world-generation feature, datapack configuration and loot tables. The current generator is a procedural feature, not yet a full vanilla `StructurePiece` graph; multi-piece jigsaw structures, bespoke animated models and custom sound assets remain follow-up work. The project does not claim those unfinished systems are already implemented.

## Install
Copy the built `WanderingStructures-*.jar` from `build/libs` into the Minecraft instance's `mods` folder. Use Forge 66.1.14 for Minecraft 26.3.

## Configure
World-generation feature placement and loot are data-driven under `src/main/resources/data/wanderingstructures`. Existing worlds only generate new content in newly generated chunks.
