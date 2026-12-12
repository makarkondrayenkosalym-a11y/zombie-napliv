# Development log

## 0.2.3 — Horde Hub, specialist zombies and optional TACZ shop

- Fixed the 0.2.2 CI compiler error: in Forge 1.20.1, NOTE_BLOCK_HAT is a Holder<SoundEvent>, so the sound is now passed via value().
- Added the Screamer (from night 7): periodically rallies nearby horde zombies onto its current target and gives them a short Speed I boost.
- Added the Spitter (from night 10): fires slow poison-tipped arrows at targets at medium range.
- H opens the dedicated rotten-flesh shop; J opens a separate Horde Hub. Both keys are independently remappable in Controls.
- The Hub shows current progression night, size of the most recently spawned wave, already unlocked zombie roles and the next planned unlock.
- Creative-mode players can open the Hub settings tab; the server still checks Creative mode plus operator/singleplayer-owner permission before applying settings.
- Added optional TACZ trading: M1911, Glock 17, P320, Desert Eagle, MP5A5, AK-47, M4A1, AA-12 and eight ammunition types. TACZ is not a required dependency; items are resolved at runtime via the tacz item registry and API.
- TACZ offers use IDs from its default 1.20.1 gun pack. Custom packs may use different IDs and are not automatically catalogued.
- CI #28 exposed two integration mistakes in the first 0.2.3 commit (missing specialist tag constants in the final logic file and the NOTE_BLOCK_HAT holder conversion not included). Follow-up commit d6294c931ab0314169e124bab4b902b5090536ff corrected both; CI #29 passed and uploaded the JAR.
- Mod version: 0.2.3. In-game validation pending.

## 0.2.2 — TNT bomber and expanded supply station

- Added rare Bomber zombies from night 5. They visibly carry TNT, approach a nearby target, prime a 50-tick fuse with warning sounds and flame/smoke particles, then detonate in a 3.2-block-radius mob explosion. The explosion follows the world mobGriefing rule; the bomber is consumed.
- Bomber chance scales gently with night and is capped at 10%; bombers have 26 HP, move faster than regular zombies, and do not spawn with ranged weapons or armor.
- Expanded the H supply station to eight rotten-flesh offers: arrows, shield and iron axe added.
- CI #27 failed in :compileJava because NOTE_BLOCK_HAT was passed as a Holder<SoundEvent> instead of SoundEvent. The 0.2.3 source fixes this error; no 0.2.2 JAR was produced.

## 0.2.1 — Siege alerts and leader rally aura

- Added per-cluster horde arrival warnings to players within 128 blocks, including the night number and actual number of zombies spawned.
- Night 15+ sends a stronger siege warning.
- Runner, Breacher and Heavy variants display recognizable overhead names.
- Horde Leaders rally nearby horde members, share their target over an 18-block radius and refresh Speed I on nearby allies.
- Leader aura only grants Speed I when an ally has no active speed effect; existing potion or other speed effects are not overwritten or shortened.
- CI #22/#23/#24 passed 0.2.1 source. Artifact ID 16618400085; JAR size 62,514 bytes; SHA-256 15fa9b1170d50d9b94eeacb6e6c6578a74d62ae5b2a8850bd029ef60e193f.

## 0.2.0 — Supply station, creative admin panel and elite horde roles

- Added key-opened supply station (default H, remappable in Controls) with server-authoritative rotten-flesh trades.
- Added steel ingot, durable steel sword and a steel sword recipe.
- Added Creative settings controls with server-side permission validation.
- Added persistent per-world toggles for horde activation, difficulty, size, wood breaking, stone breaching, dirt building and noise reaction.
- Added Runner, Breacher and rare armored Horde Leader variants.
- Improved the dusk trigger: an empty dedicated server no longer consumes the nightly wave before players join.

## Verification limits

CI confirms compilation, Forge reobfuscation and JAR packaging. Actual in-game GUI interaction, TACZ gun compatibility, ammunition IDs, multiplayer, balance and coexistence with other mods still require playtesting.
