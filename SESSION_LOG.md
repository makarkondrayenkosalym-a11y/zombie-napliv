# Session handoff — Zombie Napliv 0.8.8 Mutant Siege and Survivor Balance

## Current 0.8.8 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.8-mutant-siege-and-survivor-balance`, based on `feature/0.8.7-shop-unlocks-and-survival-payouts`.
- Version: 0.8.8; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol 6.
- Twenty extra mutants unlock from level20 to96; Horde Hub now lists 58 enemy/boss types. Their chance starts at 7% at wave20 and ramps to a 20% cap; ordinary infected remain the majority.
- New abilities include stun pulse, toxic potion, impact fireball, concussive stun projectile, frost nova, electric pounce, web projectile, leech heal, blindness, smoke cloud, melee debuffs, support howls, invisibility, napalm projectile, acid death cloud and an entity-only Siege Bomber blast.
- Explosive mutant projectiles and pulses never damage blocks; they use particles/sounds plus damage/effects on nearby players only.
- M134 Minigun costs 5,000 and unlocks at level75 in Auto. Manual override tier still unlocks it when selected at75+.
- Shop fortifications: 32 iron bars for650 (level10), 8 iron blocks for1,500 (level20), 4 iron doors for1,100 (level20). Iron doors and iron trapdoors are explicitly protected from the generic wooden-door breaching path.
- Wood destruction speeds up after level20; ordinary zombies slowly attack the safe stone whitelist starting level20; specialist demolition remains faster.
- Added Extra Hearts (+4 max HP, level25, 4,500) and Field Regeneration (Regeneration I for 4s after a credited horde kill, 12s cooldown, level45, 6,500).
- No changes to player balances, kill-bounty math, survival payouts, SavedData schema, registry/item IDs or network protocol6.
- CI SUCCESS on code/documentation head `da0cf5e0ec43a93cbdf1d1a62731efd1dfb3cf09`, run #49121365523; Java 17 compile, Forge reobfuscation and artifact upload passed. Artifact ID `16679142186`.
- Verified JAR `zombie_napliv-0.8.8.jar` manifest version 0.8.8; 200,918 bytes; SHA-256 `dfd33572f70490fb0a80147faf961b24ae14f8d8701c8ff23d1717fe13506444`. Runtime checks remain required; see QA_0.8.8.md.
- Main untouched. Intended PR target: `feature/0.8.7-shop-unlocks-and-survival-payouts`.

---

# Session handoff — Zombie Napliv 0.8.7 Shop Unlocks and Survival Rewards

## Current 0.8.7 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.7-shop-unlocks-and-survival-payouts`, based on `feature/0.8.6-combat-effects-polish`.
- Version: 0.8.7; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol 6.
- Added persisted `ShopUnlockOverride` in HordeSavedData. Manual strength sets it together with PowerOverride; switching to Auto/reset clears both. Legacy worlds migrate from old PowerOverride.
- Manual strength 100 unlocks store/perks through tier 100 even while actual world night is 1. Auto mode uses actual world night. Setting manual strength does not advance night progression or change payout history.
- Shop/perk error messages now identify the unlock tier and its source.
- Bumped network protocol 5 -> 6 to prevent older client/server versions from silently using stale shop-unlock code. All multiplayer peers need the same 0.8.7 JAR.
- Survival payout formula: waves 1–50 remain 10 coins per wave; after wave 50, `500 + 20*d + d*d/5`, with d=wave-50. Payout examples: 51=520, 100=2,000, 150=4,500, 200=8,000, 300=18,000. Waves 1–100 total 71,835 coins. Kill rewards/prices/current balances unchanged.
- Build/runtime status pending for this head. See QA_0.8.7.md; actual Minecraft tests are still required.
- Main untouched. Intended PR target: `feature/0.8.6-combat-effects-polish`.

---

# Session handoff — Zombie Napliv 0.8.6 Combat Feedback

## Current 0.8.6 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.6-combat-effects-polish`, based on `feature/0.8.5-wave-scaled-bounties`.
- Version: 0.8.6; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; protocol remains 5.
- Added low-frequency staggered visual auras for special zombie roles, distinct frost/electric/pyro hit feedback and a shield-block cue.
- Added subtle horde-kill coin feedback, stronger elite/boss takedown effects, a final-boss aura and heavier giant stomp impact.
- Initial horde arrival plays one warning horn and ash cue; reinforcements stay quiet.
- No changes to coin math, spawn size, reinforcement pacing, mob stats except a short ignition effect from Pyro melee hits, SavedData schema, item IDs, shop, registry or protocol.
- Build/runtime status: pending for this head. See QA_0.8.6.md. Do not equate CI success with in-game verification.
- Main untouched. Intended PR target: `feature/0.8.5-wave-scaled-bounties`.

---

# Session handoff — Zombie Napliv 0.8.5 Progressive Kill Bounties

