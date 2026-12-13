# Zombie Napliv

**Minecraft Forge 1.20.1 · Forge 47.2.0 · Java 17**

A cooperative zombie-siege survival mod. The horde grows night by night, reacts to player activity, attacks villages, breaks selected wooden defenses and builds limited dirt climbs.

## Manual strength and shop unlocks (0.8.7)

- The selected manual horde strength is also the shop/perk unlock tier. For example, manual strength 100 unlocks Phoenix Medkit (35), Sledgehammer (25), Titan armor (50) and all other offers/perks requiring level 100 or lower even if the actual world progression is still on night 1.
- Auto mode uses the real world night for unlocks. Changing manual strength does not advance the saved night or grant extra survival payouts.
- Client and server must use matching 0.8.7 builds (network protocol 6); older protocol-5 servers are rejected instead of silently checking purchases against old unlock logic.

## Compatibility

- No dependency on Village Reputation or other content mods.
- Uses vanilla Zombie, Skeleton, Stray, Wither Skeleton and Giant entities, vanilla equipment/projectiles and Forge networking.
- Horde behavior applies only to mobs spawned by Zombie Napliv.
- No mixins, coremods, entity replacement or villager-class modifications.
- Install the same mod version on the server and every connecting client.

## Gameplay

- Saved nightly progression: default 10 zombies on night 1, +3 per night, maximum 60.
- Zombies gain speed, follow range, damage and health over time. Tanks grow to several hundred health, while large Gromila brutes use the giant model and a heavy stomp.
- Horde types include normal and armored zombies, small fast infected, heavy Gromilas, giant Gromila brutes, Runners, Breachers, Bombers, Screamers, Spitters, Hunters, Tanks, Leaders, the existing mutant roles, Cadavers, the Plague Carrier and the Shockwave Brute. From horde level 20, twenty additional mutant classes begin unlocking in four-level steps through level 96. Skeleton archers, Strays and Wither Skeleton knights also join the later waves.
- New roles: Leaper (jumps into combat), Frost (slows on hit), Acid (poisons at range), Medic (heals nearby horde members), Shieldbearer (high damage resistance), Pyro (fires burning arrows), Electric (short-range stun pulse), Shadow (brief invisibility), Flying Archer (hovers and shoots bows), Berserker (rages at low health), Plague Carrier (infects players with Hunger and Weakness) and Shockwave Brute (telegraphs a ground slam, then launches a block-safe area shockwave).
- Unlocks: Leaper night 6; Frost night 8; Acid night 9; Medic night 10; Shieldbearer night 11; Pyro and Cadaver night 12; Electric night 13; Shadow night 15; Flying Archer night 16; Berserker night 18; Plague Carrier night 24; Shockwave Brute night 30.
- The Flying Archer is still a vanilla Zombie entity: it uses server-side no-gravity movement, keeps a controlled hover distance from its target, and attacks with ordinary arrows. No extra entity or animation dependency is required. Cadavers are slow, durable infected that emit visible spores and release a short-range Poison cloud when killed. Plague Carriers unlock at wave 24; their melee hits can briefly inflict Hunger and Weakness, so keep distance and watch their green spore particles.
- The Horde Hub tracks 58 unlocks, including the twenty new mutant classes, the Shockwave Brute and post-century boss milestones at waves 120, 140, 160 and 180.
- Every twentieth wave adds a unique giant siege enemy. Wave 20 brings a Giant Tank, waves 40–80 escalate its armor and health, and wave 100 introduces the 2,400-health Colossus with a heavy area stomp. After wave 100 the bosses continue evolving: Titan of the Swarm (120), Hive Colossus (140), Swarm Archon (160) and Prime Colossus (180+), with rising health, damage, speed and armor. Regular horde zombies, giant brutes and skeletons also keep gaining health/damage after 100; late waves contain more skeletons and a higher share of Wither Skeleton knights. Automatic mode now uses the unbounded current world wave for mob stats, while manual strength overrides still work; milestone bosses follow the actual world night. Late-game scaling therefore no longer freezes at level 100.
- Horde Leaders rally nearby horde members, share their target over a wider radius and give nearby fighters a short Speed I boost.
- Abandoned horde mobs are cleaned up after five minutes only when no player is within 48 blocks and the mob has no living target. Active village attacks and nearby fights are preserved.
- TaCZ gunner API methods are resolved lazily and cached; retarget scans are staggered every 20 ticks rather than every 10 to reduce repeated spatial queries during large late-game sieges.
- A warning is sent to players near the village when a horde arrives; later-night assaults use a more urgent warning.
- Bow and crossbow zombies fire stronger wave-scaled vanilla arrows. From wave 50 each large horde guarantees a small armed squad; visible players are prioritized as targets. When TaCZ 1.20.1 is installed on both server and clients, most of that squad uses real TaCZ pistols, SMGs, rifles, shotguns, sniper rifles and machine guns; without TaCZ, the mod safely falls back to bows/crossbows.
- Zombies react to walking, sprinting, sneaking, combat and player projectiles.
- Nearby horde members share targets; zombies attack villagers as the default siege objective unless a recent player noise draws them away.
- Approved wooden blocks can be breached, and demolition speeds up after horde level 20. From level 20 even ordinary infected can slowly break the safe stone whitelist; Breachers, Tanks, Heavy zombies and Berserkers do it faster. Ores, obsidian, containers, bedrock and iron fortification blocks are excluded. Iron blocks, bars and doors can be purchased as village defenses.
- Limited dirt pillars help zombies climb blocked routes from night 3 onward.
- Block breaking and construction obey the vanilla `mobGriefing` gamerule.

