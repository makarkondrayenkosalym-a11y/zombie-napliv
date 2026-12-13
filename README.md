# Zombie Napliv

**Minecraft Forge 1.20.1 · Forge 47.2.0 · Java 17**

A cooperative zombie-siege survival mod. The horde grows night by night, reacts to player activity, attacks villages, breaks selected wooden defenses and builds limited dirt climbs.

## Compatibility

- No dependency on Village Reputation or other content mods.
- Uses vanilla Zombie, Skeleton, Stray, Wither Skeleton and Giant entities, vanilla equipment/projectiles and Forge networking.
- Horde behavior applies only to mobs spawned by Zombie Napliv.
- No mixins, coremods, entity replacement or villager-class modifications.
- Install the same mod version on the server and every connecting client.

## Gameplay

- Saved nightly progression: default 10 zombies on night 1, +3 per night, maximum 60.
- Zombies gain speed, follow range, damage and health over time. Tanks grow to several hundred health, while large Gromila brutes use the giant model and a heavy stomp.
- Horde types include normal and armored zombies, small fast infected, heavy Gromilas, giant Gromila brutes, Runners, Breachers, Bombers, Screamers, Spitters, Hunters, Tanks, Leaders, ten mutant roles, Cadavers and the Plague Carrier. Skeleton archers, Strays and Wither Skeleton knights also join the later waves. Cadavers, Frost zombies, Berserkers, Shadows and Plague Carriers receive subtle vanilla-style skin tints on clients.
- New roles: Leaper (jumps into combat), Frost (slows on hit), Acid (poisons at range), Medic (heals nearby horde members), Shieldbearer (high damage resistance), Pyro (fires burning arrows), Electric (short-range stun pulse), Shadow (brief invisibility), Flying Archer (hovers and shoots bows), Berserker (rages at low health) and Plague Carrier (infects players with Hunger and Weakness).
- Unlocks: Leaper night 6; Frost night 8; Acid night 9; Medic night 10; Shieldbearer night 11; Pyro and Cadaver night 12; Electric night 13; Shadow night 15; Flying Archer night 16; Berserker night 18; Plague Carrier night 24.
- The Flying Archer is still a vanilla Zombie entity: it uses server-side no-gravity movement, keeps a controlled hover distance from its target, and attacks with ordinary arrows. No extra entity or animation dependency is required. Cadavers are slow, durable infected that emit visible spores and release a short-range Poison cloud when killed. Plague Carriers unlock at wave 24; their melee hits can briefly inflict Hunger and Weakness, so keep distance and watch their green spore particles.
- The Horde Hub tracks 37 unlocks, including post-century boss milestones at waves 120, 140, 160 and 180.
- Every twentieth wave adds a unique giant siege enemy. Wave 20 brings a Giant Tank, waves 40–80 escalate its armor and health, and wave 100 introduces the 2,400-health Colossus with a heavy area stomp. After wave 100 the bosses continue evolving: Titan of the Swarm (120), Hive Colossus (140), Swarm Archon (160) and Prime Colossus (180+), with rising health, damage, speed and armor. Regular horde zombies, giant brutes and skeletons also keep gaining health/damage after 100; late waves contain more skeletons and a higher share of Wither Skeleton knights. Automatic mode now uses the unbounded current world wave for mob stats, while manual strength overrides still work; milestone bosses follow the actual world night. Late-game scaling therefore no longer freezes at level 100.
- Horde Leaders rally nearby horde members, share their target over a wider radius and give nearby fighters a short Speed I boost.
- A warning is sent to players near the village when a horde arrives; later-night assaults use a more urgent warning.
- Bow and crossbow zombies fire vanilla arrows. When TaCZ 1.20.1 is installed on both server and clients, later-wave gunners use real TaCZ pistols, SMGs, rifles, shotguns, sniper rifles, machine guns and rare miniguns; without TaCZ, the mod safely falls back to vanilla bows/crossbows.
- Zombies react to walking, sprinting, sneaking, combat and player projectiles.
- Nearby horde members share targets; zombies attack villagers as the default siege objective unless a recent player noise draws them away.
- Approved wooden blocks can be breached. At night 15+, Breachers, Tanks, Heavy zombies and Berserkers can deliberately break a safe whitelist of stone blocks faster; ordinary horde members only gain stone breaching at night 28+. Ores, obsidian, containers and bedrock are excluded.
- Limited dirt pillars help zombies climb blocked routes from night 3 onward.
- Block breaking and construction obey the vanilla `mobGriefing` gamerule.

## Supply station and controls

Press **H** by default to open the field supply station. Change the key in Options → Controls → Zombie Napliv. The station has separate tabs for equipment, armor, food, TaCZ weapons, ammunition, attachments, heavy weapons and permanent survivor upgrades.

Earn personal coins for kills. Rewards now depend on the creature and the wave:
- Cow, pig, sheep, chicken or rabbit → 2 coins
- Villager or wandering trader → 3 coins
- Pillager → 6 coins; Vindicator → 8; Evoker → 14; Ravager → 25
- Ordinary horde zombie starts at 3 coins and gains +1 every five waves.
- Wave 20 Tank or milestone Giant → 85 coins; later Tanks and giants pay more. The wave-100 Colossus pays 1,000 coins.

