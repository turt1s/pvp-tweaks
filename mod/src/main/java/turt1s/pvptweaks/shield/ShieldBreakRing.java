package turt1s.pvptweaks.shield;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import turt1s.pvptweaks.TweaksConfig;

/**
 * Effect when a shield is disabled (axe) or breaks. Placed like the MasEffects shield
 * shockwave: in front of the holder at 0.6 x their height, facing the camera.
 * Styles: 1 = dark red shockwave (MasEffects look, fast), 2 = plain ring,
 * 3 = small fast sparks flying out along spiral arms. 0 = off.
 * Textures carry the Glowing Particles tag alpha % 8 == 4 (glow, no light) for the
 * patched Photon.
 */
public final class ShieldBreakRing {
    public static final String[] STYLE_NAMES = {"Off", "Shockwave", "Ring", "Lightning Spiral"};

    private ShieldBreakRing() {}

    private static long lastGameTime = -1;
    private static int lastEntityId = -1;

    /** Spawn the effect on this entity's shield (once per entity per tick). */
    public static void spawnFor(Entity e) {
        if (TweaksConfig.shieldBreakStyle <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || e == null) return;
        long now = level.getGameTime();
        if (now == lastGameTime && e.getId() == lastEntityId) return;
        lastGameTime = now;
        lastEntityId = e.getId();

        // same spot as MasEffects: eye-ish height, half a block along the look direction
        Vec3 look = e.getViewVector(1.0f);
        Vec3 pos = e.position().add(0.0, e.getBbHeight() * 0.6, 0.0).add(look.scale(0.5));
        spawnAt(pos, e instanceof LivingEntity ? 1.0f : 0.8f);
    }

    public static void spawnAt(Vec3 pos, float scale) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        int style = TweaksConfig.shieldBreakStyle;
        if (style <= 0) return;
        TextureAtlas atlas = mc.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
        if (style == 1 || style == 2) {
            TextureAtlasSprite s = atlas.getSprite(Identifier.fromNamespaceAndPath("pvptweaks", style == 1 ? "shield_shockwave" : "shield_ring"));
            mc.particleEngine.add(new Ring(mc.level, pos, s, scale));
        } else {
            TextureAtlasSprite spark = atlas.getSprite(Identifier.fromNamespaceAndPath("pvptweaks", "shield_spark"));
            // the spiral lies in the camera plane at the moment of the break
            Quaternionf q = mc.gameRenderer.getMainCamera().rotation();
            Vector3f right = new Vector3f(1.0f, 0.0f, 0.0f).rotate(q);
            Vector3f up = new Vector3f(0.0f, 1.0f, 0.0f).rotate(q);
            float base = mc.level.random.nextFloat() * Mth.TWO_PI;
            for (int arm = 0; arm < Spark.ARMS; arm++)
                for (int j = 0; j < Spark.PER_ARM; j++)
                    mc.particleEngine.add(new Spark(mc.level, pos, right, up, spark,
                            base + arm * Mth.TWO_PI / Spark.ARMS, scale * 1.1f, scale));
        }
    }

    /** Expanding see-through ring: very fast (0.35 s), eases out, fades. */
    static final class Ring extends SingleQuadParticle {
        private static final int LIFE = 7;
        private final float startSize, endSize;

        Ring(ClientLevel level, Vec3 p, TextureAtlasSprite sprite, float scale) {
            super(level, p.x, p.y, p.z, sprite);
            this.xd = this.yd = this.zd = 0.0;
            this.gravity = 0.0f;
            this.hasPhysics = false;
            this.lifetime = LIFE;
            this.startSize = 0.15f * scale;
            this.endSize = 1.15f * scale;
            this.quadSize = startSize;
            this.alpha = 0.7f;
        }

        private float progress(float pt) { return Mth.clamp((age + pt) / lifetime, 0.0f, 1.0f); }

        @Override
        public void tick() {
            this.xo = this.x; this.yo = this.y; this.zo = this.z;
            if (this.age++ >= this.lifetime) this.remove();
        }

        @Override
        public void extract(QuadParticleRenderState state, Camera camera, float pt) {
            float t = progress(pt);
            this.alpha = 0.7f * (float) Math.pow(1.0f - t, 1.3);
            super.extract(state, camera, pt);
        }

        @Override
        public float getQuadSize(float pt) {
            float t = progress(pt);
            float ease = 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
            return Mth.lerp(ease, startSize, endSize);
        }

        @Override
        protected int getLightColor(float pt) { return 0xF000F0; }

        @Override
        protected Layer getLayer() { return Layer.TRANSLUCENT; }
    }

    /**
     * One short spark per arm that flies out along a spiral path
     * (angle = start + TWIST * radius) and fades out as it gets to the end.
     */
    static final class Spark extends SingleQuadParticle {
        static final int ARMS = 6, PER_ARM = 1;
        private static final int LIFE = 8;
        private static final float TWIST = 2.4f; // radians per block along an arm
        private static final float SPIN = 0.0f;
        private final Vec3 centre;
        private final Vector3f right, up;
        private final float angle0, maxRadius, size;
        private float flicker = 1.0f;

        Spark(ClientLevel level, Vec3 c, Vector3f right, Vector3f up, TextureAtlasSprite sprite, float angle0, float maxRadius, float scale) {
            super(level, c.x, c.y, c.z, sprite);
            this.centre = c;
            this.right = right;
            this.up = up;
            this.angle0 = angle0;
            this.maxRadius = maxRadius;
            this.size = 0.10f * scale;
            this.xd = this.yd = this.zd = 0.0;
            this.gravity = 0.0f;
            this.hasPhysics = false;
            this.lifetime = LIFE;
        }

        @Override
        public void tick() {
            this.xo = this.x; this.yo = this.y; this.zo = this.z;
            if (this.age++ >= this.lifetime) { this.remove(); return; }
            flicker = 0.8f + 0.4f * random.nextFloat();
        }

        @Override
        public void extract(QuadParticleRenderState state, Camera camera, float pt) {
            float t = Mth.clamp((age + pt) / LIFE, 0.0f, 1.0f);
            // nearly constant speed, so a spark never hangs at the end of its path
            float e = t * (1.4f - 0.4f * t);
            float de = 1.4f - 0.8f * t;
            float r = maxRadius * e;
            float th = angle0 + TWIST * r + SPIN * e;
            float dr = maxRadius * de, dth = (TWIST * maxRadius + SPIN) * de;
            float cos = Mth.cos(th), sin = Mth.sin(th);
            double px = r * cos, py = r * sin;
            this.x = this.xo = centre.x + right.x() * px + up.x() * py;
            this.y = this.yo = centre.y + right.y() * px + up.y() * py;
            this.z = this.zo = centre.z + right.z() * px + up.z() * py;
            // streak points along the direction of travel
            float vx = dr * cos - r * dth * sin, vy = dr * sin + r * dth * cos;
            this.roll = (float) Math.atan2(vy, vx) - Mth.HALF_PI;
            this.alpha = t < 0.6f ? 1.0f : 1.0f - (t - 0.6f) / 0.4f;
            super.extract(state, camera, pt);
        }

        @Override
        public float getQuadSize(float pt) { return size * flicker; }

        @Override
        protected int getLightColor(float pt) { return 0xF000F0; }

        @Override
        protected Layer getLayer() { return Layer.TRANSLUCENT; }
    }
}
