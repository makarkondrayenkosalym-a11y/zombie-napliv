# Zombie Napliv

**Minecraft Forge 1.20.1 · Forge 47.2.0 · Java 17**

A cooperative zombie-siege survival mod. The horde escalates night by night, tracks player activity, attacks villages, and gradually learns to breach wooden defenses and build short dirt climbs.

## Compatibility

- No dependency on Village Reputation or on any other content mod.
- Uses vanilla Zombie entities, vanilla equipment, vanilla arrows, and server-side Forge events.
- Horde behavior is applied only to zombies spawned by Zombie Napliv. Ordinary zombies from other mods are not rewritten.
- No mixins, coremods, entity replacement, or changes to villager classes.
- Designed for dedicated servers and LAN multiplayer. Install the same mod version on the server and connecting clients.

## Current gameplay

- The first night begins the saved horde progression automatically.
- Default horde: 10 zombies on night 1, +3 per night, maximum 60.
- Zombies gain movement speed, follow range, attack damage, and health gradually.
- Baby zombies, armor variants, heavy zombies (up to 40 HP), bow users, and crossbow users appear increasingly often.
- Iron equipment becomes common in later nights; diamond-equipped elites are rare.
- Ranged zombies fire real vanilla arrows.
- Horde zombies can react to footsteps, sprinting, sneaking, player-caused damage, and player-owned projectiles. Sneaking is quieter than walking or sprinting.
- Nearby horde zombies can share targets and focus on the same threat.
- Zombies can break a small whitelist of wooden blocks. They do not mine containers, machines, or arbitrary building blocks.
- From night 15, a very rare stone-breach attempt is allowed. Stone takes much longer than wood.
- From night 3, zombies can build a limited dirt pillar while jumping into a blocked route. The height limit increases over time.
- Horde state (night, enabled state, difficulty, and size override) is stored in world SavedData.

## Commands

Commands require permission level 2 (operator / cheats):

| Command | Effect |
|---|---|
| `/horde status` | Show progression and current settings |
| `/horde start` | Enable automatic nightly hordes |
| `/horde stop` | Disable automatic nightly hordes |
| `/horde reset` | Reset night progression |
| `/horde night <number>` | Set the current progression night |
| `/horde size <number>` | Set a fixed horde size (1–100) |
| `/horde size auto` | Return to automatic scaling |
| `/horde difficulty <easy|normal|hard>` | Change the horde strength multiplier |
| `/horde spawn` | Spawn a test horde near the command sender |

## Configuration

After the first launch, edit `config/zombie_napliv-common.toml`.

Important settings include automatic progression, base horde size, growth per night, maximum horde size, spawn distance, block breaking, stone breaching, block building, and noise reactions.

## Build

Requires Java 17 and Gradle 8.8.

```bash
gradle --no-daemon clean build
```

The distributable mod is produced in `build/libs/zombie_napliv-0.1.4.jar`.

GitHub Actions builds the project on pushes and pull requests and publishes the compiled JAR as a workflow artifact.

## Compatibility and safety notes

Block destruction is intentionally allow-listed and can be disabled. Chests, barrels, furnaces, machines, command blocks, portals, bedrock, obsidian, and arbitrary modded blocks are not valid targets. Building uses a small number of dirt blocks and is height-limited. Test in a copy of the world before using the mod in a long-running survival save.