## Current 0.8.5 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.5-wave-scaled-bounties`, based on `feature/0.8.4-shop-unlocks-phoenix-medkit`.
- Version: 0.8.5; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; protocol remains 5.
- Every horde-tagged kill now adds `floor(horde level / 4)` coins to that mob's existing type-specific reward. Normal zombies, skeletons and all specialist horde roles get it. Non-horde vanilla mobs, animals and villagers keep their previous bounty.
- The bonus is applied before SurvivorPerks coin multipliers, so Scavenger/War Profiteer continue to scale the full reward. HordeManager passes the effective horde strength to the role configurators, which stamp the same level into NIGHT_TAG. Manual strength 300 therefore uses level 300 bounty values.
- Ordinary horde zombie total: level 1 = 3; 10 = 7; 50 = 25; 100 = 48; 200 = 93; 300 = 138 coins. Formula: old base `3 + level / 5` plus new `floor(level / 4)`.
- No change to coin balance NBT key, existing balances, item prices, survival wave payouts, world SavedData schema or protocol.
- 0.8.4 baseline shop-unlock and Phoenix presentation fix is retained; 0.8.3 admin coin commands are retained through ancestry.
- 0.8.4 baseline CI run #49107794579 passed Java 17 build, reobfuscation and artifact upload for 0.8.4. Artifact ID 16673219216. It did not receive runtime testing.
- Updated README, CHANGELOG, version metadata; added QA_0.8.5.md and HANDOFF_0.8.5.md.
- 0.8.5 build/runtime verification pending. See QA_0.8.5.md. Do not claim a tested 0.8.5 JAR until CI succeeds and exact artifact is inspected.
- Main untouched. Intended PR target: `feature/0.8.4-shop-unlocks-phoenix-medkit`.

---

# Session handoff — Zombie Napliv 0.8.4 Shop Unlocks and Phoenix Medkit

## Current 0.8.4 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.4-shop-unlocks-phoenix-medkit`, based on `feature/0.8.3-coin-admin-command` at `2a986175cc30b49faedc04f9f82ca9eecd5cadc9`.
- Version: 0.8.4; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Unlocks now use the effective tier: actual world progression night in Auto mode, selected manual horde strength whenever a power override is active. Manual strength 300 therefore unlocks all current shop and perk tiers while the real progression can remain on wave 1. This does not mutate currentNight, the last-wave-reward marker, or the survival-reward history.
- Added HordeSavedData.getEffectiveUnlockLevel() and used it for shop and Survivor Perks checks. Updated lock messages, shop descriptions and README.
- Phoenix Medkit remains its own registry object zombie_napliv:phoenix_medkit and its shop offer references that RegistryObject. Rebuilt its model as a separate gold-and-white case with a prominent medical cross and flame marker. Added RU/EN tooltips describing full heal, debuff cleanse, Resistance I, Regeneration II and Absorption II, plus activation message and flame particles. Existing Phoenix effects, one-use survival consumption and 60-second cooldown remain. Added contrasting Field Medkit tooltips (base 7 HP and narrower cleanse) so both items are distinct in inventory.
- Added QA_0.8.4.md and HANDOFF_0.8.4.md. Static checks passed: both language JSON files parse, the Phoenix model JSON parses with 10 elements, distinct item registration and offer reference are present, and both shop/perk gate paths use the shared effective unlock level.
- This branch includes 0.8.3 operator coin commands. Main is untouched. PR #13 remains a separate draft branch.
- CI/runtime status: pending for the 0.8.4 head. A successful CI run proves compilation/reobfuscation/package only, not in-game visuals or behavior.
- Runtime checklist: test wave 1 + manual 300, lower manual levels 20/34/35, Auto restoration, Phoenix registry ID/model/tooltip/use effects, dedicated server and legacy player balances. See QA_0.8.4.md.

---

# Session handoff — Zombie Napliv 0.8.2 Scout Goggles

## Current 0.8.2 update
- Repository: makarkondrayenkosalym-a11y/zombie-napliv
- Branch: feature/0.8.2-scout-goggles, based on feature/0.8.1-balance-performance-hardening at 94802ef1f44ad7d0bad5d625919c102b87c12319.
- Intended PR target: feature/0.8.1-balance-performance-hardening. Do not merge to main unless explicitly requested.
- Version: 0.8.2; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Added reusable 3D Scout Goggles item. Item ID: zombie_napliv:scout_goggles.
- Right-click scans a 48-block radius and applies vanilla Glowing for 200 ticks (10 seconds) to all nearby living entities implementing the hostile Enemy interface. Includes vanilla zombies, skeletons, creepers, pillagers and other hostile mobs using that interface; compatible modded enemies are also highlighted if they implement Enemy.
- Cooldown: 600 ticks (30 seconds). Item is not consumed, has no durability cost and does not damage/slow enemies. If no hostile mobs are found, it gives feedback and does not start the cooldown.
- Equipment shop offer: 250 coins, unlocked at actual world wave 5. Added a shaped recipe using tinted glass, spyglass, redstone and iron ingot; also available in the Tools & Utilities creative tab.
- Added 3D goggles model, Russian and English item/tooltips/status messages, scan sound and activation particles.
- Existing item IDs, personal coin/perk keys, world SavedData schema and network protocol 5 are retained.
- Test plan: QA_0.8.2.md.
- Important runtime detail: vanilla Glowing is synchronized by the server, so players tracking the same mob should see its outline. Confirm the exact client/multiplayer experience in game.

