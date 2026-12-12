# Development log

## 0.1.0 — Foundation

- Created a clean Forge 1.20.1 / Forge 47.2.0 project targeting Java 17.
- Added persistent night progression and server commands.
- Added controlled horde spawning around active players and nearby villagers.
- Added progressive zombie attributes, equipment tiers, baby zombies, heavy variants, and ranged variants.
- Added server-side noise memory for sprinting, player-caused damage, and player-owned projectiles.
- Added whitelisted wooden-block breaching, rare stone breaching from night 15, and capped dirt-pillar building.
- Added GitHub Actions build and JAR artifact publishing.
- Compatibility approach: no hard dependency or direct integration with Village Reputation.

## Verification status

This first source revision is being built by GitHub Actions. A local ForgeGradle compile is not available in the preparation container, which has no outbound network access and no Gradle installation. Check CI before calling the JAR verified.
