# Session handoff — Zombie Napliv

## Project identity
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: `zombie_napliv`
- Active branch: `feature/zombie-horde-foundation`
- Current development source: 0.1.2 target-priority patch (pending CI).
- Latest fully verified source: 0.1.0 commit `09a63a4f7630814a35d5ca1f0035fa8e8d6eb0a3`, CI #11 success.
- Keep `main` unchanged.

## Latest verified artifact (0.1.0)
- CI run #11 passed ForgeGradle build, reobfuscation and JAR upload.
- Artifact ID: `16614903652`; artifact name: `zombie-napliv-forge-1.20.1`.
- SHA-256: `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- Includes dirt climbing and dusk spawn trigger. No actual gameplay verification yet.

## Source updates in progress
### 0.1.1 — commit `44a9eeaf6d4eb502cd82e7a11002a64df453d816`
- `HordeNoiseTracker`: walking radius 9 / 20 ticks; sprint radius 18 / 36 ticks; sneaking radius 4.5 / 12 ticks.
- Stationary players emit no footstep events; movement sampled every 10 ticks while grounded.
- Player-caused damage and player-owned projectiles remain loud events.
- Noise memory capped at 256 events and cleared on ServerStoppingEvent.
- CI run #12 currently checks this commit. Confirm final status before treating 0.1.1 as build-verified.

### 0.1.2 — latest source patch, pending CI
- `HordeZombieLogic.reactToNoise`: villagers within 24 blocks are now the default siege objective, even if vanilla AI selected a player first.
- A recent player noise event still temporarily overrides the villager objective.
- Nearest villager chosen to avoid needless target switching.
- Check newest CI run after commit and inspect compile result.

## Implemented gameplay
- Horde starts at dusk (12000 ticks) in server START phase, preventing bed-skip.
- Saved night progression; default 10 zombies night 1, +3 per night, maximum 60.
- Speed, follow range, attack damage and HP scale by night.
- Baby zombies, armor tiers, rare diamond gear, heavy zombies up to 40 HP, bow/crossbow variants.
- Server-side noise awareness, horde target sharing.
- Wooden block whitelist destruction; protected block entities; rare stone/cobblestone breach from night 15.
- Dirt pillar building: night 3 one block, night 7 two, night 10 three, night 15 four.
- No direct dependency on Village Reputation; standard Minecraft entities only.
- Commands permission 2: `/horde status`, `start`, `stop`, `reset`, `night <n>`, `size <n|auto>`, `difficulty <easy|normal|hard>`, `spawn`.

## Important limitations / next tasks
1. Noise is an approximation, not a universal Minecraft sound-event listener.
2. Block breaking only checks a few cardinal blocks in front of target direction. Improve obstruction detection so zombies do not attack unrelated blocks and can choose a shared breach point.
3. Validate dirt building on flat and multi-block walls; prevent clipping/suffocation.
4. Verify ranged zombies' aim, fire rate, friendly fire and performance.
5. Verify spawn positions around villages, water, roofs, caves and multiplayer player clusters.
6. Verify SavedData progression across restart, LAN/dedicated multiplayer and coexistence with Village Reputation in a copied world.
7. Consider removing unused `HordeRangedAttackGoal.java` after confirming no references; ranged firing currently lives in `HordeZombieLogic`.

## Build
- Java 17, Gradle 8.8.
- `gradle --no-daemon clean build`.
- GitHub Actions workflow `.github/workflows/build.yml`.
- Keep CHANGELOG.md and SESSION_LOG.md current after each commit.