## Validation status
- CI status: pending for version 0.8.2.
- JAR output: `build/libs/zombie_napliv-0.8.2.jar`.
- Runtime verification: pending. Test all requested hostile classes, range edge, wall visibility, 10-second expiration, 30-second cooldown, no-threat behavior, multiplayer and dedicated server.
- Branch and PR target remain separate from main. Do not merge to main unless explicitly asked.

---

# Session handoff — Zombie Napliv 0.8.1 Balance and Performance Hardening

## Current 0.8.1 update
- Repository: makarkondrayenkosalym-a11y/zombie-napliv
- Branch: feature/0.8.1-balance-performance-hardening, based on feature/0.8.0-endgame-armory-mutants at 3b3dcc8df427738fb8ae14f96a65ba9245960011.
- Intended PR target: feature/0.8.0-endgame-armory-mutants. The 0.8.0 branch and main remain untouched.
- Version: 0.8.1; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Nerfed Titan set from +10 armor / +6 toughness per piece to +2 armor / +1 toughness per piece (+8/+4 across the full four-piece set), retaining Protection IV, Unbreaking III and Mending.
- Added abandoned-horde cleanup for any Horde-tagged Mob (zombies, skeletons, giants and ravagers): check is staggered every 200 entity ticks; starts a 6,000-game-tick grace window only when no player is within 48 blocks and there is no living target. Any nearby player or valid target cancels the timer.
- Cached TaCZ reflection API and Method handles lazily per class loader. Gunner target reacquisition now runs every 20 ticks with entity-ID staggering. TaCZ remains optional and existing crossbow fallback is retained.
- Existing item IDs, persistent coin/perk keys, world SavedData schema and network protocol 5 are retained.
- Audit: AUDIT_0.8.1.md. Test checklist: QA_0.8.1.md.
- Runtime verification remains required, especially abandoned-mob cleanup, TaCZ mobs, Titan damage mitigation, 100+ wave TPS and multiplayer with Village Reputation.

## Validation status
- GitHub Actions run #246 SUCCESS on source commit b8e5cf2c06571752ef210ff3138ce9e5d0f47d68: Java 17 compilation, Forge reobfuscation and JAR upload passed.
- Build run: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv/actions/runs/49102809444
- Artifact ID: 16670979603; archive name: `zombie-napliv-forge-1.20.1`.
- Extracted JAR: `zombie_napliv-0.8.1.jar`, 181,985 bytes; manifest Implementation-Version: 0.8.1.
- JAR SHA-256: `336c9c59bfa5eefd8ee9633969f083f3ed1fd24ec3c7570ed71fbf767842f054`.
- Inspected artifact contents: HordeManager, HordeZombieLogic, SurvivorPerks, TaczMobWeaponLogic$Api and SupplyExchange classes are present.
- Runtime verification remains pending; CI proves compilation/reobfuscation/packaging, not in-game balance or pathfinding.
- Main and the 0.8.0 base branch remain untouched. PR target is the 0.8.0 feature branch, not main.

---

# Session handoff — Zombie Napliv 0.8.0 Endgame Survival and Armory

## Current 0.8.0 update
- Repository: makarkondrayenkosalym-a11y/zombie-napliv
- Branch: feature/0.8.0-endgame-armory-mutants, based on feature/0.7.0-wave-rewards-veteran-perks. The 0.7.0 branch and main remain untouched.
- Intended PR target: feature/0.7.0-wave-rewards-veteran-perks. Do not merge to main unless explicitly requested.
- Version: 0.8.0; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Economy: waves 1–50 pay wave × 10; from wave 51 onward pay 500 + (wave − 50) × 20. Wave 100 pays 1,500 coins; cumulative wave rewards through 100 = 63,250.
- Added Infinite Ammo perk at wave 50 for 10,000 coins. It uses TaCZ IAmmoBox.setCreative(stack, true) on the universal ammo_box item; infinite reserve applies to compatible guns, but normal magazines and reload timing remain. The dependency is optional; the perk is blocked if TaCZ is absent. Box restoration checks inventory, offhand and nearby dropped items to avoid duplicate piles.
- Added Titan netherite armor set at wave 50 / 18,000 coins. Each armor piece receives +10 armor and +6 toughness plus Protection IV, Unbreaking III and Mending.
- Added Phoenix Medkit (full heal, debuff/fire cleanse, short Resistance/Regeneration/Absorption), Sledgehammer (area shockwave, no block damage) and a hold-right-click Chainsaw saw mode with repeated undead damage.
- Reduced Baseball Bat to 100 coins and Machete to 200 coins; Chainsaw is 850, Sledgehammer 950 (wave 25), Phoenix Medkit 900 (wave 35).
- Added Shockwave Brute from wave 30. It warns with a 24-tick windup, then damages/knocks back nearby players and villagers and applies Slowness; no blocks are broken. Spitters now throw a visible green splash potion with short Poison/Slowness.
- Late hordes have more armed infected and skeletons. TaCZ gunners actively prioritize visible players; each large horde guarantees 2–6 armed zombie shooters from wave 50. Bow/crossbow damage is stronger and cadence slightly faster.
- Raised active horde cluster limit from 48 to 60 and reinforcement group cap from 10 to 12. This is intentionally a bounded increase for TPS protection.
- Manual horde strength is now 1–300. Manual zombie count is separately adjustable from 1–60, with 0 = automatic. Updated Horde Hub and server validation.
- Shop offer descriptions wrap to up to five lines on a three-offer page. Added RU/EN names, models and recipes for Phoenix Medkit and Sledgehammer; slimmed Machete; refined Chainsaw chain geometry; removed Field Medkit intersections.
- QA checklist: QA_0.8.0.md.

