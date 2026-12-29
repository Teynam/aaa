# Cane and Bamboo Tweaks (NeoForge 1.21.1)

## Build
- GitHub: push the contents of this folder to a repository, open Actions, and download `canebamboo-jar`.
- Local (Java 21): `./gradlew build`; the jar is in `build/libs/`.

## What it does
- Sugar cane and bamboo never grow by themselves.
- Bone meal adds one block: sugar cane up to 4, bamboo up to 7.
- Bamboo is always thick and leafless, never a sapling. It can be stacked above 7 by hand.
- Generated bamboo is 1 to 7 tall.
- Sugar cane does not generate beside ice or in places cold enough for water to freeze.
- Sugar cane does not generate next to ice, or next to water that will freeze during generation.

Columns that already exist keep their height. Install on both client and server.
