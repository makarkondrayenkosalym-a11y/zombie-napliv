# QA checklist — Zombie Napliv 0.6.0

## Build and resources
- [ ] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 clean build, reobfuscation and JAR upload.
- [ ] Manifest and filename report 0.6.0.
- [ ] Parse machete model, recipe and both language JSON files.
- [ ] Confirm old registry IDs, protocol 5, saved coin balances and HordeSavedData still load.

## Late-game perks
- [ ] Shop shows all 10 upgrades across pages; mouse wheel and page buttons work.
- [ ] New purchases are blocked below their unlock wave, blocked after purchase, and charged once.
- [ ] Tactical Sprint triggers only from a horde kill and respects its 8-second cooldown.
- [ ] Combat Reflex triggers at or below 50% health, gives Resistance I for 3 seconds and respects 30-second cooldown.
- [ ] Blood Harvest heals 2 HP on horde kills, only while injured, at most once per 5 seconds.
- [ ] Field Surgeon adds 4 HP to medkits, stacks with Field Medic, and changes cooldown to 3 seconds.
- [ ] War Profiteer adds 20 percentage points to Scavenger, giving +40% total when both are owned.
- [ ] New perk flags and cooldown timestamps persist after death and relog; perks remain per-player in multiplayer.

## New enemy and weapon
- [ ] Siege Beast starts appearing from wave 60 at a low rate and never replaces the ordinary horde.
- [ ] Ravager receives the Horde and Siege Beast tags, custom name, correct attributes and bounty exactly once.
- [ ] Siege Beast does not get configured as a skeleton or counted outside the existing horde cap.
- [ ] Machete registry, creative tab, 3D model, recipe, RU/EN names and 320-coin shop offer work.
- [ ] Check machete first/third-person orientation and hit timing in game.

## Endless waves and regression
- [ ] Automatic initial horde at waves 99, 100, 101, 120 and 150 uses the real uncapped wave for stats.
- [ ] Manual 1–100 override still controls strength and remains capped at 100.
- [ ] Boss milestones remain tied to world night and do not duplicate.
- [ ] First horde and timed reinforcements continue through each active night.
- [ ] Existing variants, Plague Carrier, giant bosses, skeletons, block breaking/building and noise reactions still work.
- [ ] TaCZ installed/absent, Village Reputation compatibility, dedicated server and multiplayer tests.
- [ ] Test in a copy of the world first.

## Honest limits
CI compilation and packaging do not prove in-game balance, Ravager pathfinding, item model orientation, perk cooldown feel, multiplayer synchronization or TPS. These require Minecraft runtime testing.