## Validation status
- GitHub Actions run #237 SUCCESS: Java 17 compile, Forge reobfuscation and JAR packaging passed.
- Build run: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv/actions/runs/49101042869
- Artifact ID: 16670980770, archive: `zombie-napliv-forge-1.20.1`.
- Extracted JAR: `zombie_napliv-0.8.0.jar`, 179,345 bytes. Manifest Implementation-Version: 0.8.0.
- JAR SHA-256: `4889ffb3e93613ee64030360285c87cebecae3cb07d3cc5b69c55f6003d69a6d`.
- JAR inspected: ModItems, ChainsawItem, ChainsawCombatHandler, PhoenixMedkitItem, SledgehammerCombatHandler, CoinEconomy, HordeManager, HordeZombieLogic and SurvivorPerks classes are present; new item models and recipes are packaged.
- Draft PR #10: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv/pull/10; head `feature/0.8.0-endgame-armory-mutants` → base `feature/0.7.0-wave-rewards-veteran-perks`. PR is open and mergeable; not merged.
- Runtime verification: not performed. Specifically test TaCZ ammo box behavior, shop transactions, armor attribute modifiers, chainsaw/sledgehammer combat, Shockwave Brute pathfinding/effects, potion trajectory, GUI at low resolutions, multiplayer and long-session TPS.
- Test on a copy of the world first. CI proves compile/reobfuscation/packaging, not in-game balance.
- Main and the 0.7.0 base branch remain untouched.

---

# Session handoff — Zombie Napliv 0.7.0 Wave Rewards and Veteran Perks

## Current 0.7.0 update
- Repository: makarkondrayenkosalym-a11y/zombie-napliv
- Branch: feature/0.7.0-wave-rewards-veteran-perks, created from successful 0.6.0 source head bd5b81838aa115a73d729516b567d79d2c64f4c4.
- Intended PR target: feature/0.6.0-siege-and-survivor-arsenal. Do not merge to main unless explicitly requested.
- Version: 0.7.0; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Added once-per-night completion reward: actual world wave × 10 coins per online non-spectator player. Reward is saved, sleep-safe and not affected by kill-bounty perks.
- Added persisted SavedData marker for the last wave rewarded; old worlds initialize it to their current wave to prevent retroactive payouts.
- Rebalanced perk costs and gates. Gates now use actual world progression rather than manual 1–100 horde strength.
- Added Assault Training (+15% damage to Horde-tagged mobs), Veteran Heart (+4 maximum health with a stable attribute UUID) and Veteran Armor (additional 8% damage reduction; vest + armor = 18%).
- Repriced armor sets, high-tier machine guns/heavy weapons, repeat medkits and TaCZ ammunition; cheap attachments remain unchanged.
- Hardened coin arithmetic; existing persistent coin keys, perk keys, item IDs, shop category IDs and protocol 5 remain unchanged.
- QA checklist: QA_0.7.0.md.

## Validation status
- GitHub Actions run #186: SUCCESS on code commit 82736adef8912a1f4048173c4ed9c49e38922d17. Java 17 compile, Forge reobfuscation and JAR artifact upload all passed.
- Artifact: `zombie-napliv-forge-1.20.1`, artifact ID 16669572536, built JAR `zombie_napliv-0.7.0.jar` (161,004 bytes).
- JAR inspected: manifest Implementation-Version is 0.7.0; HordeSavedData, HordeManager, CoinEconomy, SurvivorPerks and AchievementHandler classes are present.
- JAR SHA-256: `4889ffb3e93613ee64030360285c87cebecae3cb07d3cc5b69c55f6003d69a6d`.
- Build run: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv/actions/runs/49098333745
- Draft PR #9: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv/pull/9, targets feature/0.6.0-siege-and-survivor-arsenal. Do not merge to main unless explicitly requested.
- Runtime verification: not performed; see QA_0.7.0.md. CI proves compile/reobfuscation/packaging, not in-game balance or multiplayer behavior.
- Main untouched. No merge performed.

---

# Session handoff — Zombie Napliv 0.6.0 Siege and Survivor Arsenal

