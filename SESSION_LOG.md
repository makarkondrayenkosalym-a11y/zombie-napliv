# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Active branch: feature/zombie-horde-foundation; keep main unchanged.
- Current source version: 0.2.1.
- Current branch head: 69b8eb40894891151b203dcbbc5b27a90e18ad67.

## Last fully verified release: 0.2.0
- CI #21 passed on commit 4a38c682fd149c394f2d6252178b93f40059f872.
- Artifact ID: 16617893053; JAR size: 61,594 bytes.
- JAR SHA-256: e1855e9bddeb7c3cd9e3d90fea888999ecf9646b727620528f129d0ba13de4e1.
- Extracted and inspected: classes for GUI, keybinds, network packets, steel items, models/lang/recipe, HordeManager and HordeZombieLogic are present.
- CI proves compile/reobfuscation/package only. It is not an in-game playtest.

## Current 0.2.1 changes
- CI #22 run ID 48977381007 checks first 0.2.1 commit 53c1c19b1ef440cea8e161153b688480509f48c3.
- CI #23 run ID 48977483191 checks current branch head 69b8eb40894891151b203dcbbc5b27a90e18ad67.
- Both CI runs were still in progress at last check. Do not treat 0.2.1 as build-verified until CI #23 passes.
- Horde arrival warning sent to nearby players with night number and actual spawned count; warning becomes more urgent from night 15.
- Runner, Breacher and Heavy display recognizable overhead names.
- Horde Leaders rally nearby horde members, share targets over 18 blocks and refresh a temporary Speed I aura.
- Aura only applies when the ally has no active speed effect, so it does not shorten or replace potion effects.
- Mod version is 0.2.1.

## 0.2.0 features verified by CI #21
- Key H opens supply station. Survival and Creative users can exchange rotten flesh; key is remappable.
- Trades: 24 -> steel ingot; 48 -> iron sword; 64 -> crossbow; 72 -> steel sword; 96 -> 4 steel ingots.
- Custom steel ingot and 600-durability steel sword. Recipe: 2 steel ingots + stick.
- Creative settings tab and server-validated setting packets.
- SavedData settings: horde enabled, difficulty, size override, block breaking, block building, stone breach and noise awareness.
- Singleplayer Creative owner can edit world settings without enabling cheats; dedicated-server players need operator permission.
- Runner zombies: fast, 18 HP and no armor.
- Breacher zombies: later-game variant that attacks approved blocks faster; multiplier applied after base duration initialization.
- Horde Leaders: rare from night 12; 64 HP baseline, armored; shares target over 18-block radius.
- Heavy zombies stay at a 40 HP cap.
- Empty servers do not consume that night's horde before players join.
- Removed unused duplicate HordeRangedAttackGoal class.

## Previous verified build and errors
- CI #17 passed version 0.1.4 on commit e13cb6ce7ceacc477f21778fc257060ada0b5d05; artifact ID 16616224682; JAR SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.
- CI #15/#16 failed due to missing Direction import. Restored in e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- CI #18 failed because requiredTicks was referenced before declaration. Fixed on commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #19 failed for the same earlier break-time ordering in commit 437d945; not current.
- CI #20 passed commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #21 passed commit 4a38c682fd149c394f2d6252178b93f40059f872.

## Remaining test tasks
1. Check CI #23 and repair any compile errors.
2. Download and inspect the 0.2.1 artifact after successful CI.
3. Test H menu, screen buttons, trade count, partial/full inventory, item models and recipe in game.
4. Test client and dedicated-server packet handling.
5. Test singleplayer-owner Creative controls without cheats; other LAN players denied; dedicated-server op allowed.
6. Test settings persistence across save/reload and horde behavior changes.
7. Test warning radius, Leader aura, Runner/Breacher/Heavy role rates, block destruction, dirt climbing and performance.
8. Test Village Reputation coexistence in a copied world.

## Build
- Java 17 / Gradle 8.8.
- gradle --no-daemon clean build.
- Expected output: build/libs/zombie_napliv-0.2.1.jar.
- Active branch feature/zombie-horde-foundation; never push to main.
