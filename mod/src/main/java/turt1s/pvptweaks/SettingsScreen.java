package turt1s.pvptweaks;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import me.sootysplash.box.Config;
import me.sootysplash.box.HitboxSettings;
import net.minecraft.network.chat.Component;
import turt1s.pvptweaks.cooldown.CooldownAnim;
import turt1s.pvptweaks.shield.ShieldBreakRing;
import turt1s.pvptweaks.totem.TotemPop;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;

import java.net.URI;

/** The settings screen: Combat Effects, Hitboxes, Chat & Fixes, Credits. Needs Cloth Config. */
final class SettingsScreen {
    private SettingsScreen() {}

    private static Component t(String s) { return Component.literal(s); }

    private static void credit(ConfigCategory tab, ConfigEntryBuilder eb, String name, String text, String url) {
        MutableComponent line = Component.literal(name).withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" " + text).withStyle(ChatFormatting.WHITE));
        tab.addEntry(eb.startTextDescription(line).build());
        if (url != null) {
            tab.addEntry(eb.startTextDescription(Component.literal(url).withStyle(style -> style.withColor(ChatFormatting.AQUA)
                    .withUnderlined(true).withClickEvent(new ClickEvent.OpenUrl(URI.create(url))))).build());
        }
    }

    static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(t("PvP Tweaks"))
                .setSavingRunnable(() -> {
                    CooldownAnim.setStyle(CooldownAnim.style);
                    TotemPop.saveConfig();
                    TweaksConfig.save();
                    Config.getInstance().save();
                });
        ConfigEntryBuilder eb = builder.entryBuilder();

        // ---------- Combat Effects ----------
        ConfigCategory fx = builder.getOrCreateCategory(t("Combat Effects"));

        fx.addEntry(eb.startEnumSelector(t("Weapon Pull-out"), CooldownAnim.Style.class, CooldownAnim.style)
                .setDefaultValue(CooldownAnim.Style.RISE)
                .setEnumNameProvider(e -> t(((CooldownAnim.Style) e).label))
                .setTooltip(t("How slow weapons (mace, spear, axe, trident) come up when you switch to them."),
                        t("Quick Rise: they pop up fast, then rise the last bit as they charge."),
                        t("Swings and attacks always stay vanilla."))
                .setSaveConsumer(v -> CooldownAnim.style = v)
                .build());

        Integer[] sbStyles = new Integer[ShieldBreakRing.STYLE_NAMES.length];
        for (int i = 0; i < sbStyles.length; i++) sbStyles[i] = i;
        fx.addEntry(eb.startSelector(t("Shield Break Effect"), sbStyles, TweaksConfig.shieldBreakStyle)
                .setDefaultValue(1)
                .setNameProvider(i -> t(ShieldBreakRing.STYLE_NAMES[i]))
                .setTooltip(t("What bursts from a shield when an axe disables it or it breaks. Works for you and other players."),
                        t("Shockwave: fast see-through dark red wave."),
                        t("Ring: a thin red ring."),
                        t("Lightning Spiral: small red sparks flying outwards."))
                .setSaveConsumer(v -> TweaksConfig.shieldBreakStyle = v)
                .build());

        fx.addEntry(eb.startBooleanToggle(t("Shorter Smash & Wind Waves"), TweaksConfig.windWaveFade)
                .setDefaultValue(true)
                .setTooltip(t("Mace smash and wind charge waves from the MasEffects mod fade out when their pattern ends, instead of lingering."),
                        t("Does nothing without MasEffects."))
                .setSaveConsumer(v -> TweaksConfig.windWaveFade = v)
                .build());

        Integer[] styles = new Integer[TotemPop.STYLE_NAMES.length];
        for (int i = 0; i < styles.length; i++) styles[i] = i;
        SubCategoryBuilder totem = eb.startSubCategory(t("Totem Pop")).setExpanded(true)
                .setTooltip(t("What you see on screen when your totem saves you"));
        totem.add(eb.startSelector(t("Animation"), styles, TotemPop.style)
                .setDefaultValue(TotemPop.STYLE_CORNER_FLY)
                .setNameProvider(i -> t(TotemPop.STYLE_NAMES[i]))
                .setTooltip(t("Vanilla: Minecraft's big totem in the middle of the screen."),
                        t("Corner Fly: a full-size totem rises from the bottom left and flies out the top left."),
                        t("The other three are small indicators in the bottom left."),
                        t("Try it in a world with /totempop test"))
                .setSaveConsumer(v -> TotemPop.style = v)
                .build());
        totem.add(eb.startIntSlider(t("Corner Fly Size"), Math.round(TotemPop.flySize * 100), 10, 80)
                .setDefaultValue(35)
                .setTextGetter(v -> t(v + "% of screen"))
                .setTooltip(t("How tall the Corner Fly totem is. Other animations ignore this."))
                .setSaveConsumer(v -> TotemPop.flySize = v / 100f)
                .build());
        totem.add(eb.startIntSlider(t("Move Left / Right"), TotemPop.offsetX, -200, 200)
                .setDefaultValue(0)
                .setTextGetter(v -> t(v == 0 ? "Not moved" : Math.abs(v) + (v < 0 ? " left" : " right")))
                .setSaveConsumer(v -> TotemPop.offsetX = v)
                .build());
        totem.add(eb.startIntSlider(t("Move Up / Down"), TotemPop.offsetY, -200, 200)
                .setDefaultValue(0)
                .setTextGetter(v -> t(v == 0 ? "Not moved" : Math.abs(v) + (v < 0 ? " down" : " up")))
                .setSaveConsumer(v -> TotemPop.offsetY = v)
                .build());
        fx.addEntry(totem.build());

        // ---------- Hitboxes ----------
        HitboxSettings.addTo(builder, eb);

        // ---------- Chat & Fixes ----------
        ConfigCategory misc = builder.getOrCreateCategory(t("Chat & Fixes"));
        misc.addEntry(eb.startBooleanToggle(t("Chat Scroll Lock"), TweaksConfig.chatScrollLock)
                .setDefaultValue(true)
                .setTooltip(t("When you scroll up in chat, new messages don't pull you back down"))
                .setSaveConsumer(v -> TweaksConfig.chatScrollLock = v)
                .build());
        misc.addEntry(HitboxSettings.hideStuckArrows(eb));
        misc.addEntry(eb.startBooleanToggle(t("Mob Health Bar Shader Fix"), TweaksConfig.healthBarShaderFix)
                .setDefaultValue(true)
                .setTooltip(t("With shaders on, stops the MobHealthBar mod from showing a second floating bar and see-through hearts."),
                        t("Does nothing without MobHealthBar and Iris."))
                .setSaveConsumer(v -> TweaksConfig.healthBarShaderFix = v)
                .build());

        // ---------- Credits ----------
        ConfigCategory credits = builder.getOrCreateCategory(t("Credits"));
        credit(credits, eb, "PvP Tweaks", "by turt1s.", null);
        credit(credits, eb, "Combat Hitboxes", "by Sootysplash, Apache-2.0 license. The hitbox part of this mod is a changed version of it.", "https://modrinth.com/mod/combat-hitboxes");
        credit(credits, eb, "MasEffects", "by MasUN0, MIT license. Supported, not included. The Shockwave shield break effect is inspired by it.", "https://modrinth.com/mod/mas-effects");
        credit(credits, eb, "MobHealthBar", "by YourDailyModder, CC0-1.0 license. Supported, not included.", "https://www.curseforge.com/minecraft/mc-mods/ydms-mobhealthbar-mod");

        return builder.build();
    }
}
