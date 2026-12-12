# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id `zombie_napliv`
- Active branch `feature/zombie-horde-foundation`
- Keep `main` unchanged.
- Development version 0.2.0 (new source changes pending CI).
- Last verified release 0.1.4, commit `e13cb6ce7ceacc477f21778fc257060ada0b5d05`, CI #17 passed.

## Latest fully verified artifact
- Artifact ID `16616224682`; name `zombie-napliv-forge-1.20.1`.
- JAR `zombie_napliv-0.1.4.jar`, 32,784 bytes.
- SHA-256 `e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2`.
- This is not the 0.2.0 build.

## 0.2.0 features added
- Supply station GUI on key H. Key mapping configurable through Controls.
- Exchange offers (server-side): 24 rotten flesh -> steel ingot; 48 -> iron sword; 64 -> crossbow; 72 -> steel sword; 96 -> 4 steel ingots.
- Custom steel ingot and steel sword; recipe is 2 steel ingots + stick.
- Settings tab visible only in Creative mode.
- Server checks Creative + permission level 2 before accepting changes.
- Settings persisted in world SavedData and synchronized server-to-client: horde enabled, difficulty, fixed/auto size, wood breaking, dirt building, stone breach, noise awareness.
- Runner zombies: fast, low health, no armor.
- Breacher zombies: later-game variant that attacks approved blocks faster.
- Horde Leaders: rare from night 12, armored, 64 HP baseline (up to 72 on Hard), wider target-sharing radius.
- Removed unused duplicate `HordeRangedAttackGoal.java`; actual ranged fire remains in HordeZombieLogic.
- New item assets reuse vanilla iron ingot/sword models and textures.

## Files added/changed
- New: `item/ModItems.java`, `trade/SupplyExchange.java`, `network/HordeNetwork.java`.
- New client: `HordeKeyMappings`, `HordeClientModEvents`, `HordeClientForgeEvents`, `HordeControlScreen`, `HordeClientPacketHandler`.
- New resources: steel item models, en_us/ru_ru names, steel sword recipe.
- Updated: `ZombieNapliv.java`, `HordeSavedData.java`, `HordeManager.java`, `HordeZombieLogic.java`, `HordeNoiseTracker.java`, README/changelog/session log/gradle.properties.
- Delete unused `logic/HordeRangedAttackGoal.java`.

## Prior errors and stable state
- CI #15 and #16 failed: missing `Direction` import after ray-trace rewrite.
- Fixed in commit `e13cb6ce7ceacc477f21778fc257060ada0b5d05`; CI #17 passed for all of 0.1.4.
- Older CI #1–#3 failed on Heightmap import, already fixed.

## Next tasks
1. Inspect latest CI for the new 0.2.0 branch head and correct compile errors.
2. Ensure network packet classes and client-only classes load safely on a dedicated server.
3. Check creative tab event, DeferredRegister and item resources.
4. Verify exchange removes exact flesh count, gives exact reward and cannot be spammed.
5. Verify H opens GUI; survival shows exchange only; Creative shows settings; server requires operator permission 2 for config changes.
6. Verify all GUI settings persist and affect horde behavior.
7. Test Runner/Breacher/Leader rates and balance.
8. Test LAN/dedicated multiplayer and coexistence with Village Reputation in a copied world.

## Build
- Java 17 / Gradle 8.8.
- `gradle --no-daemon clean build`.
- Expected output `build/libs/zombie_napliv-0.2.0.jar`.
- GitHub Actions `.github/workflows/build.yml`.
