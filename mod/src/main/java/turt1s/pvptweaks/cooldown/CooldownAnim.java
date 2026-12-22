package turt1s.pvptweaks.cooldown;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CooldownAnim {
	public enum Style {
		VANILLA("Vanilla"), RISE("Quick Rise");
		public final String label;
		Style(String label) { this.label = label; }
	}

	/** Weapons that take at least this many ticks to recharge get the fix (axes, tridents, maces). Swords are 12.5. */
	private static final float LONG_COOLDOWN_TICKS = 16.0F;

	public static Style style = loadStyle();

	/** Partial tick of the frame being rendered, captured from renderHandsWithItems. */
	public static float partialTick = 1.0F;

	/** True while the held weapon is coming up after being pulled out (not after an attack). */
	public static boolean pullingOut;
	public static ItemStack lastHeld = ItemStack.EMPTY;
	public static float lastSwapScale = 1.0F;
	public static int ticksSinceSwap = 100;

	/** Highest charge reached during this pull-out, so the weapon never sinks back while rising. */
	public static float riseProgress;
	public static int lastSwapTicker;
	public static boolean bumped;

	/** Ticks since the pull-out finished (for the small "ready" bump). Large = idle. */
	public static int readyTicks = 100;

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
			try (var out = Files.newOutputStream(configFile())) { props.store(out, "Cooldown Animation: VANILLA or RISE"); }
		} catch (Exception ignored) {}
	}

	/**
	 * Cooldown length of this exact item, worked out from the item itself. The player's attack-speed
	 * attribute only updates when the server says so, which can be several ticks after you scroll on a
	 * server; using it made the charge look like it reset and the weapon drop back to vanilla.
	 */
	public static float delayFor(Player player, ItemStack stack) {
		AttributeInstance attr = player.getAttribute(Attributes.ATTACK_SPEED);
		double base = attr != null ? attr.getBaseValue() : 4.0;
		double speed = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
				.compute(Attributes.ATTACK_SPEED, base, EquipmentSlot.MAINHAND);
		if (speed <= 0.0) return player.getCurrentItemAttackStrengthDelay();
		return (float) (20.0 / speed);
	}

	/** Maces, spears, and other slow weapons (axes, tridents...). */
	public static boolean isSlowWeapon(Player player, ItemStack stack) {
		if (stack.isEmpty()) return false;
		if (stack.is(Items.MACE) || stack.has(DataComponents.KINETIC_WEAPON)) return true;
		return delayFor(player, stack) >= LONG_COOLDOWN_TICKS;
	}

	/** Short 0 -> 1 -> 0 pulse over 4 ticks. */
	public static float bump(float partial) {
		float t = readyTicks + partial;
		if (t >= 4.0F) return 0.0F;
		return (float) Math.sin(Math.PI * t / 4.0F);
	}
}
