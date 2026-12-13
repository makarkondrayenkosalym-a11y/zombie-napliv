# QA checklist — Zombie Napliv 0.5.0 Survivor Progression

## Build and resources
- [ ] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 clean build, reobfuscation and JAR upload.
- [ ] Confirm manifest and filename report 0.5.0.
- [ ] Parse every JSON model, recipe, language file and advancement.
- [ ] Verify baseball_bat registry ID, creative tab, model, translations and recipe load.
- [ ] Confirm protocol remains 5 and old player coin data / horde SavedData load unchanged.

## Survivor perks and shop
- [ ] Shop has 13 tabs and the new Upgrades tab; paging and mouse wheel work.
- [ ] Perks cannot be bought before their unlock wave or more than once.
- [ ] Perk purchases deduct coins exactly once and sync the balance to the client.
- [ ] Field Medic adds +3 HP to medkits (10 total) and does not change cleanse/cooldown behavior.
- [ ] Scavenger increases kill rewards by 20%; bounty is still paid once per victim.
- [ ] Reinforced Vest reduces incoming damage by 10% without negative/zero damage bugs.
- [ ] Adrenaline grants Speed I after a horde kill and respects its 5-second cooldown.
- [ ] Second Wind cancels one lethal hit, applies its recovery effects and cannot trigger again for 10 minutes.
- [ ] All purchased perks and cooldown timestamps survive relog and player death/respawn.
- [ ] Multiplayer: perks are per-player and one player's purchase does not affect another player.

## New content and late waves
- [ ] Baseball Bat has the intended damage, 420 durability, knockback, particles and sound; no excessive knockback loop.
- [ ] Crafting recipe works and item name is correct in Russian and English.
- [ ] Plague Carrier begins appearing at wave 24, is not converted into a baby zombie, and has the correct name/hand item.
- [ ] Plague Carrier applies Hunger and Weakness only on player hits, with an 8-second per-zombie cooldown.
- [ ] Plague Carrier has its own sickly skin tint and visible green particle warning; other zombie textures remain unchanged.
- [ ] Plague Carrier bounty is paid once.
- [ ] Automatic mode scales beyond wave 100 in initial, fallback and reinforcement spawns.
- [ ] Manual 1–100 strength override still changes mob stats and unlocks perks, but does not prematurely mark a world-night milestone boss as defeated.
- [ ] Perk unlocks follow effective horde strength (automatic wave or manual override), not only the saved world-night counter.
- [ ] Wave 100 Colossus remains at 2,400 HP.
- [ ] Waves 120/140/160/180 spawn their distinct post-century boss names and increasing stats; no duplicate boss per milestone.
- [ ] Ordinary zombies, Plague Carriers, giant brutes and skeletons become progressively tougher after wave 100; skeleton and Wither Skeleton share rises without eliminating normal zombies.
- [ ] Horde Hub shows the Plague Carrier at wave 24 and post-century bosses at 120/140/160/180; next-unlock text remains correctly ordered.
- [ ] Confirm horde cap still bounds active horde mobs and reinforcement pacing remains stable.

## Regression and compatibility
- [ ] First horde spawns each active night and reinforcements continue through the night.
- [ ] Existing variants, skeleton tiers, block breaking/building and noise reactions still work.
- [ ] TaCZ installed: all weapon IDs and shop labels remain correct.
- [ ] TaCZ absent: non-TaCZ shop and perks still work without classloading errors.
- [ ] Village Reputation installed alongside Zombie Napliv.
- [ ] Dedicated server startup and multiplayer join with matching client/server JARs.
- [ ] Test in a copy of the world first.

## Honest limits
CI compilation and packaging do not prove in-game balance, combat timing, knockback feel, player-death persistence, boss pathfinding, multiplayer synchronization or TPS. These require Minecraft runtime tests.
