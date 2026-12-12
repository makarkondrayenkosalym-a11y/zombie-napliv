# Development log

## 0.1.0 — Foundation

- Created a clean Forge 1.20.1 / Forge 47.2.0 project targeting Java 17.
- Added persistent night progression, automatic nightly horde spawning, and operator commands.
- Horde spawning starts at the first vanilla sleepable night tick, preventing players from bypassing the horde by going straight to bed.
- Added progressive horde size, zombie movement speed, follow range, attack damage, and health.
- Added baby zombies, armor tiers, rare diamond elites, heavy variants up to 40 HP, bow users, and crossbow users.
- Added server-side noise memory for sprinting, player-caused damage, and player-owned projectiles.
- Added horde target sharing, allow-listed wooden-block breaching, rare stone breaching from night 15, and capped dirt-block building attempts.
- Improved dirt climbing so a blocked zombie can place a limited dirt block beneath its feet and step up from flat ground, rather than requiring it to already be elevated.
- Added GitHub Actions ForgeGradle build and JAR artifact publishing.
- Compatibility approach: no hard dependency or direct integration with Village Reputation; vanilla villagers and zombie entities are used.

## Balance defaults

- 10 zombies on the first night.
- +3 zombies per night, capped at 60 by default.
- Movement speed, follow range, attack damage, armor chance, and special variants increase with night number.
- Stone/cobblestone breaching can begin at night 15 and is deliberately slow and rare.
- Dirt construction limits: 1 block from night 3, 2 from night 7, 3 from night 10, and 4 from night 15.

## Build and error history

- CI runs #1–#3 failed during Java compilation because the Heightmap import used the wrong package.
- Fixed the import to `net.minecraft.world.level.levelgen.Heightmap` in commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI run #4 succeeded on commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI run #5 succeeded on `5a203eed533b49f10e3c4e5651091b7466f2e620`: Java compilation, Forge reobfuscation, and JAR artifact upload all passed.
- CI run #5 artifact ID: `16613974002`; artifact name: `zombie-napliv-forge-1.20.1`.
- Build #5 JAR SHA-256: `ec4bda90b785958472f887d87eeed28c6c28247c07f9ec51bdab4712ac099ddf`. It predates the later dirt-climbing and sleep-timing improvements.
- Dirt-climbing improvement was committed as `a881a86e2d89cf7923c8ebd7fb46544d7c51fb23`; CI run #9 is checking it.
- This follow-up adds the anti-bed-skip timing change; check its Actions run before treating the newest source as build-verified.
- CI runs #6–#8 were documentation-only pushes.

## Verification limits

CI verifies source compilation and Forge reobfuscation, not an actual in-game survival session. Client/server startup, multiplayer synchronization, Village Reputation coexistence, and the block-building behavior still require playtesting in a copy of a world.
