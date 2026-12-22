package turt1s.pvptweaks.particle;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import turt1s.pvptweaks.ShaderCompat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Searchable list of every particle with a glow switch and a light brightness slider. */
public class ParticleScreen extends Screen {
    private enum Filter {
        ALL("All"), GLOWING("Glowing"), LIT("Gives Light"), CHANGED("Changed");

        final String label;
        Filter(String label) { this.label = label; }
    }

    private static final int LIST_TOP = 56, FOOTER = 32, GAP = 4;

    private final Screen parent;
    private final List<ParticleEntry> entries;
    private final Map<ParticleEntry, String> searchText = new LinkedHashMap<>();
    private Filter filter = Filter.ALL;
    private String query = "";
    private ParticleList list;
    private Button resetAll;

    public ParticleScreen(Screen parent) {
        super(Component.literal("Particle Lights"));
        this.parent = parent;
        this.entries = new ArrayList<>(ParticleLights.all());
        // Minecraft first, then each mod; by name inside
        entries.sort(Comparator.comparing((ParticleEntry e) -> !e.id.getNamespace().equals("minecraft"))
                .thenComparing(ParticleNames::modName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(ParticleNames::name, String.CASE_INSENSITIVE_ORDER));
        for (ParticleEntry e : entries) {
            String note = ParticleNames.note(e);
            searchText.put(e, (ParticleNames.name(e) + " " + e.key + " " + e.key.replace('_', ' ') + " "
                    + ParticleNames.modName(e) + " " + (note == null ? "" : note)).toLowerCase(Locale.ROOT));
        }
    }

    private int rowWidth() { return Math.min(440, width - 24); }

    @Override
    protected void init() {
        int left = (width - rowWidth()) / 2;
        int filterWidth = 110;
        EditBox search = new EditBox(font, left, 28, rowWidth() - filterWidth - GAP, 20, Component.literal("Search particles"));
        search.setHint(Component.literal("Search by name or mod...").withStyle(ChatFormatting.DARK_GRAY));
        search.setMaxLength(64);
        search.setValue(query);
        search.setResponder(s -> {
            query = s;
            list.refill();
            list.setScrollAmount(0);
        });
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(filterLabel(), b -> {
            filter = Filter.values()[(filter.ordinal() + 1) % Filter.values().length];
            b.setMessage(filterLabel());
            list.refill();
            list.setScrollAmount(0);
        }).bounds(left + rowWidth() - filterWidth, 28, filterWidth, 20).build());

        double scroll = list == null ? 0 : list.scrollAmount();
        list = new ParticleList(minecraft, width, height - LIST_TOP - FOOTER, LIST_TOP);
        list.refill();
        list.setScrollAmount(scroll);
        addRenderableWidget(list);

        int y = height - 26;
        resetAll = addRenderableWidget(Button.builder(Component.literal("Reset All"), b -> minecraft.setScreen(new ConfirmScreen(yes -> {
            if (yes) {
                ParticleLights.resetAll();
                ParticleLights.save();
            }
            minecraft.setScreen(this);
        }, Component.literal("Reset all particles?"), Component.literal("Every particle goes back to its default light and glow."))))
                .bounds(width / 2 - 154, y, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(width / 2 + 4, y, 150, 20).build());
    }

    private Component filterLabel() { return Component.literal("Show: " + filter.label); }

    private boolean matches(ParticleEntry e) {
        boolean shown = switch (filter) {
            case ALL -> true;
            case GLOWING -> e.glow();
            case LIT -> e.light() > 0;
            case CHANGED -> e.isChanged();
        };
        if (!shown) return false;
        String text = searchText.get(e);
        for (String word : query.toLowerCase(Locale.ROOT).trim().split("\\s+")) if (!text.contains(word)) return false;
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        resetAll.active = entries.stream().anyMatch(ParticleEntry::isChanged);
        super.render(g, mouseX, mouseY, delta);
        boolean ok = ShaderCompat.particleMenuSupported();
        Component title = ok ? this.title
                : Component.literal("Particle Lights: needs patched Photon r50 or newer turned on").withStyle(ChatFormatting.YELLOW);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
        if (list.children().isEmpty()) {
            g.drawCenteredString(font, Component.literal("No particles match"), width / 2, LIST_TOP + 20, 0xFFA0A0A0);
        }
    }

    @Override
    public void removed() { ParticleLights.save(); }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    // ---------- list ----------

    private final class ParticleList extends ContainerObjectSelectionList<Row> {
        ParticleList(Minecraft mc, int width, int height, int y) {
            super(mc, width, height, y, 26);
            this.centerListVertically = false;
        }

        void refill() {
            List<Row> rows = new ArrayList<>();
            String mod = null;
            for (ParticleEntry e : entries) {
                if (!matches(e)) continue;
                String m = ParticleNames.modName(e);
                if (!m.equals(mod)) {
                    rows.add(new HeaderRow(m));
                    mod = m;
                }
                rows.add(new ParticleRow(e));
            }
            replaceEntries(rows);
        }

        @Override public int getRowWidth() { return ParticleScreen.this.rowWidth(); }
    }

    private abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {}

    private final class HeaderRow extends Row {
        private final Component text;

        HeaderRow(String mod) { text = Component.literal(mod).withStyle(ChatFormatting.BOLD); }

        @Override
        public void renderContent(GuiGraphics g, int mouseX, int mouseY, boolean hovered, float delta) {
            g.drawString(font, text, getContentX(), getContentBottom() - 11, 0xFFFFD75F);
        }

        @Override public List<? extends GuiEventListener> children() { return List.of(); }
        @Override public List<? extends NarratableEntry> narratables() { return List.of(); }
    }

    private final class ParticleRow extends Row {
        private final ParticleEntry entry;
        private final String name;
        private final TextureAtlasSprite sprite;
        private final ItemStack item;
        private final Button glow, reset;
        private final LightSlider light;

        ParticleRow(ParticleEntry entry) {
            this.entry = entry;
            this.name = ParticleNames.name(entry);
            List<Identifier> sprites = ParticleDefaults.sprites(entry.id);
            this.sprite = sprites.isEmpty() ? null
                    : minecraft.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).getSprite(sprites.get(sprites.size() / 2));
            this.item = sprites.isEmpty() ? iconItem(entry.key) : ItemStack.EMPTY;
            this.glow = Button.builder(Component.empty(), b -> {
                entry.setGlow(!entry.glow());
                refresh();
            }).size(62, 20).build();
            this.light = new LightSlider(entry, this::refresh);
            this.reset = Button.builder(Component.literal("Reset"), b -> {
                entry.reset();
                refresh();
            }).size(40, 20).build();
            refresh();
        }

        private void refresh() {
            boolean on = entry.glow();
            glow.setMessage(Component.literal("Glow: ").append(Component.literal(on ? "On" : "Off")
                    .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED)));
            light.sync();
            reset.active = entry.isChanged();
            ParticleDefaults.Look d = entry.defaults();
            reset.setTooltip(Tooltip.create(Component.literal("Default: glow " + (d.glow() ? "on" : "off")
                    + ", light " + (d.light() == 0 ? "off" : d.light() + "%"))));
        }

