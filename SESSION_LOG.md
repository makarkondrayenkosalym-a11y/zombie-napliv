# Session handoff — Zombie Napliv

## Project identity
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17
- Mod id: `zombie_napliv`
- Mod version: `0.1.0`
- Active branch: `feature/zombie-horde-foundation`
- Do not merge to `main` unless the owner explicitly requests it.

## Current source state
- Code commit before this handoff note: `5a203eed533b49f10e3c4e5651091b7466f2e620`.
- The handoff file and changelog update are documentation-only.
- Current implementation is a clean Forge project created from an empty repository.
- No dependency on Village Reputation. It uses standard Minecraft Zombie and Villager entities and does not change villager classes, add mixins, or replace entity registrations.
- CI run #4 passed compile and reobfuscation at earlier source commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI run #5 for source commit `5a203eed533b49f10e3c4e5651091b7466f2e620` was in progress when this note was written. Recheck its outcome before treating the latest source as build-verified.
- CI run #4 produced artifact `zombie_napliv-0.1.0.jar`. This is a compiled baseline, not the latest balanced source.
- Earlier compile error: `net.minecraft.world.level.Heightmap` was incorrect for 1.20.1. Correct package is `net.minecraft.world.level.levelgen.Heightmap`. Fixed in commit `c0e035e...`.

## Features implemented
- Automatic horde progression once per overworld night; saved through `SavedData`.
- Base default 10 zombies; +3 per night; cap 60.
- Progressively higher zombie movement speed, follow range, damage and health.
- Baby zombies; partial/full armor tiers; rare diamond armor; heavy variants up to 40 HP.
- Some bow and crossbow zombies that fire vanilla arrows.
- Server-side noise events track sprinting, player-caused damage, and player-owned projectiles. Recent noise can override the zombie's current target.
- Nearby tagged horde zombies share a target.
- Wooden block breaking is allow-listed (logs, planks, doors, trapdoors, fences and gates); block entities and arbitrary modded blocks are avoided.
- Very rare cobblestone/stone/cobbled-deepslate breaking is enabled from night 15, and takes much longer.
- Dirt-block building attempts are enabled from night 3 and capped per zombie by night.
- Commands (permission level 2): `/horde status`, `start`, `stop`, `reset`, `night <n>`, `size <n|auto>`, `difficulty <easy|normal|hard>`, `spawn`.

## Important limitations / test items
- CI only proves ForgeGradle compilation and reobfuscation. It has not been launched in a real client or dedicated server in this session.
- Must test alongside Village Reputation in a copied world, both single-player/LAN and dedicated-server multiplayer.
- The "sound" system currently approximates noise through sprinting, player hits, and player-owned projectile creation. It is not a listener for every Minecraft sound event.
- Target-sharing is a first tactical layer, not a fully simulated squad/commander AI.
- Building behavior needs in-game validation against flat walls and multiple wall heights; adjust placement logic if zombies cannot climb consistently.
- Test block damage whitelist carefully; ensure no containers or modded blocks are affected.
- Confirm horde size/FPS; tune config defaults after real gameplay.

## Commands / settings
- Default config is generated at `config/zombie_napliv-common.toml`.
- Build: `gradle --no-daemon clean build` with Java 17 and Gradle 8.8.
- Output: `build/libs/zombie_napliv-0.1.0.jar`.
- GitHub Actions workflow: `.github/workflows/build.yml`; artifact name: `zombie-napliv-forge-1.20.1`.

## Suggested next tasks
1. Recheck CI run #5 and download the latest artifact if successful.
2. Run a real Forge 1.20.1 test world with Village Reputation installed.
3. Validate horde spawning around the village, sound attraction, targeting villagers, ranged fire, wooden breaching, dirt building, and night-15 stone breaching.
4. Tune balance and AI based on observed play behavior; add regression tests / startup checks before public distribution.