## Combat presentation (0.8.6)

- Special infected now have low-frequency role auras: electric sparks, frost flakes, acid wisps, medic glimmers, shield sparks, shadow motes, berserker anger particles and other readable cues. Effects are staggered per entity and do not change mob stats.
- Frost, Electric and Pyro attacks have distinct hit feedback; Shieldbearers show a brief block spark when absorbing damage.
- Horde kills now have a small coin-like particle/sound cue, stronger elite-kill feedback and a separate boss takedown celebration. Final-boss giants also carry a subtle soul-flame aura and a heavier, more visible stomp impact.
- The first horde of a night has one warning horn and a short ash cue near the village. Reinforcement groups intentionally do not repeat the horn.

## Siege and survivor upgrades (0.8.8)

- Twenty extra mutants unlock progressively from horde level 20 to 96. Their roles include a close-range Stunner, toxic/fire/shock/napalm spitters, Frost Nova, Volt Pouncer, Webber, Leech, Blinder, Smoker, Acid Claw, Plague Brute, Shield Crusher, Siren, Rift Stalker, Acid Bloater, Disruptor, Siege Bomber and War Howler.
- Fireball and concussive spit projectiles detonate on impact. Explosions damage and apply burning/stun effects to nearby players, but are entity-only and never destroy blocks.
- Stuns are cooldown-gated per mutant (roughly 11–13 seconds) and have short durations, so the player is not locked in place continuously.
- After level 20 zombies become more effective at breaking wood and can slowly breach a safe stone whitelist. Specialist breachers are faster. Iron blocks, iron bars and iron doors are not on the horde's break whitelist.
- The Equipment shop sells 32 iron bars for 650 coins, 8 iron blocks for 1,500 coins and 4 iron doors for 1,100 coins. These are intended as defensive building materials.
- The M134 Minigun now costs **5,000 coins** and unlocks at horde level **75** in Auto progression, instead of being an early heavy-weapon purchase.
- New Survivor Perks: Extra Hearts (+4 max HP / two hearts, 4,500 coins at level 25) and Field Regeneration (Regeneration I for 4 seconds after a horde kill, 12-second cooldown; 6,500 coins at level 45).

## Supply station and controls

Press **H** by default to open the field supply station. Change the key in Options → Controls → Zombie Napliv. The station has separate tabs for equipment, armor, food, TaCZ weapons, ammunition, attachments, heavy weapons and permanent survivor upgrades.

