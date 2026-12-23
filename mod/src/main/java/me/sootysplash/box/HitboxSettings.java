package me.sootysplash.box;

import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.ArrayList;
import java.util.function.Consumer;

/** The Combat Hitboxes settings: one tab of the PvP Tweaks screen, in four foldable groups. */
public final class HitboxSettings {
    private HitboxSettings() {}

    private static Component t(String s) { return Component.literal(s); }

    private static AbstractConfigListEntry<?> toggle(ConfigEntryBuilder b, String name, boolean value, boolean def,
                                                     Consumer<Boolean> save, String... tooltip) {
        return b.startBooleanToggle(t(name), value).setDefaultValue(def).setTooltip(lines(tooltip)).setSaveConsumer(save).build();
    }

    private static AbstractConfigListEntry<?> color(ConfigEntryBuilder b, String name, int value, int def,
                                                    Consumer<Integer> save, String... tooltip) {
        return b.startAlphaColorField(t(name), value).setDefaultValue(def).setTooltip(lines(tooltip)).setSaveConsumer(save).build();
    }

    private static Component[] lines(String... s) {
        Component[] out = new Component[s.length];
        for (int i = 0; i < s.length; i++) out[i] = t(s[i]);
        return out;
    }

    private static SubCategoryBuilder group(ConfigEntryBuilder b, String name, String tooltip) {
        return b.startSubCategory(t(name)).setTooltip(t(tooltip));
    }

    /** Not a hitbox setting, so it sits on the Chat & Fixes tab. */
    public static AbstractConfigListEntry<?> hideStuckArrows(ConfigEntryBuilder b) {
        Config config = Config.getInstance();
        return toggle(b, "Hide Arrows Stuck In Players", config.hideArrow, false, v -> config.hideArrow = v,
                "Arrows and bee stingers no longer stick out of players");
    }

