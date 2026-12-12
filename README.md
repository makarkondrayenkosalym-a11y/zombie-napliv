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
- Variants include babies, armored zombies, rare diamond elites, heavy zombies (up to 40 HP), fast Runners, faster-breaching Breachers and rare armored Horde Leaders.
- Special variants display names over their heads: Бегун, Проломщик, Громила and Вожак орды.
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

Exchange rotten flesh on the server for:
- 24 flesh → 1 Steel Ingot
- 48 flesh → Iron Sword
- 64 flesh → Crossbow
- 72 flesh → Steel Sword
- 96 flesh → 4 Steel Ingots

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

JAR output: `build/libs/zombie_napliv-0.2.1.jar`.

## Testing notes

CI proves compilation and reobfuscation only. Test in a copy of the world first, especially exchange transactions, client/server GUI behavior, horde spawning, block damage and coexistence with Village Reputation.
