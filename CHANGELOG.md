## 0.8.8 — Mutant siege, fortifications and survivor balance

- Added 20 extra mutant archetypes unlocked progressively from horde level 20 through 96: Stunner, Toxic Spitter, Fireball Spitter, Concussive Spitter, Frost Nova, Volt Pouncer, Webber, Leech, Blinder, Smoker, Acid Claw, Plague Brute, Shield Crusher, Siren, Rift Stalker, Napalm Spitter, Acid Bloater, Disruptor, Siege Bomber and War Howler.
- Added separate special attacks: toxic splash, surface-impacting fireballs, concussive stun blasts, webs, frost/electric pulses, short invisibility strikes, acid death clouds and horde support calls.
- Explosive mutant projectiles use entity-only area damage/status effects; they do not call world block explosions and cannot destroy village walls. Extra-mutant chance starts at 7% at level20 and ramps to a 20% cap. Stun cooldowns are staggered: Stunner 360 ticks, Concussive Spitter 220, Disruptor 320 and Siege Bomber 320, with control windows limited to roughly 1.3–1.8 seconds.
- Horde Hub now lists 58 enemy/boss unlock entries, including the twenty new roles.
- M134 Minigun increased from 3,500 to 5,000 coins and now unlocks at horde level 75 in Auto progression. Manual horde strength continues to act as the unlock tier.
- Added Equipment-shop fortifications: 32 iron bars for 650 coins (level 10), 8 iron blocks for 1,500 coins (level 20) and 4 iron doors for 1,100 coins (level 20). Iron fortifications are not part of the zombie break whitelist.
- After horde level 20 ordinary zombies can slowly breach the safe stone whitelist, and approved wooden blocks become faster to destroy at higher levels. Breachers and heavy roles still demolish faster. Ores, containers, obsidian, bedrock, iron doors and iron trapdoors remain protected; iron fortification blocks/bars are never in the break whitelist.
- Added Extra Hearts (+4 max HP / two hearts, 4,500 coins at level 25) and Field Regeneration (Regeneration I for four seconds after a horde kill, 12-second cooldown, 6,500 coins at level 45).
- No changes to player coin balance storage, existing kill-bounty math, survival reward formula, item registry IDs, SavedData schema or network protocol 6.
- See `QA_0.8.8.md` for spawn, ability, balance, block protection, perk persistence and multiplayer checks. Runtime testing remains required.

## 0.8.7 — Reliable manual shop unlocks and accelerating night rewards

- Added a dedicated persisted shop/perk unlock override, updated together with manual horde strength. Legacy worlds migrate the previous `PowerOverride` into the new field automatically.
- Manual horde strength 100 now explicitly unlocks every offer/perk through tier 100 even while the actual survival progression says night 1. Auto mode still uses the real world night; changing manual strength does not advance progression or claim night rewards.
- Shop and perk lock messages now show the authoritative unlock tier and whether it comes from manual strength or automatic world progression.
- Bumped the network protocol from 5 to 6 so older clients/servers cannot silently mix old shop-unlock behavior with the new version. Install the same 0.8.7 JAR on every client and server.
- Kept the first 50 survival payouts unchanged (10 coins per wave). From wave 51 onward, payout now grows quadratically: `500 + 20d + d²/5`, where `d = wave - 50`. Examples: wave 100 = 2,000; 150 = 4,500; 200 = 8,000; 300 = 18,000. Waves 1–100 now pay 71,835 coins total. Kill bounties, existing balances and item prices are unchanged.
- See `QA_0.8.7.md`; in-game purchase, multiplayer and payout checks remain required after the CI build.

## 0.8.6 — Combat feedback and special-infected visual polish