Earn personal coins for kills. Rewards now depend on the creature and the wave:
- Cow, pig, sheep, chicken or rabbit → 2 coins
- Villager or wandering trader → 3 coins
- Pillager → 6 coins; Vindicator → 8; Evoker → 14; Ravager → 25
- Ordinary horde zombie starts at 3 coins and gains +1 every five horde levels, plus a universal kill bonus of +1 coin per four horde levels. That means an ordinary infected pays 3 at level 1, 25 at level 50, 48 at level 100, 93 at level 200 and 138 at level 300. The same +level/4 bonus applies to every special horde enemy, before Survivor Perks coin multipliers; passive mobs and unrelated vanilla enemies are unchanged.
- Wave 20 Tank or milestone Giant → 85 coins; later Tanks and giants pay more. The wave-100 Colossus pays 1,000 coins.

At the end of each successfully started horde night, every online non-spectator player receives a separate survival reward. Waves 1–50 pay **wave × 10 coins**. After wave 50, the reward accelerates using **500 + 20d + d²/5**, where **d = wave − 50**. Examples: wave 1 = 10, wave 10 = 100, wave 50 = 500, wave 51 = 520, wave 100 = 2,000, wave 150 = 4,500, wave 200 = 8,000 and wave 300 = 18,000 coins. The reward is issued once per successfully completed night, saved against duplicate payouts, and still granted when players sleep through the remaining night. Kill-bounty perks do not multiply this fixed wave reward. Completing waves 1–100 grants 71,835 coins in total from survival rewards alone.

The H shop has separate tabs for Pistols, SMGs, Rifles, Shotguns, Snipers, Machine Guns and Heavy Weapons, alongside Equipment, Armor, Food, Ammo, Attachments and permanent Survivor Upgrades. Weapon names include their class—for example, “Glock 17 (пистолет)” and “M4A1 (штурмовая винтовка)”—so the purpose of each gun is clear.
- Club → 20 coins; Iron Sword → 90 coins; Crossbow → 110 coins; Baseball Bat → 100 coins; Machete → 200 coins.
- Sledgehammer → 950 coins (unlocks at horde level 25); its block-safe shockwave hits nearby enemies and knocks them back.
- Chainsaw → 850 coins; hold right-click to engage its saw and deal repeated close-range hits.
- Phoenix Medkit → 900 coins (unlocks at horde level 35); distinct gold-and-white rescue case, fully heals, cleanses common debuffs and grants Resistance, Regeneration II and Absorption II.
- Scout Goggles → 250 coins (unlocks at horde level 5); right-click to outline hostile mobs through walls within 48 blocks for 10 seconds. Reusable, with a 30-second cooldown.
- Armor sets: leather → 220 coins; chainmail → 480; iron → 900; diamond → 2,200; Titan netherite set → 18,000 coins (unlocks at horde level 50).
- Machine Guns: M249 → 1,850 coins; RPK → 2,200; PKM → 2,600; FN Evolys → 2,400.
- Heavy Weapons: Minigun → 5,000 coins (unlocks at horde level 75); M320 → 1,900; RPG-7 → 2,500.
- Food includes bread, cooked meat, baked potatoes, carrots, salmon, pumpkin pies, golden carrots, honey bottles, stew and golden apples.
- Ammunition includes 4.6×30, .308 and 40 mm; optics, suppressors and extended magazines remain inexpensive.

The mod also includes more than 20 server-awarded advancements: first kill, Gromila/Tank/giant/Colossus kills, skeleton variants, gunner kills, 100/500 kills, coin milestones, first purchase and wave 5/10/20/50/100.

Steel Sword can also be crafted from 2 Steel Ingots and a stick.

### Survivor equipment (0.4.0–0.8.2)

