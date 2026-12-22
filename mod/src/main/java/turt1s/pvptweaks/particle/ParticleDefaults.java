package turt1s.pvptweaks.particle;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Works out what a particle does under the patched Photon when nothing is changed, so
 * the menu shows the real defaults. Same rules as the shader: the Glowing Particles
 * pack tags textures by alpha % 8 (6 = glow + light, 4 = glow only, 2 = only when the
 * particle has a real colour).
 */
public final class ParticleDefaults {
    public record Look(boolean glow, int light) {}

    static final Look PLAIN = new Look(false, 0);
    private static final Look GLOW = new Look(true, 0);
    private static final Look GLOW_LIGHT = new Look(true, 100);

    /** Shared grey textures (tag 2): which vanilla particles are coloured enough to glow. */
    private static final Set<String> TINTED_LIGHT = Set.of("dust", "dust_color_transition", "falling_dust", "trail",
            "crimson_spore", "warped_spore", "dragon_breath", "glow_squid_ink",
            "dripping_lava", "falling_lava", "landing_lava", "dripping_dripstone_lava", "falling_dripstone_lava",
            "dripping_obsidian_tear", "falling_obsidian_tear", "landing_obsidian_tear",
            "dripping_honey", "falling_honey", "landing_honey");
    private static final Set<String> TINTED_GLOW_ONLY = Set.of("portal", "reverse_portal", "underwater",
            "falling_spore_blossom", "spore_blossom_air");

    /** Only glows when the particle's own colour is a real colour; changes follow the same rule. */
    private static final Set<String> COLOUR_DEPENDENT = Set.of("dust", "dust_color_transition", "falling_dust", "trail");

    private static int generation = 0;

    private ParticleDefaults() {}

    static int generation() { return generation; }

    /** Resource packs were reloaded: read the textures again. */
    public static void invalidate() { generation++; }

    static Look compute(ParticleEntry e) {
        int tag = 0;
        for (Identifier sprite : sprites(e.id)) {
            tag = textureTag(sprite);
            if (tag != 0) break;
        }
        return switch (tag) {
            case 6 -> GLOW_LIGHT;
            case 4 -> GLOW;
            case 2 -> {
                if (e.key.equals(ParticleLights.REDSTONE_KEY)) yield GLOW;
                if (!e.id.getNamespace().equals("minecraft")) yield PLAIN;
                if (TINTED_LIGHT.contains(e.id.getPath())) yield GLOW_LIGHT;
                yield TINTED_GLOW_ONLY.contains(e.id.getPath()) ? GLOW : PLAIN;
            }
            default -> PLAIN;
        };
    }

    public static boolean dependsOnColour(ParticleEntry e) {
        return !e.key.equals(ParticleLights.REDSTONE_KEY) && e.id.getNamespace().equals("minecraft")
                && COLOUR_DEPENDENT.contains(e.id.getPath());
    }

    /** The shader's "tinted a real colour" test. */
    static boolean isColoured(int rgb) {
        float r = (rgb >> 16 & 255) / 255.0f, g = (rgb >> 8 & 255) / 255.0f, b = (rgb & 255) / 255.0f;
        float hi = Math.max(r, Math.max(g, b)), lo = Math.min(r, Math.min(g, b));
        boolean waterBlue = b > 0.75f && r < 0.3f && g < 0.5f;
        return hi > 0.03f && hi - lo > 0.3f * hi && !waterBlue;
    }

    /** The shader's redstone dust test (any power level). */
    static boolean isRedstoneRed(int rgb) {
        float r = (rgb >> 16 & 255) / 255.0f, g = (rgb >> 8 & 255) / 255.0f, b = (rgb & 255) / 255.0f;
        return r > 0.2f && g < 0.4f * r && b < 0.12f * r + 0.02f;
    }

    /** Sprites of a particle, from its particles/<id>.json. Empty for block and item particles. */
    public static List<Identifier> sprites(Identifier id) {
        if (id.equals(ParticleLights.SHIELD_BREAK)) {
            return List.of(Identifier.fromNamespaceAndPath("pvptweaks", "shield_shockwave"));
        }
        List<Identifier> out = new ArrayList<>();
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        Optional<Resource> json = rm.getResource(Identifier.fromNamespaceAndPath(id.getNamespace(), "particles/" + id.getPath() + ".json"));
        if (json.isEmpty()) return out;
        try (Reader r = json.get().openAsReader()) {
            JsonArray a = JsonParser.parseReader(r).getAsJsonObject().getAsJsonArray("textures");
            if (a != null) for (JsonElement el : a) out.add(Identifier.parse(el.getAsString()));
        } catch (Exception ignored) {
        }
        return out;
    }

    private static int textureTag(Identifier sprite) {
        Optional<Resource> png = Minecraft.getInstance().getResourceManager()
                .getResource(Identifier.fromNamespaceAndPath(sprite.getNamespace(), "textures/particle/" + sprite.getPath() + ".png"));
        if (png.isEmpty()) return 0;
        try (InputStream in = png.get().open(); NativeImage img = NativeImage.read(in)) {
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int a = img.getPixel(x, y) >>> 24;
                    if (a == 0) continue;
                    if (a == 255) return 0; // untagged texture
                    int tag = a & 7;
                    return tag == 6 || tag == 4 || tag == 2 ? tag : 0;
                }
            }
        } catch (Exception ignored) {
        }
        return 0;
    }
}
