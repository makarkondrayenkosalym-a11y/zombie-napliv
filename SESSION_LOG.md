# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Active branch: feature/zombie-horde-foundation; keep main unchanged.
- Development version: 0.2.3.
- Latest source commit: d6294c931ab0314169e124bab4b902b5090536ff (0.2.3 logic fix; CI #29 passed).
- Previous head: ad89aaf35734a0f5a1f5982b9d79d68da3c10e39 (0.2.2; CI #27 failed).
- Current update adds compiler fix, Screamer and Spitter roles, separate Shop and Horde Hub keys/screens, horde status sync, and optional TACZ exchange.
- First 0.2.3 commit f65be73b0e3e8cbb5090d2f5fc5543d6ca1a7899 failed CI #28 due tags missing from HordeZombieLogic and NOTE_BLOCK_HAT still passed as Holder. Follow-up commit d6294c931ab0314169e124bab4b902b5090536ff fixed both.

## Known CI issue fixed in 0.2.3 source
- CI #27 / run 48985030730 failed in :compileJava.
- Exact error: HordeZombieLogic.java line 105 passed SoundEvents.NOTE_BLOCK_HAT (Holder<SoundEvent>) where Level.playSound requires SoundEvent.
- Fixed in 0.2.3 source: SoundEvents.NOTE_BLOCK_HAT.value().
- No 0.2.2 distributable JAR was produced.

## 0.2.3 features
- H opens the dedicated rotten-flesh Shop. J opens the separate Horde Hub. Both bindings can be changed in Controls.
- Hub displays current progression night, count of zombies in most recently spawned actual horde, variant unlock states and next expected unlock.
- Creative players can open Hub Settings. Server validates Creative mode and operator permission or singleplayer owner identity before changing saved settings.
- Screamer: unlocks from night 7; checks for a valid target and line of sight, then rallies nearby tagged horde zombies to that target and applies short Speed I; 240-tick cooldown.
- Spitter: unlocks from night 10; fires slow poison-tipped arrows at medium range; 110-tick cooldown.
- Existing horde variants remain: Heavy from night 4; Runner/Bomber from night 5; Breacher from night 8; Leader from night 12.
- TACZ shop has 8 base-game weapons: M1911, Glock 17, P320, Desert Eagle, MP5A5, AK-47, M4A1, AA-12.
- TACZ shop has 8 ammunition offers: 9mm, .45 ACP, .50 AE, 7.62x39, 5.56x45, 12g, 7.62x54, .300 BLK.
- TACZ is optional, not declared as hard dependency. The shop checks mod id tacz, registry item IDs tacz:modern_kinetic_gun and tacz:ammo, then uses reflection to call IGun#setGunId and IAmmo#setAmmoId.
- TACZ IDs refer to its default 1.20.1 gun pack. Custom gun packs are not automatically detected.

## TACZ compatibility / limitations
- Mod id: tacz.
- Common 1.20.1 items: tacz:modern_kinetic_gun and tacz:ammo.
- Default pack gun IDs: m1911, glock_17, p320, deagle, hk_mp5a5, ak47, m4a1, aa12.
- Default pack ammo IDs: 9mm, 45acp, 50ae, 762x39, 556x45, 12g, 762x54, 300blk.
- TACZ must be installed on both client and server for multiplayer use. If absent, its shop tabs explain that TACZ is unavailable and base shop continues to work.
- If a TACZ item/API ID cannot be resolved, trade should return an error without consuming rotten flesh.
- Needs testing against exact installed TACZ 1.20.1 version and selected content packs.

## Latest fully verified artifact
- 0.2.1 JAR: artifact ID 16618400085; 62,514 bytes.
- SHA-256: 15fa9b1170d50d9b94eeacb6e6c6578a74d62ae5b2a8850bd029ef60e193f.
- CI #23 passed gameplay source; CI #24 passed docs-only branch head.
- CI only proves compilation, Forge reobfuscation and packaging. No in-game survival playtest has been confirmed.

## 0.2.3 test checklist
1. Confirm CI passes and inspect JAR manifest/version.
2. Install TACZ on both client and server; test every weapon and ammunition offer. Also launch without TACZ to confirm the mod still loads and base shop still works.
3. Confirm H and J are independently remappable in Controls.
4. Check Hub wave count, progression and unlock list in survival and multiplayer.
5. Check Creative Hub settings persistence and server permission denials.
6. Confirm Screamer shares targets and respects cooldown without repeated target switching.
7. Confirm Spitter fires poison-tipped arrows, cooldown and range; test against player and villagers.
8. Test Shop and Hub at GUI scales 2, 3 and 4 for clipping.
9. Recheck Bomber warning/fuse/explosion and mobGriefing behavior from 0.2.2.
10. Test coexistence with Village Reputation in a copied world and collect latest.log.

## Build
- Java 17 / Gradle 8.8.
- Command: gradle --no-daemon clean build.
- Expected output: build/libs/zombie_napliv-0.2.3.jar.
- Active branch: feature/zombie-horde-foundation. Never push to main.