- Added staggered, low-frequency role auras to special infected, making Electric, Frost, Acid/Spitter, Medic, Shieldbearer, Pyro/Bomber, Shadow, Berserker, Leader, Heavy/Tank, Runner/Leaper/Flyer and Hunter/Breacher roles easier to recognize at a glance.
- Added clear visual feedback to Frost, Electric and Pyro melee hits, plus a short shield-block spark/sound when Shieldbearers reduce incoming damage.
- Added coin-like feedback for horde kills, stronger elite takedown feedback and a boss celebration for milestone/giant kills. These effects do not change bounty amounts or player balances.
- Added a subtle final-boss aura and more impactful stomp visuals/sound. The first horde of each night now has one distant warning horn and a short ash cue; reinforcements do not repeat the horn.
- Particle pulses are staggered by entity ID and run at low frequency to limit late-wave visual and network load. No new packets, SavedData fields, item IDs, registry entries or protocol changes.

## 0.8.5 — Progressive kill-bounty bonus

- Added a universal horde-kill progression bonus: every horde member now pays an extra +1 coin for each four levels of horde strength (`floor(level / 4)`). This applies to normal infected, skeletons and special horde roles, and uses the level recorded on the mob at spawn time.
- The bonus is added before Survivor Perks multipliers, so Scavenger and War Profiteer continue to scale the full reward. Non-horde vanilla mobs and passive animals keep their existing bounty and do not receive the new bonus.
- An ordinary horde zombie now pays 3 coins at level 1, 25 at level 50, 48 at level 100, 93 at level 200 and 138 at level 300 (base reward plus the new progression bonus).
- This increases late-game purchasing power without changing existing item prices, player balances, wave-completion rewards, SavedData schema or network protocol 5.
- CI build and gameplay checks pending; see QA_0.8.5.md.

## 0.8.4 — Manual-level shop unlocks and Phoenix Medkit clarity

- Fixed equipment-shop and survivor-perk unlock checks: when a manual horde-strength override is active, its selected level is now used for store/perk unlocks. In automatic mode, unlocks still follow the real progression night. Setting strength to 300 therefore unlocks all current tier-gated shop offers and perks even while the world remains on wave 1; it does not advance the night counter or wave reward history.
- Updated lock messages and shop descriptions to refer to the current horde level instead of incorrectly reporting only the actual wave.
- Confirmed the Phoenix Medkit shop reward uses its own `zombie_napliv:phoenix_medkit` registry item. Reworked its model to a clearly different gold-and-white rescue case with a prominent red medical cross and flame marker.
- Added Phoenix Medkit tooltips explaining full healing, debuff cleansing, Resistance I, Regeneration II and Absorption II, plus an activation message and flame particles. Its stronger full-heal behavior and one-use nature remain distinct from the ordinary Field Medkit. Added a contrasting Field Medkit tooltip showing its base 7 HP heal and its narrower cleanse.
- Added QA coverage for manual override levels, automatic wave gating, separate Phoenix registry ID/model, Phoenix effects and coin purchase delivery.
- CI build and in-game verification pending; see QA_0.8.4.md.

## 0.8.3 — Administrator coin commands

- Added `/horde coins give <amount> [player]` and `/horde coins take <amount> [player]`. Omitting the player changes the command executor's own balance; an online player can be specified to adjust their balance instead.
- Restricted both commands to permission level 2, matching the existing administrative `/horde` commands.
- Coin changes are server-authoritative, persist in the existing player data, and immediately synchronize with the shop UI. Removing more than the current balance safely clamps it to zero; granting coins is capped at the integer balance limit.
- Administrative adjustments do not trigger kill rewards, survival payouts or coin-milestone achievements. Existing balances, coin keys, shop IDs and network protocol 5 are unchanged.
- CI build and multiplayer/operator checks pending; see QA_0.8.3.md.

## 0.8.2 — Scout Goggles and threat scanning

