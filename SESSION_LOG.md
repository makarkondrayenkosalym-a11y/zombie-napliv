# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Active branch: feature/zombie-horde-foundation. Keep main unchanged.
- Current development version: 0.2.4.
- Starting branch head: dbf739472ee10c4146b53be32d64052e9fb71528.
- Feature commit: 9bec41b2651c72b9d4d658ee3443bd9b077fc5e3; follow-up hardening commit: 5df8355ce22b5a6506f10aff3f140f5319c28538.
- 0.2.4 purpose: independent manual Horde Strength level. Actual progression night is unchanged; 1..100 override controls horde count formula, zombie stats, specialist spawn thresholds and unlocks. 0 means Auto.

## 0.2.4 implementation
- SavedData: PowerOverride integer persisted under "PowerOverride"; 0=automatic, 1..100=manual.
- Effective level calculation: powerOverride>0 ? powerOverride : max(1,currentNight).
- HordeManager now calculates number of zombies from effective strength level, while it still stores and announces the actual world night separately.
- Each horde zombie is configured using effective strength level, so HP, speed, damage, armor probabilities, ranged weapons and special-role unlock/spawn chances follow the selected wave level.
- Existing fixed size override is still independent: if fixed count is set, that count wins for the number of entities, but strength still follows the selected level.
- Hub Creative Settings adds a numeric EditBox (1-100), Apply and Auto buttons.
- The Hub overview uses effective strength level to show unlocked variants and the next unlock.
- Server settings packet now carries the selected override and effective level; protocol version bumped from 2 to 3.
- Server checks Creative mode plus operator permission or singleplayer owner identity before accepting manual strength changes.
- Added /horde power <1-100|auto>; /horde status reports the effective power setting.
- Settings are stored per-world and saved through the existing SavedData.

## Expected example
- Actual world night = 1.
- Set Hub > Settings > Horde Strength = 10 > Apply.
- Next and subsequent hordes run as level 10: with default config and Normal difficulty, expected calculated size is 10 + (10-1)*3 = 37 zombies, unless the separate fixed-size override is enabled or spawn positions cannot be found.
- Zombies also use level-10 armor/variant/attribute probabilities. The world night counter still says 1.
- Press Auto to return to level matching the actual world night progression.

## 0.2.4 test checklist
1. Confirm GitHub Actions compiles, reobfuscates and uploads JAR.
2. On world night 1, set strength 10 in Creative Hub and check horde count is around 37 with default normal config; actual count can be lower if spawn spots are invalid.
3. Check zombie traits and unlocks follow strength 10 (e.g. iron armor and Spitter unlock threshold), not actual night 1.
4. Set Auto and ensure strength follows actual progression again.
5. Restart the world and confirm PowerOverride persists.
6. Test /horde power 10, /horde power auto and /horde status.
7. Confirm survival/non-operator users cannot change settings; Creative host/operator can.
8. Test interaction with existing fixed-size override (20/40/60) and difficulty multipliers.
9. Confirm multiplayer client/server protocol 3 mismatch is handled as expected; both participants should use the same build.
10. Check Hub EditBox and Apply/Auto row at GUI scales 2, 3 and 4.

## Latest fully verified artifact
- 0.2.4 JAR from Actions run #32 / run ID 48990550286; artifact ID 16624220001.
- File: zombie_napliv-0.2.4.jar; 74,180 bytes.
- SHA-256: b2988b2e3b2bc10d9c5bb0bf6dbe7e73d3fb801491a4ee7b199fb338de8c6793.
- CI #32 passed compilation, Forge reobfuscation and artifact upload; downloaded ZIP passed integrity test; JAR extracted and checked. No in-game testing was confirmed.

## Known earlier CI history
- 0.2.2 CI #27 failed due SoundEvents.NOTE_BLOCK_HAT passed as Holder<SoundEvent>; corrected in 0.2.3.
- First 0.2.3 commit f65be73 failed CI #28 due missing specialist constants and missing sound .value(); follow-up d6294c9 fixed both. CI #29 passed.
- Latest docs-only 0.2.3 commit dbf739472ee10c4146b53be32d64052e9fb71528 passed CI #30.

## Build
- Java 17 / Gradle 8.8.
- Command: gradle --no-daemon clean build.
- Expected output: build/libs/zombie_napliv-0.2.4.jar.
- Active branch only: feature/zombie-horde-foundation. Never push to main.
