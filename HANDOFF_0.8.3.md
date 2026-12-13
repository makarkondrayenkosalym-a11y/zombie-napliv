# Session handoff — Zombie Napliv 0.8.3 Admin Coin Commands

- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.3-coin-admin-command`, based on `feature/0.8.2-scout-goggles` at `325e3fb7fdf2b4574224cb174dfcb37827092f13`.
- Version: 0.8.3; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; protocol remains 5.
- Added operator-only `/horde coins give <amount> [player]` and `/horde coins take <amount> [player]`. With no player argument, the command executor must be an in-game player and their own balance is changed. With a player argument, an online player may be targeted from chat, console or RCON.
- Both commands require permission level 2. Amount must be 1–1,000,000,000. Taking more than the current balance clamps to zero; giving coins saturates at Integer.MAX_VALUE.
- Balance changes use the existing `ZombieNaplivCoins` persistent-data key and immediately call the existing coin synchronization packet. No new packet, data key or migration was added.
- Admin adjustments intentionally do not award achievement milestones or count as kill/survival earnings.
- Updated README, CHANGELOG, version metadata and added `QA_0.8.3.md`.
- 0.8.2 Scout Goggles branch and PR #12 remain unchanged; main is untouched.
- Build/runtime status: pending for this 0.8.3 head. Do not claim a tested JAR until CI succeeds and the artifact is inspected.
- Spawn-egg discussion only: most special infected are configured vanilla Zombie entities with persistent-data role flags, while skeleton archetypes and Giant siege units use vanilla entity types. Dedicated role eggs are feasible, but must share the same role-configuration path as horde spawning so spawned units receive correct stats, gear, tags, abilities and coin bounty. Do not add eggs until this is designed/tested.
