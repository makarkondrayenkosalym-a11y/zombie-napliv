# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Active branch: feature/zombie-horde-foundation; keep main unchanged.
- Release/source version: 0.2.2 (development; build pending).
- Latest gameplay commit: 69b8eb40894891151b203dcbbc5b27a90e18ad67.
- Latest gameplay code commit: 69b8eb40894891151b203dcbbc5b27a90e18ad67. Commits after this SHA only update documentation and handoff logs; continue from the latest feature branch head.

## Latest fully verified artifact — 0.2.1
- CI #23 passed on gameplay commit 69b8eb40894891151b203dcbbc5b27a90e18ad67.
- CI #24 passed current branch head 3078f475fa58c04874864578b32babe1a92aeb56, with the same gameplay code and updated docs.
- Artifact ID: 16618400085; archive name: zombie-napliv-forge-1.20.1.
- JAR: zombie_napliv-0.2.1.jar; 62,514 bytes.
- JAR SHA-256: 15fa9b1170d50d9b94eeacb6e6c6578a74d62ae5b2a52a8850bd029ef60e193f.
- JAR extracted and inspected: manifest reports version 0.2.1; GUI classes, keybinds, network packets, steel items, models/lang/recipe and trade classes are present.
- CI proves compile, Forge reobfuscation and packaging only. No in-game survival playtest has yet been performed.

## 0.2.2 development changes
- Added rare TNT-carrying Bomber zombies from night 5; 50-tick fuse, sound/particle warning, 3.2-block mob explosion, obeys mobGriefing.
- Expanded rotten-flesh supply exchange from five to eight offers: 16 arrows for 20 flesh, shield for 56, iron axe for 80.
- Increased supply station panel height and added 8 trade rows.
- Build not yet verified; do not distribute a JAR until CI passes.

## 0.2.1 gameplay features
- Key H opens supply station. Survival and Creative users can exchange rotten flesh; key is remappable.
- Trades: 24 -> steel ingot; 48 -> iron sword; 64 -> crossbow; 72 -> steel sword; 96 -> 4 steel ingots.
- Custom steel ingot and 600-durability steel sword. Recipe: 2 steel ingots + stick.
- Creative settings tab; server verifies Creative mode and allows either a level-2 operator or the actual singleplayer world owner. Other non-op LAN players cannot change settings.
- World SavedData settings: horde enabled, difficulty, size override, block breaking, block building, stone breach, noise awareness.
- Runner zombies: fast, 18 HP and no armor; overhead name Бегун.
- Breacher zombies: later-game variant that attacks approved blocks faster; overhead name Проломщик.
- Heavy zombies stay at a 40 HP cap; overhead name Громила.
- Horde Leaders: rare from night 12; 64 HP baseline, armored; shares target over 18-block radius; overhead name Вожак орды.
- Leader gives nearby horde allies temporary Speed I and does not overwrite or shorten any currently active Speed effect.
- Horde arrival warning sent to nearby players with night number and actual spawned count; night 15+ warning is more urgent.
- Empty servers do not consume that night's horde before players join.
- Block breaking/building respect mobGriefing; ray-traced wall selection, wooden whitelist and rare stone from night 15 remain.
- Dirt building: night 3 one block; night 7 two; night 10 three; night 15 four.
- No direct dependency on Village Reputation; vanilla Zombie and Villager entities only.
- Removed unused duplicate HordeRangedAttackGoal class.

## Build and error history
- CI #22 passed the first 0.2.1 commit 53c1c19b1ef440cea8e161153b688480509f48c3.
- CI #23 passed the final gameplay update 69b8eb40894891151b203dcbbc5b27a90e18ad67.
- CI #24 passed branch head 3078f475fa58c04874864578b32babe1a92aeb56 (docs update only).
- CI #20 passed earlier 0.2.0 source commit 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #21 passed the singleplayer owner permissions commit 4a38c682fd149c394f2d6252178b93f40059f872.
- CI #18 failed because requiredTicks was referenced before declaration; fixed in 5e639b58bd341a1e997250c1c9ddfbf0e471437c.
- CI #15/#16 failed because Direction import was removed while dirt climbing still referenced it; restored in e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- Older CI #1–#3 failed due wrong Heightmap import; fixed in c0e035eacac56091cd8761ee04f0bde57d55997a.

## 0.2.2 test checklist
1. Confirm Bomber spawns rarely from night 5 onward and visibly holds TNT.
2. Verify it only primes when close to a valid target; observe 50-tick warning fuse and explosion.
3. Test mobGriefing=true and false: block damage must follow the gamerule.
4. Check bomber explosion damage against player, villagers and nearby horde members; rebalance if too lethal.
5. Open H supply station and confirm all 8 rows fit at common GUI scales.
6. Test each new trade, insufficient flesh, full inventory and multiplayer server validation.

## Next in-game test checklist
1. Copy your world before testing and install the same 0.2.1 JAR on every client and the server.
2. Test H key, all five trade prices, insufficient flesh, partial inventory and full inventory.
3. Test Steel Sword crafting and item models/textures.
4. Test singleplayer Creative owner settings without cheats; test other LAN player denied; test dedicated-server operator allowed.
5. Reload world and verify settings persist.
6. Test horde warning, progression, Leader aura, Runner/Breacher/Heavy roles, ranged fire, target sharing, wall breaking, dirt building and mobGriefing.
7. Test Village Reputation coexistence and FPS in a copied world.
8. Collect latest.log and gameplay observations before balancing further.

## Build
- Java 17 / Gradle 8.8.
- gradle --no-daemon clean build.
- Expected output: build/libs/zombie_napliv-0.2.1.jar.
- Active branch feature/zombie-horde-foundation; never push to main.