## Current 0.6.0 update
- Repository: makarkondrayenkosalym-a11y/zombie-napliv
- Branch: feature/0.6.0-siege-and-survivor-arsenal, based on feature/0.5.0-survivor-progression at 09ec611461727ed497326621956361ebcbf7b096.
- Version: 0.6.0; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; protocol remains 5.
- Added five late-game perks: Tactical Sprint (60), Combat Reflex (75), Blood Harvest (90), Field Surgeon (100), War Profiteer (125). Server validates unlock wave, one-time ownership and coin payment; flags/cooldowns copy on death and persist in player NBT.
- Field Surgeon stacks with Field Medic for +7 HP total and reduces medkit cooldown to 3 seconds. Scavenger and War Profiteer add +20 percentage points each, for +40% when both are owned.
- Added rare vanilla Ravager Siege Beast from wave 60 with Horde/Siege tags, custom stats/name and bounty; it counts toward the existing 48-mob cluster cap and scales beyond 100.
- Added vanilla-textured 3D Machete, iron-and-stick recipe, 320-coin equipment offer, creative tab registration and RU/EN names.
- Fixed initial automatic horde spawn strength to use uncapped world wave; manual override still stays within 1–100.
- Existing protocol 5, SavedData schema, coin key, previous item IDs and shop category IDs are unchanged.
- See QA_0.6.0.md for the full checklist.

## Validation status
- GitHub Actions build and artifact: pending for this branch.
- Runtime testing in Minecraft: pending. Specifically test perk cooldowns, Ravager AI/spawn rate, model transforms, wave 100+ stats, multiplayer, dedicated server, TaCZ and Village Reputation combinations.
- Do not claim runtime validation from CI alone. Main is untouched; PR should target feature/0.5.0-survivor-progression.

---

# Session handoff — Zombie Napliv 0.5.0 Survivor Progression

## Current 0.5.0 update
- Repository: makarkondrayenkosalym-a11y/zombie-napliv.
- Branch: feature/0.5.0-survivor-progression, created from feature/0.4.2-performance-and-variants at 0.4.2 head 8bb82af4ecc158a004625aad81911a86b49023f3.
- PR #7: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv/pull/7 (OPEN, DRAFT), base feature/0.4.2-performance-and-variants. Do not merge to main unless explicitly requested.
- Version: 0.5.0; Minecraft 1.20.1 / Forge 47.2.0 / Java 17. Network protocol remains 5.
- Added SurvivorPerks: Field Medic (350 coins, strength 5, +3 medkit healing), Scavenger (700, strength 10, +20% kill rewards), Reinforced Vest (1,200, strength 20, -10% incoming damage), Adrenaline (1,800, strength 35, short Speed I after horde kill), Second Wind (2,800, strength 50, cancels one lethal hit with 10-minute cooldown). Server validates effective strength, balance and one-time purchase. Player persistent NBT stores ownership/cooldowns and clone handler copies it on death.
- Added shop category 12, Улучшения, without changing existing category IDs or network protocol. The new tab reuses the existing trade request packet and server-side validation.
- Added baseball_bat item: iron-tier sword stats tuned for moderate damage, 420 durability, custom 3D model using vanilla spruce/dark-oak block textures, spruce-plank recipe and controlled knockback against undead. Russian/English translations and Equipment shop offer included.
- Added Plague Carrier zombie from wave 24: 4.5% starting chance scaling gently to 10%, custom name and fermented spider eye, 50–120 HP by wave, a sickly yellow-green skin tint, visible green warning particles, Hunger/Weakness on player melee hit with an 8-second per-zombie cooldown, and 10+wave/3 bounty. Baby-zombie randomization excludes this special role.
- Fixed late-wave scaling without breaking manual overrides: automatic effective power now follows the uncapped current night, and all spawn paths pass world night and effective power separately. Mob stats honor a manual 1–100 override; milestone bosses remain tied to the real world night. Before this, getEffectivePowerLevel() capped at 100 and caused automatic late waves to stop scaling.
- Milestone bosses continue after wave 100: wave 120 Titan of the Swarm, 140 Hive Colossus, 160 Swarm Archon, 180+ Prime Colossus. Ordinary infected, giant brutes and skeletons also gain capped health/damage/speed multipliers after 100, and late waves contain more skeletons/Wither Skeletons. Horde Hub now lists 36 enemy/boss unlocks through wave 180. Post-century tiers add 400 HP, 3 damage, 1.5 armor and 1 toughness per 20 waves, with speed capped at 0.42.
- Updated weapon shop labels to identify types (Glock 17 — pistol, M4A1 — assault rifle, etc.), README, CHANGELOG, version metadata and QA checklist.
- Existing protocol 5, coin key, SavedData schema, shop category IDs 0–11, TaCZ optional integration and prior item IDs are unchanged. Main untouched.
- Build status: SUCCESS on code/PR head bd284097e301ed1bd5d5b289786d69ecf6b884ed. GitHub Actions run #49093649360 completed Java 17 compilation, Forge reobfuscation and artifact upload successfully. Artifact ID 16667781619; ZIP name zombie-napliv-forge-1.20.1; JAR size 155,812 bytes; manifest Implementation-Version 0.5.0; SHA-256 f25e5c23545e6fba1c596b8ca0493d883f5f3379f3c7af5e655e45cf32ad5c45. JSON model, recipe and language resources were parsed successfully. JAR inspected: SurvivorPerks, HordeManager, HordeZombieLogic, client texture layer, Baseball Bat model and recipe are present.
- Runtime status: not tested in Minecraft. Perk persistence, second-wind timing, bat model/knockback, Plague Carrier frequency/effects, boss pathfinding and 100+ wave balance need in-game testing. The CI artifact proves compilation/reobfuscation/packaging only.