At the end of each successfully started horde night, every online non-spectator player receives a separate survival reward: **wave number × 10 coins** (wave 1 = 10, wave 10 = 100, wave 100 = 1,000). The reward is issued once, is saved against duplicate payouts, and is still granted when players sleep through the remaining night. Kill-bounty perks do not multiply this fixed wave reward. Completing waves 1–100 grants 50,500 coins in total from wave rewards alone.

The H shop has separate tabs for Pistols, SMGs, Rifles, Shotguns, Snipers, Machine Guns and Heavy Weapons, alongside Equipment, Armor, Food, Ammo, Attachments and permanent Survivor Upgrades. Weapon names include their class—for example, “Glock 17 (пистолет)” and “M4A1 (штурмовая винтовка)”—so the purpose of each gun is clear.
- Club → 20 coins; Iron Sword → 90 coins; Crossbow → 110 coins; Baseball Bat → 240 coins (knocks undead away)
- Armor sets: leather → 220 coins; chainmail → 480; iron → 900; diamond → 2,200.
- Machine Guns: M249 → 1,850 coins; RPK → 2,200; PKM → 2,600; FN Evolys → 2,400.
- Heavy Weapons: Minigun → 3,500 coins; M320 → 1,900; RPG-7 → 2,500.
- Food includes bread, cooked meat, baked potatoes, carrots, salmon, pumpkin pies, golden carrots, honey bottles, stew and golden apples.
- Ammunition includes 4.6×30, .308 and 40 mm; optics, suppressors and extended magazines remain inexpensive.

The mod also includes more than 20 server-awarded advancements: first kill, Gromila/Tank/giant/Colossus kills, skeleton variants, gunner kills, 100/500 kills, coin milestones, first purchase and wave 5/10/20/50/100.

Steel Sword can also be crafted from 2 Steel Ingots and a stick.

### Survivor equipment (0.4.0) and Cadaver update (0.4.1)

- **Riot Shield** — 600 durability and the normal Minecraft shield block mechanic. It blocks frontal attacks and projectiles; craft it by reinforcing a regular shield with iron.
- **Chainsaw** — a fast axe-like melee tool with 520 durability. It can cut wood and deals +2 damage to undead enemies. It is intentionally not an instant-kill weapon.
- **Field Medkit** — restores 7 health points and removes Poison, Wither and Slowness. It is consumed on use, has a 5-second cooldown, and cannot be wasted at full health when no listed debuff is active.
- **Baseball Bat** — a custom 3D wooden melee weapon with 420 durability. It deals modest damage but knocks undead enemies back to create breathing room; craft it from spruce planks and a stick or buy it from the Equipment tab.

The shield, chainsaw, medkit and baseball bat are available from the Equipment tab. The baseball bat has its own 3D model and crafting recipe. No extra library or TaCZ installation is required.

### Survivor upgrades (0.5.0–0.7.0)

Buy permanent upgrades with coins in the new **Улучшения** shop tab. They are saved to the player and survive death and relog:
- **Полевой медик** — wave 5, 280 coins: medkits heal +3 HP.
- **Собиратель** — wave 10, 900 coins: +20% coins from kills.
- **Усиленный жилет** — wave 20, 2,400 coins: −10% incoming damage.
- **Адреналин** — wave 35, 4,500 coins: horde kills grant brief Speed I.
- **Второе дыхание** — wave 50, 8,500 coins: cancels one lethal hit; recharges after 10 minutes.
- **Тактический рывок** — wave 60, 11,500 coins: horde kills grant brief Speed II (8-second cooldown).
- **Боевые рефлексы** — wave 75, 14,500 coins: when a hit would drop health to 50% or lower, grants Resistance I for 4 seconds (30-second cooldown).
- **Кровавая жатва** — wave 90, 18,500 coins: horde kills restore 2 HP (5-second cooldown).
- **Полевой хирург** — wave 100, 22,000 coins: medkits heal +4 HP and have a 3-second cooldown; stacks with Field Medic.
- **Штурмовая подготовка** — wave 110, 28,000 coins: +15% damage against horde enemies.
- **Ветеран снабжения** — wave 125, 32,000 coins: an additional +20% coins from kills; stacks with Scavenger for +40% total.
- **Крепкое сердце** — wave 130, 32,000 coins: +4 maximum health (two extra hearts).
- **Броня ветерана** — wave 150, 40,000 coins: an additional −8% incoming damage; stacks with Reinforced Vest for −18% total.

All perks are one-time purchases saved per player across death and relog. Unlocks use the real world progression wave rather than the temporary 1–100 horde-strength override. The shop validates ownership, unlocks and coin payment on the server.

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

JAR output: `build/libs/zombie_napliv-0.7.0.jar`.

## Performance and visual safeguards (0.4.2)

- A player cluster has a maximum of 48 active Zombie Napliv-tagged mobs in its 96-block horizontal radius. At capacity, reinforcement spawning waits instead of piling up more entities.
- AI neighborhood work is staggered across entity IDs: noise/target scans, ally coordination and block-breach checks no longer all run for every zombie on the same tick.
- Cadaver, Frost, Berserker and Shadow skin variants are generated from the built-in vanilla zombie texture at client startup. Only green skin pixels are recolored; clothing and the original UV atlas are preserved. No server renderer classes are loaded.

## Testing notes

CI proves compilation and reobfuscation only. Test in a copy of the world first, especially exchange transactions, client/server GUI behavior, horde spawning, block damage and coexistence with Village Reputation.