- **Riot Shield** — 600 durability and the normal Minecraft shield block mechanic. It blocks frontal attacks and projectiles; craft it by reinforcing a regular shield with iron.
- **Chainsaw** — a custom 3D saw with 650 durability. Hold right-click to engage the chain; while running, it deals repeated close-range damage every 8 ticks rather than behaving like a normal sword.
- **Field Medkit** — the standard white-and-green kit. Restores 7 health points (before perk bonuses) and removes Poison, Wither and Slowness. It is consumed on use and cannot be wasted at full health when no listed debuff is active.
- **Phoenix Medkit** — a separate gold-and-white rescue case with a flame marker. Restores the player to full health, clears several dangerous effects and fire, grants Resistance I, Regeneration II and Absorption II. One-use item with a 60-second cooldown.
- **Scout Goggles** — reusable 3D tactical scanner. Right-click highlights all nearby hostile `Enemy` mobs (zombies, skeletons, creepers, pillagers and compatible modded enemies) through walls within 48 blocks for 10 seconds. The scanner has a 30-second cooldown and does not damage or slow targets.
- **Sledgehammer** — heavy 3D melee weapon with a telegraphed area shockwave. It damages and knocks back nearby enemies; it never creates a world explosion or breaks blocks.
- **Titan Armor** — a late-game enchanted netherite set available from wave 50. Each piece adds +2 armor and +1 toughness on top of netherite values (+8 armor / +4 toughness for the full set), with Protection IV, Unbreaking III and Mending.
- **Baseball Bat** — a custom 3D wooden melee weapon with 420 durability. It deals modest damage but knocks undead enemies back to create breathing room; craft it from spruce planks and a stick or buy it from the Equipment tab.

The shield, chainsaw, medkit and baseball bat are available from the Equipment tab. The baseball bat has its own 3D model and crafting recipe. No extra library or TaCZ installation is required.

### Survivor upgrades (0.5.0–0.8.2)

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
- **Бесконечный боезапас** — wave 50, 10,000 coins: grants a universal TaCZ creative ammo box with unlimited reserve ammunition. Normal magazine capacity, reload animation and reload time remain; requires TaCZ on the server and client.
- **Запас здоровья** — wave 25, 4,500 coins: +4 maximum health (+2 hearts).
- **Полевая регенерация** — wave 45, 6,500 coins: Regeneration I for 4 seconds after a horde kill (12-second cooldown).

All 16 perks are one-time purchases saved per player across death and relog. Unlock requirements use the real world wave in automatic mode, or the manually selected horde strength when an override is active. For example, setting horde strength to 300 immediately meets every current shop and perk unlock threshold, even if the world is still on wave 1. The setting does not advance the actual night counter or alter survival-wave reward history. The shop validates unlocks and coin payment on the server.

In Creative mode, the singleplayer world owner or a dedicated-server operator can open the Settings tab to change horde activation, difficulty, wood breaking, stone breaching, dirt building and noise reaction. Manual horde strength can be set from 1 to 300; manual horde size can be set from 1 to 60, or 0 for automatic sizing. Settings are saved in the world and synchronized by the server.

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
- `/horde coins give <amount> [player]` — выдаёт коины себе или указанному игроку.
- `/horde coins take <amount> [player]` — снимает коины; баланс не может стать отрицательным.

Примеры: `/horde coins give 500`, `/horde coins take 100`, `/horde coins give 500 Steve`. Команды требуют уровень прав 2 (оператор).

## Build

Java 17 and Gradle 8.8:
```bash
gradle --no-daemon clean build
```

JAR output: `build/libs/zombie_napliv-0.8.2.jar`.

## Performance and visual safeguards (0.4.2)

- A player cluster has a maximum of 60 active Zombie Napliv-tagged mobs in its 96-block horizontal radius. At capacity, reinforcement spawning waits instead of piling up more entities.
- AI neighborhood work is staggered across entity IDs: noise/target scans, ally coordination and block-breach checks no longer all run for every zombie on the same tick.
- Cadaver, Frost, Berserker and Shadow skin variants are generated from the built-in vanilla zombie texture at client startup. Only green skin pixels are recolored; clothing and the original UV atlas are preserved. No server renderer classes are loaded.

## Testing notes

CI proves compilation and reobfuscation only. Test in a copy of the world first, especially exchange transactions, client/server GUI behavior, horde spawning, block damage and coexistence with Village Reputation.
