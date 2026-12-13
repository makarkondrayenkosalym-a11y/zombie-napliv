# QA checklist — Zombie Napliv 0.8.1

## Build and compatibility
- [x] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 compile, reobfuscation and JAR packaging pass (GitHub Actions run #246).
- [x] Manifest reports Implementation-Version 0.8.1; JAR size 181,985 bytes and SHA-256 recorded in SESSION_LOG.md.
- [ ] Existing registry IDs, protocol 5, player coin/perk keys and world SavedData load from 0.8.0 saves.
- [ ] TaCZ absent: mod loads and gunner fallback remains usable.
- [ ] TaCZ 1.20.1 present: API cache resolves, guns equip, draw, shoot, bolt and reload without reflection errors.

## Titan armor balance
- [ ] Set still unlocks at wave 50 and costs 18,000 coins.
- [ ] Each piece grants +2 armor / +1 toughness (full set +8/+4), plus Protection IV, Unbreaking III and Mending.
- [ ] Re-equipping/relogging does not duplicate attribute modifiers.
- [ ] Test PvE hits from normal zombies, Tanks, Shockwave Brutes and milestone Giants; the armor is strong but should not make the player effectively invulnerable.

## Abandoned horde cleanup
- [ ] Mobs with Horde tag are checked at a staggered 200-tick cadence; non-horde mobs are never affected.
- [ ] A mob with a living target is never cleaned up.
- [ ] A non-spectator player within 48 blocks resets/clears the abandonment timer.
- [ ] A targetless mob outside the player radius is removed only after 6,000 game ticks (five minutes) of continuous abandonment.
- [ ] A player returning before the grace period expires resets the timer and the mob remains.
- [ ] Live villager attacks continue while players are temporarily outside the area if the mob still has a live villager target.
- [ ] Test zombie, skeleton, Stray, Wither Skeleton, Giant and Ravager horde mobs.
- [ ] Confirm mobs in unloaded chunks are unaffected until loaded and ticking again.

## TaCZ performance and firing
- [ ] API lookup occurs lazily and is reused for subsequent shots/reloads.
- [ ] Gunner target scan is every 20 ticks with entity-ID staggering.
- [ ] Gunners still prioritize visible nearby players, can navigate around cover and do not remain stuck after invalid gun IDs/API errors.
- [ ] TaCZ firing cadence, ammo count, heat, bolt and magazine reload remain correct.

## Long-session / multiplayer
- [ ] Run waves 50 / 100 / 150 / 200 in a copied world and monitor TPS and loaded entity counts.
- [ ] Test solo, two players in one village, and players in separate village clusters.
- [ ] Test disconnect/reconnect, death/respawn, teleport and dimension changes.
- [ ] Test coexistence with Village Reputation, with and without TaCZ.

## Honest limits
No runtime Minecraft test is possible from CI alone. This checklist must be completed in-game; successful CI proves Java compilation, Forge reobfuscation and JAR packaging only.