        @Override
        public void renderContent(GuiGraphics g, int mouseX, int mouseY, boolean hovered, float delta) {
            int x = getContentX(), y = getContentY(), right = getContentRight();
            if (hovered) g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0x20FFFFFF);
            if (sprite != null) g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x + 1, y + 3, 16, 16);
            else if (!item.isEmpty()) g.renderItem(item, x + 1, y + 3);

            reset.setPosition(right - reset.getWidth(), y + 1);
            light.setWidth(Math.max(80, Math.min(120, getContentWidth() / 3 - 20)));
            light.setPosition(reset.getX() - GAP - light.getWidth(), y + 1);
            glow.setPosition(light.getX() - GAP - glow.getWidth(), y + 1);

            int textX = x + 22, textRight = glow.getX() - GAP;
            boolean cut = font.width(name) > textRight - textX;
            String shown = cut ? font.plainSubstrByWidth(name, textRight - textX - font.width("...")) + "..." : name;
            g.drawString(font, shown, textX, y + 7, entry.isChanged() ? 0xFFFFFF55 : 0xFFFFFFFF);
            if (hovered && mouseX < textRight) {
                List<Component> tip = new ArrayList<>();
                tip.add(Component.literal(name));
                String note = ParticleNames.note(entry);
                if (note != null) tip.add(Component.literal(note).withStyle(ChatFormatting.GRAY));
                tip.add(Component.literal(entry.id.toString()).withStyle(ChatFormatting.DARK_GRAY));
                g.setComponentTooltipForNextFrame(font, tip, mouseX, mouseY);
            }

            glow.render(g, mouseX, mouseY, delta);
            light.render(g, mouseX, mouseY, delta);
            reset.render(g, mouseX, mouseY, delta);
        }

        @Override public List<? extends GuiEventListener> children() { return List.of(glow, light, reset); }
        @Override public List<? extends NarratableEntry> narratables() { return List.of(glow, light, reset); }
    }

    /** Block and item particles have no texture of their own. */
    private static ItemStack iconItem(String key) {
        return new ItemStack(switch (key) {
            case "minecraft:block_marker" -> Items.BARRIER;
            case "minecraft:item" -> Items.IRON_SWORD;
            case "minecraft:item_slime" -> Items.SLIME_BALL;
            case "minecraft:item_snowball" -> Items.SNOWBALL;
            case "minecraft:item_cobweb" -> Items.COBWEB;
            case "minecraft:dust_pillar" -> Items.MACE;
            default -> Items.GRASS_BLOCK;
        });
    }

    private static final class LightSlider extends AbstractSliderButton {
        private final ParticleEntry entry;
        private final Runnable changed;

        LightSlider(ParticleEntry entry, Runnable changed) {
            super(0, 0, 120, 20, Component.empty(), 0.0);
            this.entry = entry;
            this.changed = changed;
        }

        void sync() {
            value = entry.light() / (double) ParticleEntry.MAX_LIGHT;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int v = entry.light();
            setMessage(Component.literal("Light: " + (v == 0 ? "Off" : v + "%")));
        }

        @Override
        protected void applyValue() {
            entry.setLight((int) Math.round(value * ParticleEntry.MAX_LIGHT));
            changed.run();
        }
    }
}
