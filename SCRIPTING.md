# Scripting Setworked

The examples use CraftTweaker and the Setworks script loader on Minecraft 1.12.2. They use Mo’ Creatures Extended 12.5.1 with `ArmorSetEffects` enabled. Copy the example `.zs` files you want into the `scripts/` directory on the server and each client in the pack, then restart.

| Equipment set | Set ID | Mirrored bonus ID |
| --- | --- | --- |
| Earth | `setworked:mocreatures_scorpion_earth` | `setworked:mocreatures_scorpion_earth_speed` |
| Frost | `setworked:mocreatures_scorpion_frost` | `setworked:mocreatures_scorpion_frost_resistance` |
| Fire | `setworked:mocreatures_scorpion_fire` | `setworked:mocreatures_scorpion_fire_resistance` |
| Dark | `setworked:mocreatures_scorpion_dark` | `setworked:mocreatures_scorpion_dark_night_vision` |
| Undead | `setworked:mocreatures_scorpion_undead` | `setworked:mocreatures_scorpion_undead_strength` |
| Neutral Sage Armor | `setworked:ebwizardry_sage_neutral` | `setworked:ebwizardry_sage_neutral_nonmatching_spells` |

The stock Neutral Sage entry applies to the qualified Electroblob's Wizardry 4.3.19 release without JAWMS or Ancient Spellcraft. The script files below use the Fire Scorpion entries.

## Change a mirrored description

With the set in `Integrated` mode, copy [edit-mirror.zs](examples/crafttweaker/edit-mirror.zs). The script edits the description of the Fire mirror that Setworked registers. Mo’ Creatures still grants Fire Resistance when the player wears the full Fire outfit.

## Add a gameplay bonus

Copy [add-fire-haste.zs](examples/crafttweaker/add-fire-haste.zs) and replace `examplepack` with your pack’s namespace if you adapt the script. Its bonus uses the published Fire set ID and grants Haste I while the player wears the four Fire pieces. It works alongside the mirror in `Integrated` mode.

To supply the Fire tooltip with the pack’s authored bonus, use `add-fire-haste.zs` by itself and set the Fire entry under `integrations` in `config/setworked.cfg` to `Hide original only`. Change the dedicated server’s copy for multiplayer, then restart. The Fire set ID and four armor requirements remain available to scripts. With `ArmorSetEffects` enabled, Setworked suppresses the original combined tooltip when it can identify the source lines safely. Mo’ Creatures still governs the original gameplay effect.

`Disabled` keeps the native tooltip and makes Setworked's set and mirror registrations unavailable for that variant. Each variant has its own setting.
