# QA checklist — Zombie Napliv 0.8.0

## Build and resources
- [x] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 clean build, reobfuscation and JAR upload (GitHub Actions run #237).
- [x] Manifest and JAR filename report 0.8.0 (artifact inspected).
- [x] Parse all changed/added JSON: machete, chainsaw, field medkit, Phoenix medkit, sledgehammer, recipes and RU/EN language files.
- [ ] Confirm old registry IDs, protocol 5, player coin keys, perk persistent keys and world SavedData load from 0.7.0 saves.

## Economy and wave progression
- [ ] Wave 1 pays 10; wave 50 pays 500; wave 51 pays 520; wave 100 pays 1,500; wave 300 pays 5,500.
- [ ] Completed waves 1–100 yield 63,250 coins from survival rewards alone.
- [ ] The payout remains once-per-wave, sleep-safe, restart-safe and unaffected by kill-bounty bonus perks.
- [ ] The reward marker handles an empty server at dawn and is not reset when a world is upgraded.
- [ ] Shockwave Brute bounty is higher than ordinary horde zombies.
- [ ] Manual strength 1–300 works in the UI and /horde power; size override is 1–60, 0 = auto.
- [ ] Verify manual 300 power drives zombie attributes/roles without integer overflow or crashes.

## Infinite TaCZ ammo
- [ ] Infinite Ammo perk unlocks at actual world wave 50 and costs 10,000 coins; strength override alone does not unlock it.
- [ ] Buying the perk creates one tacz:ammo_box with AllTypeCreative set.
- [ ] The universal box reloads every compatible TaCZ gun and does not decrement its reserve count.
- [ ] Magazine capacity, fire rate, reload animation and reload time remain normal.
- [ ] Box is restored after relog/death if missing; no duplicate is made if the same box is in inventory, offhand or nearby on the ground.
- [ ] Empty inventory does not create a repeated pile of dropped boxes.
- [ ] With TaCZ absent, perk purchase is blocked clearly and the rest of the mod still runs.

## Titan armor and survivor equipment
- [ ] Titan set unlocks at wave 50 and costs 18,000 coins.
- [ ] Each Titan piece has the intended +10 armor, +6 toughness, Protection IV, Unbreaking III and Mending; modifiers do not stack twice on re-equip.
- [ ] Phoenix Medkit fully heals, extinguishes fire, removes the listed effects, grants Resistance I/Regeneration II/Absorption II, consumes once and respects its 60-second cooldown.
- [ ] Phoenix Medkit cannot be wasted at full health with no listed negative effects.
- [ ] Sledgehammer AoE damages and knocks back nearby enemies, respects its cooldown, and never breaks blocks or creates a world explosion.
- [ ] Chainsaw right-click starts the saw; repeated close-range damage runs at the intended cadence, stops when released, and does not behave like an instant-kill sword.
- [ ] Baseball Bat costs 100; Machete costs 200 and has the slim model; chainsaw has the new bar/chain geometry.
- [ ] Field Medkit cross/strap geometry no longer overlaps and causes z-fighting.

## Horde abilities and ranged combat
- [ ] Shockwave Brute appears from wave 30, has a visible 24-tick windup, hits players/villagers in range, applies knockback/slowness and never breaks blocks.
- [ ] Acid Spitter throws a visible green splash potion; poison and slowness durations match the intended short effect.
- [ ] Electric, Frost, Pyro, Shadow and existing mutant roles still function.
- [ ] From wave 50, large hordes include at least 2–6 armed zombie shooters; the count scales with horde size.
- [ ] TaCZ gunner mobs choose visible nearby players over villagers, fire and reload correctly; without TaCZ, guaranteed shooters use bows/crossbows.
- [ ] Bow/crossbow damage and cooldowns scale as intended through wave 300.
- [ ] Skeleton and armed-zombie shares are noticeable at wave 100 without overwhelming early waves.
- [ ] Mob cap is 60 per active player cluster; reinforcement groups cap at 12 and TPS remains stable over long sessions.

## UI and compatibility
- [ ] Shop offer text wraps to multiple lines; no names, prices, unlock levels or effects are cut off.
- [ ] Check the shop at common resolutions (1920×1080, 1600×900, 1280×720) and smaller GUI scales.
- [ ] Horde Hub strength field accepts 1–300; horde-size field accepts 0–60.
- [ ] Both settings sync and persist after relog/restart; invalid values are rejected server-side.
- [ ] Test singleplayer, dedicated server, multiplayer, TaCZ installed/absent and coexistence with Village Reputation.
- [ ] Test on a copy of the world first.

## Honest limits
CI proves compilation, reobfuscation and packaging only. In-game combat feel, models/hand poses, TaCZ ammo integration, pathfinding, performance and wave-100+ balance require runtime tests.
