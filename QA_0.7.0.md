# QA checklist — Zombie Napliv 0.7.0

## Build and compatibility
- [x] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 clean build, reobfuscation and JAR upload (GitHub Actions run #186).
- [x] Packaged JAR filename and manifest report version 0.7.0 (artifact inspected).
- [ ] Confirm old worlds initialize the new reward marker to their current wave (no retroactive payout on upgrade).
- [ ] Existing coin balances, perk ownership flags, item registry IDs, shop categories and network protocol 5 remain unchanged.
- [ ] Confirm same-version client/server connection and dedicated-server startup.

## Wave-completion rewards
- [ ] Wave 1 pays exactly 10 coins; wave 2 pays 20; wave 10 pays 100; wave 100 pays 1,000.
- [ ] Completing waves 1–100 gives exactly 50,500 coins from wave completion rewards alone.
- [ ] Reward is paid once at the end of the horde window and cannot repeat on later ticks or after a restart.
- [ ] Sleeping through the remaining night still pays on the first daytime tick.
- [ ] Failed initial spawn / a night that never started does not pay.
- [ ] Empty server or spectator-only server does not consume the reward marker; a later eligible player tick can still receive it.
- [ ] Each online non-spectator player receives their own reward in multiplayer, including players in another dimension.
- [ ] Scavenger and War Profiteer do not multiply the fixed wave reward; they still multiply kill bounties only.
- [ ] Manual 1–100 strength override does not change the world-wave payout amount.

## Survivor perks and shop
- [ ] Shop lists 13 upgrades over dynamic pages; next/previous buttons and mouse wheel work.
- [ ] Unlock checks use actual world progression, including waves 110, 125, 130 and 150 while manual strength is set to 100.
- [ ] Every perk is one-time, server-authoritative, charged once, synchronized and retained after death/relog.
- [ ] Assault Training adds 15% damage to Horde-tagged mobs for melee and player-attributed projectiles, including TaCZ damage sources where attribution is supported.
- [ ] Veteran Heart adds exactly 4 maximum health once; login and respawn do not stack the modifier.
- [ ] Veteran Armor and Reinforced Vest combine to 18% damage reduction, without exceeding the 25% internal cap.
- [ ] Combat Reflex triggers when an incoming hit would take health to 50% or lower; Resistance I lasts 4 seconds and cooldown is 30 seconds.
- [ ] Field Medic and Field Surgeon stack to +7 medkit healing; Field Surgeon cooldown is 3 seconds.
- [ ] Second Wind still prevents one lethal hit and recharges after 10 minutes.
- [ ] Tactical Sprint, Adrenaline and Blood Harvest retain their cooldowns and trigger only on Horde-tagged kills.
- [ ] Scavenger and War Profiteer give +40% combined kill bounty, with no integer overflow.

## Economy and regressions
- [ ] Medkit price is 75; armor sets are 220 / 480 / 900 / 2,200 coins.
- [ ] Machine guns and heavy weapons show the updated prices in both descriptions and server-side deductions.
- [ ] TaCZ ammo prices match descriptions and all 17 ammo items still resolve; attachment prices remain unchanged.
- [ ] Purchase with insufficient coins, empty TaCZ result, full inventory and rapid repeated click remains safe.
- [ ] Existing enemy variants, boss milestones, reinforcement cadence, 48-mob cluster cap, noise reaction, breaching/building and Village Reputation coexistence still work.
- [ ] Test at waves 1, 10, 20, 50, 100, 110, 125, 130, 150 and 180+ in a copied world.

## Honest limits
CI proves compilation, reobfuscation and packaging only. In-game combat feel, TaCZ damage attribution, wave reward timing under sleep/time commands, multiplayer fairness, entity AI and long-session TPS require runtime testing.
