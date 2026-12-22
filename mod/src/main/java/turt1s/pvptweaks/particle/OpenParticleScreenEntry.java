package turt1s.pvptweaks.particle;

import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Optional;

/** A button inside the Cloth Config screen that opens the particle list. */
public class OpenParticleScreenEntry extends AbstractConfigListEntry<Void> {
    private final Button button = Button.builder(Component.literal("Open Particle List..."),
            b -> Minecraft.getInstance().setScreen(new ParticleScreen(Minecraft.getInstance().screen))).size(200, 20).build();

    public OpenParticleScreenEntry() { super(Component.literal("Particle Lights"), false); }

    @Override
    public void render(GuiGraphics g, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float delta) {
        super.render(g, index, y, x, entryWidth, entryHeight, mouseX, mouseY, hovered, delta);
        button.setPosition(x + (entryWidth - button.getWidth()) / 2, y);
        button.render(g, mouseX, mouseY, delta);
    }

    @Override public Void getValue() { return null; }
    @Override public Optional<Void> getDefaultValue() { return Optional.empty(); }
    @Override public boolean isEdited() { return false; }
    @Override public List<? extends GuiEventListener> children() { return List.of(button); }
    @Override public List<? extends NarratableEntry> narratables() { return List.of(button); }
}
