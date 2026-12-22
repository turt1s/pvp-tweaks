package turt1s.pvptweaks.particle;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Map;

/** Readable names, and where each particle comes from when its id doesn't say. */
final class ParticleNames {
    private ParticleNames() {}

    /** Names that replace the id-based one. */
    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("minecraft:block", "Block Breaking"),
            Map.entry("minecraft:block_marker", "Barrier / Light Marker"),
            Map.entry("minecraft:item", "Item Breaking"),
            Map.entry("minecraft:crit", "Critical Hit"),
            Map.entry("minecraft:enchanted_hit", "Enchanted Hit (Sharpness)"),
            Map.entry("minecraft:damage_indicator", "Damage Hearts"),
            Map.entry("minecraft:sweep_attack", "Sweep Attack"),
            Map.entry("minecraft:effect", "Splash Potion"),
            Map.entry("minecraft:instant_effect", "Instant Potion / Spectral Arrow"),
            Map.entry("minecraft:entity_effect", "Potion Effect Swirls"),
            Map.entry("minecraft:enchant", "Enchanting Table Letters"),
            Map.entry("minecraft:dust", "Coloured Dust"),
            Map.entry("minecraft:dust/redstone", "Redstone Dust"),
            Map.entry("minecraft:poof", "Poof (Mob Death)"),
            Map.entry("minecraft:witch", "Witch Magic"),
            Map.entry("minecraft:fishing", "Fishing Splash"),
            Map.entry("minecraft:happy_villager", "Happy Villager / Bone Meal"),
            Map.entry("minecraft:nautilus", "Conduit Nautilus"),
            Map.entry("minecraft:glow", "Glow Squid Sparkle"),
            Map.entry("minecraft:underwater", "Underwater Specks"),
            Map.entry("minecraft:current_down", "Magma Bubble Column"),
            Map.entry("minecraft:bubble_column_up", "Soul Sand Bubble Column"),
            Map.entry("minecraft:gust", "Wind Burst"),
            Map.entry("minecraft:small_gust", "Small Wind Burst"),
            Map.entry("minecraft:dust_pillar", "Mace Smash Blocks"),
            Map.entry("minecraft:trail", "Creaking Trail"),
            Map.entry("minecraft:vibration", "Sculk Vibration"),
            Map.entry("pvptweaks:shield_break", "Shield Break Effect"));

    private static final Map<String, String> NOTES = Map.ofEntries(
            Map.entry("minecraft:dust", "Glows only when it has a real colour, not grey or white"),
            Map.entry("minecraft:dust_color_transition", "Sculk sensors. Glows only when it has a real colour"),
            Map.entry("minecraft:falling_dust", "Sand, gravel, concrete powder. Glows only for coloured blocks"),
            Map.entry("minecraft:trail", "Glows only when it has a real colour, not grey or white"),
            Map.entry("minecraft:dust/redstone", "Redstone wire, torches, repeaters, ore"));

    static String name(ParticleEntry e) {
        String custom = NAMES.get(e.key);
        if (custom != null) return custom;
        StringBuilder sb = new StringBuilder();
        for (String word : e.id.getPath().split("[_/]")) {
            if (word.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }

    static String note(ParticleEntry e) { return NOTES.get(e.key); }

    static String modName(ParticleEntry e) {
        String ns = e.id.getNamespace();
        if (ns.equals("minecraft")) return "Minecraft";
        return FabricLoader.getInstance().getModContainer(ns).map(m -> m.getMetadata().getName()).orElse(ns);
    }
}
