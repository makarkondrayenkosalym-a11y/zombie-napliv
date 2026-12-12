# Development log

## 0.2.4 — Manual horde strength level

- Added a persistent world setting, **Horde Strength**, independent from the actual progression night.
- In the Creative Hub settings, enter a level from 1 to 100 and press Apply. Press Auto to return to the normal night-by-night progression.
- Example: on the first world night, selecting strength 10 runs the horde as a level-10 wave: horde count uses the level-10 growth formula, and zombie health, speed, damage, armor chances, specialist roles and role-unlock thresholds use level 10.
- The world's actual night counter remains unchanged; automatic progression resumes from the actual night when Auto is selected.
- Existing fixed zombie-count override remains separate and takes precedence over calculated count, while the selected strength still controls zombie variants and stats.
- Added /horde power <1-100|auto> and included the strength override in /horde status.
- The setting is stored in world SavedData, synchronized to the Hub, and validated server-side (Creative mode plus operator/singleplayer-owner permission).
- Protocol version bumped to 3; both sides should use the same mod build.
- CI #32 / run 48990550286 passed: compilation, Forge reobfuscation and JAR upload succeeded.
- Artifact ID 16624220001; JAR size 74,180 bytes; SHA-256 b2988b2e3b2bc10d9c5bb0bf6dbe7e73d3fb801491a4ee7b199fb338de8c6793.
- Mod version: 0.2.4. In-game validation pending.

## 0.2.3 — Horde Hub, specialist zombies and optional TACZ shop

- Fixed the 0.2.2 CI compiler error: in Forge 1.20.1, NOTE_BLOCK_HAT is a Holder<SoundEvent>, so the sound is now passed via value().
- Added the Screamer (from night 7): periodically rallies nearby horde zombies onto its current target and gives them a short Speed I boost.
- Added the Spitter (from night 10): fires slow poison-tipped arrows at targets at medium range.
- H opens the dedicated rotten-flesh shop; J opens a separate Horde Hub. Both keys are independently remappable in Controls.
- The Hub shows current progression night, size of the most recently spawned wave, already unlocked zombie roles and the next planned unlock.
- Creative-mode players can open the Hub settings tab; the server still checks Creative mode plus operator/singleplayer-owner permission before applying settings.
- Added optional TACZ trading: M1911, Glock 17, P320, Desert Eagle, MP5A5, AK-47, M4A1, AA-12 and eight ammunition types. TACZ is not a required dependency; items are resolved at runtime via the tacz item registry and API.
- TACZ offers use IDs from its default 1.20.1 gun pack. Custom packs may use different IDs and are not automatically catalogued.
- CI #28 exposed two integration mistakes in the first 0.2.3 commit; follow-up commit d6294c931ab0314169e124bab4b902b5090536ff corrected both. CI #29 passed.
- CI #30 / run 48988687514 passed on branch head dbf739472ee10c4146b53be32d64052e9fb71528. Artifact ID 16622663505; JAR size 71,669 bytes; SHA-256 7fda1bf0403adf0e27453016bb955cebaf03adfb10355da6c32ebf8ea33a1991.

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
- Earlier CI #23/#24 passed 0.2.1 source.

## 0.2.0 — Supply station, creative admin panel and elite horde roles

- Added key-opened supply station (default H, remappable in Controls) with server-authoritative rotten-flesh trades.
- Added steel ingot, durable steel sword and a steel sword recipe.
- Added Creative settings controls with server-side permission validation.
- Added persistent per-world toggles for horde activation, difficulty, size, wood breaking, stone breaching, dirt building and noise reaction.
- Added Runner, Breacher and rare armored Horde Leader variants.
- Improved the dusk trigger: an empty dedicated server no longer consumes the nightly wave before players join.

## Verification limits

CI confirms compilation, Forge reobfuscation and JAR packaging. Actual in-game GUI interaction, progression balance, TACZ runtime compatibility, multiplayer and coexistence with other mods still require playtesting.
