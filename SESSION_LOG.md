# Session handoff — Zombie Napliv (0.2.9 in progress)

## Current 0.2.9 work
- Base: 0.2.8 branch head `9e7121f4c616aff2b38501c74ed20e5c3a647635`; source 0.2.8 CI run #49 passed.
- Branch: `feature/0.2.9-mutant-horde-expansion`. Keep `main` unchanged. The 0.2.8 PR #1 remains the base; open a separate PR targeting `feature/0.2.8-coins-special-zombies`.
- Version target: 0.2.9; network protocol remains 4 because no packets were added or reordered.
- Added ten roles: Leaper, Frost, Acid, Medic, Shieldbearer, Pyro, Electric, Shadow, Flying Archer and Berserker. Their role tags, spawn selection, names, attributes, abilities, coin rewards and Horde Hub unlock entries must remain consistent.
- Flying Archer uses a vanilla Zombie with no gravity, server-driven hover movement and a bow. No new entity registration, custom renderer or mixin.
- Added 10 TaCZ default-pack firearms: `mk18`, `m249`, `p90`, `m870`, `spas_12`, `svd`, `mrad`, `m95`, `ak12`, `rpg7`; ammo: `545x39`, `57x28`, `rpg_rocket`. IDs verified against the TaCZ 1.20.1 default pack files.
- Price additions: MK18 670, M249 1250, P90 620, M870 450, SPAS-12 760, SVD 780, MRAD 1200, M95 1400, AK-12 720, RPG-7 1650. New ammo packs 125, 160, 450 respectively.
- Audit fixes: duplicate ItemStack import removed; coin balance copied consistently on player clone; player-owned projectile kills are credited to their owner.
- Build/run and in-game tests pending. Must verify compile, reobfuscation, artifact upload, flyer movement/shooting, all ten ability triggers, kill bounties, full shop pagination, TACZ content IDs and no regression to nightly waves/reinforcements.
- Do not merge to main. Do not claim runtime validation from CI alone.

## 0.2.8 verification
- Actions run #49 for commit `9e7121f4c616aff2b38501c74ed20e5c3a647635` passed.
- PR #1: `feature/0.2.8-coins-special-zombies` into `feature/0.2.7-nightly-reinforcements-tacz-shop`; open as the baseline for this update.
- In-game testing was not completed.

# Session handoff — Zombie Napliv (0.2.8 in progress)

## Current 0.2.8 work
- Base commit: `d99e59bcf1d818421da8a4e62debf61606922f7d` from successful Actions run #46.
- Branch: `feature/0.2.8-coins-special-zombies`; `main` is unchanged.
- Added persistent per-player coins, kill rewards, coin balance sync in the H shop, and converted every catalog price from rotten flesh to coins.
- Added Hunter (night 9+) and Tank (night 14+) horde roles, with role-specific stats, names, armor, unlock display and higher bounty values.
- Intended balance: common mob 1 coin, zombie 3, powerful horde roles 5–30+; standard TACZ ammo pack 100 coins; low-cost attachments 25–40; firearms 300–950; armor sets 180–1,200.
- CI and runtime playtesting pending. Do not merge to main until build and in-game tests pass.

# Session handoff — Zombie Napliv

