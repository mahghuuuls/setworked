#loader setworks
import mods.setworks.Setworks;

Setworks.replaceBonus("setworked:ancientspellcraft_jewels_of_power_potency")
    .requires("setworked:ancientspellcraft_jewels_of_power", 2)
    .description("Haste I with at least two eligible Jewels of Power")
    .potion("minecraft:haste", 1);
