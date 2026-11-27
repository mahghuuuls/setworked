#loader setworks
import mods.setworks.Setworks;

Setworks.replaceBonus("setworked:ebwizardry_sage_fire_nonmatching_spells")
    .requiresAll("setworked:ebwizardry_sage_fire")
    .description("Night Vision I with all Fire Sage pieces")
    .potion("minecraft:night_vision", 1);
