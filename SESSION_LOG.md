# Session handoff — Zombie Napliv (0.2.9 expanded build in progress)

## Latest 0.2.9 scope and state
- Base: `9e7121f4c616aff2b38501c74ed20e5c3a647635`; first 0.2.9 commit: `9189b3f7a5739f44178c5e57caa761cce27beb96`.
- Branch: `feature/0.2.9-mutant-horde-expansion`. Open draft PR #2 targeting `feature/0.2.8-coins-special-zombies`; never merge directly to `main`.
- First 0.2.9 CI run #52 passed on commit `9189b3f7a5739f44178c5e57caa761cce27beb96`, artifact uploaded. Further follow-up changes below require a fresh CI run before using a new JAR.
- Ten mutant roles remain: Leaper, Frost, Acid, Medic, Shieldbearer, Pyro, Electric, Shadow, Flying Archer, Berserker. Horde Hub now also displays armed TaCZ gunners as a separate unlock entry (night 8+).
- Added `TaczMobWeaponLogic`: optional reflection integration with TaCZ's `IGun` and `IGunOperator` APIs. It equips gun stacks with IDs, selects fire mode, initializes TaCZ's shooter state through `draw`, and calls TaCZ's `shoot` method to create real kinetic bullets. It polls once per game tick while TaCZ enforces each weapon's actual RPM; magazine sizes are matched to TaCZ default-pack values (e.g. 7–17 for sidearms, 20–50 for SMGs, 30 for rifles, 75 for M249/PKM, 60 for the minigun NPC loadout). It catches optional-API failures and falls back to a vanilla crossbow. TaCZ is not a hard dependency.
- Horde gunner loadouts: pistols from night 8, SMGs from night 15, assault rifles from night 13+, M249 from night 18+, PKM from night 21+, rare minigun from night 25+. The actual loadout selection is random within the current progression tier.
- Stone breaching: specialists (Breacher/Heavy/Tank/Berserker) unlock at night 15, ordinary members at night 28. Specialists select stone targets more often and have faster work intervals. Safe whitelist excludes ores, obsidian, containers and bedrock.
- Shop now has seven categories: Equipment, Armor, Food, TaCZ Weapons, TaCZ Ammo, TaCZ Attachments and TaCZ Heavy. Five offers per page; the category screen now uses three rows of tabs. Food contains 12 survival items. Heavy shelf contains minigun, M249, PKM, RPK, FN Evolys, M320 and RPG-7.
- Additional standard weapons include FN FAL, HK MP7A1, SCAR-H, Vector .45, UZI, TEC-9, AUG, MCX Spear and HCAR. Extra ammo includes 4.6×30, .308 and 40 mm.
- Existing personal coins, rewards, coin sync, and transaction logic remain server-authoritative. Gunners receive a small additional bounty. Projectile kill attribution from the prior update remains.
- Next commit must include the new helper and updates to HordeManager, HordeZombieLogic, CoinEconomy, SupplyExchange, HordeControlScreen, README, CHANGELOG, QA log. Verify all modified sources before committing.

## Current required verification
- [ ] Fresh GitHub Actions clean build + reobfuscation + JAR upload for the latest head.
- [ ] TaCZ installed: gunners hold valid pistols/SMGs/rifles/machine guns, TaCZ bullets hit targets, magazine refills and weapon draw/shoot sync work in multiplayer.
- [ ] No TaCZ installed: no classloading errors; bows/crossbows and shop's vanilla categories still work.
- [ ] Minigun and all listed heavy/normal content IDs resolve using the installed TaCZ default pack.
- [ ] Food tab purchases all stackable and non-stackable items correctly; no coin deduction on empty/unavailable rewards.
- [ ] All category tabs, pagination buttons and mouse-wheel paging fit and work.
- [ ] High-level Breacher/Tank/Heavy/Berserker breach stone at the intended rate; ordinary zombies wait until night 28; block whitelist never includes containers, ores, obsidian or bedrock.
- [ ] Check existing mutant ability logic, coin rewards/persistence, horde spawn retry, nightly 75-second reinforcements, and settings UI for regressions.
- [ ] Test only on a copy of the world. CI cannot prove the runtime feel or multiplayer TaCZ behavior.

