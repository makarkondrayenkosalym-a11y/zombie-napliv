# Session handoff — Zombie Napliv

## Project identity
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17
- Mod id: `zombie_napliv`
- Current development version: 0.1.1 (sound-awareness patch pending CI)
- Last fully build-verified version: 0.1.0 on commit `09a63a4f7630814a35d5ca1f0035fa8e8d6eb0a3`
- Active branch: `feature/zombie-horde-foundation`
- Never modify `main` unless the owner explicitly requests it.

## Latest verified build (0.1.0)
- CI run #11 passed: Java 17, Gradle setup, ForgeGradle build/reobfuscation, and artifact upload.
- Commit: `09a63a4f7630814a35d5ca1f0035fa8e8d6eb0a3`.
- Artifact ID: `16614903652`.
- Artifact name: `zombie-napliv-forge-1.20.1`.
- Artifact SHA-256: `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- This build contains the dirt climb improvement and dusk start at server START phase / 12000 ticks.
- CI does not prove in-game behavior or compatibility. No real client/server gameplay test has been completed.

## Current implementation
- Automatic horde progression once per overworld day at dusk; SavedData persists night, enabled state, difficulty and size override.
- First horde 10 zombies; +3 per night; default max 60.
- Zombies gain movement speed, follow range, attack damage and health with night progression.
- Baby zombies, armor tiers, rare diamond equipment, heavy variants up to 40 HP, bows and crossbows.
- Vanilla arrows are fired by horde ranged zombies.
- Noise system currently being upgraded: walking/sprinting/sneaking, player damage and player-owned projectiles; latest patch is not yet CI verified.
- Nearby horde zombies share targets.
- Wood breaking whitelist: logs, planks, doors, trapdoors, fences and gates. Block entities are protected.
- Rare stone/cobblestone/cobbled deepslate breach from night 15.
- Dirt climbing starts night 3: 1 block; night 7: 2; night 10: 3; night 15: 4.
- No direct dependency or modifications to Village Reputation; vanilla Zombie and Villager entities only.
- Commands (permission 2): `/horde status`, `/horde start`, `/horde stop`, `/horde reset`, `/horde night <n>`, `/horde size <n|auto>`, `/horde difficulty <easy|normal|hard>`, `/horde spawn`.

## Current code change — 0.1.1 sound-awareness patch
- Updated `HordeNoiseTracker.java`.
- Walking creates moderate noise (radius 9, duration 20 ticks).
- Sprinting creates louder noise (radius 18, duration 36 ticks).
- Sneaking creates quiet noise (radius 4.5, duration 12 ticks).
- Stationary players do not emit movement noise.
- Combat and player-owned projectiles remain loud noise sources.
- Noise event list remains capped at 256 and is cleared on ServerStoppingEvent to avoid retaining old ServerLevel references.
- New patch uses player horizontal movement velocity, only while grounded, sampled every 10 ticks.
- Must check CI compilation, especially Forge event imports and MC 1.20.1 Vec3.horizontalDistanceSqr() mapping.

## Known technical limitations / next quality tasks
1. Noise is an approximation, not a universal Minecraft sound listener.
2. Horde AI currently shares targets but has no proper squad roles / flanking or path obstruction memory.
3. Block breaking only checks a few cardinal blocks in front of the target direction; improve path obstruction selection and prevent unrelated wall damage.
4. Dirt climbing uses a teleport step onto a placed block; validate no clipping/suffocation and that it works against multi-block walls.
5. The extra `HordeRangedAttackGoal.java` appears unused because ranged fire is implemented directly in `HordeZombieLogic`; remove the dead class after confirming no references.
6. Ranged attacks need playtesting for aim, fire rate, friendly fire and server performance.
7. Spawn positions need playtesting near real villages, water, roofs, caves and multiplayer player clusters.
8. Test horde size/FPS, persistence across restart, LAN/dedicated multiplayer, and coexistence with Village Reputation in a copied world.

## Build
- Java 17, Gradle 8.8.
- `gradle --no-daemon clean build`.
- JAR output: `build/libs/zombie_napliv-0.1.0.jar` (update version when release version changes).
- GitHub Actions workflow: `.github/workflows/build.yml`.
- Keep CHANGELOG.md and this file updated after each code update with version, branch, commit, CI status, errors, and unfinished work.
