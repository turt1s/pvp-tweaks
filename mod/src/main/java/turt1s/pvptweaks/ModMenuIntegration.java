package turt1s.pvptweaks;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.sootysplash.box.Config;
import me.sootysplash.box.HitboxSettings;
import net.minecraft.network.chat.Component;
import turt1s.pvptweaks.cooldown.CooldownAnim;
import turt1s.pvptweaks.totem.TotemPop;

/** One Mod Menu screen with a tab for every feature. */
public class ModMenuIntegration implements ModMenuApi {
    private static Component t(String s) { return Component.literal(s); }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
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

            // ---------- Cooldown animation ----------
            ConfigCategory cd = builder.getOrCreateCategory(t("Cooldown Animation"));
            cd.addEntry(eb.startEnumSelector(t("Pull-out Animation"), CooldownAnim.Style.class, CooldownAnim.style)
                    .setDefaultValue(CooldownAnim.Style.RISE)
                    .setEnumNameProvider(e -> t(((CooldownAnim.Style) e).label))
                    .setTooltip(t("Quick Rise: maces, spears, axes and tridents pop up fast when you pull them out, then finish rising as they charge. Attacks and swings stay vanilla."))
                    .setSaveConsumer(v -> CooldownAnim.style = v)
                    .build());

            // ---------- Totem pop ----------
            ConfigCategory tp = builder.getOrCreateCategory(t("Totem Pop"));
            Integer[] styles = new Integer[TotemPop.STYLE_NAMES.length];
            for (int i = 0; i < styles.length; i++) styles[i] = i;
            tp.addEntry(eb.startSelector(t("Pop Style"), styles, TotemPop.style)
                    .setDefaultValue(TotemPop.STYLE_CORNER_FLY)
                    .setNameProvider(i -> t(TotemPop.STYLE_NAMES[i]))
                    .setTooltip(t("What shows when your totem pops. Corner Fly = full-size totem rising from the bottom-left and flying out the top-left."))
                    .setSaveConsumer(v -> TotemPop.style = v)
                    .build());
            tp.addEntry(eb.startIntSlider(t("Corner Fly Size"), Math.round(TotemPop.flySize * 100), 10, 80)
                    .setDefaultValue(35)
                    .setTextGetter(v -> t("Corner Fly Size: " + v + "% of screen"))
                    .setTooltip(t("How big the Corner Fly totem is, as a share of the screen height"))
                    .setSaveConsumer(v -> TotemPop.flySize = v / 100f)
                    .build());
            tp.addEntry(eb.startIntSlider(t("Move Right"), TotemPop.offsetX, -200, 200)
                    .setDefaultValue(0)
                    .setTextGetter(v -> t("Move Right: " + v))
                    .setTooltip(t("Shift the indicator sideways (negative = left)"))
                    .setSaveConsumer(v -> TotemPop.offsetX = v)
                    .build());
            tp.addEntry(eb.startIntSlider(t("Move Up"), TotemPop.offsetY, -200, 200)
                    .setDefaultValue(0)
                    .setTextGetter(v -> t("Move Up: " + v))
                    .setTooltip(t("Shift the indicator up (negative = down)"))
                    .setSaveConsumer(v -> TotemPop.offsetY = v)
                    .build());
            tp.addEntry(eb.startTextDescription(t("Preview with /totempop test. You can also bind a key to cycle styles in Controls."))
                    .build());

            // ---------- Chat and fixes ----------
            ConfigCategory misc = builder.getOrCreateCategory(t("Chat & Fixes"));
            misc.addEntry(eb.startBooleanToggle(t("Chat Scroll Lock"), TweaksConfig.chatScrollLock)
                    .setDefaultValue(true)
                    .setTooltip(t("Keep chat where you scrolled it when new messages arrive"))
                    .setSaveConsumer(v -> TweaksConfig.chatScrollLock = v)
                    .build());
            misc.addEntry(eb.startBooleanToggle(t("Health Bar Shader Fix"), TweaksConfig.healthBarShaderFix)
                    .setDefaultValue(true)
                    .setTooltip(t("Fix MobHealthBar with shaders on: no stray floating copy, and hearts no longer see-through. Only does anything if MobHealthBar and Iris are installed."))
                    .setSaveConsumer(v -> TweaksConfig.healthBarShaderFix = v)
                    .build());

            // ---------- Effects ----------
            ConfigCategory fx = builder.getOrCreateCategory(t("Effects"));
            Integer[] sbStyles = new Integer[turt1s.pvptweaks.shield.ShieldBreakRing.STYLE_NAMES.length];
            for (int i = 0; i < sbStyles.length; i++) sbStyles[i] = i;
            fx.addEntry(eb.startSelector(t("Shield Break Effect"), sbStyles, TweaksConfig.shieldBreakStyle)
                    .setDefaultValue(1)
                    .setNameProvider(i -> t(turt1s.pvptweaks.shield.ShieldBreakRing.STYLE_NAMES[i]))
                    .setTooltip(t("What bursts from a shield when an axe disables it or it breaks (yours and other players'). Shockwave = fast see-through dark red wave like MasEffects. Ring = just the ring. Lightning Spiral = small fast red sparks flying out along spiral arms."))
                    .setSaveConsumer(v -> TweaksConfig.shieldBreakStyle = v)
                    .build());
            fx.addEntry(eb.startBooleanToggle(t("Smooth MasEffects Fade"), TweaksConfig.windWaveFade)
                    .setDefaultValue(true)
                    .setTooltip(t("MasEffects mace smash and wind charge waves fade out as their pattern finishes, instead of lingering. Needs MasEffects. Applies to new effects."))
                    .setSaveConsumer(v -> TweaksConfig.windWaveFade = v)
                    .build());

            fx.addEntry(eb.startBooleanToggle(t("XP Glow Fade-in"), TweaksConfig.xpGlowDelay)
                    .setDefaultValue(true)
                    .setTooltip(t("With the patched Photon (r31+): new XP orbs don't glow for 1.5 s, then their glow and light fade in."))
                    .setSaveConsumer(v -> TweaksConfig.xpGlowDelay = v)
                    .build());

            fx.addEntry(eb.startBooleanToggle(t("XP Orbs Glow Out of Sync"), TweaksConfig.xpGlowDesync)
                    .setDefaultValue(true)
                    .setTooltip(t("With the patched Photon (r32+): every XP orb runs its own green/yellow colour loop, at its own speed, instead of all orbs changing together."))
                    .setSaveConsumer(v -> TweaksConfig.xpGlowDesync = v)
                    .build());

            // ---------- Particle lights ----------
            ConfigCategory pl = builder.getOrCreateCategory(t("Particle Lights"));
            pl.addEntry(new turt1s.pvptweaks.particle.OpenParticleScreenEntry());
            pl.addEntry(eb.startTextDescription(t("Set how much light every particle gives off and whether it glows, vanilla and modded. Changes show right away. Needs the patched Photon r50 or newer."))
                    .build());

            // ---------- Combat Hitboxes (tabs: Hitboxes, Hitbox Colors, Hitbox Lines, Entity Colors) ----------
            HitboxSettings.addTo(builder, eb);

            return builder.build();
        };
    }
}