- Added reusable Scout Goggles, a new 3D item available in the Equipment shop for 250 coins from wave 5, plus a crafting recipe using a spyglass, tinted glass, redstone and iron.
- Right-click scans a 48-block radius and applies the vanilla Glowing outline to all nearby hostile mobs implementing Minecraft's Enemy interface, including zombies, skeletons, creepers and pillagers. The outline lasts 10 seconds and is visible through walls.
- Added a 30-second cooldown, range/cooldown tooltip, success/no-threat feedback, scan sound and activation particles. The item is not consumed and has no durability cost; scanning does not damage, slow or otherwise alter the enemies.
- Registered the item in Tools & Utilities and added Russian/English translations and a custom 3D model.
- Existing item IDs, coin/perk data, saved wave progress and network protocol 5 are retained.
- CI build and in-game checks pending; see QA_0.8.2.md. Runtime checks must cover the full hostile mob roster, wall visibility, cooldown, multiplayer visibility and dedicated-server behavior.

## 0.8.1 — Balance and long-session hardening

- Audited 0.8.0 combat, economy and performance. Reduced Titan armor bonuses from +10 armor / +6 toughness to +2 armor / +1 toughness per piece (+8/+4 for the full set), retaining its late-game enchantments.
- Added safe abandoned-horde cleanup: horde mobs in loaded chunks are removed only after five minutes without a nearby player (48-block radius) and without any living target. Active player fights and live village attacks are preserved. Cleanup checks are staggered.
- Cached optional TaCZ API classes and Method handles per class loader, removing repeated reflective method lookups from the gunner firing/reload loop. Player retarget scans now run every 20 ticks per staggered gunner instead of every 10.
- Kept TaCZ optional, retained the crossbow fallback, and preserved item registry IDs, coin data, saved wave progress and network protocol 5.
- GitHub Actions run #246 passed Java 17 compilation, Forge reobfuscation and JAR packaging (artifact ID 16670979603). In-game combat feel, TaCZ runtime compatibility and long-session TPS still require testing; see QA_0.8.1.md and AUDIT_0.8.1.md.

## 0.8.0 — Endgame survival, armory and mutant abilities

- Reworked survival payouts: waves 1–50 pay wave × 10; from wave 51 onward the payout is 500 + (wave − 50) × 20. Wave 100 now pays 1,500 coins; waves 1–100 yield 63,250 coins in survival rewards alone.
- Added the wave-50 Infinite Ammo perk. It supplies a universal TaCZ creative ammo box with unlimited reserve ammunition while retaining normal magazine capacity and reload time. TaCZ remains optional for servers that do not purchase/use this perk.
- Added the Titan netherite armor set to the shop, unlocked at wave 50: Protection IV, Unbreaking III, Mending, plus +10 armor and +6 toughness on each piece.
- Added Phoenix Medkit (full heal, debuff cleanse, temporary Resistance/Regeneration/Absorption), Sledgehammer (block-safe area shockwave), and an active Chainsaw saw mode using hold-right-click for repeated close-range hits.
- Reduced Baseball Bat to 100 coins and Machete to 200 coins; refined the Machete to a thinner blade. Reworked the Chainsaw guide bar and chain model. Fixed intersecting Field Medkit geometry.
- Added the Shockwave Brute from wave 30. It telegraphs a ground slam, then damages/knocks back nearby players and villagers with particles and sound; it does not destroy blocks. Spitters now throw a visible green poison splash potion with a short slowness effect.
- Increased late-wave ranged infected and skeleton frequency, improved bow/crossbow damage, made TaCZ gunners actively prioritize visible players, and guaranteed 2–6 armed zombie shooters per large horde from wave 50. Increased the live mob cap from 48 to 60 and reinforcement group cap from 10 to 12.
- Extended manual horde strength from 100 to 300 in the Horde Hub, commands and saved data. Added a separate manual horde-size field (1–60; 0 = automatic).
- Improved shop descriptions to wrap over multiple lines, added new item translations/models/recipes, and retained existing item IDs, coin data, shop category IDs and network protocol 5.
- GitHub Actions run #237 passed Java 17 compilation, Forge reobfuscation and JAR packaging. Runtime combat, TaCZ behavior, UI layout and balance checks remain required; see QA_0.8.0.md.

