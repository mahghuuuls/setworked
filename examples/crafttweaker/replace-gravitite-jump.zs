#loader setworks
import mods.setworks.Setworks;

Setworks.replaceBonus("setworked:aether_legacy_gravitite_jump")
    .requiresAll("setworked:aether_legacy_gravitite")
    .description("Night Vision I with all Gravitite pieces")
    .potion("minecraft:night_vision", 1);
