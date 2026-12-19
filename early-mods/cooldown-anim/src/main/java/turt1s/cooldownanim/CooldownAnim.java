package turt1s.cooldownanim;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CooldownAnim {
	/** "rise" = Quick Rise, "tilt" = Ready Tilt. Baked in at build time. */
	public static final String STYLE = readStyle();
	public static final boolean TILT = STYLE.equals("tilt");

	/** Partial tick of the frame being rendered, captured from renderHandsWithItems. */
	public static float partialTick = 1.0F;

	/** Ticks since each hand's cooldown finished (for the "ready" bump). Large = idle. */
	public static int mainReadyTicks = 100, offReadyTicks = 100;
	public static boolean mainWasCharging, offWasCharging;

	private CooldownAnim() {}

	private static String readStyle() {
		try (InputStream in = CooldownAnim.class.getResourceAsStream("/cooldownanim.style")) {
			if (in != null) return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
		} catch (Exception ignored) {}
		return "rise";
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
