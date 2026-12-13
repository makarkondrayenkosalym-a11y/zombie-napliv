# Session handoff — Zombie Napliv 0.8.6 Combat Feedback

- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.6-combat-effects-polish`, based on `feature/0.8.5-wave-scaled-bounties` at `8ef1cc263fe813d119f87aa07c10431e600fbb63`.
- Version: 0.8.6; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Added staggered, low-frequency particle auras for special zombie roles so players can identify Electric, Frost, Acid/Spitter, Medic, Shieldbearer, Pyro/Bomber, Shadow, Berserker, Leader, Heavy/Tank, Runner/Leaper/Flyer and Hunter/Breacher units.
- Added frost/electric/pyro melee hit feedback and Shieldbearer block sparks. Pyro melee now ignites a target briefly; this is a small gameplay addition and needs balance testing.
- Added visual/sound feedback for horde kills, stronger cues for elite bounties, and a boss celebration for final-boss/giant kills. Coin formulas and payment persistence are unchanged.
- Giant bosses have a staggered soul-flame aura and stronger stomp visuals/sound. First horde arrival each night triggers one Raid Horn cue + ash particles near the village; reinforcement groups deliberately do not repeat the horn.
- All new particle aura updates are staggered by entity ID and sent no more often than once per 24 ticks per zombie. No new packets, SavedData fields, item IDs, registry objects or protocol changes.
- Updated README, CHANGELOG, SESSION_LOG, QA checklist and version metadata.
- Main untouched. PR target: `feature/0.8.5-wave-scaled-bounties`.
- Build status: pending until GitHub Actions completes for the exact branch head. In-game behavior, visual quality and TPS are not yet runtime-verified; see `QA_0.8.6.md`.

## Next runtime checks
- Verify role auras are distinct and not too bright/dense during 60-mob and 100+ wave fights.
- Verify hit effects and brief Pyro melee ignition, Shieldbearer block mitigation, bounty sounds and boss kill celebration.
- Check that the warning horn plays only once at initial horde arrival and does not repeat for reinforcements.
- Test singleplayer, dedicated server, multiplayer clients, Village Reputation compatibility and optional TaCZ installed/absent.
- Compare TPS and particle/network volume in a copied world during long waves.
