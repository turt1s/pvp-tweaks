package turt1s.pvptweaks.particle;

import net.minecraft.resources.Identifier;

/** One row of the particle menu: a particle type, its default look and the user's changes. */
public final class ParticleEntry {
    public static final int MAX_LIGHT = 400, LIGHT_STEP = 5;

    /** Key in the config file. Usually the particle id. */
    public final String key;
    public final Identifier id;

    // user changes; null = default
    private Boolean glow;
    private Integer light;

    private ParticleDefaults.Look defaults;
    private int defaultsGeneration = -1;

    ParticleEntry(String key, Identifier id) {
        this.key = key;
        this.id = id;
    }

    public ParticleDefaults.Look defaults() {
        if (defaults == null || defaultsGeneration != ParticleDefaults.generation()) {
            defaults = ParticleDefaults.compute(this);
            defaultsGeneration = ParticleDefaults.generation();
        }
        return defaults;
    }

    public boolean glow() { return glow != null ? glow : defaults().glow(); }

    /** Light brightness in percent, 0..400. */
    public int light() { return light != null ? light : defaults().light(); }

    public boolean isChanged() { return glow != null || light != null; }

    public void setGlow(boolean v) { glow = v == defaults().glow() ? null : v; }

    public void setLight(int v) {
        v = clampLight(v);
        light = v == defaults().light() ? null : v;
    }

    public void reset() {
        glow = null;
        light = null;
    }

    static int clampLight(int v) {
        return Math.max(0, Math.min(MAX_LIGHT, Math.round(v / (float) LIGHT_STEP) * LIGHT_STEP));
    }

    // raw access for the config file
    Boolean rawGlow() { return glow; }
    Integer rawLight() { return light; }
    void setRaw(Boolean glow, Integer light) {
        this.glow = glow;
        this.light = light == null ? null : clampLight(light);
    }

    /**
     * Bits to add to the packed lightmap value (block light in the low 16 bits, sky
     * light in the high 16), read by the patched Photon r50+. 0 = leave as it is.
     */
    public int shaderBits() {
        if (!isChanged()) return 0;
        int u = 64 | (glow == null ? 0 : glow ? 2 : 1);
        int v = 0;
        if (light != null) {
            v = light / LIGHT_STEP + 1;
            // no light by default (smoke, blocks...): 100% means full brightness, however dark its colour is
            if (defaults().light() == 0) u |= 4;
        }
        return u << 8 | v << 24;
    }
}
