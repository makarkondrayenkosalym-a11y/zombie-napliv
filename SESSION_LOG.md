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

## Build status
- CI run #5 **passed** on gameplay source commit `5a203eed533b49f10e3c4e5651091b7466f2e620`: ForgeGradle compilation, reobfuscation, and JAR upload all succeeded.
- Artifact ID: `16613974002`, artifact name: `zombie-napliv-forge-1.20.1`.
- Built file: `zombie_napliv-0.1.0.jar` (31,695 bytes).
- SHA-256: `ec4bda90b785958472f887d87eeed28c6c28247c07f9ec51bdab4712ac099ddf`.
- Runs #6–#8 were documentation-only pushes and may still be completing.
- A new gameplay-source improvement to dirt-pillar climbing is included in the latest working branch change; recheck the newest CI run before using a JAR built from that patch.
- Initial CI runs #1–#3 failed due to a wrong Heightmap import. Fixed to `net.minecraft.world.level.levelgen.Heightmap` in commit `c0e035e...`.
- The build #5 JAR has been inspected: it contains the mod main class, command/config/data/AI classes, and `META-INF/mods.toml` declaring Forge 47 and Minecraft 1.20.1. It does not contain the later dirt-climbing improvement.

## Current implementation
- Clean Forge project created from an empty repository.
- No dependency on Village Reputation. Uses standard Minecraft Zombie and Villager entities; no mixins, coremods, entity replacement, villager-class modifications, or direct integration.
- Automatic horde progression once per overworld night; saved through `SavedData`.
- Default horde: 10 zombies on night 1, +3 per night, max 60.
- Zombies progressively gain movement speed, follow range, attack damage, and health.
- Baby zombies; partial/full armor tiers; rare diamond armor; heavy variants up to 40 HP.
- Some bow and crossbow zombies fire vanilla arrows.
- Server-side noise events track sprinting, player-caused damage, and player-owned projectile creation. Recent noise can override the zombie's current target.
- Nearby tagged horde zombies share a target.
- Wooden block breaking is allow-listed (logs, planks, doors, trapdoors, fences and gates); block entities and arbitrary modded blocks are avoided.
- Very rare cobblestone/stone/cobbled-deepslate breaking is enabled from night 15, and takes much longer.
- Dirt building starts at night 3. Latest patch places dirt beneath a blocked zombie and raises it onto the new block; per-zombie limit is 1 block from night 3, 2 from night 7, 3 from night 10, and 4 from night 15.
- Commands (permission level 2): `/horde status`, `/horde start`, `/horde stop`, `/horde reset`, `/horde night <n>`, `/horde size <n|auto>`, `/horde difficulty <easy|normal|hard>`, `/horde spawn`.

## Important limitations / test items
- CI proves ForgeGradle compilation and reobfuscation only. The mod has not been launched in a real client or dedicated server in this session.
- Must test alongside Village Reputation in a copied world, both single-player/LAN and dedicated-server multiplayer.
- The "sound" system currently approximates noise through sprinting, player hits, and player-owned projectile creation. It is not a listener for every Minecraft sound event.
- Target-sharing is a first tactical layer, not a fully simulated squad/commander AI.
- New dirt-pillar logic needs in-game validation against flat walls and multiple wall heights; adjust placement if mobs clip, suffocate, or fail to step forward.
- Test block damage whitelist carefully; ensure no containers or modded blocks are affected.
- Confirm horde size/FPS; tune config after real gameplay.

## Commands / settings
- Default config is generated at `config/zombie_napliv-common.toml`.
- Build: `gradle --no-daemon clean build` with Java 17 and Gradle 8.8.
- Output: `build/libs/zombie_napliv-0.1.0.jar`.
- GitHub Actions workflow: `.github/workflows/build.yml`; artifact name: `zombie-napliv-forge-1.20.1`.

## Suggested next tasks
1. Check the newest CI run for the dirt-building code patch and download its artifact if successful.
2. Launch the JAR in a Forge 1.20.1 test world with Village Reputation installed.
3. Validate horde spawning, noise attraction, target sharing, ranged fire, wooden breaching, dirt building, and night-15 stone breaching.
4. Check dedicated-server multiplayer and saved progression across restart.
5. Tune balance and AI based on observed behavior; add regression tests / startup checks before public distribution.
