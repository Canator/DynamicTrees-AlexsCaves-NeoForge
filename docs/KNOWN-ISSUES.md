# Beta limitations

- Thornwood surface roots were reported as short disconnected branches that can disappear during growth at trunk radius 8. The latest local fix reuses existing roots and increases thickness, but the complete visual result has not been confirmed in a normal world.
- Orphaned fertile/rooted soil from earlier failed world generation is not repaired.
- The earlier local test instance also reported disconnects while exploring caves: an incoming biome palette contained ID -1. The suspected origin was biome reference/cache handling in the Alex's Caves port, but the exact cause was not isolated. This release does not claim to resolve those disconnects; reproduce cave exploration before recommending a production world.
- Full tick-based growth, cave generation density, hanging thornwood rendering and mega-ancient recipe behavior after reload still need normal-world validation.
- Tests use loaded registries and simulated world access. They do not prove a dedicated server starts or validate rendering; Citadel prevented the earlier ephemeral server test.
- Existing generated Alex's Caves trees are not converted; explore new chunks.
- Legacy migration is one-way. Back up worlds before loading them; restoring old addon versions requires restoring the matching world backup.
- Only the exact dependency versions listed in README have been tested. Do not advertise Forge, Fabric, other Minecraft versions, or later Alex's Caves ports as supported.
- User-supplied seed texture redistribution rights and Modrinth AI eligibility require publisher review before submission.
