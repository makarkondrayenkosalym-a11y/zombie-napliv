# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Active branch: feature/zombie-horde-foundation; keep main unchanged.
- Development version: 0.2.0.
- Current parent before this refinement commit: ce9089ec31660201aaac20008a712a284c84ed0e.

## Last verified release
- Version 0.1.4, CI #17 passed on commit e13cb6ce7ceacc477f21778fc257060ada0b5d05.
- Artifact ID 16616224682; 32,784 byte JAR; SHA-256 e50954614f82c7b861ee42f79cacb5a4bb7bc8d514dee01186b369d237c604f2.
- CI #18 validates first 0.2.0 implementation; later refinements create another run.

## 0.2.0 features currently in source
- Key H opens supply station. Survival and Creative users can exchange rotten flesh; key is remappable in Controls.
- Trades: 24 -> steel ingot; 48 -> iron sword; 64 -> crossbow; 72 -> steel sword; 96 -> 4 steel ingots.
- Custom steel ingot and 600-durability steel sword. Recipe: 2 steel ingots + stick.
- Creative tab for settings; server validates Creative + permission level 2.
- World SavedData settings: wave enabled, difficulty, size override, block breaking, block building, stone breach and noise awareness.
- Runner zombies: fast, 18 HP and no armor.
- Breacher zombies: later-game variant that attacks approved blocks faster.
- Horde Leaders: rare from night 12; 64 HP baseline, armored; shares target over 18-block radius.
- Heavy zombies stay at a 40 HP cap.
- Unused duplicate HordeRangedAttackGoal class removed.
- Empty servers no longer consume that night's horde before players join.
- GUI settings button spacing corrected; /horde status includes wood/building/stone/noise state.

## Latest refinements / checks
- HordeManager.onServerTick: skip wave trigger without online players; progression waits until someone joins.
- HordeNoiseTracker: run persistent SavedData lookup only every 10 ticks rather than each player tick.
- HordeControlScreen: separate progress text from setting buttons.
- HordeCommands: status includes wood/building/stone/noise state.
- Inspect the newest Actions run after this commit.

## Main remaining tasks
1. Verify newest CI, fix compile errors and download new artifact.
2. Launch on Forge 1.20.1 client. Test H menu, screen buttons, trade count and full inventory.
3. Test dedicated server startup and multiplayer packet handling.
4. Test Creative admin settings permissions and persistence across save/reload.
5. Test Runner/Breacher/Leader rates, attack balance, wall destruction and dirt climbing.
6. Test Village Reputation coexistence in a copied world.

## Build
- Java 17 / Gradle 8.8.
- gradle --no-daemon clean build.
- Expected build/libs/zombie_napliv-0.2.0.jar.
- Branch feature/zombie-horde-foundation; never push to main.
