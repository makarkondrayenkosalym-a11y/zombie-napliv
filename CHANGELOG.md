# Development log

## 0.1.3 — World-rule and elite-health safeguards

- Horde block breaking and dirt construction now respect the vanilla `mobGriefing` gamerule.
- Heavy zombies are capped at 40 maximum HP even on Hard difficulty; the previous hard multiplier could raise them above the advertised 40 HP.
- Bumped the distributable mod version to 0.1.3.
- Kept the destruction whitelist and block-entity protection unchanged.

## 0.1.2 — Village siege target priority

- Horde zombies now treat nearby villagers as their default siege objective, even if vanilla AI had selected a player first.
- Fresh player noise can still temporarily divert a zombie toward the noisy player.
- The nearest villager is selected to reduce target switching.
- This remains standard vanilla Zombie/Villager targeting and does not add a dependency on Village Reputation.

## 0.1.1 — Sound awareness hardening

- Expanded noise awareness from sprint-only movement to walking, sprinting, combat and player-owned projectiles.
- Sneaking produces a much smaller noise radius instead of being treated like normal walking.
- Stationary players no longer create repeated footstep noise.
- Added a hard cap on remembered noise events and clear the sound memory when the server stops.
- Kept the sound tracker server-side and independent of Village Reputation.

## 0.1.0 — Foundation

- Created a clean Forge 1.20.1 / Forge 47.2.0 project targeting Java 17.
- Added persistent night progression, automatic nightly horde spawning, and operator commands.
- Horde spawning starts at dusk (12000 ticks) during the server START phase, before players can skip the night by sleeping.
- Added progressive horde size, movement speed, follow range, attack damage, and health.
- Added baby zombies, armor tiers, rare diamond elites, heavy variants up to 40 HP, bow users, and crossbow users.
- Added server-side noise memory, horde target sharing, wooden block breaking, rare stone breaching from night 15, and capped dirt-block building.
- Added GitHub Actions ForgeGradle build and JAR artifact publishing.
- Compatibility approach: no hard dependency or direct integration with Village Reputation.

## Build and error history

- CI runs #1–#3 failed due to an incorrect Heightmap import; fixed in commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI runs #4, #5, #9, #10 and #11 succeeded.
- CI run #11 verified dusk start and dirt climbing; artifact SHA-256 `b8ddbf24516c7ce149a7593fb82d9167d38a8a9cdc6fffdc0c2a86e265c551fd`.
- CI run #12 is building sound-awareness commit `44a9eeaf6d4eb502cd82e7a11002a64df453d816`.
- CI run #13 is building village-target priority commit `fc447982e5874fdc926f85793967bccf64149e07`.
- CI run #14 will validate this 0.1.3 safeguard patch.
- No known current compile failure; latest three source changes are awaiting CI completion.

## Verification limits

Successful CI means Java compilation, Forge reobfuscation and artifact packaging only. In-game survival, multiplayer and compatibility testing remain necessary.