## 0.7.0 — Wave rewards and veteran progression

- Added a once-per-night survival reward for every online non-spectator player: world wave × 10 coins. The marker is saved, the payout works after sleeping through the night, and kill-bounty perks do not multiply it.
- Added three late-game survivor perks: Assault Training (+15% damage to horde enemies), Veteran Heart (+4 max health) and Veteran Armor (additional 8% damage reduction).
- Rebalanced the permanent upgrade ladder and high-tier armor, machine guns, heavy weapons and TaCZ ammunition. Early weapons remain reachable; heavy gear now costs more in line with its impact; attachments remain inexpensive.
- Reduced repeat medkit price and made ammo packs a little cheaper.
- Fixed high-tier perk unlocks to use the real world wave, not the manual 1–100 horde-strength override; wave-125+ upgrades can now be purchased in automatic progression.
- Hardened coin arithmetic against integer overflow. Added one backward-compatible SavedData field; existing player coin balances, perk keys, item IDs, shop category IDs and network protocol 5 remain unchanged.
- GitHub Actions run #186 passed Java 17 compilation, Forge reobfuscation and JAR packaging. Runtime balance, multiplayer and gameplay checks remain required; see QA_0.7.0.md.

## 0.6.0 — Siege Beast and veteran survivor upgrades

- Added five late-game coin perks unlocked at waves 60, 75, 90, 100 and 125: Tactical Sprint, Combat Reflexes, Blood Harvest, Field Surgeon and War Profiteer.
- Field Surgeon stacks with Field Medic and reduces medkit cooldown; Scavenger and War Profiteer add their bonuses for +40% total when both are owned.
- Added the Siege Beast: a rare vanilla Ravager in hordes from wave 60, with custom scaling, a clear name and a 35+ coin bounty. Its stats continue scaling after wave 100.
- Added a custom vanilla-textured 3D Machete, recipe, shop offer and RU/EN item names.
- Fixed initial automatic horde strength so the first wave also scales beyond 100; manual 1–100 overrides remain unchanged.
- Kept network protocol 5, existing SavedData fields, coin keys, old item IDs and shop category IDs unchanged.

## 0.5.0 — Survivor progression, Plague Carrier and post-century bosses

- Added five permanent coin-purchased survivor perks: Field Medic, Scavenger, Reinforced Vest, Adrenaline and Second Wind. Unlocks are wave-gated, purchases are server-validated, each perk can be bought once, and player data survives death/relog.
- Added a new Upgrades tab to the field shop. Weapon descriptions now identify their class, including Glock 17 (pistol), M4A1 (assault rifle), SMGs and sniper rifles.
- Added a custom 3D Baseball Bat with vanilla block textures, 420 durability, a spruce-plank recipe and controlled knockback against undead.
- Added the Plague Carrier infected from wave 24. Its melee hit applies brief Hunger and Weakness on a per-zombie cooldown; it has its own name, held item, sickly client skin tint, green warning particles and bounty.
- Fixed late-game progression: automatic effective power now follows the actual world night beyond 100, and spawn paths pass world night and effective horde strength separately. Manual 1–100 overrides still affect mob strength, while milestone bosses remain tied to the real world night.
- Added post-100 milestone boss evolution: Titan of the Swarm (120), Hive Colossus (140), Swarm Archon (160) and Prime Colossus (180+), with increasing health, damage, movement speed and armor. Ordinary infected, giant brutes and skeletons also continue scaling beyond 100, while skeleton and Wither Skeleton shares rise in late waves.
- Kept network protocol 5, existing SavedData format, old coin balances, existing shop IDs and optional TaCZ integration. New shop category uses the next free ID.
- GitHub Actions Java 17 compilation, Forge reobfuscation and artifact upload passed for code head bd284097e301ed1bd5d5b289786d69ecf6b884ed. In-game verification remains pending; see QA_0.5.0.md.

