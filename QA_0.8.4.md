# Zombie Napliv 0.8.4 — QA checklist

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Shop unlock level
- [ ] Start on real progression wave 1, set manual horde strength to 300, then open the H shop.
- [ ] Scout Goggles (level 5), Sledgehammer (level 25), Phoenix Medkit (level 35), Titan armor (level 50) and the higher-tier gated items can all be purchased when coins are sufficient.
- [ ] Verify all currently defined Survivor Perks unlock when the manual strength override is 300, including perks gated at levels 100–150.
- [ ] Set manual strength to 20: Scout Goggles are available, Sledgehammer (25) and Phoenix Medkit (35) remain locked.
- [ ] Set manual strength to 34: Sledgehammer is available; Phoenix Medkit remains locked until level 35.
- [ ] Set manual strength to 35: Phoenix Medkit is available.
- [ ] Reset strength to Auto on real wave 1: the shop returns to real wave-based gating.
- [ ] Advance actual progression to wave 35 while in Auto: Phoenix Medkit unlocks.
- [ ] Check denial messages show the required and current horde levels accurately.
- [ ] Confirm changing manual strength does not change current night, duplicate/replay wave-completion rewards, or modify the last rewarded wave marker.

## Phoenix Medkit identity and behavior
- [ ] Buy Phoenix Medkit from the equipment tab and verify the inventory item is `zombie_napliv:phoenix_medkit`, not `zombie_napliv:field_medkit`.
- [ ] Verify its model is visually distinct: gold outer shell, white central case, bright medical cross and orange flame marker.
- [ ] Verify tooltip names the full-heal, cleansing, Resistance I, Regeneration II, Absorption II and 60-second cooldown behavior.
- [ ] Verify the ordinary Field Medkit tooltip explicitly says 7 HP and its narrower cleanse, making it clearly distinct from Phoenix.
- [ ] Use below maximum health: health becomes full, negative effects are removed, fire is extinguished, and the three defensive effects are applied.
- [ ] Verify it is consumed in Survival and not consumed in Creative.
- [ ] Verify the normal Field Medkit remains a separate item with its original +7 HP / perk bonus and does not receive Phoenix's stronger effects.
- [ ] Verify the Phoenix activation message and particles appear only after successful use.
- [ ] Verify the purchase deducts 900 coins and the reward is not replaced by a Field Medkit.

## Regression
- [ ] Existing player balances and survivor perks remain intact.
- [ ] 0.8.3 admin coin commands still work and sync the shop UI.
- [ ] Existing item registry IDs and network protocol 5 remain unchanged.
- [ ] Singleplayer and dedicated-server tests pass with matching client/server JARs.
- [ ] Test with Village Reputation and with/without optional TaCZ installed.

## Validation boundary
A successful GitHub Actions run proves Java compilation, Forge reobfuscation and packaging only. It does not replace the in-game tests above.
