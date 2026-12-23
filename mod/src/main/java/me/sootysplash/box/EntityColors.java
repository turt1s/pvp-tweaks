package me.sootysplash.box;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Per-entity hitbox colours: player names and entity ids from the list, then categories. */
public final class EntityColors {
    private static List<String> parsedFrom;
    private static final Map<String, Integer> byId = new HashMap<>();
    private static final Map<String, Integer> byPlayer = new HashMap<>();
    /** byId looked up once per entity type, so drawing doesn't build id strings every frame. */
    private static final Map<EntityType<?>, Optional<Integer>> byType = new IdentityHashMap<>();

    private EntityColors() {}

    /** Returns an ARGB colour for this entity, or null if no rule matches. */
    public static Integer colorFor(Entity entity, Config config) {
        if (!config.entityColorsEnabled) return null;
        refresh(config);

        Integer c = listedColor(entity);
        if (c != null) return c;

        if (config.onlyListedEntities) return null;

        if (entity instanceof Player) return config.playerColorEnabled ? config.playerColor : null;
        if (entity instanceof Enemy) return config.hostileColorEnabled ? config.hostileColor : null;
        if (entity instanceof Projectile) return config.projectileColorEnabled ? config.projectileColor : null;
        if (entity instanceof ItemEntity) return config.itemColorEnabled ? config.itemColor : null;
        if (entity instanceof LivingEntity && !(entity instanceof ArmorStand))
            return config.passiveColorEnabled ? config.passiveColor : null;
        return null;
    }

    /** True if this entity is matched by the custom list (used by "Only listed entities"). */
    public static boolean isListed(Entity entity, Config config) {
        refresh(config);
        return listedColor(entity) != null;
    }

    /** Colour from the custom list: player name first, then entity id. */
    private static Integer listedColor(Entity entity) {
        if (!byPlayer.isEmpty() && entity instanceof Player p) {
            Integer c = byPlayer.get(p.getGameProfile().name().toLowerCase(Locale.ROOT));
            if (c != null) return c;
        }
        if (byId.isEmpty()) return null;
        return byType.computeIfAbsent(entity.getType(),
                t -> Optional.ofNullable(byId.get(BuiltInRegistries.ENTITY_TYPE.getKey(t).toString()))).orElse(null);
    }

    private static void refresh(Config config) {
        if (config.customEntityColors == parsedFrom) return;
        parsedFrom = config.customEntityColors;
        byId.clear();
        byPlayer.clear();
        byType.clear();
        if (parsedFrom == null) return;
        for (String raw : parsedFrom) {
            if (raw == null) continue;
            String line = raw.trim();
            int sep = line.lastIndexOf('=');
            if (sep < 0) sep = line.lastIndexOf(' ');
            if (sep <= 0) continue;
            String key = line.substring(0, sep).trim().toLowerCase(Locale.ROOT);
            Integer color = parseColor(line.substring(sep + 1).trim());
            if (key.isEmpty() || color == null) {
                Main.LOGGER.warn("CombatHitboxes: skipping bad colour entry '{}'", raw);
                continue;
            }
            if (key.startsWith("player:")) {
                byPlayer.put(key.substring(7).trim(), color);
            } else {
                if (!key.contains(":")) key = "minecraft:" + key;
                byId.put(key, color);
            }
        }
    }

    static Integer parseColor(String s) {
        if (s.startsWith("#")) s = s.substring(1);
        else if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
        try {
            if (s.length() == 6) return 0xFF000000 | Integer.parseUnsignedInt(s, 16);
            if (s.length() == 8) return Integer.parseUnsignedInt(s, 16);
        } catch (NumberFormatException ignored) {
        }
        return null;
    }
}