## 0.4.2 — Performance, crowd control and subtle infected skins

- Added a per-player-cluster live horde budget of 48 tagged mobs. Reinforcements stop adding entities when a cluster is full and resume on a later interval as old infected are defeated or despawned; a full cluster no longer causes repeated five-second failed-spawn retries.
- Staggered noise/target scans, group coordination and block-breach checks by entity ID and separate intervals to reduce synchronized AI spikes and repeated nearby-entity searches.
- Added client-only vanilla-faithful skin variants for Cadavers, Frost zombies, Berserkers and Shadows. The client copies the built-in 1.20.1 zombie texture and subtly recolors green skin pixels only; clothing, UV layout, model and server-side behavior remain unchanged. No custom entity, mixin or external texture dependency.
- Tightened Cadaver poison to a true 3.5-block distance check rather than the corners of an expanded bounding box.
- No network protocol, SavedData schema, shop category IDs or mandatory dependencies changed.
- CI build/reobfuscation and runtime visual/performance tests pending; see QA_0.4.2.md.

## 0.4.1 — Audit hardening and Cadaver infected

- Added the Cadaver horde archetype from strength/night 12: slow, durable infected with a visible spore trail and a short-range poison cloud when killed.
- Cadavers award a higher bounty than ordinary infected; the cloud applies brief Poison only to nearby players and is telegraphed with particles and sound.
- Fixed a role-classification edge case: Runners and Breachers no longer randomly inherit the baby-zombie variant, preserving their intended movement and siege behavior.
- Preserved the existing network protocol, SavedData schema, shop category IDs and optional TaCZ integration.
- CI Java 17 compilation, Forge reobfuscation and artifact upload passed for the 0.4.1 code head. In-game tests remain pending; see QA_0.4.1.md.

## 0.4.0 — Survivor equipment

- Added a Riot Shield with 600 durability using the vanilla shield blocking and rendering behavior.
- Added a Chainsaw: a durable axe-like tool with improved close-combat speed and +2 damage against undead mobs.
- Added a Field Medkit that heals 7 health points and cures Poison, Wither and Slowness; it has a 100-tick cooldown and is consumed only when it can help.
- Added crafting recipes, creative-tab entries, Russian/English item names and Equipment-shop offers for all three items.
- Kept the existing network protocol at 5; no new packets or entity registrations were introduced.
- CI build and in-game checks: pending for this update.

## 0.3.0 — Apocalypse progression, large mutants, skeleton legions, balanced bounties and achievements

- Reworked kill bounties for ordinary creatures: farm animals give 2 coins, villagers/traders 3, Pillagers 6, Vindicators 8, Evokers 14, Ravagers 25, and other hostile mobs have their own tiered values.
- Horde zombie bounties now rise with the wave number. Normal horde zombies start at 3 and gain one coin every five waves; special roles scale above that.
- Wave 20 Tank pays 85 coins; Tank and giant rewards grow in later waves. Every twentieth wave spawns one saved milestone Giant, with the wave-100 Colossus paying 1,000 coins.
- Heavy Gromila zombies now have substantially more health and slower movement. Rare giant-model Gromila brutes can join from wave 8; a player cluster is capped at one roaming giant brute so the horde does not become a wall of oversized entities.
- Every 20th wave brings a named giant milestone boss (20, 40, 60, 80, 100). The wave-100 Colossus has 2,400 health, high armor, heavy melee damage and a server-side area stomp with knockback. The giant AI/attributes are registered using Forge's 1.20.1 attribute event and custom goals.
- Small infected remain baby zombies but now have a clear name, lower health and damage, higher speed, and their own bounty.
- Later waves now add Skeleton Archers, Strays and Wither Skeleton knights with wave-scaled health/damage and better armor at later progression levels.
- Expanded the Horde Hub to 31 progression entries, including giant Gromilas, skeleton tiers, milestone giants and the Colossus. Unlock levels are sorted to keep the next-unlock hint accurate.
- Split the TaCZ shop into separate Pistols, SMGs, Rifles, Shotguns, Snipers, Machine Guns and Heavy Weapons tabs. The existing Equipment, Armor, Food, Ammo and Attachments tabs remain.
- Added more default-pack TaCZ weapons. Heavy weapons now include Minigun, M320 and RPG-7, while machine guns are kept in their own category.
- Reduced Club price from 35 to 20 coins. Added 22 unique advancements for first kill, special zombie kills, giant/Colossus kills, skeleton classes, TaCZ gunners, total kills, coin savings, purchases and wave milestones.
- Bumped the network protocol to 5 because the shop category IDs changed. Server and clients must all use the 0.3.0 JAR.
- Added per-world saved milestone-giant tracking so the same 20-wave boss cannot be duplicated by reinforcement groups or a server restart.
- CI and in-game validation pending; see QA_0.3.0.md.
## 0.2.9 follow-up — TaCZ gunner AI, stone breaching, food and heavy weapons

