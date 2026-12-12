# Development log

## 0.2.2 — TNT bomber and expanded supply station

- Added rare Bomber zombies from night 5. They visibly carry TNT, approach a nearby target, prime a 50-tick fuse with warning sounds and flame/smoke particles, then detonate in a 3.2-block-radius mob explosion. The explosion follows the world mobGriefing rule; the bomber is consumed.
- Bomber chance scales gently with night and is capped at 10%; bombers have 26 HP, move faster than regular zombies, and do not spawn with ranged weapons or armor.
- Expanded the H supply station to eight rotten-flesh offers: arrows, shield and iron axe added. Increased panel height and row spacing to fit the extra offers.
- Mod version: 0.2.2. Build pending; in-game explosion balance, multiplayer and GUI fit still require playtesting.


## 0.2.1 — Siege alerts and leader rally aura

- Added per-cluster horde arrival warnings to players within 128 blocks, including the night number and actual number of zombies spawned.
- Night 15+ sends a stronger siege warning.
- Runner, Breacher and Heavy variants display recognizable overhead names.
- Horde Leaders rally nearby horde members, share their target over an 18-block radius and refresh Speed I on nearby allies.
- Leader aura only grants Speed I when an ally has no active speed effect; existing potion or other speed effects are not overwritten or shortened.
- Mod version: 0.2.1.
- Code commit: 69b8eb40894891151b203dcbbc5b27a90e18ad67.
- CI #22 passed initial 0.2.1 commit 53c1c19b1ef440cea8e161153b688480509f48c3.
- CI #23 passed final 0.2.1 gameplay commit 69b8eb40894891151b203dcbbc5b27a90e18ad67.
- CI #24 passed current branch head 3078f475fa58c04874864578b32babe1a92aeb56, including updated handoff logs.
- Artifact #23 ID: 16618400085; JAR size 62,514 bytes; SHA-256 15fa9b1170d50d9b94eeacb6e6c6578a74d62ae5b2a52a8850bd029ef60e193f.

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
- CI #20 passed the 0.2.0 source before the permission refinement; CI #21 passed the singleplayer-owner permission update.
- CI #21 artifact ID 16617893053; 0.2.0 JAR SHA-256 e1855e9bddeb7c3cd9e3d90fea888999ecf9646b727620528f129d0ba13de4e1.

## Earlier errors
- CI #15 and #16 exposed missing Direction import after ray-trace rewrite; restored in commit e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- CI #17 passed with complete 0.1.4 source. Artifact ID 16616224682; SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.
- CI #18 failed because Breacher multiplier referenced requiredTicks before declaration; fixed in commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #19 failed for the same earlier break-time ordering in commit 437d945; not current.
- Earlier CI #1–#3 failed on wrong Heightmap import; fixed in commit c0e035eacac56091cd8761ee04f0bde57d55997a.

## Verification limits
CI confirms compilation, Forge reobfuscation and JAR packaging. Actual in-game GUI interaction, trading, server persistence, difficulty balance, multiplayer and mod compatibility still need playtesting.
