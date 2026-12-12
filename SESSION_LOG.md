# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id `zombie_napliv`
- Active branch `feature/zombie-horde-foundation`; do not merge/change `main`.

## Latest known verified artifact
- CI #11 success, commit `09a63a4f7630814a35d5ca1f0035fa8e8d6eb0a3`.
- Artifact ID `16614903652`, SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- It contains the dusk trigger and dirt-climb patch only; it does not contain later 0.1.1–0.1.4 code.
- CI #12 passed sound-awareness commit `44a9eeaf6d4eb502cd82e7a11002a64df453d816`.
- CI #13 is building target-priority commit `fc447982e5874fdc926f85793967bccf64149e07`.
- CI #14 is building mobGriefing and 40 HP cap commit `acd659805dfeb7ad19e79607e50a981fac7a1fd7`.
- Latest 0.1.4 ray-trace patch needs a commit SHA and CI #15 status after push.

## Source features
- Automatic horde at dusk (12000 ticks) in ServerTick START phase; prevents sleep skip.
- 10 zombies night 1, +3 per night, cap 60.
- Progressive speed, follow range, attack damage and health.
- Babies, armor tiers, rare diamond, heavy zombies capped at 40 HP, bow/crossbow zombies.
- Noise: walk radius 9/20 ticks, sprint 18/36, sneak 4.5/12, damage 26/50, player projectile 30/55; stationary players silent; max 256 events; clear on server stop.
- Nearby villagers are prioritized as siege target unless a recent player noise pulls zombies to player.
- Nearby horde zombies share target.
- Wood whitelist and rare stone/cobblestone/cobbled deepslate breach from night 15.
- Dirt build cap: night 3 one block; night 7 two; night 10 three; night 15 four.
- Both block breaking and building respect vanilla mobGriefing.
- No direct dependency on Village Reputation; uses vanilla Zombie/Villager.

## Latest patch 0.1.4 — uncommitted in this handoff until commit result
- Replaced cardinal block check with three ray traces at zombie body heights toward current target.
- Selects first allowed obstruction actually between zombie and target; handles diagonal approaches.
- Does not skip an unbreakable block to attack a different block behind it.
- Preserves block entity protection, whitelist, night 15 stone restriction and existing break timing.
- Verify Forge 1.20.1 mappings for ClipContext / BlockHitResult compile and test doors/fences/walls in game.

## Next tasks
1. Confirm CI #13, #14, #15 and repair any compile failures.
2. Update mod version after successful CI (currently gradle.properties says 0.1.3).
3. Improve path obstruction memory / coordinated breach point if ray trace works.
4. Validate dirt pillar, ranged accuracy, spawn positions, server performance, LAN/dedicated multiplayer, save/restart, Village Reputation coexistence.
5. Remove unused `HordeRangedAttackGoal.java` after confirming no references.

## Build
- Java 17, Gradle 8.8.
- `gradle --no-daemon clean build`.
- Current configured JAR version 0.1.3; bump once 0.1.4 is confirmed.
- Workflow `.github/workflows/build.yml`.
