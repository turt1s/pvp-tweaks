package turt1s.pvptweaks.mixin;

import net.minecraft.client.renderer.entity.state.ExperienceOrbRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import turt1s.pvptweaks.XpOrbSeed;

/** Gives each XP orb render state its entity's random seed (for its own glow timing). */
@Mixin(ExperienceOrbRenderState.class)
public class XpOrbStateMixin implements XpOrbSeed {
    @Unique private int pvptweaks$seed;

    @Override public int pvptweaks$getSeed() { return pvptweaks$seed; }
    @Override public void pvptweaks$setSeed(int seed) { pvptweaks$seed = seed; }
}
