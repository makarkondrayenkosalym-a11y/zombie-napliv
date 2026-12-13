# QA checklist — Zombie Napliv 0.8.2 Scout Goggles

## Build and resources
- [ ] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 compilation, reobfuscation and JAR packaging pass.
- [ ] Manifest reports Implementation-Version 0.8.2.
- [ ] New item ID `zombie_napliv:scout_goggles` is registered without changing existing IDs.
- [ ] New item model and recipe JSON parse and load; both RU/EN language files parse.
- [ ] Old 0.8.1 worlds load with no change to coins, perks, wave progress or protocol 5.

## Scout Goggles behavior
- [ ] Item is available from Equipment shop for 250 coins, unlocks at actual world wave 5, and is sold as a single reusable item.
- [ ] Recipe uses tinted glass, spyglass, redstone and iron ingot and crafts one pair.
- [ ] Right-click highlights hostile Enemy mobs within 48 blocks for 200 ticks (10 seconds).
- [ ] Test zombies, baby zombies, skeletons, Strays, Wither Skeletons, creepers, spiders, pillagers, vindicators, evokers and ravagers.
- [ ] Test that other modded hostile mobs implementing Enemy are also highlighted.
- [ ] Enemies behind walls/terrain are still outlined; non-hostile animals, villagers and players are not highlighted.
- [ ] Mobs outside the 48-block radius are not highlighted.
- [ ] The item has a 600-tick (30-second) cooldown, is not consumed and loses no durability.
- [ ] When there are no hostiles nearby, the user receives feedback and no cooldown is applied.
- [ ] Scan does not deal damage, apply debuffs, move mobs or interfere with their target/pathfinding logic.
- [ ] Glowing expires after 10 seconds if no further scan is activated.

## Multiplayer and UI
- [ ] In multiplayer, nearby tracking players see the same glowing outlines; server is authoritative.
- [ ] Dedicated server loads without client-only references or missing assets.
- [ ] Tooltip clearly states the 48-block range, 10-second reveal and 30-second cooldown.
- [ ] 3D model looks correct in first person, third person, GUI, ground and item frame.
- [ ] Shop offer fits existing three-offer pages and remains purchasable without TaCZ.

## Honest limits
CI proves compilation, Forge reobfuscation and JAR packaging only. In-game behavior, entity outline rendering, model transforms and multiplayer synchronization still require a runtime test in a copied world.