    public static void addTo(ConfigBuilder builder, ConfigEntryBuilder b) {
        Config config = Config.getInstance();
        ConfigCategory tab = builder.getOrCreateCategory(t("Hitboxes"));

        tab.addEntry(toggle(b, "Custom Hitboxes", config.enabled, true, v -> config.enabled = v,
                "Use the settings below for hitboxes. Off = Minecraft's own look.",
                "Press F3 + B in game to show or hide hitboxes."));

        // ---------- what is drawn ----------
        SubCategoryBuilder show = group(b, "What To Show", "Which lines are drawn, and which entities get a hitbox").setExpanded(true);
        show.add(toggle(b, "Eye Height Line", config.renderEyeHeight, true, v -> config.renderEyeHeight = v,
                "The line around the box at the entity's eye height"));
        show.add(toggle(b, "Look Direction", config.renderLookDir, true, v -> config.renderLookDir = v,
                "Shows which way the entity is looking"));
        show.add(toggle(b, "Look Direction As Plain Line", config.lineLookDir, true, v -> config.lineLookDir = v,
                "On: a simple line. Off: Minecraft's newer arrow."));
        show.add(toggle(b, "Hide On Dropped Items", config.hideItems, false, v -> config.hideItems = v,
                "No hitboxes on items lying on the ground"));
        show.add(toggle(b, "Hide On Fireworks", config.hideFireworks, false, v -> config.hideFireworks = v,
                "No hitboxes on firework rockets"));
        show.add(toggle(b, "Hide On Things Attached To You", config.hideAttachedToSelf, true, v -> config.hideAttachedToSelf = v,
                "Skips entities riding you or sitting exactly where you are.",
                "Some servers do this, and it shows up as a flickering line."));
        tab.addEntry(show.build());

        // ---------- colours ----------
        SubCategoryBuilder colors = group(b, "Colors", "Colors of the box and its lines");
        colors.add(color(b, "Box", config.hitBoxColor, Color.WHITE.getRGB(), v -> config.hitBoxColor = v,
                "The normal hitbox color"));
        colors.add(color(b, "Eye Height Line", config.eyeColor, Color.RED.getRGB(), v -> config.eyeColor = v));
        colors.add(color(b, "Look Direction", config.lookColor, Color.BLUE.getRGB(), v -> config.lookColor = v));
        colors.add(toggle(b, "Recolor Your Target", config.changeTargetColor, true, v -> config.changeTargetColor = v,
                "The entity under your crosshair gets its own color"));
        colors.add(color(b, "Target Color", config.targetBoxColor, Color.RED.getRGB(), v -> config.targetBoxColor = v,
                "Used when Recolor Your Target is on"));
        colors.add(toggle(b, "Recolor When Hurt", config.hitBoxHurt, false, v -> config.hitBoxHurt = v,
                "Entities get their own color for a moment after taking damage"));
        colors.add(color(b, "Hurt Color", config.hurtBoxColor, Color.MAGENTA.getRGB(), v -> config.hurtBoxColor = v,
                "Used when Recolor When Hurt is on"));
        tab.addEntry(colors.build());

        // ---------- colours by entity ----------
        SubCategoryBuilder ent = group(b, "Colors By Entity", "Different colors for players, mobs, projectiles, or anything you list");
        ent.add(toggle(b, "Use Colors By Entity", config.entityColorsEnabled, true, v -> config.entityColorsEnabled = v,
                "Turns this whole group on or off. Target and hurt colors still win."));
        ent.add(b.startStrList(t("Your List"), config.customEntityColors)
                .setDefaultValue(Config.defaultCustomColors())
                .setExpanded(true)
                .setTooltip(lines("One per line: an entity id or player:Name, then = and a color code.",
                        "minecraft:end_crystal=#FF55FF",
                        "player:Notch=#00FF00",
                        "Your list wins over the groups below."))
                .setSaveConsumer(v -> config.customEntityColors = new ArrayList<>(v))
                .build());
        ent.add(toggle(b, "Only Show Hitboxes From Your List", config.onlyListedEntities, false, v -> config.onlyListedEntities = v,
                "Everything not in Your List gets no hitbox at all"));
        entityGroup(ent, b, "Players", config.playerColorEnabled, config.playerColor, 0xFF55FFFF,
                v -> config.playerColorEnabled = v, v -> config.playerColor = v);
        entityGroup(ent, b, "Hostile Mobs", config.hostileColorEnabled, config.hostileColor, 0xFFAA55FF,
                v -> config.hostileColorEnabled = v, v -> config.hostileColor = v);
        entityGroup(ent, b, "Other Mobs", config.passiveColorEnabled, config.passiveColor, 0xFF55FF55,
                v -> config.passiveColorEnabled = v, v -> config.passiveColor = v);
        entityGroup(ent, b, "Projectiles", config.projectileColorEnabled, config.projectileColor, 0xFFFFFF55,
                v -> config.projectileColorEnabled = v, v -> config.projectileColor = v);
        entityGroup(ent, b, "Dropped Items", config.itemColorEnabled, config.itemColor, 0xFFFFFFFF,
                v -> config.itemColorEnabled = v, v -> config.itemColor = v);
        tab.addEntry(ent.build());

        // ---------- lines ----------
        SubCategoryBuilder lines = group(b, "Line Thickness & Outline", "How thick the lines are, near and far, and an optional outline");
        lines.add(b.startFloatField(t("Thickness Up Close"), config.line1)
                .setMin(0).setMax(25f).setDefaultValue(2.5f)
                .setSaveConsumer(v -> config.line1 = v).build());
        lines.add(b.startFloatField(t("Thickness Far Away"), config.line2)
                .setMin(0).setMax(25f).setDefaultValue(2.5f)
                .setSaveConsumer(v -> config.line2 = v).build());
        lines.add(b.startDoubleField(t("Far Away Starts At (Blocks)"), config.distFor2)
                .setMin(0).setMax(256).setDefaultValue(32)
                .setTooltip(t("From this distance on, Thickness Far Away is used"))
                .setSaveConsumer(v -> config.distFor2 = v).build());
        lines.add(toggle(b, "Outline", config.outlineEnabled, false, v -> config.outlineEnabled = v,
                "Draws a second, thicker line behind each line so it stands out"));
        lines.add(color(b, "Outline Color", config.outlineColor, Color.BLACK.getRGB(), v -> config.outlineColor = v));
        lines.add(b.startFloatField(t("Outline Thickness"), config.outlineMultiplier)
                .setDefaultValue(2).setMin(Math.nextUp(1)).setMax(10F)
                .setTooltip(t("Times the line thickness: 2 = twice as thick"))
                .setSaveConsumer(v -> config.outlineMultiplier = v).build());
        tab.addEntry(lines.build());
    }

    private static void entityGroup(SubCategoryBuilder cat, ConfigEntryBuilder b, String name, boolean on, int color, int defColor,
                                    Consumer<Boolean> saveOn, Consumer<Integer> saveColor) {
        cat.add(toggle(b, "Recolor " + name, on, false, saveOn, "Give " + name.toLowerCase(java.util.Locale.ROOT) + " their own hitbox color"));
        cat.add(color(b, name + " Color", color, defColor, saveColor, "Used when Recolor " + name + " is on"));
    }
}
