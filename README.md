# Zombie Napliv

**Minecraft Forge 1.20.1 · Forge 47.2.0 · Java 17**

A cooperative zombie-siege survival mod. The horde grows night by night, reacts to player activity, attacks villages, breaks selected wooden defenses and builds limited dirt climbs.

## Compatibility

- No dependency on Village Reputation or other content mods.
- Uses vanilla Zombie entities, vanilla equipment/projectiles and Forge networking.
- Horde behavior applies only to zombies spawned by Zombie Napliv.
- No mixins, coremods, entity replacement or villager-class modifications.
- Install the same mod version on the server and every connecting client.

## Gameplay

- Saved nightly progression: default 10 zombies on night 1, +3 per night, maximum 60.
- Zombies gain speed, follow range, damage and health over time.
- Horde types include normal and armored zombies, heavy Gromilas, Runners, Breachers, Bombers, Screamers, Spitters, Hunters, Tanks and Leaders, plus ten new mutants.
- New roles: Leaper (jumps into combat), Frost (slows on hit), Acid (poisons at range), Medic (heals nearby horde members), Shieldbearer (high damage resistance), Pyro (fires burning arrows), Electric (short-range stun pulse), Shadow (brief invisibility), Flying Archer (hovers and shoots bows), and Berserker (rages at low health).
- Unlocks: Leaper night 6; Frost night 8; Acid night 9; Medic night 10; Shieldbearer night 11; Pyro night 12; Electric night 13; Shadow night 15; Flying Archer night 16; Berserker night 18.
- The Flying Archer is still a vanilla Zombie entity: it uses server-side no-gravity movement, keeps a controlled hover distance from its target, and attacks with ordinary arrows. No extra entity or animation dependency is required.
- Horde Leaders rally nearby horde members, share their target over a wider radius and give nearby fighters a short Speed I boost.
- A warning is sent to players near the village when a horde arrives; later-night assaults use a more urgent warning.
- Bow and crossbow zombies fire vanilla arrows. When TaCZ 1.20.1 is installed on both server and clients, additional horde gunners use real TaCZ pistols, SMGs, rifles, machine guns and rare miniguns; without TaCZ, the mod safely falls back to vanilla bows/crossbows.
- Zombies react to walking, sprinting, sneaking, combat and player projectiles.
- Nearby horde members share targets; zombies attack villagers as the default siege objective unless a recent player noise draws them away.
- Approved wooden blocks can be breached. At night 15+, Breachers, Tanks, Heavy zombies and Berserkers can deliberately break a safe whitelist of stone blocks faster; ordinary horde members only gain stone breaching at night 28+. Ores, obsidian, containers and bedrock are excluded.
- Limited dirt pillars help zombies climb blocked routes from night 3 onward.
- Block breaking and construction obey the vanilla `mobGriefing` gamerule.

## Supply station and controls

Press **H** by default to open the field supply station. Change the key in Options → Controls → Zombie Napliv. The station has separate tabs for equipment, armor, food, TaCZ weapons, ammunition, attachments and heavy weapons.

Earn personal coins for kills: every ordinary mob gives 1 coin, every zombie gives 3 coins, and stronger horde variants give 5–30 coins depending on role and night strength. The balance is saved to each player's data and survives death.

Every shop category uses coins. Example prices:
- 30 TACZ rounds → 100 coins
- Club → 35 coins; Iron Sword → 90 coins; Crossbow → 110 coins
- Full Iron Armor set → 650 coins
- TACZ pistols → 300–480 coins; SMGs/assault rifles → 550–720 coins
- Shotguns → 450–760 coins; machine gun M249 → 1,250 coins
- Sniper rifles → 500–1,400 coins
- Heavy TaCZ tab: M249, PKM, RPK, FN Evolys, M320, RPG-7 and minigun (2,200 coins)
- Food: bread, cooked meat, baked potatoes, carrots, salmon, pumpkin pies, golden carrots, honey bottles, stew and golden apples
- Ammunition also includes 4.6×30, .308 and 40 mm
- Optics, suppressors and extended magazines → 25–40 coins

Steel Sword can also be crafted from 2 Steel Ingots and a stick.

In Creative mode, the singleplayer world owner or a dedicated-server operator can open the Settings tab to change horde activation, difficulty, size, wood breaking, stone breaching, dirt building and noise reaction. Settings are saved in the world and synchronized by the server.

## Commands

Requires permission level 2:
- `/horde status`
- `/horde start`
- `/horde stop`
- `/horde reset`
- `/horde night <number>`
- `/horde size <number|auto>`
- `/horde difficulty <easy|normal|hard>`
- `/horde spawn`

## Build

Java 17 and Gradle 8.8:
```bash
gradle --no-daemon clean build
```

JAR output: `build/libs/zombie_napliv-0.2.9.jar`.

## Testing notes

CI proves compilation and reobfuscation only. Test in a copy of the world first, especially exchange transactions, client/server GUI behavior, horde spawning, block damage and coexistence with Village Reputation.
