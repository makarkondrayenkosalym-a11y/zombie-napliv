# Zombie Napliv 0.8.6 — QA checklist

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Visual role identity
- [ ] Electric, Frost, Acid/Spitter, Medic, Shieldbearer, Pyro/Bomber, Shadow, Berserker, Leader, Heavy/Tank, Runner/Leaper/Flyer and Hunter/Breacher auras use their intended particles.
- [ ] Aura pulses are staggered; 60+ active horde entities do not produce a constant particle wall or major server/network spike.
- [ ] Cadaver and Plague Carrier keep their existing trails without duplicate or overly dense effects.

## Combat feedback
- [ ] Frost melee hits apply the existing Slowness and show snowflake particles.
- [ ] Electric melee hits show sparks without changing damage/effect balance.
- [ ] Pyro melee hits show flame particles and briefly ignite the target; ranged fire arrows still work.
- [ ] Shieldbearer mitigation remains 55% of incoming damage (minimum 0.5) and produces a brief block cue.
- [ ] Ordinary horde kills produce a subtle XP-like sound and small particles; special/elite kills use the stronger effect.
- [ ] Giant/final-boss kills use the boss celebration; no unrelated vanilla mob kill triggers it.
- [ ] The player coin balance, bounty formula, perk multiplier and one-time payment are unchanged.

## Horde arrival and bosses
- [ ] First horde each night plays one Raid Horn cue near the village and an ash particle cue.
- [ ] Reinforcement groups do not repeat the horn.
- [ ] Giant warning remains telegraphed; final boss has a subtle aura and stronger stomp impact.
- [ ] No changes to damage radius, stomp damage, knockback, horde spawn count, reinforcements or mob cap.

## Regression / compatibility
- [ ] Manual power override, Auto mode, 100+ strength and night-long reinforcements still work.
- [ ] Shop unlock fixes, Phoenix Medkit, Scout Goggles, coin admin commands and Survivor Perks still work.
- [ ] Run singleplayer and dedicated-server tests; check that a server with no connected client does not load client-only classes.
- [ ] Test with Village Reputation and with/without optional TaCZ installed.
- [ ] Compare TPS and particle/network load during multiple 100+ waves.

## Validation boundary
A successful GitHub Actions run proves Java compilation, Forge reobfuscation and packaging only. In-game visual, multiplayer, balance and performance checks remain necessary.
