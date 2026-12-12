# Development log

## 0.1.2 — Village siege target priority

- Horde zombies now treat nearby villagers as their default siege objective, even if vanilla AI had selected a player first.
- Fresh player noise can still temporarily divert a zombie toward the noisy player.
- The nearest villager is selected to reduce target switching and keep the horde focused on the village.
- This remains standard vanilla Zombie/Villager targeting and does not add a dependency on Village Reputation.

## 0.1.1 — Sound awareness hardening

- Expanded noise awareness from sprint-only movement to walking, sprinting, combat and player-owned projectiles.
- Sneaking produces a much smaller noise radius instead of being treated like normal walking.
- Stationary players no longer create repeated footstep noise.
- Added a hard cap on remembered noise events and clear the sound memory when the server stops.
- Kept the sound tracker server-side and independent of Village Reputation.
- No global sound-event interception was added; this is a controlled gameplay approximation.

## 0.1.0 — Foundation

- Created a clean Forge 1.20.1 / Forge 47.2.0 project targeting Java 17.
- Added persistent night progression, automatic nightly horde spawning, and operator commands.
- Horde spawning starts at dusk (12000 ticks) during the server START phase, before players can skip the night by sleeping.
- Added progressive horde size, zombie movement speed, follow range, attack damage, and health.
- Added baby zombies, armor tiers, rare diamond elites, heavy variants up to 40 HP, bow users, and crossbow users.
- Added server-side noise memory for sprinting, player-caused damage, and player-owned projectiles.
- Added horde target sharing, allow-listed wooden-block breaching, rare stone breaching from night 15, and capped dirt-block building attempts.
- Improved dirt climbing so a blocked zombie can place a limited dirt block beneath its feet and step up from flat ground.
- Added GitHub Actions ForgeGradle build and JAR artifact publishing.
- Compatibility approach: no hard dependency or direct integration with Village Reputation; vanilla villagers and zombie entities are used.

## Build and error history

- CI runs #1–#3 failed during Java compilation because the Heightmap import used the wrong package.
- Fixed the import to `net.minecraft.world.level.levelgen.Heightmap` in commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI run #4 succeeded on commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI run #5 succeeded on `5a203eed533b49f10e3c4e5651091b7466f2e620`.
- CI run #9 succeeded with the dirt-climbing improvement.
- CI run #10 succeeded with the pre-sleep timing changes.
- CI run #11 succeeded on `09a63a4f7630814a35d5ca1f0035fa8e8d6eb0a3`; artifact ID `16614903652`, SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- CI run #12 is building the 0.1.1 sound-awareness patch on commit `44a9eeaf6d4eb502cd82e7a11002a64df453d816`.
- 0.1.2 target-priority patch is pending a fresh CI build.
- Previous known compilation error: incorrect Heightmap import; fixed and covered by later successful CI runs.

## Verification limits

CI verifies source compilation and Forge reobfuscation, not an actual in-game survival session. Client/server startup, multiplayer synchronization, Village Reputation coexistence, and AI behavior still require playtesting in a copy of a world.
