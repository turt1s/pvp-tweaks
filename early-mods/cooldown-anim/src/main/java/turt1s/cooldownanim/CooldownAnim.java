package turt1s.cooldownanim;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CooldownAnim {
	public enum Style {
		VANILLA("Vanilla"), RISE("Quick Rise"), TILT("Ready Tilt");
		public final String label;
		Style(String label) { this.label = label; }
	}

	public static Style style = loadStyle();

	/** Partial tick of the frame being rendered, captured from renderHandsWithItems. */
	public static float partialTick = 1.0F;

	/** Ticks since each hand's cooldown finished (for the "ready" bump). Large = idle. */
	public static int mainReadyTicks = 100, offReadyTicks = 100;
	public static boolean mainWasCharging, offWasCharging;

	private CooldownAnim() {}

	private static Path configFile() {
		return FabricLoader.getInstance().getConfigDir().resolve("cooldownanim.properties");
	}

	private static Style loadStyle() {
		try {
			Path f = configFile();
			if (Files.exists(f)) {
				Properties props = new Properties();
				try (var in = Files.newInputStream(f)) { props.load(in); }
				return Style.valueOf(props.getProperty("style", "RISE").trim().toUpperCase());
			}
		} catch (Exception ignored) {}
		return Style.RISE;
	}

	public static void setStyle(Style s) {
		style = s;
		try {
			Properties props = new Properties();
			props.setProperty("style", s.name());
			try (var out = Files.newOutputStream(configFile())) { props.store(out, "Cooldown Animation: VANILLA, RISE or TILT"); }
		} catch (Exception ignored) {}
	}

	/** 0 = just started cooling down, 1 = ready. Covers attack charge and item cooldowns (pearls, shields...). */
	public static float progress(Player player, ItemStack stack, boolean mainHand, float partial) {
		float p = 1.0F;
		if (mainHand) p = player.getItemSwapScale(partial);
		if (!stack.isEmpty()) {
			p = Math.min(p, 1.0F - player.getCooldowns().getCooldownPercent(stack, partial));
		}
		return p;
	}

	/** Short 0 -> 1 -> 0 pulse over 4 ticks right after a cooldown finishes. */
	public static float bump(int readyTicks, float partial) {
		float t = readyTicks + partial;
		if (t >= 4.0F) return 0.0F;
		return (float) Math.sin(Math.PI * t / 4.0F);
	}

	public static float easeOut(float x) {
		float inv = 1.0F - x;
		return 1.0F - inv * inv * inv;
	}
}
