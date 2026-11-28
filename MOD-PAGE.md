This mod displays equipment set bonuses from supported mods in Setworks tooltips. The tooltips show equipped piece counts and bonus requirements. Supported items also display these tooltips in chests and compatible item browsers.

<span style="color:#d6a100">**AI usage disclaimer:** This mod was developed with AI-agent assistance using [this agent workflow](https://github.com/mahghuuuls/minecraft-1.12.2-mod-agent-workflow). The project owner reviewed the work during development.</span>

Setworks tooltips appear automatically on supported setups. The source mods continue to apply their original bonuses.

## Sets with Setworks tooltips

### [The Aether](https://www.curseforge.com/minecraft/mc-mods/aether/files/6316434)

- Neptune Armor
- Gravitite Armor
- Phoenix Armor
- Obsidian Armor
- Valkyrie Armor

### [Ancient Spellcraft](https://www.curseforge.com/minecraft/mc-mods/ancient-spellcraft/files/8555709)

- Jewels of Power

### [Beast Slayer (Ancient Beasts)](https://www.curseforge.com/minecraft/mc-mods/beast-slayer/files/8818852)

- Scale Armor

### [BetterEndForge Unofficial GBPort](https://www.curseforge.com/minecraft/mc-mods/betterendforge-backport/files/7593909)

- Crystalite Armor

### [Chocolate Quest Repoured](https://www.curseforge.com/minecraft/mc-mods/cqrepoured/files/7237428)

- Spider Armor
- Bull Armor
- Slime Armor
- Tortoiseshell Armor

### [Electroblob's Wizardry](https://www.curseforge.com/minecraft/mc-mods/electroblobs-wizardry/files/8320066)

#### Battlemage Armor

- Neutral Battlemage Armor
- Fire Battlemage Armor
- Ice Battlemage Armor
- Lightning Battlemage Armor
- Necromancy Battlemage Armor
- Earth Battlemage Armor
- Sorcery Battlemage Armor
- Healing Battlemage Armor

#### Sage Armor

- Neutral Sage Armor
- Fire Sage Armor
- Ice Sage Armor
- Lightning Sage Armor
- Necromancy Sage Armor
- Earth Sage Armor
- Sorcery Sage Armor
- Healing Sage Armor

#### Warlock Armor

- Neutral Warlock Armor
- Fire Warlock Armor
- Ice Warlock Armor
- Lightning Warlock Armor
- Necromancy Warlock Armor
- Earth Warlock Armor
- Sorcery Warlock Armor
- Healing Warlock Armor

### [End Expansion - The Lamented Islands](https://www.curseforge.com/minecraft/mc-mods/end-expansion-the-lamented-islands/files/8373922)

- Dark Armor
- Conqueror's Armor (Lamented)
- End Fall Armor
- Cordium Armor

### [Mo' Creatures Extended](https://www.curseforge.com/minecraft/mc-mods/mo-creatures-extended/files/8548169)

- Earth Scorpion Armor
- Frost Scorpion Armor
- Fire Scorpion Armor
- Dark Scorpion Armor
- Undead Scorpion Armor

### [Shipwrecks!](https://www.curseforge.com/minecraft/mc-mods/shipwrecks/files/2552903)

- Diving Suit

### [Stygian End Re-Continuation](https://www.curseforge.com/minecraft/mc-mods/stygian-end-recontinuation/files/8455764)

- Lunar Armor

### [Unseen's Dungeon Additions](https://www.curseforge.com/minecraft/mc-mods/unseens-dungeon-additions/files/8670115)

- Flame Metal Armor
- Frostborn Armor (Draugr)

## For modpack authors

Choose **Integrated**, **Hide original only**, or **Disabled** for each set in `config/setworked.cfg`. Hide original only keeps the set available for a pack-authored tooltip. Disabled keeps the source tooltip and turns off the integration. In multiplayer, edit the server's config. Restart to apply changes.

With optional [CraftTweaker](https://www.curseforge.com/minecraft/mc-mods/crafttweaker) scripts, you can edit or replace a displayed bonus or add a gameplay bonus using the same equipment requirements. See the [compatibility guide](https://github.com/mahghuuuls/setworked/blob/main/SCRIPTING.md#supported-equipment-mods-and-versions) and [scripting examples](https://github.com/mahghuuuls/setworked/blob/main/SCRIPTING.md#change-a-mirrored-description).

## Installation

[Cleanroom](https://github.com/CleanroomMC/Cleanroom) is the supported runtime. Use a Cleanroom release that includes [MixinBooter](https://www.curseforge.com/minecraft/mc-mods/mixin-booter) and install [Setworks](https://www.curseforge.com/minecraft/mc-mods/setworks). In multiplayer, install Setworks and the same Setworked release on the server and each client. See the [installation requirements](https://github.com/mahghuuuls/setworked#requirements) for the minimum supported MixinBooter and Setworks versions.

[Source code](https://github.com/mahghuuuls/setworked)
