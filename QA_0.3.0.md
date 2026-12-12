# Zombie Napliv 0.3.0 QA checklist

## Build and compatibility
- [ ] Java 17 / Forge 47.2.0 clean build.
- [ ] Forge reobfuscation succeeds and JAR artifact uploads.
- [ ] No mandatory dependency on TaCZ; with no TaCZ, optional gunner logic falls back to vanilla crossbows.
- [ ] Server and every client run exactly the same 0.3.0 version/protocol 5.
- [ ] Old 0.2.9 world loads and keeps night, size/difficulty settings and player coins. Last giant wave marker defaults to 0 for old worlds.

## Economy
- [ ] Cow/pig/sheep/chicken/rabbit = 2 coins; villager/trader = 3; Pillager = 6; Vindicator = 8; Evoker = 14; Ravager = 25.
- [ ] Ordinary horde zombie reward is 3 + floor(wave/5); one payout per victim; player-owned projectile kills are credited.
- [ ] Wave20 Tank and milestone Giant each pay 85 coins; Tank bounty rises +2/wave.
- [ ] Wave100 Colossus pays 1,000 coins. Giant Gromila rewards use Giant bounty rule.
- [ ] Balances and kill totals persist through death/respawn, relog and server restart.
- [ ] Shop does not spend coins if the balance is insufficient or a TaCZ reward is missing.

## Horde progression
- [ ] Small infected are baby zombies, named, faster and squishier than standard zombies.
- [ ] Heavy Gromilas have visibly higher health; rare Giant Gromila is roughly 12 blocks tall and attacks.
- [ ] Tank zombies have increased size in health/armor/threat, with diamond/netherite tiers later.
- [ ] Skeleton Archer appears from wave8; Stray begins wave20; Wither Skeleton knight begins wave40. Verify target behavior and no equipment drops.
- [ ] At most one roaming Giant Gromila per player horde cluster. Boss milestones at waves20/40/60/80/100 are unique and do not duplicate on reinforcement waves or restart.
- [ ] Wave100 Colossus appears with 2,400 HP, stomp AoE, knockback, and boss name notification.
- [ ] Giant collision/spawn placement works in forests, plains, village outskirts and under roofs; failed boss placement is retried in later reinforcement.
- [ ] Existing horde spawning retry, 75-second reinforcements, 0.2.9 mutant abilities, stone breach, block building and noise response still work.

## Shop and weapons
- [ ] 12 categories are displayed and map to the right server-side arrays.
- [ ] Pistols, SMGs, Rifles, Shotguns, Snipers, Machine Guns and Heavy Weapons have unique offers and correct TaCZ content IDs.
- [ ] FireMode compatibility: CZ-75 AUTO only; AA-12 AUTO/SEMI; M870/M1014/SPAS-12 SEMI; other armed zombies select supported modes.
- [ ] Verify correct NPC magazines: pistol and rifle clip sizes, Minigun 60, M249/PKM/FN Evolys 75, RPK 40.
- [ ] Ammo/attachments categories load on server and client with TaCZ installed; categories show a safe message if TaCZ is absent.
- [ ] Club costs 20 coins. Previous Equipment/Armor/Food offers and all coin costs still function.
- [ ] Paginated shop controls fit the screen; mouse wheel and previous/next buttons work on all categories.

## Achievements
- [ ] 22 JSON advancement definitions load without parse errors.
- [ ] AchievementHandler advancement IDs match file names.
- [ ] First kill, horde, Gromila, small infected, TaCZ gunner, Tank, Leader, giant, Colossus, skeleton, kill totals, coin thresholds, purchase and wave milestone achievements trigger correctly.
- [ ] Achievements are only granted on server side and do not spam duplicate advancement notifications.

## Runtime
- [ ] Singleplayer and dedicated server boot without errors.
- [ ] Giant EntityAttributeCreationEvent registration completes; Giant has max-health/attack/speed attributes before spawning.
- [ ] Giant goal/target selectors work; the stomp has a visible warning phase, deals area damage and pushback.
- [ ] Test multiplayer with two clients; coins, kills, shop offers and advancement messages stay player-specific.
- [ ] Test only in a COPY of the main save. CI can prove compilation/reobfuscation/packaging, not pathfinding or game balance.