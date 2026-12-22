package turt1s.pvptweaks.totem;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

final class PopHud {
    private PopHud() {}

    private static final int MARGIN = 4;

    static void render(GuiGraphics ctx, DeltaTracker tick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || TotemPop.style == 0) return;
        long t = System.currentTimeMillis() - TotemPop.popTimeMs;
        int left = MARGIN + TotemPop.offsetX;
        int bottom = ctx.guiHeight() - MARGIN - TotemPop.offsetY;
        ItemStack icon = TotemPop.popStack.isEmpty() ? new ItemStack(Items.TOTEM_OF_UNDYING) : TotemPop.popStack;
        switch (TotemPop.style) {
            case 1 -> cornerPop(ctx, t, left, bottom, icon);
            case 2 -> counter(ctx, mc, t, left, bottom);
            case 3 -> banner(ctx, mc, t, left, bottom, icon);
            default -> {}
        }
    }

    // ---------- Style 1: the vanilla pop, but small and in the corner ----------
    private static final long POP_MS = 1600;

    private static void cornerPop(GuiGraphics ctx, long t, int left, int bottom, ItemStack icon) {
        if (t < 0 || t > POP_MS) return;
        float s;
        if (t < 120) s = 2.4f * t / 120f;
        else if (t < 350) s = lerp(2.4f, 1.6f, (t - 120) / 230f);
        else if (t < POP_MS - 250) s = 1.6f;
        else s = 1.6f * (POP_MS - t) / 250f;
        float wiggle = (float) (Math.sin(t / 45.0) * 0.35 * Math.max(0, 1 - t / 700.0));

        float cx = left + 14, cy = bottom - 14;

        float flash = Math.max(0, 1 - t / 500f);
        if (flash > 0) {
            int r = (int) (8 + 14 * (1 - flash));
            ctx.fill((int) cx - r, (int) cy - r, (int) cx + r, (int) cy + r, argb(flash * 0.45f, 0xFFD54A));
        }

        Matrix3x2fStack m = ctx.pose();
        m.pushMatrix();
        m.translate(cx, cy);
        m.rotate(wiggle);
        m.scale(s, s);
        ctx.renderItem(icon, -8, -8);
        m.popMatrix();
    }

    // ---------- Style 2: totems-left counter that flashes on pop ----------
    private static final long COUNTER_LINGER_MS = 4000;

    private static void counter(GuiGraphics ctx, Minecraft mc, long t, int left, int bottom) {
        int count = countTotems(mc.player.getInventory());
        boolean recent = t >= 0 && t < COUNTER_LINGER_MS;
        if (count == 0 && !recent) return;

        Font tr = mc.font;
        String label = "x" + count;
        int w = 22 + tr.width(label) + 4, h = 20;
        int x = left, y = bottom - h;

        if (t >= 0 && t < 300) x += (int) Math.round(Math.sin(t / 20.0) * 3 * (1 - t / 300.0));

        float flash = t >= 0 ? Math.max(0, 1 - t / 700f) : 0;
        ctx.fill(x, y, x + w, y + h, 0x90000000);
        if (flash > 0) ctx.fill(x, y, x + w, y + h, argb(flash * 0.75f, 0xE03030));
        int border = count == 0 ? 0xFFE03030 : (flash > 0 ? 0xFFFFD54A : 0x60FFFFFF);
        outline(ctx, x, y, w, h, border);

        ctx.renderItem(new ItemStack(Items.TOTEM_OF_UNDYING), x + 2, y + 2);
        int color = count == 0 ? 0xFFFF5555 : count == 1 ? 0xFFFFAA00 : 0xFFFFFFFF;
        ctx.drawString(tr, label, x + 20, y + 6, color);

        if (t >= 0 && t < 1000) {
            float a = 1 - t / 1000f;
            int ty = y - 4 - (int) (t / 1000f * 16);
            ctx.drawString(tr, "-1", x + w + 3, ty, argb(Math.max(0.05f, a), 0xFF5555));
        }
    }

    // ---------- Style 3: slide-in banner with a 5s absorption timer ----------
    private static final long BANNER_MS = 5000;

    private static void banner(GuiGraphics ctx, Minecraft mc, long t, int left, int bottom, ItemStack icon) {
        if (t < 0 || t > BANNER_MS + 200) return;
        Font tr = mc.font;
        String text = TotemPop.popsThisLife > 1 ? "Totem popped  #" + TotemPop.popsThisLife : "Totem popped";
        int w = 26 + tr.width(text) + 6, h = 24;

        float slide;
        if (t < 150) slide = 1 - easeOut(t / 150f);
        else if (t > BANNER_MS) slide = Math.min(1, (t - BANNER_MS) / 200f);
        else slide = 0;
        int x = left - (int) (slide * (w + left + 2));
        int y = bottom - h;

        float flash = Math.max(0, 1 - t / 400f);
        ctx.fill(x, y, x + w, y + h, 0xA0101010);
        if (flash > 0) ctx.fill(x, y, x + w, y + h, argb(flash * 0.5f, 0xFFD54A));
        ctx.fill(x, y, x + 2, y + h, 0xFFFFC21A);

        ctx.renderItem(icon, x + 6, y + 3);
        ctx.drawString(tr, text, x + 26, y + 5, 0xFFFFE08A);

        float remain = Math.max(0, 1 - t / (float) BANNER_MS);
        int barX = x + 26, barW = w - 26 - 6, barY = y + h - 6;
        ctx.fill(barX, barY, barX + barW, barY + 2, 0x60FFFFFF);
        ctx.fill(barX, barY, barX + (int) (barW * remain), barY + 2, 0xFFFFC21A);
    }

    // ---------- helpers ----------
    private static int countTotems(Inventory inv) {
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.TOTEM_OF_UNDYING)) n += s.getCount();
        }
        return n;
    }

    private static void outline(GuiGraphics ctx, int x, int y, int w, int h, int c) {
        ctx.fill(x, y, x + w, y + 1, c);
        ctx.fill(x, y + h - 1, x + w, y + h, c);
        ctx.fill(x, y + 1, x + 1, y + h - 1, c);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
    }

    private static int argb(float a, int rgb) {
        int ai = Math.max(0, Math.min(255, (int) (a * 255)));
        return (ai << 24) | (rgb & 0xFFFFFF);
    }

    private static float lerp(float a, float b, float f) { return a + (b - a) * f; }

    private static float easeOut(float f) { return 1 - (1 - f) * (1 - f); }
}