- Added optional reflection-based TaCZ mob shooter integration. Horde gunners draw and fire TaCZ's own server-authoritative kinetic bullets with pistols, SMGs, assault rifles, machine guns and rare miniguns. TaCZ enforces each gun's configured RPM; NPC magazines are initialized/refilled using the matching default-pack capacity. No hard TaCZ dependency was added; without TaCZ, armed mobs use vanilla bows/crossbows.
- Armed variants now appear progressively more often on later nights. Their ranged AI holds a firing lane, repositions when the target gets too close, and refills its internal magazine for sustained horde combat.
- Advanced stone breaching is now role- and progression-gated: Breachers from night 15, Tanks/Heavy/Berserkers from night 15, and ordinary horde members from night 28. High-tier demolition roles break whitelisted stone more quickly and attempt it much more often.
- Expanded the safe stone whitelist to stone, deepslate, tuff, granite, diorite, andesite, blackstone and their selected brick/polished forms. Ores, containers, obsidian and bedrock remain excluded.
- Added a dedicated Food shop tab with bread, meats, baked potatoes, carrots, salmon, pies, honey, stew and golden apples. Food is purchased with coins.
- Added a dedicated Heavy TaCZ tab with minigun, M249, PKM, RPK, FN Evolys, M320 and RPG-7.
- TaCZ armed gunners award +3 bonus coins on top of their normal horde-role bounty.
- Added more standard weapons (FN FAL, HK MP7A1, SCAR-H, Vector .45, UZI, TEC-9, AUG, MCX Spear and HCAR) and ammunition packs for .308, 4.6×30 and 40 mm.
- Fixed the coin-shop balance label being too close to the second tab row; reflowed the station to three tab rows to fit seven categories.

## 0.2.9 — Ten mutant horde roles and expanded TaCZ arsenal

- Added ten roles while retaining the existing horde roles: Leaper, Frost, Acid, Medic, Shieldbearer, Pyro, Electric, Shadow, Flying Archer and Berserker.
- Added real role abilities: controlled gap-closing leap; slowness on Frost melee hits; acid poison/weakness pulse; Medic healing aura; Shieldbearer damage reduction and shield equipment; flaming Pyro arrows; Electric weakness/slow pulse; timed Shadow invisibility; Flying Archer hover movement and bow attacks; Berserker low-health speed/strength rage.
- New roles unlock progressively from strength 6 through 18. Their selection is performed after the existing role rolls so the previous special variants keep their established selection probabilities.
- Added role-specific coin rewards. Ordinary mob/zombie rewards remain unchanged.
- Added ten TaCZ default-pack firearms to the purchase catalogue: MK18, M249, P90, M870, SPAS-12, SVD, MRAD, M95, AK-12 and RPG-7.
- Added matching 5.45×39, 5.7×28 and RPG rocket ammunition bundles. Each gun and ammo content ID was checked against the TaCZ 1.20.1 default pack.
- The Horde Hub now lists all 20 progression entries in a two-column layout.
- Code review cleanup: removed a duplicate import, copied the coin balance consistently on player clone, and made player-owned projectile kills resolve to their owner for coin rewards.
- CI and in-game validation pending.