## 0.5.0 QA and known risks
- See QA_0.5.0.md for the complete checklist.
- Second Wind is deliberately strong but once per 10 minutes; test lethal damage sources, absorption, fire and multiplayer.
- Adrenaline currently triggers for direct player kills credited by the damage source; test projectile kills too.
- The Baseball Bat uses a 3D block-texture model; inspect hand transforms and model orientation in first/third person.
- Post-100 bosses scale each 20-wave milestone; check the 48-mob cluster cap and whether the boss can spawn when the cluster is near capacity.
- CI only proves compilation, reobfuscation and packaging, not runtime gameplay or balance.

---

# Session handoff — Zombie Napliv 0.4.2 Performance and Variants

## Current 0.4.2 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.4.2-performance-and-variants`, created from `feature/0.4.1-audit-hardening`.
- Base 0.4.1 head: `84b1138f8e114cafbb10a9ac57b558ab4a7b5df3`.
- Version: 0.4.2; Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- PR target should be `feature/0.4.1-audit-hardening`; do not merge to `main` unless explicitly requested.
- Added a live horde budget of 48 tagged mobs per 96-block player cluster. When full, reinforcements are deferred by updating the saved successful reinforcement timestamp; when mobs die/despawn, a later reinforcement can fill the free capacity. Existing non-horde mobs do not count.
- Staggered per-zombie neighborhood work using entity ID phases: noise/target scans every 20 ticks, ally coordination every 40 ticks, and block-breach checks every 10 ticks. This reduces synchronized spikes and repeated nearby entity queries while preserving the original average cadence.
- Added client-only `HordeZombieTextureLayer`: dynamically copies the built-in vanilla 1.20.1 zombie texture and recolors only green skin pixels for Cadaver, Frost, Berserker and Shadow names. Clothing and UV atlas remain sourced from vanilla. No custom entity, mixin, external dependency or server-side renderer reference.
- Tightened Cadaver poison to a true 3.5-block distance radius.
- Protocol remains 5; SavedData schema, shop category IDs, item registry and optional TaCZ integration are unchanged.
- Added `QA_0.4.2.md`; updated README, CHANGELOG and version metadata.
- CI status for code head `f0b85df539c3fa2162999ca7f0c1d75d014b2d8c`: SUCCESS on PR run #49089764334; Java 17 compile, Forge reobfuscation and artifact upload all passed. Push run #49089685755 also passed build/reobfuscation and artifact upload. Artifact ID `16665394803`, name `zombie-napliv-forge-1.20.1`, JAR size 145,568 bytes, SHA-256 `00d890734ca09948d1a12198c56da7d564d13b6920749cdeea09598aff676d0f`. The JAR was downloaded and inspected; `HordeZombieTextureLayer.class`, HordeManager and HordeZombieLogic are present; manifest Implementation-Version is 0.4.2.
- Runtime status: not tested in Minecraft. Texture rendering, multiplayer, AI responsiveness, population cap and TPS need in-game verification.

## Audit findings and remaining risks
- Strengths: broad progression, many distinct enemy roles, server-authoritative coins/shop/settings, SavedData persistence, safe block whitelist, optional TaCZ dependency, and retry-on-failed-spawn behavior.
- Population risk is now bounded to 48 live tagged mobs per 96-block cluster. This is a conservative safety cap, but test whether it makes late-night reinforcements feel too sparse; adjust only after measured playtests.
- AI scans are staggered, but the code still uses per-entity LivingTick handlers and some special abilities run every tick. Monitor TPS with multiple player clusters.
- Texture variants are generated dynamically from the vanilla zombie skin. Verify AddLayers event registration, texture manager reload behavior, exact green-pixel mask, face/clothing alignment and absence of duplicate-render artifacts on the client.
- TaCZ reflection and gun IDs remain dependent on the exact TaCZ API/content pack. Test both installed and absent.
- Giant vanilla AI and no-gravity flyer movement need runtime validation.
- CI cannot prove any of the above runtime behavior.

## Required next steps
- [x] Inspect GitHub Actions run for code head and verify successful build/reobfuscation/artifact upload.
- [x] Download the exact CI artifact, inspect JAR contents and verify the manifest reports version 0.4.2.
- [ ] Fix any compile/resource errors before adding more content.
- [ ] Confirm client-only texture class compiles and dedicated-server startup does not load it.
- [ ] Test 4 visual variants in a real client; inspect F3+T reload and resource pack compatibility.
- [ ] Test 48-mob cap with multiple players, clusters, full cap and capacity recovery.
- [ ] Compare TPS/entity counts over at least five in-game nights against 0.4.1.
- [ ] Test with Village Reputation and with/without TaCZ.

---

# Session handoff — Zombie Napliv 0.4.1 Audit Hardening

