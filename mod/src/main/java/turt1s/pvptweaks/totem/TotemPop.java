package turt1s.pvptweaks.totem;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Totem Pop Indicator. Settings stay in config/totempop.properties so old settings carry over. */
public final class TotemPop {
    public static final String[] STYLE_NAMES = {"Vanilla (off)", "Corner Pop", "Totem Counter", "Banner + Timer", "Corner Fly"};
    public static final int STYLE_CORNER_FLY = 4;
    public static float flySize = 0.35f;

    public static int style = 4;
    public static int offsetX = 0, offsetY = 0;

    static long popTimeMs = -100_000;
    static ItemStack popStack = ItemStack.EMPTY;
    static int popsThisLife = 0;

    private static KeyMapping cycleKey;
    private static boolean wasDead = false;

    private TotemPop() {}

    public static void init() {
        loadConfig();

        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("pvptweaks", "totem_indicator"), PopHud::render);

        cycleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.totempop.cycle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (cycleKey.consumeClick()) {
                setStyle((style + 1) % STYLE_NAMES.length, true);
                preview();
            }
            boolean dead = client.player != null && client.player.isDeadOrDying();
            if (dead && !wasDead) popsThisLife = 0;
            wasDead = dead;
        });
        ClientPlayConnectionEvents.JOIN.register((h, s, c) -> popsThisLife = 0);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                ClientCommandManager.literal("totempop")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(gold("Totem pop style: " + style + " = " + STYLE_NAMES[style]
                                    + "  (use /totempop 0-4, /totempop size <10-80>, /totempop test, /totempop offset <x> <y>, or the Mod Menu settings)"));
                            return 1;
                        })
                        .then(ClientCommandManager.argument("style", IntegerArgumentType.integer(0, STYLE_NAMES.length - 1))
                                .executes(ctx -> {
                                    setStyle(IntegerArgumentType.getInteger(ctx, "style"), true);
                                    preview();
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("size")
                                .then(ClientCommandManager.argument("percent", IntegerArgumentType.integer(10, 80))
                                        .executes(ctx -> {
                                            flySize = IntegerArgumentType.getInteger(ctx, "percent") / 100f;
                                            saveConfig();
                                            ctx.getSource().sendFeedback(gold("Corner Fly totem size: " + Math.round(flySize * 100) + "% of screen height"));
                                            if (style == STYLE_CORNER_FLY) preview();
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("test").executes(ctx -> { preview(); return 1; }))
                        .then(ClientCommandManager.literal("offset")
                                .then(ClientCommandManager.argument("x", IntegerArgumentType.integer(-1000, 1000))
                                        .then(ClientCommandManager.argument("y", IntegerArgumentType.integer(-1000, 1000))
                                                .executes(ctx -> {
                                                    offsetX = IntegerArgumentType.getInteger(ctx, "x");
                                                    offsetY = IntegerArgumentType.getInteger(ctx, "y");
                                                    saveConfig();
                                                    ctx.getSource().sendFeedback(gold("Indicator moved by " + offsetX + ", " + offsetY
                                                            + " (positive x = right, positive y = up)"));
                                                    preview();
                                                    return 1;
                                                }))))));
    }

    private static Component gold(String s) {
        return Component.literal(s).withStyle(ChatFormatting.GOLD);
    }

    /** Called from the mixin. Returns true to cancel the vanilla floating totem. */
    public static boolean onPop(ItemStack stack) {
        if (style == 0 || style == STYLE_CORNER_FLY) return false;
        popStack = stack.copy();
        popTimeMs = System.currentTimeMillis();
        popsThisLife++;
        return true;
    }

    /** Fake pop so you can see the current style without dying. */
    public static void preview() {
        Minecraft client = Minecraft.getInstance();
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        if (style == 0 || style == STYLE_CORNER_FLY) {
            if (client.gameRenderer != null) client.gameRenderer.displayItemActivation(totem);
        } else {
            popStack = totem;
            popTimeMs = System.currentTimeMillis();
        }
    }

    public static void setStyle(int s, boolean announce) {
        style = Math.max(0, Math.min(STYLE_NAMES.length - 1, s));
        saveConfig();
        Minecraft client = Minecraft.getInstance();
        if (announce && client.player != null) {
            client.player.displayClientMessage(gold("Totem pop style " + style + ": " + STYLE_NAMES[style]), true);
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("totempop.properties");
    }

    private static void loadConfig() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(configPath())) {
            p.load(r);
            style = Math.max(0, Math.min(STYLE_NAMES.length - 1, Integer.parseInt(p.getProperty("style", "4").trim())));
            offsetX = Integer.parseInt(p.getProperty("offsetX", "0").trim());
            offsetY = Integer.parseInt(p.getProperty("offsetY", "0").trim());
            flySize = Math.max(0.1f, Math.min(0.8f, Integer.parseInt(p.getProperty("flySize", "35").trim()) / 100f));
        } catch (Exception ignored) {
        }
    }

    public static void saveConfig() {
        Properties p = new Properties();
        p.setProperty("style", Integer.toString(style));
        p.setProperty("offsetX", Integer.toString(offsetX));
        p.setProperty("offsetY", Integer.toString(offsetY));
        p.setProperty("flySize", Integer.toString(Math.round(flySize * 100)));
        try (Writer w = Files.newBufferedWriter(configPath())) {
            p.store(w, "Totem Pop Indicator (PvP Tweaks). style: 0 = vanilla, 1 = Corner Pop, 2 = Totem Counter, 3 = Banner + Timer, 4 = Corner Fly. flySize: % of screen height for style 4");
        } catch (Exception ignored) {
        }
    }
}
