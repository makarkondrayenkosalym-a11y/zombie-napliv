# Development log

## 0.2.0 — Supply station, creative admin panel and elite horde roles

- Added key-opened supply station (default key H, configurable in Controls).
- Added server-authoritative rotten-flesh exchange for steel ingots, iron sword, crossbow and steel sword.
- Added custom steel ingot and durable steel sword; steel ingot has a crafting recipe for the sword.
- Added a Creative-only settings tab. Server verifies Creative mode and operator permission before changing world settings.
- Added persistent per-world toggles for horde activation, difficulty, horde size, wood breaking, stone breaching, dirt building and noise reaction.
- Settings synchronize from server to client and survive world reloads.
- Added Runner zombies (fast, fragile), Breacher zombies (break approved blocks faster), and rare Horde Leaders (high health, armor and wider target-sharing radius).
- Removed unused duplicate ranged attack goal class; actual ranged behavior remains in HordeZombieLogic.
- Bumped mod version to 0.2.0.

## Audit findings and fixes
- CI #15 and #16 exposed the missing `Direction` import after the ray-trace rewrite; restored it in commit `e13cb6ce7ceacc477f21778fc257060ada0b5d05`.
- CI #17 passed with the full 0.1.4 source, including ray-traced wall obstruction logic.
- Previous safeguards remain: block breaking/building respect `mobGriefing`; heavy zombies stay capped at 40 HP; block entities are excluded from destruction.
- Current 0.2.0 changes require CI compilation and in-game multiplayer testing.

## Earlier history
- CI #1–#3 failed on the wrong Heightmap import; fixed in commit `c0e035eacac56091cd8761ee04f0bde57d55997a`.
- CI #4, #5 and #9–#14 succeeded.
- CI #12 verified sound awareness; CI #13 target priority; CI #14 world-rule and health safeguards; CI #17 complete 0.1.4 source.
- Latest stable artifact before 0.2.0: CI #17, artifact ID `16616224682`, JAR SHA-256 `e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2`.

## Verification limits

CI verifies source compilation, Forge reobfuscation and JAR packaging. Actual in-game behavior, screen interaction, transaction correctness, LAN/dedicated multiplayer and compatibility with other mods still require playtesting.
