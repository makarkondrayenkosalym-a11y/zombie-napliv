# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Active branch: feature/zombie-horde-foundation; keep main unchanged.
- Development version: 0.2.0.
- Parent before permission refinement: 5e639b58bd341a1e997250c1c9ddfbf0e471437c.

## Last verified release
- Version 0.1.4, CI #17 passed on commit e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- Artifact ID 16616224682; 32,784 byte JAR; SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.

## 0.2.0 features
- Key H opens supply station. Survival and Creative users can exchange rotten flesh; key is remappable.
- Trades: 24 -> steel ingot; 48 -> iron sword; 64 -> crossbow; 72 -> steel sword; 96 -> 4 steel ingots.
- Custom steel ingot and 600-durability steel sword. Recipe: 2 steel ingots + stick.
- Creative settings tab and server-validated setting packets.
- SavedData settings: horde enabled, difficulty, size override, block breaking, block building, stone breach and noise awareness.
- Runner zombies: fast, 18 HP and no armor.
- Breacher zombies: later-game variant that attacks approved blocks faster; multiplier now calculated after base break duration is initialized.
- Horde Leaders: rare from night 12; 64 HP baseline, armored; shares target over 18-block radius.
- Heavy zombies stay at a 40 HP cap.
- Empty servers do not consume that night's horde before players join.

## Latest permission refinement
- Settings packet now requires Creative mode plus either operator permission level 2 or the actual singleplayer world owner identity. It does not allow other LAN players to edit world settings.
- This should let the singleplayer Creative owner use the settings GUI even if cheats are disabled.
- Method verified against Forge 1.20.1 / Forge 47.2.0 Javadocs: MinecraftServer.isSingleplayerOwner(GameProfile).

## Build status / errors
- CI #17 is last successful full artifact (0.1.4).
- CI #18 failed: requiredTicks referenced before declaration in Breacher block-breaking logic. Fixed on current branch in commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #19 checks older commit 437d945 and carries the same earlier failure.
- CI #20 checks the break-time fix (still in progress at last look).
- Permission refinement commit will produce another CI run; verify that final run before issuing a 0.2.0 JAR.

## Remaining test tasks
1. Confirm latest CI passes and download 0.2.0 JAR.
2. Test H menu, screen buttons, trade count, partial/full inventory, item models and recipe in game.
3. Test dedicated server startup and multiplayer packet handling.
4. Test singleplayer-owner Creative controls without cheats; test other LAN player denied; test dedicated-server op allowed.
5. Test settings persistence across save/reload and horde behavior changes.
6. Test Runner/Breacher/Leader rates, attack balance, wall destruction and dirt climbing.
7. Test Village Reputation coexistence in a copied world.

## Build
- Java 17 / Gradle 8.8.
- gradle --no-daemon clean build.
- Expected build/libs/zombie_napliv-0.2.0.jar.
- Active branch feature/zombie-horde-foundation; never push to main.
