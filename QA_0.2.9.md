# 0.2.9 static review checklist

- [ ] Java 17 / Forge 47.2.0 clean build and reobfuscation.
- [ ] JAR artifact uploads and opens as a valid archive.
- [ ] Existing horde start, retry, saved progression, and 75-second reinforcement timing remain unchanged.
- [ ] Existing eight legacy special roles plus Hunter/Tank keep their existing spawn selection paths.
- [ ] Ten new role tags are set by HordeManager and read by HordeZombieLogic/CoinEconomy.
- [ ] Flying Archer uses no gravity, targets/maintains bow range, does not build dirt or break walls, and fires arrows.
- [ ] Leaper jump, Frost debuff, Acid pulse, Medic healing, Shieldbearer reduction, Pyro fire arrows, Electric pulse, Shadow invisibility, and Berserker rage are verified in-game.
- [ ] Coin rewards are only credited once; player-owned projectile hits credit the owner; balance survives death/respawn.
- [ ] Every one of the 21 TaCZ gun offers and 14 ammunition offers resolves on a server with the default TaCZ 1.20.1 pack installed.
- [ ] H shop pagination and mouse-wheel navigation work on all five pages; balance label remains visible.
- [ ] Multiplayer test uses the same mod build on server and clients.
- [ ] Test world is a copy, not the primary survival save.

CI can prove Java compilation, Forge reobfuscation and packaging; it cannot prove the actual flight/combat feel or TACZ runtime content behavior.

## Follow-up verification
- [ ] Check actual TaCZ operator API reflection on server-side Zombies: `IGunOperator.fromLivingEntity`, `draw(Supplier)`, `shoot(Supplier,Supplier)`.
- [ ] Ensure unsupported TaCZ API/version gracefully falls back to a crossbow and does not crash when TaCZ is absent.
- [ ] Test semi-auto pistols and automatic SMGs/rifles/machine guns, target tracking, retreat distance, server-authoritative bullet hits, magazine reset and TaCZ draw/fire sync.
- [ ] Verify minigun content ID `minigun`, PKM `pkm`, RPK `rpk`, M249 `m249`, FN Evolys `fn_evolys`, and M320 `m320`; check matching ammo IDs `308`, `46x30`, `40mm`.
- [ ] Verify seven shop categories, including heavy weapons and the food tab, on a small and normal screen; test all pages and scrolling.
- [ ] Verify food items, including non-stackable mushroom stew, are granted without loss or negative balance.
- [ ] Check Breachers, Tanks, Heavy zombies and Berserkers can break the whitelisted stone from night 15 (with faster pacing as levels rise); ordinary zombies wait until night 28; protected blocks cannot be targeted.
- [ ] In TaCZ's absence, shop hides all TaCZ offers and Horde gunners use vanilla arrows instead.

- [ ] Verify NPC clip sizes match the default TaCZ gun data (M1911/Deagle 7, P320 12, Glock/M9A4 17, P90 50, MP5 30, MP7/UZI/TEC-9 20, rifles 30, M249/PKM 75, minigun NPC clip 60).
- [ ] Verify TaCZ's own RPM controls fire cadence; minigun/automatic SMGs should not be slowed by a mod-side interval.
