# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id `zombie_napliv`
- Active branch `feature/zombie-horde-foundation`; keep `main` unchanged.
- Mod version `0.1.4`.
- Current parent branch head before import-fix commit: `531f880b226e6fc618eefa93317aa728991c32fa`.

## Verified builds
- CI #11 success: dusk trigger and dirt building; artifact ID `16614903652`; SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- CI #12 success: sound-awareness commit `44a9eeaf6d4eb502cd82e7a11002a64df453d816`.
- CI #13 success: villager target priority commit `fc447982e5874fdc926f85793967bccf64149e07`; artifact ID `16616736011`.
- CI #14 success: mobGriefing and heavy HP cap commit `acd659805dfeb7ad19e79607e50a981fac7a1fd7`; artifact ID `16615364880`.
- CI #15 failed: `HordeZombieLogic.java:290` cannot resolve `Direction`; the import had been removed although dirt-building still uses Direction.
- CI #16 was running on versioned ray-trace source and is expected to encounter the same missing import; check final result.
- Follow-up commit restores `import net.minecraft.core.Direction;`; CI #17 must confirm full build.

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
- Ray-traced obstruction selection across three body heights handles diagonal approaches; latest patch needed import fix.
- No direct dependency on Village Reputation; vanilla Zombie/Villager only.
- Commands permission 2: `/horde status`, `start`, `stop`, `reset`, `night <n>`, `size <n|auto>`, `difficulty <easy|normal|hard>`, `spawn`.

## Remaining quality work
1. Confirm CI #16 and #17; repair further compile errors if any.
2. Download latest successful 0.1.4 artifact.
3. Validate path breaking, dirt building, ranged aiming, spawn positions and server performance in-game.
4. Test SavedData across restart, LAN/dedicated multiplayer, and Village Reputation coexistence in a copied world.
5. Improve coordinated breach point / flanking after ray-trace behavior is tested.

## Build
- Java 17, Gradle 8.8.
- `gradle --no-daemon clean build`.
- Expected JAR: `build/libs/zombie_napliv-0.1.4.jar`.
- Workflow `.github/workflows/build.yml`.
