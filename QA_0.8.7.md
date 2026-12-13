# Zombie Napliv 0.8.7 — QA checklist

Minecraft 1.20.1 · Forge 47.2.0 · Java 17 · Network protocol 6

## Manual strength and shop/perk access
- [ ] In a copied world at actual night 1, set manual horde strength to 100 and confirm the server acknowledgement says unlock tier 100 (manual strength).
- [ ] Buy Phoenix Medkit (unlock 35), Sledgehammer (25), Scout Goggles (5) and Titan armor (50) with enough coins while actual world night remains 1.
- [ ] Verify all Survivor Perks through level 100 are purchasable at manual strength 100.
- [ ] Set manual strength to 34: Phoenix remains locked, but Sledgehammer and Scout Goggles unlock.
- [ ] Set manual strength to 35: Phoenix unlocks.
- [ ] Set manual strength to 20: offers/perks above level 20 remain locked.
- [ ] Switch to Auto at actual night 1: gates use actual night 1 again.
- [ ] Confirm shop lock messages report both the numeric unlock tier and source (manual strength vs automatic world night).
- [ ] Load a legacy save with PowerOverride but no ShopUnlockOverride NBT key; confirm the old manual value is migrated and retained.
- [ ] Reset progression and manual strength; confirm both manual overrides clear without changing player coin balances.

## Network compatibility
- [ ] Client and server running 0.8.7/protocol 6 connect successfully.
- [ ] A protocol-5 client/server cannot silently connect to 0.8.7.
- [ ] Test singleplayer and dedicated-server play with matching JARs.

## Accelerating survival rewards
- [ ] Wave 1 = 10 coins; wave 10 = 100; wave 50 = 500.
- [ ] Wave 51 = 520; wave 100 = 2,000; wave 150 = 4,500; wave 200 = 8,000; wave 300 = 18,000.
- [ ] Consecutive completed waves have increasing payouts, and the per-wave increase itself grows after wave 50.
- [ ] A completed wave pays only once even if the server restarts, ticks repeatedly at dawn, or the players slept through the night.
- [ ] No payout is awarded for a night that never successfully started.
- [ ] Kill bounty perks do not multiply survival payouts; kill bounty values and existing player balances remain unchanged.
- [ ] Confirm waves 1–100 yield 71,835 coins in survival rewards alone.

## Regression / compatibility
- [ ] Existing Phoenix item ID/model/effects are unchanged.
- [ ] Coin commands, kill bounties, perks, horde spawning and reinforcements still work.
- [ ] Test with Village Reputation and with/without optional TaCZ installed.
- [ ] Test a copy of the user's world first; do not use a production save for initial checks.

## Validation boundary
A successful GitHub Actions run proves Java compilation, Forge reobfuscation and packaging only. In-game purchase, progression, multiplayer and economy tests are still required.
