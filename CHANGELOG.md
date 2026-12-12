# Development log

## 0.1.4 — Actual-path breach selection (compile fix in progress)

- Replaced cardinal-neighbour block selection with three body-height ray traces toward the zombie's current target.
- Selects the first allowed obstruction actually between zombie and target, including diagonal approaches.
- Does not skip a non-whitelisted obstruction to destroy a different block behind it.
- Preserves block-entity protection, wood whitelist, stone-night-15 gate, and break timing.
- CI #15 caught a compile error: `Direction` import was removed although dirt-building logic still uses it.
- Restored the `net.minecraft.core.Direction` import in the follow-up fix. Await CI #17 for verification.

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
- CI #4, #5, #9, #10, #11, #12, #13 and #14 succeeded.
- CI #11 verified dusk start and dirt climbing; artifact SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- CI #12 verified sound-awareness update.
- CI #13 verified village target priority; artifact ID `16616736011`.
- CI #14 verified mobGriefing and 40 HP safeguards; artifact ID `16615364880`.
- CI #15 failed compilation due to the missing `Direction` import; fixed in the follow-up commit.
- CI #16 was running the same ray-trace code plus version metadata when checked; inspect its final result.
- CI #17 validates the restored import and complete 0.1.4 source.

## Verification limits

CI confirms compilation, reobfuscation and artifact packaging only. In-game pathing, block destruction, multiplayer and compatibility still require a test world.
