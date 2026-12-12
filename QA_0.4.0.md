# QA checklist — Zombie Napliv 0.4.0 Survivor Gear

## Automated checks
- [ ] Java 17 / Forge 47.2.0 clean build, reobfuscation and JAR packaging complete.
- [ ] All JSON recipe, model and language files parse successfully.
- [ ] No changes to network protocol 5, packet IDs, horde spawning or saved-data schema.

## In-game checks
- [ ] New items load without missing-model or missing-texture warnings.
- [ ] Riot Shield appears in the Combat creative tab and Equipment shop; verify vanilla shield blocking in main/off hand and durability loss.
- [ ] Chainsaw appears in the Combat tab and shop; verify model transforms in GUI, first person and third person.
- [ ] Chainsaw can mine logs and attacks undead for its additional 2 damage. Other damage sources and non-undead targets must not receive the bonus.
- [ ] Field Medkit appears in Tools & Utilities and Equipment shop; test health restoration (7 HP), Poison/Wither/Slowness removal, no consumption when no treatment is needed, and the 100-tick cooldown.
- [ ] Verify all 3 recipes in a crafting table and normal recipe unlock behavior.
- [ ] Test purchases with enough/insufficient coins and with a full inventory.
- [ ] Test singleplayer and dedicated-server play with the same 0.4.0 JAR installed on server and clients.
- [ ] Test in a copy of the world before replacing an existing installation.

CI compilation does not prove that the rendered models, combat feel, item recipes or runtime behavior are correct. These require an in-game check.