## 0.2.8 — Personal coin economy and expanded horde roles

- Added a persistent per-player coin balance. Coins survive death and are stored in player data.
- Kill rewards: ordinary mobs 1 coin; ordinary zombies 3; stronger horde zombies pay more based on role (Runner 5, Bomber/Breacher 7, Screamer/Spitter 8, Heavy 9, Hunter 10+, Leader 25+, Tank 22+), with a small bonus for later nights.
- The H supply station now displays the live coin balance and every equipment, armor, TACZ weapon, ammo and attachment purchase uses coins instead of rotten flesh.
- Rebalanced the catalog for steady progression: standard 30-round ammo bundles cost 100 coins; inexpensive attachments cost 25–40; core equipment costs 25–180; TACZ firearms cost 300–950; armor sets cost 180–1,200.
- Added two special horde roles without replacing existing behavior: Hunter (night 9+, fast/high damage) and Tank (night 14+, slow, 88 HP, full iron armor; diamond armor from night 30).
- Updated the Horde Hub unlock list to show both new roles. Existing night progression, reinforcement timing, spawn retry logic and TACZ compatibility are retained.
- CI build and in-game validation pending.

# Development log

## 0.2.7 — Night-long horde reinforcements and expanded TACZ exchange

- Reworked the server night loop into two phases: one full initial horde per active night, then recurring reinforcement groups until dawn.
- Reinforcement groups arrive every 1,500 game ticks (75 seconds). Each group is 25% of the calculated horde size, bounded to 3–10 zombies per player cluster. Multiple nearby players share one horde cluster; separated groups can each receive a wave.
- Reinforcement timing is saved in world SavedData and survives a server restart. Legacy 0.2.6 saves initialize the timer safely on first load.
- Failed reinforcement spawn placement does not advance the successful-wave timestamp; the manager retries placement every five seconds.
- Kept the 0.2.6 compatibility recovery for already-consumed nights with zero spawned zombies, as well as retry-on-failed initial spawn and the independent doMobSpawning behavior.
- TACZ weapon prices reduced around 20–30%; existing ammo bundles are cheaper too.
- Added three default-pack sniper rifles: M700, AWM (ai_awp), and M107.
- Added dedicated TACZ ammo offers for .338 Lapua, .30-06, and .50 BMG for the new sniper rifles.
- Added a TACZ Attachments shop tab with inexpensive optics, red dots, suppressors, and extended magazines. Items are delivered as actual TaCZ attachment stacks and can be installed with TaCZ's refit interface.
- Expanded the shop to five categories using two compact tab rows; existing pagination and mouse-wheel navigation are retained.
- TaCZ content IDs and item/API contracts were checked against the public 1.20.1 default-pack source. Custom gun packs can still have different IDs.
- Fixed a final state-isolation edge case: manual /horde spawn no longer overwrites the saved automatic night-wave spawn count.
- Final CI #45 / run 49002408132 passed: Java 17 Gradle build, Forge reobfuscation and artifact upload succeeded for the final code commit.
- Artifact ID 16629305053; JAR 83,046 bytes; SHA-256 0470ca6a1784973a4358e120ce423507110332204ac90129df98046023ec7693. ZIP/JAR integrity checks passed; updated horde, SavedData, shop, screen and command classes are present.
- In-game and TACZ runtime validation pending.


## 0.2.6 — Reliable night horde spawning

