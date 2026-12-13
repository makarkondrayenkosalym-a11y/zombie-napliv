# Session handoff — Zombie Napliv 0.8.8 Mutant Siege and Survivor Balance

- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.8-mutant-siege-and-survivor-balance`, based on `feature/0.8.7-shop-unlocks-and-survival-payouts` at `d0a297605755ca957f496c7ed5ba28a0ea84ee6e`.
- Version: 0.8.8; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 6.
- Main untouched. Intended PR target: `feature/0.8.7-shop-unlocks-and-survival-payouts`.
- Added 20 extra mutant roles, selected by an integer `ZombieNaplivExtraMutantIndex` NBT field. First unlock is level20; one additional mutant becomes available every four horde levels, all 20 available at level96. Mutant roles are rolled only after the older specialist rolls and have an additional 7%→20% chance among otherwise normal infected, to preserve a healthy share of ordinary zombies.
- The 20 roles: Stunner, Toxic Spitter, Fireball Spitter, Concussive Spitter, Frost Nova, Volt Pouncer, Webber, Leech, Blinder, Smoker, Acid Claw, Plague Brute, Shield Crusher, Siren, Rift Stalker, Napalm Spitter, Acid Bloater, Disruptor, Siege Bomber and War Howler.
- Added extra mutant-specific tick abilities, melee effects, role auras and a death cloud. Fireball/concussive/web projectiles use a persistent projectile-kind tag and Forge ProjectileImpactEvent; area effects are entity-only and never call Level.explode. Fire/Napalm blasts ignite and damage nearby ServerPlayers; Concussive blasts slow/blind nearby players. All area damage is block-safe.
- Stuns are cooldown-gated per mob; latest balance: Stunner = 360 ticks, Concussive Spitter = 220 ticks, Disruptor = 320 ticks, Siege Bomber = 320 ticks. The control durations are short (about 1.3–1.8 seconds).
- Horde Hub extended from 38 to 58 unlock rows (5-column display).
- M134 Minigun raised from 3,500 to 5,000 coins and locked until horde level75 (manual strength still qualifies through effective unlock logic).
- Added Equipment offers: 32 Iron Bars (650 / level10), 8 Iron Blocks (1,500 / level20), 4 Iron Doors (1,100 / level20). None of these blocks is in the zombie break whitelist.
- After level20 ordinary zombies may attempt to breach the safe stone whitelist, with a reduced but bounded break time as levels rise. Wood break progress accelerates after level20. Iron blocks, iron bars, iron doors and iron trapdoors, ores, containers, obsidian and bedrock remain excluded. Existing mobGriefing and saved setting checks remain.
- Added Survivor Perk Extra Hearts (+4 max HP / two hearts, 4,500 / level25) with a permanent UUID attribute modifier, and Field Regeneration (Regeneration I for 4s after a credited horde kill, 12s cooldown, 6,500 / level45). Extra Hearts modifier is restored on login/clone; Field Regeneration cooldown is copied during clone.
- No changes to coin balance storage, survival reward formula, horde spawn cap, existing item IDs, registry IDs, SavedData schema or network protocol 6.
- Updated README, CHANGELOG, gradle.properties, SESSION_LOG, QA checklist and handoff.
- CI build: SUCCESS on exact code/documentation head `da0cf5e0ec43a93cbdf1d1a62731efd1dfb3cf09`; GitHub Actions run #49121365523 passed Java 17 compilation, Forge reobfuscation and artifact upload. Artifact ID `16679142186`.
- Verified JAR: `zombie_napliv-0.8.8.jar`, `Implementation-Version: 0.8.8`, size 200,918 bytes, SHA-256 `dfd33572f70490fb0a80147faf961b24ae14f8d8701c8ff23d1717fe13506444`. Build ZIP artifact digest: `44cdd8455b7bf163d7138dcdca8af013f9d84bbb7dab34c8d342258729b72728`.
- Runtime status: not tested in Minecraft. Combat feel, projectile impacts, balance, block protection, performance and multiplayer still require in-game checks; see QA_0.8.8.md.

## Priority in-game checks
1. At manual strength 100 and actual night1, verify all mutant types/shops unlock but night progression remains unchanged.
2. In Auto mode, verify M134 is locked at74 and purchasable at75 for 5,000 coins.
3. Test fireball and concussive projectiles against blocks and players; ensure no village blocks are destroyed by these special projectile effects.
4. Spawn ordinary zombies at level20 and above against wood and stone walls; check break speed and iron block/bar/door immunity.
5. Purchase Extra Hearts, die/relog, and confirm the +4 health modifier is present once. Purchase Field Regeneration and test kill trigger/cooldown.
6. Run mixed 60-mob hordes in singleplayer/dedicated multiplayer and monitor TPS.
