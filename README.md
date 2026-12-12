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
- Variants include babies, armored zombies, rare diamond elites, heavy zombies, fast Runners, faster-breaching Breachers, Hunters, Tanks and rare armored Horde Leaders.
- Special variants display names over their heads: Бегун, Проломщик, Громила, Охотник, Танк and Вожак орды.
- Hunters unlock from night 9: fast, hard-hitting pursuers. Tanks unlock from night 14: very slow, heavily armored zombies with up to 88 HP (and diamond armor from night 30).
- Horde Leaders rally nearby horde members, share their target over a wider radius and give nearby fighters a short Speed I boost.
- A warning is sent to players near the village when a horde arrives; later-night assaults use a more urgent warning.
- Bow and crossbow zombies fire vanilla arrows.
- Zombies react to walking, sprinting, sneaking, combat and player projectiles.
- Nearby horde members share targets; zombies attack villagers as the default siege objective unless a recent player noise draws them away.
- Approved wooden blocks can be breached; very rare stone breaching begins at night 15.
- Limited dirt pillars help zombies climb blocked routes from night 3 onward.
- Block breaking and construction obey the vanilla `mobGriefing` gamerule.

## Supply station and controls

Press **H** by default to open the field supply station. Change the key in Options → Controls → Zombie Napliv.

Earn personal coins for kills: every ordinary mob gives 1 coin, every zombie gives 3 coins, and stronger horde variants give 5–30 coins depending on role and night strength. The balance is saved to each player's data and survives death.

Every shop category uses coins. Example prices:
- 30 TACZ rounds → 100 coins
- Club → 35 coins; Iron Sword → 90 coins; Crossbow → 110 coins
- Full Iron Armor set → 650 coins
- TACZ pistols → 300–360 coins; assault rifles → 620–700 coins
- TACZ sniper rifles → 500–950 coins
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

JAR output: `build/libs/zombie_napliv-0.2.8.jar`.

## Testing notes

CI proves compilation and reobfuscation only. Test in a copy of the world first, especially exchange transactions, client/server GUI behavior, horde spawning, block damage and coexistence with Village Reputation.
