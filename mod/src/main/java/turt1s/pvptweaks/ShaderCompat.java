package turt1s.pvptweaks;

import net.fabricmc.loader.api.FabricLoader;

public final class ShaderCompat {
    private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");

    private ShaderCompat() {}

    public static boolean skipHealthBar() {
        return TweaksConfig.healthBarShaderFix && IRIS && IrisHook.isShadowPass();
    }

    /** Kept in its own class so Iris classes are only touched when Iris is installed. */
    private static final class IrisHook {
        static boolean isShadowPass() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isRenderingShadowPass();
        }
    }
}
