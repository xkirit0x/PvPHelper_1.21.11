package de.pvphelper;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EffectsScreen extends Screen {
    private final Screen parent;

    public EffectsScreen(Screen parent) {
        super(Component.literal("Partikel & Elytra"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        toggle(0, "Totem-Partikel", !c.hideTotem, () -> c.hideTotem = !c.hideTotem);
        toggle(1, "Raketen-Partikel", !c.hideRocket, () -> c.hideRocket = !c.hideRocket);
        toggle(2, "Mace-Partikel", !c.hideMace, () -> c.hideMace = !c.hideMace);
        toggle(3, "Elytra-Anzeige", c.elytra, () -> c.elytra = !c.elytra);
        add(4, "Elytra verschieben / Größe", () -> minecraft.setScreen(new HudEditScreen(this, HudEditScreen.Part.ELYTRA)));
        add(5, "Zurück", this::onClose);
    }

    private void toggle(int row, String name, boolean on, Runnable change) {
        add(row, name + ": " + (on ? "AN" : "AUS"), () -> {
            change.run();
            rebuildWidgets();
        });
    }

    private void add(int row, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(width / 2 - 90, height / 2 - 72 + row * 24, 180, 20).build());
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
