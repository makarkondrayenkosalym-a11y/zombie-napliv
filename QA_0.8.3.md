# Zombie Napliv 0.8.3 — QA checklist

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Commands
- [ ] Operator can run `/horde coins give 500`; own balance increases by 500.
- [ ] Operator can run `/horde coins take 100`; own balance decreases by 100.
- [ ] `/horde coins take 999999` with a smaller balance clamps to zero, never a negative balance.
- [ ] `/horde coins give 100 Steve` changes the named online player's balance, not the command executor's.
- [ ] The affected player receives a notification when another operator changes their balance.
- [ ] The new balance is reflected immediately in the shop UI and remains after relog/world restart.
- [ ] Console/RCON can use the commands when an explicit online player argument is supplied.
- [ ] Non-operators cannot access the commands.
- [ ] Invalid values (zero, negative, or above 1,000,000,000) are rejected by Brigadier.
- [ ] Giving coins does not trigger kill/survival payouts or coin-milestone advancements.

## Regression
- [ ] Kill rewards, end-of-wave rewards and normal shop purchases still work.
- [ ] Existing player coin balances remain intact after upgrading from 0.8.2.
- [ ] Singleplayer and dedicated-server tests pass with matching client/server JARs.
- [ ] Test with Village Reputation and with/without optional TaCZ installed.

## Validation boundary
A successful GitHub Actions run proves Java compilation, Forge reobfuscation and packaging only. It does not replace the in-game tests above.