## Current 0.4.1 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.4.1-audit-hardening`, created from `feature/0.4.0-survivor-gear` at 0.4.0 head `3e16aacad8d9b17386bd9d9883e6d7ef48c6d3a6`.
- PR target should remain `feature/0.3.0-apocalypse-progression`; do not merge to `main` unless explicitly requested.
- Version bumped to 0.4.1; Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Added Cadaver infected at horde strength/night 12: slow and durable, faint witch-particle spore trail, and on death a short-range (3.5 block) Poison cloud affecting nearby non-spectator players only. Cadaver pays `12 + wave / 3` coins.
- Fixed role classification so Runners and Breachers are excluded from the baby-zombie roll; Cadavers are excluded too.
- Existing protocol 5, SavedData schema, shop category IDs, item registry and optional TaCZ integration are unchanged.
- Updated README, CHANGELOG, gradle.properties and added QA_0.4.1.md.
- Build status: pending for this branch head. Do not call the branch release-ready until GitHub Actions passes.
- Runtime status: not tested in Minecraft. CI cannot validate AI, poison radius, rendering, networking, balance or long-session performance.

## Audit findings / honest assessment
- Strengths: broad progression and enemy variety; horde-only NBT tagging keeps vanilla mobs mostly untouched; server-authoritative coins/shop/settings; SavedData persists night progression and reinforcement timing; optional TaCZ integration avoids a hard dependency; safe block whitelist avoids containers/ores/bedrock.
- Risks requiring runtime tests: horde mobs are persistent and reinforcements can accumulate over many nights; long-session entity count/TPS needs measurement. Spawn placement is sampled and may fail on unusual terrain, although retry logic exists. Giant AI and no-gravity flyer behavior need actual world tests. TaCZ reflection depends on the exact API/content IDs of the installed pack. Shield/Chainsaw models and blocking pose require client tests.
- No claim of exhaustive runtime verification is made. See QA_0.4.1.md for the exact checklist.

## Required next steps
- [ ] Wait for / inspect latest Actions run on the 0.4.1 branch.
- [ ] Fix any compile/resource errors before adding further features.
- [ ] Test first horde, retries, night-long reinforcements and manual power override in a copied world.
- [ ] Test Cadaver spawn frequency, spore telegraph, poison radius and once-only coin reward.
- [ ] Run at least five in-game nights and monitor entity count/TPS.
- [ ] Test with TaCZ installed and absent, and with Village Reputation installed alongside it.

---

# Session handoff — Zombie Napliv 0.4.0 Survivor Gear

## Current 0.4.0 update
- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.4.0-survivor-gear`, created from successful 0.3.0 head `59161b5d8f938a55f4972c0c9427087ddad430f0`.
- Intended PR target: `feature/0.3.0-apocalypse-progression`. Do not merge to `main) unless the user explicitly asks.
- Version: Forge 1.20.1 / Forge 47.2.0 / Java 17; mod version 0.4.0.
- Added Riot Shield (`ShieldItem`, 600 durability), Chainsaw (`AxeItem`, 520 durability, +2 damage against undead), and Field Medkit (7 HP heal, cures Poison/Wither/Slowness, 100-tick cooldown, consumed only when useful).
- All items registered through the existing `ModItems` DeferredRegister, added to creative tabs, Equipment shop and crafting recipes. Russian and English names included.
- Network protocol remains 5; no new packets, custom entities, mixins or external dependencies.
- No changes were made to horde spawning, progression, boss logic or existing coin persistence.
- **Build status: SUCCESS** on code commit `3e2622649e53b87b35504638a367e083c68ef8bd`. GitHub Actions push run #83 (`49018245361`) and pull-request run #84 (`49018249170`) both completed successfully: Java 17, Gradle build, reobfuscation and JAR artifact upload. Artifact ID `16635767178`; JAR SHA-256 `68d4fc692318a358483c35dc8405e8847b8ba4bdcc6dedde4d677565ab3e81d2`. Runtime checks (actual in-game behavior and rendering) are still pending.

## Required verification
- [ ] Java 17 / Forge 47.2.0 clean build + reobfuscation + JAR artifact on latest branch head.
- [ ] Verify all three items appear in creative tabs and both language files load.
- [ ] Buy each item from Equipment tab; confirm exact price, one purchase, inventory/drop overflow behavior and coin deduction.
- [ ] Riot Shield: test melee, arrows/projectiles, durability loss and offhand blocking.
- [ ] Chainsaw: test mainhand hits against zombies/skeletons/giants and verify +2 damage only applies to direct player attacks with the chainsaw.
- [ ] Chainsaw: test wood mining, durability, repair and held/inventory model.
- [ ] Field Medkit: test 7 HP heal, Poison/Wither/Slowness removal, no consumption at full health, cooldown and survival/creative behavior.
- [ ] Craft all three items; verify ingredients and recipe unlock.
- [ ] Test singleplayer and dedicated-server client/server with matching 0.4.0 JARs.
- [ ] Test in a copy of the world first. Do not treat successful CI compilation as proof of in-game behavior.

## Previous 0.3.0 handoff and history


