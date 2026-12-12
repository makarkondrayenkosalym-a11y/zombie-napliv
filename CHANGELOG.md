# Development log

## 0.2.0 — Supply station, creative admin panel and elite horde roles

- Added key-opened supply station (default H, remappable in Controls) with server-authoritative rotten-flesh trades.
- Added steel ingot, durable steel sword and a steel sword recipe.
- Added Creative settings tab; server verifies Creative mode and operator permission before changing world state.
- Added persistent per-world toggles for horde activation, difficulty, size, wood breaking, stone breaching, dirt building and noise reaction.
- Added Runner, Breacher and rare armored Horde Leader variants.
- Removed unused duplicate ranged attack goal class.
- Improved the dusk trigger: an empty dedicated server no longer consumes the nightly wave before players join.
- Fixed GUI settings-row spacing and expanded /horde status with saved feature toggles.
- CI #18 found a compile error: Breacher break-time multiplier referenced requiredTicks before its declaration. Moved the multiplier after the material-specific duration is selected.
- Await CI #20 for the corrected 0.2.0 source.

## Previous error history
- CI #15 and #16 exposed missing Direction import after ray-trace rewrite; restored in commit e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- CI #17 passed with complete 0.1.4 source. Artifact ID 16616224682; SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.
- Earlier CI #1–#3 failed on wrong Heightmap import; fixed in commit c0e035eacac56091cd8761ee04f0bde57d55997a.

## Verification limits
CI confirms compilation, Forge reobfuscation and JAR packaging. Actual in-game GUI interaction, trading, server persistence, difficulty balance, multiplayer and mod compatibility still need playtesting.
