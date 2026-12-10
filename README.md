# Dynamic Trees - Alex's Caves: NeoForge Port

Bring the trees of Alex's Caves to life with Dynamic Trees. Grow pewen, ancient and thornwood trees from seeds, watch their branches develop, and fell them with Dynamic Trees' tree-cutting mechanics.

This is an unofficial NeoForge port of the original Dynamic Trees - Alex's Caves addon, for Minecraft 1.21.1.

## Features

- **Pewen, ancient, mega ancient and thornwood trees** with Dynamic Trees growth and felling.
- **Hanging thornwood** that grows down from cave ceilings. Plant a Thornwood Seed on the underside of a solid ceiling to grow your own.
- **Cave foliage and tree stars** integrated with the dynamic trees.
- **Natural generation** in newly explored chunks. Trees in existing chunks stay as they are.

## Requirements

For **Minecraft 1.21.1**, **NeoForge 21.1.268 or newer in the 21.1 series**, and **Java 21**.

Install the addon and these dependencies on both the client and the server:

| Mod | Supported version |
| --- | --- |
| [Dynamic Trees](https://modrinth.com/mod/dynamictrees/version/G4uJ0UA0) | 1.7.2, NeoForge |
| [Alex's Caves (Unofficial Port)](https://modrinth.com/mod/kSsLSjEt/version/pC1MYhqR) | 2.0.10 |
| [Citadel (Unofficial Port)](https://modrinth.com/mod/XjY0RcQj/version/mIylVpkN) | 2.7.6 |

Place the JARs in your mods folder, then restart Minecraft. Explore new chunks to find the dynamic tree variants.

## Beta notes

This version is still in development. Thornwood surface roots may appear incomplete or disappear during growth. Cave exploration has also produced disconnects involving biome data; the cause is still being investigated. Dedicated-server startup and full tree growth are still being tested.

Back up your world before updating. This version does not repair rooted soil left behind by earlier generation failures.

## Credits

Based on [Dynamic Trees - Alex's Caves](https://github.com/DynamicTreesTeam/DynamicTrees-AlexsCaves/tree/1.20.1) by **Max Hyper and DynamicTreesTeam**, under the MIT license. Alex's Caves was created by its original authors, with the NeoForge port maintained by Raguto.

This community port is not affiliated with or endorsed by DynamicTreesTeam or the Alex's Caves authors.

## Building from source

Install a JDK 21 and Node.js 22 or newer, set JAVA_HOME, and run:

```sh
./gradlew build
```

On Windows, use `./gradlew.bat build`. The compiled addon and source JARs are written to `build/libs/`. Gradle downloads the required dependencies automatically.

For development, use `./gradlew runClient`, `runServer`, or `runData`.

## Reporting issues

Report bugs on [GitHub Issues](https://github.com/Canator/DynamicTrees-AlexsCaves-NeoForge/issues). Include your Minecraft, NeoForge and dependency versions, steps to reproduce, and a relevant log or screenshot. Remove personal information from logs before uploading. See [known issues](docs/KNOWN-ISSUES.md) and [credits](NOTICE.md).