## Historical 0.3.0 feature summary (CI build passed after the Giant AI import correction)
- Base commit: df165335332b780ce324aec92cd6a63a5ab1ff8f (0.2.9 with successful CI). New branch: feature/0.3.0-apocalypse-progression. Do not modify or merge to main.
- PR #3 is intended to target feature/0.2.9-mutant-horde-expansion after the branch commit is pushed.
- Version bumped to 0.3.0; network protocol bumped to 5 because shop category numeric IDs were split/reordered.
- Economy: kill rewards are server-authoritative, once per victim, and now classify vanilla entities. Cow/pig/sheep/chicken/rabbit = 2; villager/trader = 3; Pillager 6; Vindicator 8; Evoker 14; Ravager 25; other hostiles have tiers. Ordinary horde zombie = 3 + wave/5. Wave-20 Tank and a milestone Giant = 85 coins. Tank bounty increases by two per wave; Colossus at wave100 = 1,000 coins. Player balance and total kill count persist through clone/death.
- Heavy Gromila zombie: 70 + 0.9*wave health capped at 170, slower movement, heavier name from wave30. Tank zombie: min(280, 100 + 2.2*wave) health, slower, greater damage; higher armor tiers at waves30/60. Small infected baby zombies get name, lower HP/damage, higher speed and their own bounty.
- Rare oversized Gromila brutes use vanilla Giant, are unlocked from wave8, gain wave-scaled health/armor/damage and stomp behavior. One roaming giant brute is allowed per player horde cluster; this is separate from the milestone boss.
- Every 20th wave spawns one giant milestone enemy: wave20 Tank-Giant; wave40 armored giant; wave60 siege destroyer; wave80 giant herald; wave100 Colossus. Final boss: 2,400 HP, 48 damage, heavy armor and area stomp with knockback. The milestone number is persisted in HordeSavedData to prevent duplicates through night reinforcements / server restarts; /horde reset clears it.
- Skeleton units join from wave8: Skeleton Archers, Strays from wave20, Wither Skeleton knights from wave40. Wave-scaled HP/damage and armor tiers. They share Horde/Skeleton NBT tags so rewards/achievements resolve correctly.
- Shop has 12 categories: Equipment, Armor, Food, Pistols, SMGs, Rifles, Shotguns, Snipers, Machine Guns, Heavy Weapons, Ammo, Attachments. Club price 20 coins. Added more TaCZ offers; all IDs were checked against the default 1.20.1 pack. Duplicate UZI entry was removed. CZ-75 mob loadout uses AUTO; shotgun loadout only selects AUTO for AA-12, not M870/M1014.
- Achievement system uses datapack advancements in data/zombie_napliv/advancements and server-side AchievementHandler. There are 22 JSON advancements: first kill, horde kill, bruiser, small infected, TaCZ gunner, Tank, Leader, Giant, Colossus, three skeleton classes, 100/500 kills, 1,000/5,000 coins, first purchase, waves 5/10/20/50/100.
- Giant attributes are registered on the Forge mod bus. GiantBossLogic adds target/melee goals on EntityJoinLevelEvent and server-side stomp/knockback on LivingTick. Confirm it runs in both singleplayer and dedicated-server modes.
- Files changed in current pending tree include HordeManager, HordeZombieLogic, HordeSavedData, CoinEconomy, GiantBossLogic (new), AchievementHandler (new), TaczMobWeaponLogic (clip sizes), SupplyExchange, HordeControlScreen, HordeHubScreen, ZombieNapliv, HordeNetwork, gradle.properties, 22 advancement JSON files, README, CHANGELOG, QA_0.3.0.

## Historical 0.3.0 runtime verification still required
- [x] Java 17 / Forge 47.2.0 clean build + reobfuscation + JAR upload on the 0.3.0 head.
- [ ] Confirm EntityType.GIANT attributes exist on runtime; giant entities spawn with 12-block height, no wall/roof collision and are persistent.
- [ ] Confirm GiantBossLogic gives Giants target/melee goals, boss stomp warning, area damage and knockback.
- [ ] Confirm one random giant Gromila max per player cluster; 20/40/60/80/100 milestones spawn once each and saved marker survives restarts.
- [ ] Confirm wave100 Colossus has 2,400 HP and 1,000 coin bounty.
- [ ] Confirm Tank gives 85 coins at wave20; Gromila and small zombie bounties scale as documented; animal/NPC bounty table matches README.
- [ ] Confirm skeleton archer, Stray and Wither Skeleton spawn chances and tags; all weapon/armor items are no-drop.
- [ ] Confirm all 12 shop categories, pagination, coin checks, TACZ checks and purchases on the 0.3.0 client/server.
- [ ] Verify all TaCZ content IDs and fire modes; CZ-75 is AUTO-only; AA-12 can be AUTO; M870/M1014/SPAS12 use SEMI; magazine sizes are correct.
- [ ] Check all 22 advancement JSON files load, and all AchievementHandler IDs map to files.
- [ ] Verify existing 0.2.9 roles/abilities, full-night reinforcements, block breaching, coin sync, settings GUI and legacy save data.
- [ ] Test in a copy of the world first. CI cannot prove the in-game balance or actual Giant AI pathfinding.

## Prior successful baseline
- 0.2.9 base SHA: df165335332b780ce324aec92cd6a63a5ab1ff8f.
- 0.2.9 CI run #56/#57 passed and artifact zombie-napliv-forge-1.20.1 was uploaded.
- PR #2 remains draft/open to feature/0.2.8-coins-special-zombies; it is not merged.