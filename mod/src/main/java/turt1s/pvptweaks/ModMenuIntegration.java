package turt1s.pvptweaks;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.network.chat.Component;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (FabricLoader.getInstance().isModLoaded("cloth-config")) return SettingsScreen::create;
        // everything keeps working with the saved settings, there is just no screen to change them
        return parent -> new AlertScreen(() -> Minecraft.getInstance().setScreen(parent), Component.literal("PvP Tweaks"),
                Component.literal("Install the Cloth Config mod to change these settings."));
    }
}
