# Development log

## 0.2.1 — Siege alerts and leader rally aura

- Horde arrival now sends a radius-limited warning to players near each village/player cluster, including the night number and actual number of zombies spawned.
- Assault warnings become more urgent from night 15 onward.
- Runner, Breacher and Heavy variants now display recognizable names above their heads.
- Horde Leaders rally nearby horde members, share their target over an 18-block radius and refresh a short Speed I aura on nearby allies.
- Leader aura only grants Speed I when an ally has no active speed effect; existing potion or other speed effects are not shortened or replaced.
- Mod version bumped to 0.2.1.
- CI #22 checks the first 0.2.1 source; the safe aura-refresh follow-up will be checked by CI #23.

## 0.2.0 — Supply station, creative admin panel and elite horde roles

- Added key-opened supply station (default H, remappable in Controls) with server-authoritative rotten-flesh trades.
- Added steel ingot, durable steel sword and a steel sword recipe.
- Added Creative settings tab; server verifies Creative mode plus operator permission or singleplayer owner identity.
- Added persistent per-world toggles for horde activation, difficulty, size, wood breaking, stone breaching, dirt building and noise reaction.
- Added Runner, Breacher and rare armored Horde Leader variants.
- Removed unused duplicate ranged attack goal class.
- Improved the dusk trigger: an empty dedicated server no longer consumes the nightly wave before players join.
- Fixed GUI settings-row spacing and expanded /horde status with saved feature toggles.
- Fixed Breacher break-time calculation order after CI #18 caught a variable declaration error.
- CI #20 passed on commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #21 passed on commit 4a38c682fd149c394f2d6252178b93f40059f872, including singleplayer-owner Creative settings permission.
- CI #21 artifact ID: 16617893053; 0.2.0 JAR size: 61,594 bytes; SHA-256: e1855e9bddeb7c3cd9e3d90fea888999ecf9646b727620528f129d0ba13de4e1.

## Previous error history
- CI #15 and #16 exposed missing Direction import after ray-trace rewrite; restored in commit e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- CI #17 passed with complete 0.1.4 source. Artifact ID 16616224682; SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.
- CI #18 failed because Breacher multiplier referenced requiredTicks before declaration; fixed in commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #19 checks older commit 437d945 and failed with the earlier break-time ordering.
- CI #22 and #23 were still running at last check; #23 validates follow-up commit 69b8eb40894891151b203dcbbc5b27a90e18ad67, which avoids replacing an existing speed effect.
- Earlier CI #1–#3 failed on wrong Heightmap import; fixed in commit c0e035eacac56091cd8761ee04f0bde57d55997a.

## Verification limits
CI confirms compilation, Forge reobfuscation and JAR packaging. Actual in-game GUI interaction, trading, server persistence, difficulty balance, multiplayer and mod compatibility still need playtesting.
