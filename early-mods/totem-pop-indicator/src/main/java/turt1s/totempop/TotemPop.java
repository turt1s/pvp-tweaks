package turt1s.totempop;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class TotemPop implements ClientModInitializer {
    public static final String[] STYLE_NAMES = {"Vanilla (off)", "Corner Pop", "Totem Counter", "Banner + Timer"};

    static int style = 1;
    static int offsetX = 0, offsetY = 0;

    // pop state (read by the HUD)
    static long popTimeMs = -100_000;
    static ItemStack popStack = ItemStack.EMPTY;
    static int popsThisLife = 0;

    private static KeyBinding cycleKey;
    private static boolean wasDead = false;

    @Override
    public void onInitializeClient() {
        loadConfig();

        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.of("totempop", "indicator"), PopHud::render);

        cycleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.totempop.cycle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (cycleKey.wasPressed()) {
                setStyle((style + 1) % STYLE_NAMES.length, true);
                preview();
            }
            boolean dead = client.player != null && client.player.isDead();
            if (dead && !wasDead) popsThisLife = 0;
            wasDead = dead;
        });
        ClientPlayConnectionEvents.JOIN.register((h, s, c) -> popsThisLife = 0);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                ClientCommandManager.literal("totempop")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(Text.literal("Totem pop style: " + style + " = " + STYLE_NAMES[style]
                                    + "  (use /totempop 0-3, /totempop test, /totempop offset <x> <y>)").formatted(Formatting.GOLD));
                            return 1;
                        })
                        .then(ClientCommandManager.argument("style", IntegerArgumentType.integer(0, STYLE_NAMES.length - 1))
                                .executes(ctx -> {
                                    setStyle(IntegerArgumentType.getInteger(ctx, "style"), true);
                                    preview();
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("test").executes(ctx -> { preview(); return 1; }))
                        .then(ClientCommandManager.literal("offset")
                                .then(ClientCommandManager.argument("x", IntegerArgumentType.integer(-1000, 1000))
                                        .then(ClientCommandManager.argument("y", IntegerArgumentType.integer(-1000, 1000))
                                                .executes(ctx -> {
                                                    offsetX = IntegerArgumentType.getInteger(ctx, "x");
                                                    offsetY = IntegerArgumentType.getInteger(ctx, "y");
                                                    saveConfig();
                                                    ctx.getSource().sendFeedback(Text.literal("Indicator moved by " + offsetX + ", " + offsetY
                                                            + " (positive x = right, positive y = up)").formatted(Formatting.GOLD));
                                                    preview();
                                                    return 1;
                                                }))))));
    }

    /** Called from the mixin. Returns true to cancel the vanilla floating totem. */
    public static boolean onPop(ItemStack stack) {
        if (style == 0) return false;
        popStack = stack.copy();
        popTimeMs = System.currentTimeMillis();
        popsThisLife++;
        return true;
    }

    /** Fake pop so you can see the current style without dying. */
    static void preview() {
        MinecraftClient client = MinecraftClient.getInstance();
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        if (style == 0) {
            client.gameRenderer.showFloatingItem(totem);
        } else {
            popStack = totem;
            popTimeMs = System.currentTimeMillis();
        }
    }

    static void setStyle(int s, boolean announce) {
        style = s;
        saveConfig();
        MinecraftClient client = MinecraftClient.getInstance();
        if (announce && client.player != null) {
            client.player.sendMessage(Text.literal("Totem pop style " + s + ": " + STYLE_NAMES[s]).formatted(Formatting.GOLD), true);
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("totempop.properties");
    }

    private static void loadConfig() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(configPath())) {
            p.load(r);
            style = Math.max(0, Math.min(STYLE_NAMES.length - 1, Integer.parseInt(p.getProperty("style", "1").trim())));
            offsetX = Integer.parseInt(p.getProperty("offsetX", "0").trim());
            offsetY = Integer.parseInt(p.getProperty("offsetY", "0").trim());
        } catch (Exception ignored) {
        }
    }

    private static void saveConfig() {
        Properties p = new Properties();
        p.setProperty("style", Integer.toString(style));
        p.setProperty("offsetX", Integer.toString(offsetX));
        p.setProperty("offsetY", Integer.toString(offsetY));
        try (Writer w = Files.newBufferedWriter(configPath())) {
            p.store(w, "Totem Pop Indicator. style: 0 = vanilla, 1 = Corner Pop, 2 = Totem Counter, 3 = Banner + Timer");
        } catch (Exception ignored) {
        }
    }
}
