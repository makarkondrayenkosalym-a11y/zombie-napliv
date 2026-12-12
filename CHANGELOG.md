# Development log

## 0.2.0 — Supply station, creative admin panel and elite horde roles

- Added key-opened supply station (default H, remappable in Controls) with server-authoritative rotten-flesh trades.
- Added steel ingot, durable steel sword and a steel sword recipe.
- Added Creative settings tab; server verifies Creative mode and operator permission before changing world state.
- Singleplayer Creative host can also configure their own world without enabling cheats; dedicated-server players still require operator permission.
- Added persistent per-world toggles for horde activation, difficulty, size, wood breaking, stone breaching, dirt building and noise reaction.
- Added Runner, Breacher and rare armored Horde Leader variants.
- Removed unused duplicate ranged attack goal class.
- Improved the dusk trigger: an empty dedicated server no longer consumes the nightly wave before players join.
- Fixed GUI settings-row spacing and expanded /horde status with saved feature toggles.
- Fixed Breacher break-time calculation order after CI #18 caught a variable declaration error.
- Current 0.2.0 source is being checked by CI #20; permission refinement needs a new build.

## Previous error history
- CI #15 and #16 exposed missing Direction import after ray-trace rewrite; restored in commit e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- CI #17 passed with complete 0.1.4 source. Artifact ID 16616224682; SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.
- CI #18 failed because Breacher multiplier referenced requiredTicks before declaration; fixed in commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #19 checks older commit 437d945 and is expected to contain the same earlier break-time ordering.
- Earlier CI #1–#3 failed on wrong Heightmap import; fixed in commit c0e035eacac56091cd8761ee04f0bde57d55997a.

## Verification limits
CI confirms compilation, Forge reobfuscation and JAR packaging. Actual in-game GUI interaction, trading, server persistence, difficulty balance, multiplayer and mod compatibility still need playtesting.
