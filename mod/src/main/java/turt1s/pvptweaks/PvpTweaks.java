package turt1s.pvptweaks;

import net.fabricmc.api.ClientModInitializer;
import turt1s.pvptweaks.totem.TotemPop;

public class PvpTweaks implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TweaksConfig.load();
        TotemPop.init();
    }
}
