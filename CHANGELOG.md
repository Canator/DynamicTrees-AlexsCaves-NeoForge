# Changelog

## Unreleased — repository conventions

- Follow DynamicTreesTeam's NeoForge 1.21.1 addon structure, with metadata in src/main/templates and centralized mod properties.
- Resolve the exact public Alex's Caves and Citadel ports through Gradle Maven dependencies; remove the manual libs/bootstrap step.
- Use conventional mod_id/mod_version JAR naming, a Minecraft version branch, and group maintainer scripts and publication material under .github and docs.
- Preserve gameplay code, registry IDs, textures, tests and the earlier draft-release snapshot.

## 1.2.0-beta.1 — 2026-12-10

First beta release for Minecraft 1.21.1 and NeoForge.

### Added

- Dynamic pewen, ancient, mega ancient and thornwood trees.
- Hanging thornwood that grows from cave ceilings.
- Seeds, tree felling, cave foliage and tree stars.
- Dynamic tree generation in new chunks.
- Migration support for older addon block, item and species IDs.

### Requirements

Minecraft 1.21.1, Java 21 and NeoForge 21.1.268 or newer in the 21.1 series. Install Dynamic Trees 1.7.2, Alex's Caves (Unofficial Port) 2.0.10 and Citadel (Unofficial Port) 2.7.6 on both client and server.

### Known issues

- Thornwood surface roots may be incomplete or disappear during growth.
- Cave exploration may encounter disconnects related to biome data.
- Full growth and dedicated-server startup are still being tested.
- Rooted soil left behind by earlier generation failures is not repaired.

Back up your world before updating.
