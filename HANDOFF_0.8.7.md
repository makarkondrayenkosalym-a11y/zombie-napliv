# Session handoff — Zombie Napliv 0.8.7 Shop Unlocks and Survival Rewards

- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.7-shop-unlocks-and-survival-payouts`, based on `feature/0.8.6-combat-effects-polish` at `80c49d8b15d49054e99312191764065628eeac7d`.
- Version: 0.8.7; Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Network protocol bumped from 5 to 6. Matching 0.8.7 JARs must be installed on client and server; protocol-5 clients/servers must not silently mix with the updated shop logic.
- Added persisted `ShopUnlockOverride` NBT field separate from world night progression. `setPowerOverride` updates both `PowerOverride` and `ShopUnlockOverride`; `resetPowerOverride` and `resetProgress` clear both. Legacy worlds missing the new NBT field migrate it from `PowerOverride`.
- `getEffectiveUnlockLevel()` prefers the persisted manual tier, falling back to actual world night in Auto mode. A manual strength of 100 therefore unlocks Phoenix Medkit (35), Sledgehammer (25), Titan armor (50) and all lower tiers while actual world night stays 1. Manual strength does not change `currentNight`, `lastWaveRewardedNight`, or survival reward history.
- Shop and perk purchase errors report the numeric unlock tier and its source: manual strength or automatic world progression.
- Updated end-of-night survival reward formula: waves 1–50 retain `10 * wave`; from 51 onward, `500 + 20*d + d*d/5`, where `d = wave - 50`. Examples: wave51=520, wave100=2,000, wave150=4,500, wave200=8,000, wave300=18,000. Total waves 1–100 = 71,835 survival coins. Kill bounties, player balances, item prices and once-per-night guard are unchanged.
- Updated README, CHANGELOG, SESSION_LOG, QA checklist and version metadata.
- Main untouched. PR target: `feature/0.8.6-combat-effects-polish`.
- Build status pending for exact branch head; see `QA_0.8.7.md`. Runtime shop, multiplayer and reward tests are not yet completed.

## Priority runtime checks
- In a copied world at night 1, set manual strength 100; verify server confirmation and buy Phoenix Medkit for 900 coins.
- Repeat with manual 20, 34 and 35 to test edge thresholds, then Auto at night 1.
- Load an existing save with legacy PowerOverride only and verify migration to ShopUnlockOverride.
- Verify old protocol-5 client/server are rejected, while matching protocol-6 clients connect.
- Test payout amounts at waves 1/10/50/51/100/150/200/300, including server restart and sleep-through-night cases.
- Test singleplayer/dedicated multiplayer, Village Reputation and optional TaCZ installed/absent.
