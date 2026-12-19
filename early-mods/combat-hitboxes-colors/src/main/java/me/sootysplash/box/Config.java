package me.sootysplash.box;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.shedaniel.autoconfig.ConfigData;
import net.fabricmc.loader.api.FabricLoader;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {

    //Andy is the goat https://github.com/AndyRusso/pvplegacyutils/blob/main/src/main/java/io/github/andyrusso/pvplegacyutils/PvPLegacyUtilsConfig.java

    private static final Path file = FabricLoader.getInstance().getConfigDir().resolve("combat-hitboxes.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    public boolean enabled = true;
    public boolean hideArrow = false;
    public boolean hideFireworks = false;
    public boolean hideItems = false;
    public boolean changeTargetColor = true;
    public int eyeColor = Color.RED.getRGB();
    public int lookColor = Color.BLUE.getRGB();
    public int hitBoxColor = Color.WHITE.getRGB();
    public int targetBoxColor = Color.RED.getRGB();
    public boolean hitBoxHurt = false;
    public boolean renderEyeHeight = true;
    public boolean renderLookDir = true;
    public boolean lineLookDir = true;
    public int hurtBoxColor = Color.MAGENTA.getRGB();
    public float line1 = 2.5f;
    public double distFor2 = 32;
    public float line2 = 2.5f;
    public boolean outlineEnabled = false;
    public int outlineColor = Color.BLACK.getRGB();
    public float outlineMultiplier = 2;

    // Hide entities glued to the local player, e.g. server-side passengers (added)
    public boolean hideAttachedToSelf = true;

    // Per-entity colours (added)
    public boolean entityColorsEnabled = true;
    public boolean onlyListedEntities = false;
    public boolean playerColorEnabled = false;
    public int playerColor = 0xFF55FFFF;
    public boolean hostileColorEnabled = false;
    public int hostileColor = 0xFFAA55FF;
    public boolean passiveColorEnabled = false;
    public int passiveColor = 0xFF55FF55;
    public boolean projectileColorEnabled = false;
    public int projectileColor = 0xFFFFFF55;
    public boolean itemColorEnabled = false;
    public int itemColor = 0xFFFFFFFF;
    public List<String> customEntityColors = new ArrayList<>(defaultCustomColors());

    public static List<String> defaultCustomColors() {
        return List.of("minecraft:ender_pearl=#AA00FF");
    }

    public void save() {
        try {
            Files.writeString(file, GSON.toJson(this));
        } catch (IOException e) {
            Main.LOGGER.error("CombatHitboxes could not save the config.");
            throw new RuntimeException(e);
        }
    }

    public static Config getInstance() {
        if (instance == null) {
            try {
                instance = GSON.fromJson(Files.readString(file), Config.class);
            } catch (IOException exception) {
                Main.LOGGER.warn("CombatHitboxes couldn't load the config, using defaults.");
                instance = new Config();
            }
        }

        return instance;
    }

}
