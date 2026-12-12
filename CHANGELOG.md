# Development log

## 0.1.4 — Actual-path breach selection

- Replaced cardinal-neighbour block selection with three body-height ray traces toward the zombie's current target.
- Horde zombies now select the first allowed wooden/stone obstruction actually between them and the target, including diagonal approaches.
- Unbreakable or non-whitelisted blocks are never skipped to destroy a different block behind them.
- Existing block-entity protection, wood whitelist, stone-night-15 gate, and break timing remain in place.
- Bumped the distributable mod version to 0.1.4.

## 0.1.3 — World-rule and elite-health safeguards

- Horde block breaking and dirt construction respect vanilla `mobGriefing`.
- Heavy zombies are capped at 40 maximum HP on every difficulty.

## 0.1.2 — Village siege target priority

- Nearby villagers become the default siege objective unless a recent player noise is heard.
- Nearest villager chosen to reduce target switching.

## 0.1.1 — Sound awareness hardening

- Walking, sprinting, sneaking, combat and player-owned projectiles create noise events.
- Stationary players do not emit movement noise.
- Noise cache capped at 256 and cleared when server stops.

## 0.1.0 — Foundation

- Forge 1.20.1 / Forge 47.2.0 / Java 17 base project.
- Persistent nightly horde progression and operator commands.
- Dusk trigger at 12000 ticks, server START phase.
- Progressive horde size, speed, follow range, attack damage and health.
- Baby, armored, diamond elite, heavy (40 HP), bow and crossbow variants.
- Noise tracking, target sharing, whitelist wooden breach, rare stone breach from night 15, limited dirt climbing.
- No dependency on Village Reputation.

## Build and error history

- CI #1–#3 failed on wrong Heightmap import; fixed in commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI #4, #5, #9, #10, #11, #12 and #13 succeeded.
- CI #11 verified dusk start and dirt climbing; artifact SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- CI #12 verified sound-awareness update.
- CI #13 verified village target priority; artifact ID `16616736011`.
- CI #14 validates mobGriefing and 40 HP safeguards.
- CI #15 validates ray-traced obstruction selection.
- CI #16 will validate the complete 0.1.4 versioned source.
- No known current compiler failure. In-game behavior is not yet verified.

## Verification limits

CI confirms compilation, reobfuscation and artifact packaging only. In-game pathing, block destruction, multiplayer and compatibility still require a test world.
