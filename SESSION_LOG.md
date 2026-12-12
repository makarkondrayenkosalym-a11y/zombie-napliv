# Session handoff — Zombie Napliv 0.3.0 Apocalypse Progression

## Current 0.3.0 work (build pending)
- Base commit: df165335332b780ce324aec92cd6a63a5ab1ff8f (0.2.9 with successful CI). New branch: feature/0.3.0-apocalypse-progression. Do not modify or merge to main.
- PR #3 is intended to target feature/0.2.9-mutant-horde-expansion after the branch commit is pushed.
- Version bumped to 0.3.0; network protocol bumped to 5 because shop category numeric IDs were split/reordered.
- Economy: kill rewards are server-authoritative, once per victim, and now classify vanilla entities. Cow/pig/sheep/chicken/rabbit = 2; villager/trader = 3; Pillager 6; Vindicator 8; Evoker 14; Ravager 25; other hostiles have tiers. Ordinary horde zombie = 3 + wave/5. Wave-20 Tank and a milestone Giant = 85 coins. Tank bounty increases by two per wave; Colossus at wave100 = 1,000 coins. Player balance and total kill count persist through clone/death.
- Heavy Gromila zombie: 70 + 0.9*wave health capped at 170, slower movement, heavier name from wave30. Tank zombie: min(280, 100 + 2.2*wave) health, slower, greater damage; higher armor tiers at waves30/60. Small infected baby zombies get name, lower HP/damage, higher speed and their own bounty.
- Rare oversized Gromila brutes use vanilla Giant, are unlocked from wave8, gain wave-scaled health/armor/damage and stomp behavior. One roaming giant brute is allowed per player horde cluster; this is separate from the milestone boss.
- Every 20th wave spawns one giant milestone enemy: wave20 Tank-Giant; wave40 armored giant; wave60 siege destroyer; wave80 giant herald; wave100 Colossus. Final boss: 2,400 HP, 48 damage, heavy armor and area stomp with knockback. The milestone number is persisted in HordeSavedData to prevent duplicates through night reinforcements / server restarts; /horde reset clears it.
- Skeleton units join from wave8: Skeleton Archers, Strays from wave20, Wither Skeleton knights from wave40. Wave-scaled HP/damage and armor tiers. They share Horde/Skeleton NBT tags so rewards/achievements resolve correctly.
- Shop has 12 categories: Equipment, Armor, Food, Pistols, SMGs, Rifles, Shotguns, Snipers, Machine Guns, Heavy Weapons, Ammo, Attachments. Club price 20 coins. Added more TaCZ offers; all IDs were checked against the default 1.20.1 pack. Duplicate UZI entry was removed. CZ-75 mob loadout uses AUTO; shotgun loadout only selects AUTO for AA-12, not M870/M1014.
- Achievement system uses datapack advancements in data/zombie_napliv/advancements and server-side AchievementHandler. There are 22 JSON advancements: first kill, horde kill, bruiser, small infected, TaCZ gunner, Tank, Leader, Giant, Colossus, three skeleton classes, 100/500 kills, 1,000/5,000 coins, first purchase, waves 5/10/20/50/100.
- Giant attributes are registered on the Forge mod bus. GiantBossLogic adds target/melee goals on EntityJoinLevelEvent and server-side stomp/knockback on LivingTick. Confirm it runs in both singleplayer and dedicated-server modes.
- Files changed in current pending tree include HordeManager, HordeZombieLogic, HordeSavedData, CoinEconomy, GiantBossLogic (new), AchievementHandler (new), TaczMobWeaponLogic (clip sizes), SupplyExchange, HordeControlScreen, HordeHubScreen, ZombieNapliv, HordeNetwork, gradle.properties, 22 advancement JSON files, README, CHANGELOG, QA_0.3.0.

## Required verification
- [ ] Java 17 / Forge 47.2.0 clean build + reobfuscation + JAR upload on the latest head.
- [ ] Confirm EntityType.GIANT attributes exist on runtime; giant entities spawn with 12-block height, no wall/roof collision and are persistent.
- [ ] Confirm GiantBossLogic gives Giants target/melee goals, boss stomp warning, area damage and knockback.
- [ ] Confirm one random giant Gromila max per player cluster; 20/40/60/80/100 milestones spawn once each and saved marker survives restarts.
- [ ] Confirm wave100 Colossus has 2,400 HP and 1,000 coin bounty.
- [ ] Confirm Tank gives 85 coins at wave20; Gromila and small zombie bounties scale as documented; animal/NPC bounty table matches README.
- [ ] Confirm skeleton archer, Stray and Wither Skeleton spawn chances and tags; all weapon/armor items are no-drop.
- [ ] Confirm all 12 shop categories, pagination, coin checks, TACZ checks and purchases on the 0.3.0 client/server.
- [ ] Verify all TaCZ content IDs and fire modes; CZ-75 is AUTO-only; AA-12 can be AUTO; M870/M1014/SPAS12 use SEMI; magazine sizes are correct.
- [ ] Check all 22 advancement JSON files load, and all AchievementHandler IDs map to files.
- [ ] Verify existing 0.2.9 roles/abilities, full-night reinforcements, block breaching, coin sync, settings GUI and legacy save data.
- [ ] Test in a copy of the world first. CI cannot prove the in-game balance or actual Giant AI pathfinding.

## Prior successful baseline
- 0.2.9 base SHA: df165335332b780ce324aec92cd6a63a5ab1ff8f.
- 0.2.9 CI run #56/#57 passed and artifact zombie-napliv-forge-1.20.1 was uploaded.
- PR #2 remains draft/open to feature/0.2.8-coins-special-zombies; it is not merged.