- Fixed the night trigger consuming the entire night before checking whether any zombies actually spawned. Progression and the day trigger are now committed only after at least one horde zombie successfully enters the world.
- Added compatibility recovery for existing 0.2.5 worlds: if the current night was already marked consumed but the saved last horde size is zero, 0.2.6 re-arms the current night and retries immediately.
- Failed spawn placement retries every five seconds instead of silently leaving the village without a horde.
- Added a second placement attempt around the player when the nearest villager/village center has no usable terrain.
- Increased candidate spawn-position checks per zombie from 36 to 72.
- Removed the vanilla `doMobSpawning` gamerule gate: this mod's horde is explicitly spawned by the mod and now works even when natural mob spawning is disabled.
- Disabling hordes no longer consumes that night's trigger; enabling them later in the same night can still start the wave.
- `/horde status` now shows the last spawned horde count and the vanilla mob-spawning gamerule for diagnosis.
- Final CI #40 / run 49000568089 passed: Gradle build, Forge reobfuscation and artifact upload succeeded.
- Artifact ID 16628206574; JAR 80,944 bytes; SHA-256 4d656df9655cd2397f2324c49e74f2fc0eb310ca309cec181c87477d5e970edf. ZIP and JAR integrity checks passed; updated horde classes are present.
- In-game validation pending.

# Development log

## 0.2.5 — Club weapon, armor shop and paginated supply menus

- Added a craft-free club item rendered with the vanilla wooden sword model and named "Дубинка".
- The Club has low base damage (2 damage points) and performs a wide 4.5-block melee sweep against nearby hostile mobs for 1 additional damage point per secondary target, with light knockback and sweep sound/particle.
- Club costs 20 rotten flesh in the equipment shop and is also listed in the Combat creative tab.
- Added a dedicated Armor shop category with full four-piece sets: leather (40 flesh), chainmail (100), iron (180), and diamond (440).
- All shop categories are paginated with five offers per page. Pages can be changed with previous/next buttons or the mouse wheel.
- Purchase logic now supports multiple reward stacks for armor sets; if inventory is full, remaining items drop at the player's feet. Rotten flesh is only charged after every item in the requested reward has been resolved.
- Shop categories: Equipment, Armor, TACZ Weapons, TACZ Ammo. TACZ remains optional.
- Supply screen now adapts to the available GUI width/height, centers the four category tabs and shortens long offer descriptions to fit instead of overflowing.
- CI #35 / run 48991903343 passed: compile, Forge reobfuscation and JAR upload all succeeded.
- Artifact ID 16624395972; JAR size 80,269 bytes; SHA-256 c4e57809a983edd7edf0741b11c2285d2e87603555b932fc0d2b8353dba7e0c1.
- ZIP and JAR integrity checks passed; the expected club/combat and shop screen classes/resources are present.
- Mod version: 0.2.5. In-game combat/menu validation pending.

## 0.2.4 — Manual horde strength level

- Added a persistent world setting, **Horde Strength**, independent from the actual progression night.
- In the Creative Hub settings, enter a level from 1 to 100 and press Apply. Press Auto to return to the normal night-by-night progression.
- Example: on the first world night, selecting strength 10 runs the horde as a level-10 wave: horde count uses the level-10 growth formula, and zombie health, speed, damage, armor chances, specialist roles and role-unlock thresholds use level 10.
- The world's actual night counter remains unchanged; automatic progression resumes from the actual night when Auto is selected.
- Existing fixed zombie-count override remains separate and takes precedence over calculated count, while the selected strength still controls zombie variants and stats.
- Added /horde power <1-100|auto> and included the strength override in /horde status.
- The setting is stored in world SavedData, synchronized to the Hub, and validated server-side (Creative mode plus operator/singleplayer-owner permission).
- Protocol version bumped to 3; both sides should use the same mod build.
- CI #32 and #33 passed: compilation, Forge reobfuscation and JAR upload succeeded.
- Mod version: 0.2.4. In-game validation pending.

## Verification limits

CI confirms compilation, Forge reobfuscation and JAR packaging. Actual in-game GUI interaction, combat balance, TACZ runtime compatibility, multiplayer and coexistence with other mods still require playtesting.