## Project
- Repository: https://github.com/makarkondrayenkosalym-a11y/zombie-napliv
- Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Mod id: zombie_napliv
- Stable baseline branch: feature/zombie-horde-foundation. Previous fix branch: fix/0.2.6-horde-night-spawn. Active feature branch: feature/0.2.7-nightly-reinforcements-tacz-shop. Keep main unchanged.
- Development version: 0.2.7.
- Starting head for 0.2.5: 11286778ebbdf2d4277c2e77f6ca950fb7a96acc (0.2.4, CI #33 passed).
- Main feature commit: 77b220c890177142636dd4d986461e8e3e801d9a. UI scaling fix: 5875122c96ee0d90ba731c72a27721eeef3843fb.

## 0.2.7 changes
- Server night logic is now a two-phase event: the first horde is spawned once per night, followed by reinforcements every 1,500 game ticks (75 seconds) until dawn.
- Each reinforcement wave is 25% of calculated horde size, clamped to 3–10 zombies for each player cluster; nearby players share a cluster.
- Reinforcement timestamp is stored in SavedData and survives a server restart. Legacy 0.2.6 worlds initialize the timestamp on first load so they do not get an immediate duplicate wave after updating.
- Failed reinforcement waves retry every 5 seconds and do not advance the saved success timestamp until at least one zombie appears.
- Existing compatibility recovery for 0.2.5 worlds with a consumed zero-spawn night is retained.
- TACZ prices lowered; added M700, AWM (ai_awp), M107, their matching ammo (.30-06, .338, .50 BMG), and the dedicated inexpensive attachments category (sights/scopes, suppressors, extended magazines).
- TACZ attachment item stacks use the actual tacz:attachment registry item and IAttachment.setAttachmentId via reflection, keeping TACZ optional.
- Manual /horde spawn now leaves the saved automatic horde count unchanged, so a failed manual test cannot re-arm or duplicate the current night's scheduled main wave.
- Shop has five categories in a two-row compact layout; five-offer pagination and mouse wheel paging retained.
- CI and artifact generation pending. In-game validation pending.

## 0.2.6 changes
- Fixed silent loss of the night wave: the night is now marked as triggered and progression advances only after at least one horde zombie is successfully spawned.
- Added save migration/recovery for worlds opened with 0.2.5: when the current day was marked triggered but the stored last horde size is zero and progression had already advanced, 0.2.6 re-arms that same night instead of forcing the player to wait for tomorrow.
- Failed placement retries every 100 game ticks (5 seconds), with one warning per night rather than silently giving up.
- If the nearest villager/village center cannot provide a spawn point, a second attempt is made around the player.
- Increased spawn-position search attempts from 36 to 72 per zombie.
- Removed the vanilla doMobSpawning gamerule check because horde entities are spawned directly by the mod, not by natural spawning.
- If hordes are disabled, the night's trigger remains available so enabling the mod during that same night still works.
- /horde status now shows lastSpawn and doMobSpawning for diagnostics.
- Final CI #40 / run ID 49000568089 passed: Gradle build, Forge reobfuscation and JAR upload all succeeded for code commit 4a0ed38b430b7523b75dcd37920939b007cf8f25. Artifact ID 16628206574; JAR size 80,944 bytes; SHA-256 4d656df9655cd2397f2324c49e74f2fc0eb310ca309cec181c87477d5e970edf. ZIP and JAR integrity checks passed; HordeManager.class and HordeCommands.class are present. In-game verification still pending.

## 0.2.5 changes
- Added new registered item zombie_napliv:club. It is a wooden SwordItem using Tiers.WOOD with attack damage argument 1 (2.0 final damage points) and vanilla wooden sword model.
- Localized name: Дубинка / Club. It appears in Combat creative tab.
- Shop: Club costs 20 rotten flesh.
- ClubCombatHandler listens to server-side LivingHurtEvent, only when direct damage source is a ServerPlayer melee hit with the Club in main hand.
- Club sweep radius: 4.5 blocks. Secondary targets are hostile Enemy entities only (not players, villagers or passive mobs), excluding primary target and requiring line of sight. Secondary damage 1.0 with light knockback. ThreadLocal guard prevents recursive sweeps.
- Shop now has distinct categories: Equipment, Armor, TACZ Weapons, TACZ Ammo.
- Supply screen adapts to available GUI width and height; category tabs are centered; descriptions are shortened to the available row width; page navigation stays accessible.
- Armor offers: full leather set for 40 flesh; full chainmail set 100; full iron set 180; full diamond set 440.
- Every shop category is paginated, five offers per page. Previous/Next buttons and mouse wheel navigation.
- SupplyExchange offer result changed from single ItemStack to List<ItemStack> to allow armor bundles. If the inventory is full, leftovers drop at player's feet. Validate all rewards exist before charging rotten flesh.
- TACZ remains optional and existing gun/ammo catalog retained.
- Mod version 0.2.5.

## 0.2.5 test checklist
1. Confirm CI passes compileJava, reobfJar and artifact upload.
2. Open H shop; verify categories and 5-offer pages; check buttons and mouse-wheel navigation.
3. Buy Club for 20 flesh; verify correct item name and wooden sword appearance.
4. Hit a hostile mob and verify nearby hostile mobs in 4.5-block radius take 1 additional damage and light knockback.
5. Verify the club sweep does not hit players, villagers, passive mobs or the primary target twice.
6. Verify club has small primary-hit damage; compare to vanilla wooden sword.
7. Buy each armor set and verify four correct pieces are given for the listed price.
8. Test purchases with full inventory; remaining set pieces should drop instead of disappearing.
9. Verify inadequate flesh and invalid TACZ item IDs do not consume rotten flesh.
10. Check all menu categories and the last page at GUI scales 2, 3 and 4.
11. Test multiplayer and co-existence with TACZ and Village Reputation in a copied world.

## 0.2.7 verification
- Final CI #45 / run ID 49002408132 passed for final code commit b8b281fe2a35599faad32d2307deb4b54b504a30: Java 17 setup, Gradle build, Forge reobfuscation and artifact upload all succeeded.
- Final artifact ID 16629305053; JAR file zombie_napliv-0.2.7.jar, 83,046 bytes; SHA-256 0470ca6a1784973a4358e120ce423507110332204ac90129df98046023ec7693.
- Artifact ZIP size 75,509 bytes; ZIP SHA-256 b208e62c6c56adf9814f769261686b506b620bceaf081002c20ae60084019267. ZIP and JAR integrity checks passed.
- Verified that HordeManager, HordeSavedData, SupplyExchange, HordeControlScreen and HordeCommands classes are present. javap inspection confirmed reinforcement timer fields/methods, persistent SavedData timestamp API and TACZ attachment factory. Final manual /horde spawn no longer overwrites LastHordeSize from the automatic night wave.
- In-game tests still required: observe initial wave plus repeated reinforcements across a full night; verify no reinforcements after dawn or after sleeping; restart mid-night and confirm timer resumes without an immediate duplicate wave; verify separate player clusters; test TACZ M700/AWM/M107 ammo compatibility and attachment refit UI.

## 0.2.6 verification
- Source changes are on branch fix/0.2.6-horde-night-spawn.
- CI #40 passed and the JAR was downloaded and integrity-checked. In-game verification remains the only outstanding test.
- Required in-game test: start or load an active night near a village with the vanilla doMobSpawning gamerule both true and false; verify the horde arrives, and confirm the warning/retry path by testing a location with no safe spawn surfaces.
- If /horde status is available, check lastSpawn and doMobSpawning.

## Latest fully verified artifact
- 0.2.7 JAR from final code commit b8b281fe2a35599faad32d2307deb4b54b504a30, Actions run #45 / run ID 49002408132; artifact ID 16629305053.
- File: zombie_napliv-0.2.7.jar; 83,046 bytes.
- SHA-256: 0470ca6a1784973a4358e120ce423507110332204ac90129df98046023ec7693.
- ZIP/JAR integrity checks passed; expected compiled classes, reinforcement timer/SavedData and TACZ attachment factory are present. CI passed. In-game behavior/TACZ playtest still outstanding.

- 0.2.6 JAR from final code commit 4a0ed38b430b7523b75dcd37920939b007cf8f25, Actions run #40 / run ID 49000568089; artifact ID 16628206574.
- File: zombie_napliv-0.2.6.jar; 80,944 bytes.
- SHA-256: 4d656df9655cd2397f2324c49e74f2fc0eb310ca309cec181c87477d5e970edf.
- CI passed; downloaded ZIP and JAR integrity checks passed. Updated HordeManager.class and HordeCommands.class are present. In-game behavior still needs confirmation.

## Previous artifact — 0.2.5
- 0.2.5 JAR from Actions run #35 / run ID 48991903343; artifact ID 16624395972.
- File: zombie_napliv-0.2.5.jar; 80,269 bytes.
- SHA-256: c4e57809a983edd7edf0741b11c2285d2e87603555b932fc0d2b8353dba7e0c1.
- CI #34 passed the main feature commit; CI #35 passed the final UI-scaled source commit. The downloaded ZIP and JAR both passed integrity tests. ClubCombatHandler.class, club item model, ru_ru language file, and HordeControlScreen.class were verified inside the JAR.
- No in-game combat or GUI playtest has been confirmed.

## Build
- Java 17 / Gradle 8.8.
- Command: gradle --no-daemon clean build.
- Expected output: build/libs/zombie_napliv-0.2.7.jar.
- Latest code commit: b8b281fe2a35599faad32d2307deb4b54b504a30; CI #45 passed.
- Current branch: feature/0.2.7-nightly-reinforcements-tacz-shop. Never push to main.
