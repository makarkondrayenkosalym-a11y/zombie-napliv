# Session handoff — Zombie Napliv 0.8.5 Progressive Kill Bounties

- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.5-wave-scaled-bounties`, based on `feature/0.8.4-shop-unlocks-phoenix-medkit`.
- Version: 0.8.5; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Added a universal horde-kill progression bonus in CoinEconomy: every horde-tagged mob now pays +floor(horde level / 4) coins above its existing type-specific reward. The level is read from HordeZombieLogic.NIGHT_TAG, which HordeManager stamps from the effective power level on spawned horde units. Applies to ordinary zombies, skeletons, and specialist horde roles. Does not apply to ordinary non-horde mobs, animals or villagers.
- The bonus is applied before SurvivorPerks.applyCoinBonus, so Scavenger and War Profiteer multiply the entire reward.
- Expected ordinary horde zombie rewards: level 1 = 3; 10 = 7; 50 = 25; 100 = 48; 200 = 93; 300 = 138 coins. Formula: existing base (3 + level / 5) + floor(level / 4).
- No changes to coin balance storage keys, saved player data, item prices, wave-completion payout formula, SavedData schema or protocol 5.
- 0.8.4 baseline includes manual-strength shop unlock fix and distinct Phoenix Medkit presentation. 0.8.3 admin coin commands are retained through the branch ancestry.
- GitHub Actions 0.8.4 baseline succeeded on run #49107794579, exact code head before 0.8.5, artifact ID 16673219216. JAR is version 0.8.4. Runtime tests remain outstanding.
- Updated README, CHANGELOG, version metadata; added QA_0.8.5.md.
- 0.8.5 build/runtime status: pending until Actions completes on this branch head. Do not claim a tested JAR until artifact is inspected.
- Required runtime tests: see QA_0.8.5.md, particularly coin payouts on 1/10/50/100/200/300 levels, role bonus, perk stacking, projectile credit and no duplicate payments.
- Main untouched. Intended PR target: `feature/0.8.4-shop-unlocks-phoenix-medkit`.
