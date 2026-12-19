package turt1s.pvptweaks;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small settings that the old separate mods never had (on/off switches). config/pvptweaks.properties */
public final class TweaksConfig {
    public static boolean chatScrollLock = true;
    public static boolean healthBarShaderFix = true;

    private TweaksConfig() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvptweaks.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(path())) {
            p.load(r);
            chatScrollLock = Boolean.parseBoolean(p.getProperty("chatScrollLock", "true").trim());
            healthBarShaderFix = Boolean.parseBoolean(p.getProperty("healthBarShaderFix", "true").trim());
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("chatScrollLock", Boolean.toString(chatScrollLock));
        p.setProperty("healthBarShaderFix", Boolean.toString(healthBarShaderFix));
        try (Writer w = Files.newBufferedWriter(path())) {
            p.store(w, "PvP Tweaks on/off switches. Other settings: cooldownanim.properties, totempop.properties, combat-hitboxes.json");
        } catch (Exception ignored) {
        }
    }
}
