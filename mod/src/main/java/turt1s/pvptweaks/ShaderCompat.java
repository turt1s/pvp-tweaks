package turt1s.pvptweaks;

import net.fabricmc.loader.api.FabricLoader;

public final class ShaderCompat {
    private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");

    private ShaderCompat() {}

    public static boolean skipHealthBar() {
        return TweaksConfig.healthBarShaderFix && IRIS && IrisHook.isShadowPass();
    }

    /** True while a shader pack is on and the health bar fix is enabled. */
    public static boolean useShaderSafeHealthBar() {
        return TweaksConfig.healthBarShaderFix && IRIS && IrisHook.shadersOn();
    }

    /** True while a shader pack is in use. */
    public static boolean shadersOn() {
        return IRIS && IrisHook.shadersOn();
    }

    /** True while the patched Photon (r50+), which understands the particle menu, is on. */
    public static boolean particleMenuSupported() {
        return IRIS && IrisHook.shadersOn() && IrisHook.patchBuild() >= 50;
    }

    /** Kept in its own class so Iris classes are only touched when Iris is installed. */
    private static final class IrisHook {
        static boolean isShadowPass() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isRenderingShadowPass();
        }

        static boolean shadersOn() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
        }

        private static Object checkedPack = null;
        private static int patchBuild = 0;

        /** The pack's "Patched Build" number, 0 for any other shader pack. */
        static int patchBuild() {
            var pack = net.irisshaders.iris.Iris.getCurrentPack().orElse(null);
            if (pack != checkedPack) {
                checkedPack = pack;
                patchBuild = 0;
                try {
                    var option = pack == null ? null : pack.getShaderPackOptions().getOptionSet().getStringOptions().get("PATCH_BUILD");
                    // the pack's own value: a settings file copied from an older build may hold an old number
                    if (option != null) patchBuild = Integer.parseInt(option.getOption().getDefaultValue());
                } catch (RuntimeException | LinkageError ignored) {
                }
            }
            return patchBuild;
        }
    }
}
