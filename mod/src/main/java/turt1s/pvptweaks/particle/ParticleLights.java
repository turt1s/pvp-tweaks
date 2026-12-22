package turt1s.pvptweaks.particle;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import turt1s.pvptweaks.ShaderCompat;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Light brightness and glow per particle type. Changed particles carry a small code in
 * the spare bits of their lightmap value, which the patched Photon (r50+) reads.
 * Unchanged ones, and other shader packs, are left alone. config/pvptweaks-particles.json
 */
public final class ParticleLights {
    public static final Identifier SHIELD_BREAK = Identifier.fromNamespaceAndPath("pvptweaks", "shield_break");
    private static final Identifier DUST = Identifier.withDefaultNamespace("dust");
    static final String REDSTONE_KEY = "minecraft:dust/redstone";
    /** Drawn as a mob model, or invisible helpers that only spawn other particles. */
    private static final Set<String> NOT_DRAWN = Set.of("minecraft:elder_guardian", "minecraft:explosion_emitter",
            "minecraft:gust_emitter_large", "minecraft:gust_emitter_small");

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Map<String, ParticleEntry> ENTRIES = new TreeMap<>();
    private static final Map<ParticleType<?>, ParticleEntry> BY_TYPE = new IdentityHashMap<>();
    private static final Map<Class<?>, ParticleEntry> BY_CLASS = new IdentityHashMap<>();
    private static final ParticleEntry DUST_ENTRY = entry(DUST);
    private static final ParticleEntry REDSTONE = entry(REDSTONE_KEY, DUST);

    private static boolean active = false;
    private static int current = 0;

    private ParticleLights() {}

    private static ParticleEntry entry(String key, Identifier id) {
        return ENTRIES.computeIfAbsent(key, k -> new ParticleEntry(k, id));
    }

    private static ParticleEntry entry(Identifier id) { return entry(id.toString(), id); }

    // ---------- while the game runs ----------

    /** Remember which type a new particle was made from. */
    public static void tag(SingleQuadParticle particle, ParticleType<?> type) {
        ParticleEntry e = BY_TYPE.get(type);
        if (e == null) {
            Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
            if (id == null) return;
            e = entry(id);
            BY_TYPE.put(type, e);
        }
        ((ParticleTag) particle).pvptweaks$setEntry(e);
        BY_CLASS.putIfAbsent(particle.getClass(), e);
    }

    /** Particles added directly, without a type (block breaking, firework trails...). */
    private static ParticleEntry guess(SingleQuadParticle p) {
        if (p instanceof TerrainParticle) return entry(Identifier.withDefaultNamespace("block"));
        if (p instanceof BreakingItemParticle) return entry(Identifier.withDefaultNamespace("item"));
        if (p.getClass().getName().startsWith("turt1s.pvptweaks.shield.")) return entry(SHIELD_BREAK);
        return BY_CLASS.get(p.getClass());
    }

    public static void beginFrame() { active = ShaderCompat.particleMenuSupported(); }

    public static void beginParticle(SingleQuadParticle particle) {
        current = 0;
        if (!active) return;
        ParticleTag tag = (ParticleTag) particle;
        ParticleEntry e = tag.pvptweaks$getEntry();
        if (e == null) {
            e = guess(particle);
            if (e == null) return;
            tag.pvptweaks$setEntry(e);
        }
        if (e == DUST_ENTRY && ParticleDefaults.isRedstoneRed(tag.pvptweaks$getColor())) e = REDSTONE;
        if (!e.isChanged()) return;
        if (ParticleDefaults.dependsOnColour(e) && !ParticleDefaults.isColoured(tag.pvptweaks$getColor())) return;
        current = e.shaderBits();
    }

    public static void endParticle() { current = 0; }

    /** Adds the current particle's code to its lightmap value. */
    public static int encode(int light) {
        return current == 0 ? light : (light & 0x00FF00FF) | current;
    }

    // ---------- menu ----------

    /** Every particle that can be drawn, vanilla and modded. */
    public static List<ParticleEntry> all() {
        for (Identifier id : BuiltInRegistries.PARTICLE_TYPE.keySet()) entry(id);
        entry(SHIELD_BREAK);
        List<ParticleEntry> out = new ArrayList<>();
        for (ParticleEntry e : ENTRIES.values()) {
            // skips particles kept in the config whose mod is gone
            boolean exists = e.id.equals(SHIELD_BREAK) || BuiltInRegistries.PARTICLE_TYPE.containsKey(e.id);
            if (exists && !NOT_DRAWN.contains(e.key)) out.add(e);
        }
        return out;
    }

    public static void resetAll() { all().forEach(ParticleEntry::reset); }

    // ---------- config ----------

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvptweaks-particles.json");
    }

    public static void load() {
        if (!Files.exists(path())) return;
        try (Reader r = Files.newBufferedReader(path())) {
            for (Map.Entry<String, JsonElement> en : JsonParser.parseReader(r).getAsJsonObject().entrySet()) {
                String key = en.getKey();
                Identifier id = key.equals(REDSTONE_KEY) ? DUST : Identifier.tryParse(key);
                if (id == null || !en.getValue().isJsonObject()) continue;
                JsonObject o = en.getValue().getAsJsonObject();
                entry(key, id).setRaw(o.has("glow") ? o.get("glow").getAsBoolean() : null,
                        o.has("light") ? o.get("light").getAsInt() : null);
            }
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (ParticleEntry e : ENTRIES.values()) {
            if (!e.isChanged()) continue;
            JsonObject o = new JsonObject();
            if (e.rawGlow() != null) o.addProperty("glow", e.rawGlow());
            if (e.rawLight() != null) o.addProperty("light", e.rawLight());
            root.add(e.key, o);
        }
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(root, w);
        } catch (Exception ignored) {
        }
    }
}
