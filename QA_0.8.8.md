# Zombie Napliv 0.8.8 — QA checklist

Minecraft 1.20.1 · Forge 47.2.0 · Java 17 · Network protocol 6

## Twenty extra mutants
- [ ] At horde level 20, Stunner can spawn; its close-range pulse is telegraphed, lasts under two seconds and cannot chain continuously from one mob (360-tick cooldown).
- [ ] Extra mutant chance starts at 7% at level 20 and rises gradually to a 20% cap; at level 20 only Stunner is unlocked, then one additional type unlocks every four levels through 96.
- [ ] Concussive Spitter cooldown is 220 ticks; Disruptor and Siege Bomber cooldowns are 320 ticks. Confirm stun control windows remain short and do not lock players repeatedly.
- [ ] The other 19 mutant classes unlock in four-level steps from 24 to 96 and display the correct custom names in the world and Horde Hub.
- [ ] Toxic Spitter throws a poison/weakness splash; Fireball Spitter launches a small fireball that bursts on entity/block impact; Concussive Spitter creates an area stun burst.
- [ ] Frost Nova slows nearby players; Volt Pouncer performs a controlled dash; Webber launches a slowing projectile.
- [ ] Leech heals itself on hit; Blinder applies brief blindness; Smoker produces a short smoke/blindness cloud.
- [ ] Acid Claw, Plague Brute and Shield Crusher apply their intended melee debuffs.
- [ ] Siren and War Howler buff only nearby horde members; Rift Stalker gets a brief invisibility/speed window.
- [ ] Napalm Spitter's fireball applies a larger burn blast; Acid Bloater releases a short toxic cloud when killed.
- [ ] Disruptor pulse and Siege Bomber blast apply short stun effects and do not destroy blocks.
- [ ] All special abilities work only on horde-tagged zombies with the extra-mutant NBT index; legacy mobs without the new tag do not accidentally become Stunners.
- [ ] New roles do not become guaranteed TaCZ gunners or have their signature items overwritten by ranged loadout fallback.

## Minigun and shop balance
- [ ] M134 Minigun costs exactly 5,000 coins and unlocks at horde level 75 in Auto progression.
- [ ] Manual strength 74 keeps it locked; manual strength 75 unlocks it. Manual 100 also unlocks it while world night remains 1.
- [ ] Verify TaCZ gun creation and delivery with TaCZ installed; without TaCZ, heavy-weapons category remains safely unavailable.
- [ ] Existing player balances, kill-bounty values, survival reward formula and other prices are unchanged.
- [ ] Iron fortifications are sold correctly: 32 iron bars / 650 coins / level 10; 8 iron blocks / 1,500 coins / level 20; 4 iron doors / 1,100 coins / level 20.

## Survivor perks
- [ ] Extra Hearts costs 4,500 coins, unlocks at level 25 and adds +4 max health (two hearts).
- [ ] Extra Hearts modifier persists across death, clone and relog without stacking duplicate attribute modifiers.
- [ ] Field Regeneration costs 6,500 coins, unlocks at level 45 and grants Regeneration I for four seconds after a credited horde kill, with a 12-second cooldown.
- [ ] Field Regeneration does not trigger on unrelated passive-mob kills or at full health; cooldown persists through player clone/death.

## Siege and fortification safety
- [ ] Wooden doors/planks/logs become faster to breach after level 20, without instant block deletion.
- [ ] Ordinary horde members can select stone whitelist blocks from level 20; specialists break them faster.
- [ ] Ores, containers, obsidian, bedrock, iron blocks/bars/doors and iron trapdoors cannot be destroyed by the horde breaking routine.
- [ ] Block breaking/building still obeys both the saved setting and vanilla mobGriefing.
- [ ] Iron fortifications can be placed and act as reliable defensive materials during 20+ waves.

## Performance / compatibility
- [ ] Test 60 active horde mobs and late-wave mixed mutant packs; inspect TPS, server log and particle/network load.
- [ ] Test singleplayer and dedicated-server play with matching protocol-6 clients.
- [ ] Test with Village Reputation and with/without optional TaCZ.
- [ ] Existing 0.8.7 world loads; player coins/perks, wave/night data and manual strength are retained.
- [ ] Test a copied world before using the update in the main survival save.

## Validation boundary
A successful GitHub Actions run proves compilation, Forge reobfuscation and packaging only. Mutant combat, projectile impact, balance, block protection, performance and multiplayer still need in-game verification.
