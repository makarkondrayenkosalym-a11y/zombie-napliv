# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id `zombie_napliv`
- Active branch `feature/zombie-horde-foundation`; never merge or write to `main` unless user explicitly asks.
- Current source/mod version: 0.1.4.
- Latest source commit before version metadata update: `f9a722d4980c68c0e4c85b8d72aa9bafec7a6b8c`.
- Version bump + documentation commit will be the current branch head; inspect it after this session.

## Latest fully verified artifact
- CI #11 passed on commit `09a63a4f7630814a35d5ca1f0035fa8e8d6eb0a3`.
- Artifact ID `16614903652`; SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- This is older 0.1.0 and does not include 0.1.1–0.1.4.
- CI #12 passed sound-awareness commit `44a9eeaf6d4eb502cd82e7a11002a64df453d816`.
- CI #13 passed village-target priority commit `fc447982e5874fdc926f85793967bccf64149e07`; artifact ID `16616736011`.
- CI #14 was still running when last checked; it checks mobGriefing and HP cap.
- CI #15 was still running when last checked; it checks ray-traced obstruction selection.
- CI #16 will validate the complete versioned 0.1.4 branch head.

## Implemented gameplay
- Automatic horde at dusk (12000 ticks) in ServerTick START phase; prevents sleep skip.
- 10 zombies night 1, +3 per night, cap 60.
- Progressive speed, follow range, attack damage and HP.
- Baby zombies, armor tiers, rare diamond gear, heavy zombies capped at 40 HP, bow/crossbow zombies.
- Noise: walk radius 9/20 ticks, sprint 18/36, sneak 4.5/12, damage 26/50, player projectile 30/55; stationary players silent; max 256 events; clear on server stop.
- Nearby villagers prioritized as siege target unless recent player noise pulls zombies to player.
- Nearby horde zombies share target.
- Wood whitelist and rare stone/cobblestone/cobbled deepslate breach from night 15.
- Dirt build cap: night 3 one block; night 7 two; night 10 three; night 15 four.
- Block breaking and dirt building respect vanilla `mobGriefing`.
- No direct dependency on Village Reputation; vanilla Zombie/Villager only.
- Commands permission 2: `/horde status`, `start`, `stop`, `reset`, `night <n>`, `size <n|auto>`, `difficulty <easy|normal|hard>`, `spawn`.

## 0.1.4 source changes
- `HordeZombieLogic.findBreachableObstruction` uses three ray traces at different body heights toward the actual target.
- It selects the first allowed obstruction between zombie and target, including diagonal approaches.
- It will not skip an unbreakable block to destroy another block behind it.
- Existing block-entity protection, whitelist, night-15 stone gate and break timing remain.
- `gradle.properties` now sets mod_version=0.1.4.
- Verify Forge 1.20.1 ClipContext / BlockHitResult compilation and test doors, fences, diagonal walls and two-block barriers in game.

## Remaining quality work
1. Check CI #14–#16; fix any compile failures and rerun.
2. Download latest artifact after the current branch head passes CI.
3. Validate path breaking, dirt building, ranged aiming, spawn positions and server performance in-game.
4. Test SavedData across restart, LAN/dedicated multiplayer, and Village Reputation coexistence in a copied world.
5. Consider coordinated breach-point selection / flanking after current block selection is validated.

## Build
- Java 17, Gradle 8.8.
- `gradle --no-daemon clean build`.
- Expected JAR: `build/libs/zombie_napliv-0.1.4.jar`.
- Workflow `.github/workflows/build.yml`.
