# QA checklist — Zombie Napliv 0.4.2

## Automated build and packaging
- [ ] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 clean build, reobfuscation and JAR upload.
- [ ] Verify generated JAR metadata and filename report 0.4.2.
- [ ] Parse every JSON model, recipe, language file, advancement and pack metadata file.
- [ ] Verify no client-only class is referenced from common/server initialization.
- [ ] Verify protocol remains 5; SavedData fields and shop category IDs remain unchanged.
- [ ] Verify TaCZ remains optional and absent-TaCZ startup still works.

## Client texture variants
- [ ] Launch client with only Zombie Napliv installed; confirm no crash during renderer registration.
- [ ] Spawn Cadaver, Frost zombie, Berserker and Shadow; confirm four distinct but subtle skin tints.
- [ ] Check that the face, clothing, arms, legs and head overlays remain aligned with the vanilla zombie UV layout.
- [ ] Check for z-fighting, double-brightness, transparent holes or duplicate render layers.
- [ ] Check normal zombies, Tanks, Runners, Breachers and all other unselected variants keep the vanilla texture.
- [ ] Reload resources (F3+T) and reconnect to a server; confirm textures remain available.
- [ ] Run a dedicated server; confirm no classloading error from client-only rendering code.

## Horde population / performance
- [ ] Spawn multiple players within 96 blocks: they share one cluster and stay under the 48-live-horde-mob budget.
- [ ] Separate players by more than 96 blocks: each cluster can receive its own horde budget.
- [ ] Fill a cluster to 48 mobs and wait through multiple reinforcement intervals: no extra mobs should spawn and no five-second retry spam should occur.
- [ ] Kill/despawn some tagged horde mobs: a later reinforcement interval should fill only the newly available slots.
- [ ] Confirm ordinary non-horde zombies, villagers, animals and other mobs do not count toward the cap.
- [ ] Run at least five in-game nights and compare entity count/TPS against the 0.4.1 build.
- [ ] Verify AI scans remain responsive: noise attraction, target sharing, block breaking and building still work with staggered ticks.

## Regression checks
- [ ] First horde spawns each active night; failed spawn retries without consuming progression.
- [ ] Reinforcements continue throughout night and pause at dawn.
- [ ] Manual power override, difficulty, size override and reset commands/settings work.
- [ ] Cadaver cloud affects only players within 3.5 blocks (including diagonal edge cases); no effect beyond the radius.
- [ ] Cadaver reward pays once; all existing role bounties remain correct.
- [ ] Test shield, chainsaw, medkit, shop, coins and achievements.
- [ ] Test Village Reputation installed alongside Zombie Napliv.
- [ ] Test TaCZ installed and absent.

## Honest limits
CI proves compilation, reobfuscation and packaging. It does not prove client rendering, texture alignment, multiplayer networking, in-game AI, balance, TPS or compatibility with a specific TaCZ content pack. Those require Minecraft runtime tests.
