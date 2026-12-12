# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Active branch: feature/zombie-horde-foundation; keep main unchanged.
- Development version: 0.2.0.
- Latest source parent before Breacher timing fix: 437d945130ca17762e92f119277008b28abae916.

## Last verified release
- Version 0.1.4, CI #17 passed on commit e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- Artifact ID 16616224682; 32,784 byte JAR; SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.

## 0.2.0 features in source
- Key H opens supply station. Survival and Creative users can exchange rotten flesh; key is remappable.
- Trades: 24 -> steel ingot; 48 -> iron sword; 64 -> crossbow; 72 -> steel sword; 96 -> 4 steel ingots.
- Custom steel ingot and 600-durability steel sword. Recipe: 2 steel ingots + stick.
- Creative settings tab; server validates Creative + permission level 2.
- World SavedData settings: horde enabled, difficulty, size override, block breaking, block building, stone breach and noise awareness.
- Runner zombies: fast, 18 HP and no armor.
- Breacher zombies: later-game variant that attacks approved blocks faster.
- Horde Leaders: rare from night 12; 64 HP baseline, armored; shares target over 18-block radius.
- Heavy zombies stay at a 40 HP cap.
- Empty servers no longer consume that night's horde before players join.
- GUI settings row spacing fixed; command status includes world feature toggles.

## Build issue and fix
- CI #18 failed at HordeZombieLogic.java:191: requiredTicks was referenced before declaration in Breacher speed-up logic.
- Fixed by moving the multiplier after material-specific break duration is selected.
- CI #19 checks the first follow-up source (still contains the original ordering); CI #20 should check the fix. Confirm final status.
- CI #17 remains last fully verified JAR, version 0.1.4.

## Remaining checks
1. Confirm CI #20 passes and download new artifact.
2. Test H menu, screen buttons, trade count, partial/full inventory, and item models in game.
3. Test dedicated server startup and multiplayer packet handling.
4. Test Creative admin settings permissions and persistence across save/reload.
5. Test Runner/Breacher/Leader rates, attack balance, wall destruction and dirt climbing.
6. Test Village Reputation coexistence in a copied world.

## Build
- Java 17 / Gradle 8.8.
- gradle --no-daemon clean build.
- Expected build/libs/zombie_napliv-0.2.0.jar.
- Branch feature/zombie-horde-foundation; never push to main.
