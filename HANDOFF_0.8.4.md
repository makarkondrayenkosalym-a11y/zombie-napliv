# Session handoff — Zombie Napliv 0.8.4 Shop Unlocks and Phoenix Medkit

- Repository: `makarkondrayenkosalym-a11y/zombie-napliv`.
- Branch: `feature/0.8.4-shop-unlocks-phoenix-medkit`, based on `feature/0.8.3-coin-admin-command`.
- Version: 0.8.4; Minecraft 1.20.1 / Forge 47.2.0 / Java 17; network protocol remains 5.
- Shop/perk unlock rules now use the active effective unlock level: real `currentNight` while strength is Auto, or the manual `powerOverride` if it is set. Thus manual strength 300 unlocks all current shop/perk thresholds even if the actual saved world progression is still wave 1. This does not mutate `currentNight`, wave completion markers or survival payouts.
- Added `HordeSavedData.getEffectiveUnlockLevel()` and used it in `SupplyExchange.execute` and `SurvivorPerks.purchase`. Updated UI descriptions, lock messages and README. Old behavior that explicitly excluded manual strength overrides from perks was removed intentionally to match the requested setting behavior.
- Phoenix Medkit was already a distinct registry object (`zombie_napliv:phoenix_medkit`) and the equipment-shop offer already referenced it. The model reused the ordinary medkit's visual shape, so the appearance could easily be mistaken. Replaced that child/inherited model with a standalone gold-and-white rescue-case model, added unique red cross/flame detailing, four translated tooltip lines, a Phoenix activation message and flame particles. Existing Phoenix behavior remains full heal, debuff cleanse, extinguish fire, Resistance I, Regeneration II, Absorption II; it consumes one item in Survival and has a 60-second cooldown. Field Medkit remains separate.
- Files changed: HordeSavedData.java, SupplyExchange.java, SurvivorPerks.java, ModItems.java, phoenix_medkit.json, RU/EN language files, gradle.properties, README.md, CHANGELOG.md; added QA_0.8.4.md.
- Base version/branch includes the 0.8.3 admin coin commands. PR #13 remains a separate draft branch; this branch is a follow-on and does not touch main.
- Build/runtime status: pending until GitHub Actions completes for this exact head. Do not claim a tested JAR until the run succeeds and the artifact is inspected.
- Runtime tests: see QA_0.8.4.md. Pay special attention to manual strength 300 with wave 1, Auto mode lock restoration, Phoenix item registry ID and actual in-game model/effects.
