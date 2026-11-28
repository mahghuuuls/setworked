# Scripting Setworked

The examples use [CraftTweaker](https://www.curseforge.com/minecraft/mc-mods/crafttweaker) and the Setworks script loader on Minecraft 1.12.2. Copy the `.zs` files for your source profile into the `scripts/` directory on the server and each client in the pack, then restart.

## Supported equipment mods and versions

These are the optional source profiles tested for Setworked 1.0.0. Match the source file and any listed settings. Setworked leaves the original tooltip in place when it can't verify an integration.

| Source mod | Tested version or file | Profile notes |
| --- | --- | --- |
| [Mo' Creatures Extended](https://www.curseforge.com/minecraft/mc-mods/mo-creatures-extended/files/8548169) | 12.5.1 | Scorpion sets require `ArmorSetEffects`. |
| [Electroblob's Wizardry](https://www.curseforge.com/minecraft/mc-mods/electroblobs-wizardry) | 4.3.19 | Includes Battlemage, Sage, and Warlock variants. Sage also covers [Just Another Wizardry Mana System](https://www.curseforge.com/minecraft/mc-mods/just-another-wizardry-mana-system) 1.5.0. |
| [Ancient Spellcraft](https://www.curseforge.com/minecraft/mc-mods/ancient-spellcraft) | 1.8.3 | Covers the Warlock override and Jewels of Power with classic [Baubles](https://www.curseforge.com/minecraft/mc-mods/baubles) 1.5.2. See the Jewels settings below. |
| [The Aether](https://www.curseforge.com/minecraft/mc-mods/aether/files/6316434) | 1.5.4.1 | Native gloves, or [The Aether's Baubles](https://www.curseforge.com/minecraft/mc-mods/the-aethers-baubles/files/5966798) 2.0.1 with classic Baubles 1.5.2 and the RING setting. |
| [Chocolate Quest Repoured](https://www.curseforge.com/minecraft/mc-mods/cqrepoured/files/7237428) | 2.8.0B | Spider, Bull, Slime, and Tortoiseshell. |
| [End Expansion - The Lamented Islands](https://www.curseforge.com/minecraft/mc-mods/end-expansion-the-lamented-islands/files/8373922) | `end_expansion_v1.3.jar` | Dark, Lamented, End Fall, and Cordium. |
| [BetterEndForge Unofficial GBPort](https://www.curseforge.com/minecraft/mc-mods/betterendforge-backport/files/7593909) | 1.3.9 | Crystalite in the profile with [Nether API](https://www.curseforge.com/minecraft/mc-mods/nether-api) 1.5.4. |
| [Beast Slayer](https://www.curseforge.com/minecraft/mc-mods/beast-slayer/files/8818852) | 2.0.1 hotfix, file 8818852 | Enable Desert Robes for Scale Armor. The earlier 2.0.1 download uses the same filename. Use the linked hotfix. |
| [Unseen's Dungeon Additions](https://www.curseforge.com/minecraft/mc-mods/unseens-dungeon-additions/files/8670115) | 1.7.5 | Flame Metal and Draugr. The Flame Metal Fire Resistance line follows the source switch. |
| [Shipwrecks!](https://www.curseforge.com/minecraft/mc-mods/shipwrecks/files/2552903) | 2.0.0 | Diving Suit Water Breathing. |
| [Stygian End Re-Continuation](https://www.curseforge.com/minecraft/mc-mods/stygian-end-recontinuation/files/8455764) | 2.1.2 beta, file 8455764 | Lunar Armor. The tested 1.1.21 stable version has no Lunar set integration. |

[Had Enough Items](https://www.curseforge.com/minecraft/mc-mods/had-enough-items/files/9641480) 4.38.1 is the tested item-browser profile for compatible hovers. Eligible equipment already in a world can use the tooltip.

## Set and bonus IDs

| Equipment set | Set ID | Mirrored bonus ID |
| --- | --- | --- |
| Earth | `setworked:mocreatures_scorpion_earth` | `setworked:mocreatures_scorpion_earth_speed` |
| Frost | `setworked:mocreatures_scorpion_frost` | `setworked:mocreatures_scorpion_frost_resistance` |
| Fire | `setworked:mocreatures_scorpion_fire` | `setworked:mocreatures_scorpion_fire_resistance` |
| Dark | `setworked:mocreatures_scorpion_dark` | `setworked:mocreatures_scorpion_dark_night_vision` |
| Undead | `setworked:mocreatures_scorpion_undead` | `setworked:mocreatures_scorpion_undead_strength` |
| Neutral Sage Armor | `setworked:ebwizardry_sage_neutral` | `setworked:ebwizardry_sage_neutral_nonmatching_spells` |
| Fire Sage Armor | `setworked:ebwizardry_sage_fire` | `setworked:ebwizardry_sage_fire_nonmatching_spells` |
| Ice Sage Armor | `setworked:ebwizardry_sage_ice` | `setworked:ebwizardry_sage_ice_nonmatching_spells` |
| Lightning Sage Armor | `setworked:ebwizardry_sage_lightning` | `setworked:ebwizardry_sage_lightning_nonmatching_spells` |
| Necromancy Sage Armor | `setworked:ebwizardry_sage_necromancy` | `setworked:ebwizardry_sage_necromancy_nonmatching_spells` |
| Earth Sage Armor | `setworked:ebwizardry_sage_earth` | `setworked:ebwizardry_sage_earth_nonmatching_spells` |
| Sorcery Sage Armor | `setworked:ebwizardry_sage_sorcery` | `setworked:ebwizardry_sage_sorcery_nonmatching_spells` |
| Healing Sage Armor | `setworked:ebwizardry_sage_healing` | `setworked:ebwizardry_sage_healing_nonmatching_spells` |
| Neutral Warlock Armor | `setworked:ebwizardry_warlock_neutral` | `setworked:ebwizardry_warlock_neutral_full_set` |
| Fire Warlock Armor | `setworked:ebwizardry_warlock_fire` | `setworked:ebwizardry_warlock_fire_full_set` |
| Ice Warlock Armor | `setworked:ebwizardry_warlock_ice` | `setworked:ebwizardry_warlock_ice_full_set` |
| Lightning Warlock Armor | `setworked:ebwizardry_warlock_lightning` | `setworked:ebwizardry_warlock_lightning_full_set` |
| Necromancy Warlock Armor | `setworked:ebwizardry_warlock_necromancy` | `setworked:ebwizardry_warlock_necromancy_full_set` |
| Earth Warlock Armor | `setworked:ebwizardry_warlock_earth` | `setworked:ebwizardry_warlock_earth_full_set` |
| Sorcery Warlock Armor | `setworked:ebwizardry_warlock_sorcery` | `setworked:ebwizardry_warlock_sorcery_full_set` |
| Healing Warlock Armor | `setworked:ebwizardry_warlock_healing` | `setworked:ebwizardry_warlock_healing_full_set` |
| Neutral Battlemage Armor | `setworked:ebwizardry_battlemage_neutral` | `setworked:ebwizardry_battlemage_neutral_ward` |
| Fire Battlemage Armor | `setworked:ebwizardry_battlemage_fire` | `setworked:ebwizardry_battlemage_fire_ward` |
| Ice Battlemage Armor | `setworked:ebwizardry_battlemage_ice` | `setworked:ebwizardry_battlemage_ice_ward` |
| Lightning Battlemage Armor | `setworked:ebwizardry_battlemage_lightning` | `setworked:ebwizardry_battlemage_lightning_ward` |
| Necromancy Battlemage Armor | `setworked:ebwizardry_battlemage_necromancy` | `setworked:ebwizardry_battlemage_necromancy_ward` |
| Earth Battlemage Armor | `setworked:ebwizardry_battlemage_earth` | `setworked:ebwizardry_battlemage_earth_ward` |
| Sorcery Battlemage Armor | `setworked:ebwizardry_battlemage_sorcery` | `setworked:ebwizardry_battlemage_sorcery_ward` |
| Healing Battlemage Armor | `setworked:ebwizardry_battlemage_healing` | `setworked:ebwizardry_battlemage_healing_ward` |
| Jewels of Power | `setworked:ancientspellcraft_jewels_of_power` | `setworked:ancientspellcraft_jewels_of_power_potency` |
| Spider Armor | `setworked:cqrepoured_spider` | `setworked:cqrepoured_spider_climb_and_jump` |
| Bull Armor | `setworked:cqrepoured_bull` | `setworked:cqrepoured_bull_sprint_speed` |
| Slime Armor | `setworked:cqrepoured_slime` | `setworked:cqrepoured_slime_healing_slime` |
| Tortoiseshell Armor | `setworked:cqrepoured_turtle` | `setworked:cqrepoured_turtle_periodic_heal`, `setworked:cqrepoured_turtle_emergency_recovery` |
| Neptune Armor | `setworked:aether_legacy_neptune` | `setworked:aether_legacy_neptune_liquid_movement` |
| Gravitite Armor | `setworked:aether_legacy_gravitite` | `setworked:aether_legacy_gravitite_jump`, `setworked:aether_legacy_gravitite_fall_immunity` |
| Phoenix Armor | `setworked:aether_legacy_phoenix` | `setworked:aether_legacy_phoenix_fire_immunity`, `setworked:aether_legacy_phoenix_liquid_movement` |
| Obsidian Armor | `setworked:aether_legacy_obsidian` | `setworked:aether_legacy_obsidian_damage_reduction` |
| Valkyrie Armor | `setworked:aether_legacy_valkyrie` | `setworked:aether_legacy_valkyrie_flight`, `setworked:aether_legacy_valkyrie_fall_immunity` |
| Dark Armor | `setworked:ee_dark` | `setworked:ee_dark_clear_corrupted` |
| Conqueror's Armor (Lamented) | `setworked:ee_lamented` | `setworked:ee_lamented_recovery` |
| End Fall Armor | `setworked:ee_endfall` | `setworked:ee_endfall_speed_and_jump` |
| Cordium Armor | `setworked:ee_cordium` | `setworked:ee_cordium_haste`, `setworked:ee_cordium_glowing` |
| Crystalite Armor | `setworked:betterendforge_crystalite` | `setworked:betterendforge_crystalite_regeneration` |
| Scale Armor | `setworked:ancientbeasts_scale` | `setworked:ancientbeasts_scale_hurt_tornadoes`, `setworked:ancientbeasts_scale_interact_tornadoes` |
| Flame Metal Armor | `setworked:da_flame_metal` | `setworked:da_flame_metal_fire_resistance`, `setworked:da_flame_metal_ambition_range` |
| Frostborn Armor (Draugr) | `setworked:da_draugr` | `setworked:da_draugr_hurt_strength` |
| Diving Suit | `setworked:shipwrecks_winslow_diving_suit` | `setworked:shipwrecks_winslow_diving_suit_water_breathing` |
| Lunar Armor | `setworked:stygian_lunar` | `setworked:stygian_lunar_night_resistance` |

Dark and Conqueror's Armor each require only their matching helmet and chestplate. End Fall and Cordium require all four armor pieces. Cordium uses the source item IDs `ee:amber_helmet`, `ee:amber_chestplate`, `ee:amber_leggings`, and `ee:amber_boots`.

Sage uses the same IDs for the stock mana discount and the JAWMS 1.5.0 efficiency points. Warlock uses the same IDs for the stock movement bonus and the Ancient Spellcraft 1.8.3 potency override. A script that edits a mirror description supplies its own text. The examples below use the Fire Scorpion and Fire Sage entries.

Jewels of Power uses classic Baubles 1.5.2, Electroblob's Wizardry 4.3.19, and Ancient Spellcraft 1.8.3. Enable Baubles integration in both source mods and keep the Ring of Power, Amulet of Power, and Orb of Power enabled at startup. Integrated and Hide original only expose the same set ID. Scripts can use a threshold of two to match the first native bonus. Committing a Wizardry setting in a running singleplayer world can suspend and restore the built-in match. While suspended, the native tooltip is preserved. Startup-disabled and the tested Bubbles 2.4.9 and 2.4.10 profiles retain the native presentation.

Aether armor sets use The Aether 1.5.4.1 with its native glove slot, or The Aether’s Baubles 2.0.1 with classic Baubles 1.5.2 and the bridge glove type set to RING. Integrated and Hide original only expose the same set ID. A full-set script bonus uses the four armor pieces and Aether’s selected glove. You can change or disable each mirror by its own ID. The Aether applies the native effects and supplies the Book of Lore. With the tested Bubbles 2.4.10 bridge profile, the built-in Aether sets and mirrors are unavailable.

Flame Metal keeps the same four-piece set ID when the source Fire Resistance switch is off. The Greatsword of Ambition range mirror remains applicable in Integrated mode.

## Change a mirrored description

With the set in `Integrated` mode, copy [edit-mirror.zs](examples/crafttweaker/edit-mirror.zs). The script edits the description of the Fire mirror that Setworked registers. Mo’ Creatures still grants Fire Resistance when the player wears the full Fire outfit.

## Add a gameplay bonus

Copy [add-fire-haste.zs](examples/crafttweaker/add-fire-haste.zs) and replace `examplepack` with your pack’s namespace if you adapt the script. Its bonus uses the published Fire set ID and grants Haste I while the player wears the four Fire pieces. It works alongside the mirror in `Integrated` mode.

To supply the Fire tooltip with the pack’s authored bonus, use `add-fire-haste.zs` by itself and set the Fire entry under `integrations` in `config/setworked.cfg` to `Hide original only`. Change the dedicated server’s copy for multiplayer, then restart. The Fire set ID and four armor requirements remain available to scripts. With `ArmorSetEffects` enabled, Setworked suppresses the original combined tooltip when it can identify the source lines safely. Mo’ Creatures still governs the original gameplay effect.

`Disabled` keeps the native tooltip and makes Setworked's set and mirror registrations unavailable for that variant. Each variant has its own setting.

## Replace a mirrored bonus

These examples use `Integrated` and replace one mirror under its existing ID. The source mod continues to apply its native bonus.

- Fire Sage with JAWMS 1.5.0 grants an authored Night Vision I effect when the entire Fire Sage set is worn. [replace-fire-sage.zs](examples/crafttweaker/replace-fire-sage.zs)
- Jewels of Power with classic Baubles 1.5.2 grants an authored Haste I effect with two or more eligible pieces. [replace-jewels-potency.zs](examples/crafttweaker/replace-jewels-potency.zs)
- Gravitite with the verified native glove or classic RING profile grants an authored Night Vision I effect when all five pieces match. Only the jump mirror uses the new authored description. [replace-gravitite-jump.zs](examples/crafttweaker/replace-gravitite-jump.zs)
