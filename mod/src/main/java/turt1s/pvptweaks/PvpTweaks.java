package turt1s.pvptweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import turt1s.pvptweaks.particle.ParticleDefaults;
import turt1s.pvptweaks.particle.ParticleLights;
import turt1s.pvptweaks.totem.TotemPop;

public class PvpTweaks implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TweaksConfig.load();
        TotemPop.init();
        ParticleLights.load();
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() { return Identifier.fromNamespaceAndPath("pvptweaks", "particle_defaults"); }

            @Override
            public void onResourceManagerReload(ResourceManager manager) { ParticleDefaults.invalidate(); }
        });
    }
}
