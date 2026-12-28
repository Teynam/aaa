# Hive, Vine and Glowstone Tweaks (Minecraft 1.21.1, NeoForge)

Status: not yet compiled or tested.

## Build
Needs Java 21 and internet. In this folder:

    gradlew.bat build        (Windows)
    ./gradlew build          (Linux / macOS)

The jar is written to `build/libs/`. Copy it into the `mods` folder.

No Java setup: upload the contents of this folder (so `.github` and `build.gradle`
sit at the top level, not inside a `hivetweaks` folder) to a GitHub repository,
open Actions, and download the `hivetweaks-jar` file from the finished run.

## Test checklist
1. Shears on a full bee nest or beehive (by hand or dispenser): no honeycomb.
2. Mine a bee nest holding bees with shears: the nest drops, no bees come out.
3. Empty a nest that had bees, then `/tick sprint 3d`: 2 bees appear inside.
4. Glowstone: a pickaxe drops the block; a bare hand drops nothing and is slow.
5. Shears on weeping, twisting and glow berry vine tips: they keep growing.
6. Bone meal on a berried glow berry tip with air below: one new segment.
7. Fill a bottle from a full hive with no campfire: bees stay inside. Hit a bee: it does not attack.
8. Craft 4 planks in a plus shape around a honey bottle: a bee nest, and the glass bottle stays.
