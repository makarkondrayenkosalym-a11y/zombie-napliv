# Zombie Napliv 0.8.5 — QA checklist

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Progressive kill bounty
- [ ] At horde level 1, an ordinary horde zombie pays 3 coins.
- [ ] At horde level 10, an ordinary horde zombie pays 7 coins.
- [ ] At horde level 50, an ordinary horde zombie pays 25 coins.
- [ ] At horde level 100, an ordinary horde zombie pays 48 coins.
- [ ] At horde level 200, an ordinary horde zombie pays 93 coins.
- [ ] At horde level 300, an ordinary horde zombie pays 138 coins.
- [ ] Each special horde archetype receives the same additional floor(level / 4) bonus on top of its existing bounty, preserving the existing relative differences.
- [ ] Scavenger and War Profiteer multipliers apply after the new progression bonus.
- [ ] Non-horde vanilla zombies, animals, villagers and unrelated vanilla mobs do not receive the new bonus.
- [ ] Player-owned projectile kills, direct melee kills and TaCZ gunner kills still award coins once to the correct player.
- [ ] Each victim pays only once; repeated death callbacks or entity removal cannot duplicate payment.
- [ ] Manual power override 300 stamps new horde mobs with level 300 for bounty calculation; Auto mode uses actual progression.
- [ ] Wave-completion reward is unchanged and remains once per wave. Existing saved balances are retained.

## Shop progression regression
- [ ] On real wave 1 with manual strength 300, Scout Goggles, Sledgehammer, Phoenix Medkit and all level-gated offers/perks can be purchased with sufficient coins.
- [ ] At manual strength 20, offers requiring level 25 or 35 remain locked.
- [ ] At manual strength 35, Phoenix Medkit unlocks.
- [ ] Returning to Auto on real wave 1 restores the normal progression gates.
- [ ] No changes to the real world night counter or last-wave reward marker when strength is adjusted.

## Phoenix Medkit regression
- [ ] Phoenix shop purchase yields `zombie_napliv:phoenix_medkit`, not Field Medkit.
- [ ] Its distinct gold-white model, cross/flame marker and RU/EN tooltips load.
- [ ] Full heal, cleanse, Resistance I, Regeneration II, Absorption II, 60-second cooldown and Survival consumption work.
- [ ] Ordinary Field Medkit still gives its normal 7 HP heal before perks.

## Compatibility and persistence
- [ ] Existing coin balances, perk keys, saved wave progress and protocol 5 remain compatible.
- [ ] Singleplayer and dedicated-server tests pass with matching client/server JARs.
- [ ] Test with Village Reputation and with/without optional TaCZ installed.

## Validation boundary
A successful GitHub Actions run proves Java compilation, Forge reobfuscation and packaging only. It does not replace the in-game tests above.
