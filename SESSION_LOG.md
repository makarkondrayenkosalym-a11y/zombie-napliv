# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: `zombie_napliv`
- Active branch: `feature/zombie-horde-foundation`
- Current source version: 0.1.3 (new safeguards pending CI).
- Keep `main` unchanged.

## Latest fully verified build
- CI #11 succeeded on commit `09a63a4f7630814a35d5ca1f0035fa8e8d6eb0a3`.
- Artifact ID `16614903652`; SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- Includes dirt climb and dusk trigger; does not include 0.1.1–0.1.3 code changes.
- No in-game testing completed.

## Changes awaiting CI
### 0.1.1 — commit `44a9eeaf6d4eb502cd82e7a11002a64df453d816`, CI #12
- Movement sound: walk radius 9 / 20 ticks; sprint radius 18 / 36 ticks; sneak radius 4.5 / 12 ticks.
- Stationary players silent; only grounded movement sampled every 10 ticks.
- Player damage and player-owned projectiles remain loud.
- Noise cache capped at 256 and cleared on server stop.

### 0.1.2 — commit `fc447982e5874fdc926f85793967bccf64149e07`, CI #13
- Nearby villagers (24 block radius) become the default horde objective even when vanilla AI has selected a player.
- A recent player noise can still temporarily pull zombies toward that player.
- Nearest villager chosen to limit target switching.

### 0.1.3 — latest commit (CI #14 expected)
- `HordeZombieLogic`: block breaking and dirt building now respect `mobGriefing`.
- `HordeManager`: hard difficulty no longer lets heavy zombies exceed 40 HP.
- `gradle.properties`: distributable mod version bumped to 0.1.3.
- Must verify imports/API compile and update artifact checksum after CI success.

## Current gameplay baseline
- Automatic horde starts at dusk 12000 ticks on server START phase.
- 10 zombies first night; +3 per night; default cap 60.
- Speed, follow range, attack damage and HP scale by night.
- Baby zombies, armor tiers, rare diamond gear, heavy variants up to 40 HP, bows/crossbows.
- Noise reactions, horde target sharing, villagers as default siege target.
- Wooden block whitelist destruction; block entities protected.
- Rare stone/cobblestone/cobbled deepslate breach from night 15.
- Dirt build caps: night 3 one block; night 7 two; night 10 three; night 15 four.
- No direct dependency on Village Reputation; vanilla entities only.
- Commands permission 2: `/horde status`, `start`, `stop`, `reset`, `night <n>`, `size <n|auto>`, `difficulty <easy|normal|hard>`, `spawn`.

## Remaining quality work
1. Inspect CI #12–#14; fix any compile failures and rerun.
2. Improve block obstruction selection so zombies attack the actual wall between them and their target, not merely one cardinal block.
3. Validate dirt pillar on multiple wall heights and check for clipping/suffocation.
4. Tune ranged zombie aiming, cadence and friendly fire.
5. Test spawn locations, FPS, persistence, multiplayer, and Village Reputation coexistence in a copied world.
6. Remove unused `HordeRangedAttackGoal.java` if no references are found.

## Build
- Java 17, Gradle 8.8.
- `gradle --no-daemon clean build`.
- Expected JAR: `build/libs/zombie_napliv-0.1.3.jar`.
- Workflow: `.github/workflows/build.yml`.
- Always update CHANGELOG.md and this handoff after code changes.
