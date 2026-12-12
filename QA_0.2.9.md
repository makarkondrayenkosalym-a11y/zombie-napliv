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
