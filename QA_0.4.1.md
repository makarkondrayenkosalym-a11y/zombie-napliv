# QA checklist — Zombie Napliv 0.4.1 Audit Hardening

## Automated checks
- [ ] Java 17 / Minecraft 1.20.1 / Forge 47.2.0 clean build, reobfuscation and JAR packaging.
- [ ] Confirm the generated release JAR reports mod version 0.4.1.
- [ ] Parse every JSON model, recipe, language file, advancement and pack metadata file.
- [ ] Verify protocol remains 5 and no SavedData field/category ID was changed.
- [ ] Verify no mandatory TaCZ dependency was introduced.

## Horde regression tests
- [ ] New world: first horde appears during the night; progression increments only after at least one mob is added.
- [ ] Failed initial spawn retries without consuming the night.
- [ ] Reinforcement groups continue arriving every 1,500 game ticks until dawn; failed placement retries without advancing the reinforcement timestamp.
- [ ] Multiple players close together share one spawn cluster; separated players receive independent clusters.
- [ ] Set manual power override 10 on early world days: check variant strength and progression display; reset to automatic and verify normal progression resumes.
- [ ] Check skeletons, Strays, Wither Skeletons, giant brutes and 20-wave bosses still spawn at intended strength thresholds.
- [ ] Check that Runner and Breacher roles are no longer baby zombies; normal baby infected still spawn.
- [ ] Check Cadaver unlocks at strength/night 12, has lower movement speed and higher health, and is not given random armor.
- [ ] Kill a Cadaver: nearby players within roughly 3.5 blocks receive brief Poison; players outside the radius do not. Verify warning spore particles and death sound.
- [ ] Check Cadaver bounty is paid once, only when a player earns the kill, and is not duplicated by projectile attribution.

## Existing mechanics / multiplayer
- [ ] Test wooden breaching, stone whitelist, dirt building, noise tracking and mobGriefing behavior.
- [ ] Test screamer target sharing, medic healing, bomber fuse, spitter/archer attacks, leaper jump, flyer hover, shield reduction and giant stomp.
- [ ] Test TaCZ installed and absent; gunner fallback must not crash or remain stuck.
- [ ] Test shop all categories, invalid packet indices, insufficient funds, full inventory and rapid repeat clicks.
- [ ] Test coin persistence across death/relog and client/server balance synchronization.
- [ ] Test settings permissions: creative + owner/operator only; non-authorized clients cannot alter world settings.
- [ ] Test shield, chainsaw and medkit in singleplayer and dedicated-server play.
- [ ] Run a long survival session (at least 5 in-game nights) and watch entity count, TPS and server log.

## Manual-only limitations
CI can prove compilation/reobfuscation and resource packaging, but cannot prove in-game AI, balance, model rendering, network behavior, long-session performance or compatibility with a specific TaCZ content pack. Those still require Minecraft runtime testing.
