# Zombie Napliv 0.8.1 — code audit

## Strong foundations

- **Server authority:** coin balances, purchases, wave progression, rewards and horde settings are handled and validated server-side. Shop requests validate category/index, unlock wave, balance and a short transaction cooldown.
- **Reliable progression:** world wave and reward markers are saved. The initial horde does not consume a night until at least one mob is actually spawned, and failed spawn placement retries rather than silently skipping the assault.
- **Bounded combat load:** horde spawning is capped per player cluster; reinforcement groups are smaller and paced; nearby-AI scans are staggered; TaCZ remains optional and has a vanilla crossbow fallback.
- **Readable enemy mechanics:** specialist roles have visible names, attack cooldowns, telegraphs and distinct roles. Stone breaching uses an explicit whitelist that excludes ores, containers, obsidian and bedrock.
- **Compatibility discipline:** old item IDs, coin/perk persistent keys, SavedData fields and network protocol 5 are retained.

## Weak points found and addressed in 0.8.1

1. **Titan armor overpowered the endgame.** Four pieces each granting +10 armor and +6 toughness added +40 armor and +24 toughness on top of netherite. The bonus is now +2 armor and +1 toughness per piece (+8/+4 total), with the existing enchantments retained.
2. **Persistent named horde mobs could accumulate.** Some skeletons, giants and ravagers are explicitly persistence-required; special zombies may also stay because they have custom names. A safe cleanup now starts a five-minute timer only when the mob has no living target and no non-spectator player within 128 blocks. A nearby player or live target resets the timer. Checks are staggered to avoid a single large cleanup spike.
3. **TaCZ shooting performed repeated reflective lookups.** Gunner tick logic previously resolved API methods during each shot and bolt/reload path, and retargeted every 10 ticks. API classes/Method handles are now cached per loader and retarget checks are spaced to 20 ticks with entity-ID staggering.

## Strengths deliberately retained

- Survival completion coins are paid once per completed wave; kill-bounty bonus perks do not multiply that fixed reward.
- Real world progression is distinct from manual power override, so changing test difficulty does not prematurely unlock permanent progression.
- A full active-mob cluster does not block the next night's progression.
- TaCZ is still optional. Unsupported reflection calls fall back to a crossbow rather than leaving a gunner stuck forever.
- Cleanup does not target normal vanilla mobs, non-horde entities, active attacks or mobs currently fighting a live target.

## Remaining risks — require in-game QA

- TaCZ API behavior can only be verified with the exact TaCZ 1.20.1 build and its content pack installed.
- Verify Titan armor modifiers and vanilla protection enchantments produce the intended damage reduction in actual combat.
- Verify cleanup after player retreat, teleport, death, disconnect, dimension change and village evacuation. Ensure a live villager target protects an ongoing siege.
- Run a long session through waves 50, 100, 150 and 200 with multiple players; observe TPS, entity count, pathfinding and projectile volume.
- Test the shop/Horde Hub at low GUI scales, on a dedicated server, in multiplayer and alongside Village Reputation.
- Economy risk to watch: renewable animal/villager/pillager farms may generate coins faster than intended. No bounty system change was made in this audit to avoid breaking established progression.
- Build success proves compile/reobfuscation/package only. It does not prove combat balance, model appearance, pathfinding or multiplayer behavior.
