package me.sootysplash.box;

import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared handles for the Combat Hitboxes code (no entrypoint of its own any more). */
public final class Main {
    public static Minecraft mc = Minecraft.getInstance();
    public static final Logger LOGGER = LoggerFactory.getLogger("PvPTweaks/Hitboxes");

    private Main() {}
}
