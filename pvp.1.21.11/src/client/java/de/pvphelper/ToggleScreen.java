package de.pvphelper;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Gemeinsame Basis für Untermenüs mit Knöpfen untereinander. */
public abstract class ToggleScreen extends Screen {
    private final Screen parent;
    private int row;

    protected ToggleScreen(Screen parent, String title) {
        super(Component.literal(title));
        this.parent = parent;
    }

    protected abstract void rows();

    @Override
    protected void init() {
        row = 0;
        rows();
        add("Zurück", this::onClose);
    }

    protected void toggle(String name, boolean on, Runnable change) {
        add(name + ": " + (on ? "AN" : "AUS"), () -> {
            change.run();
            rebuildWidgets();
        });
    }

    protected void add(String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(width / 2 - 100, 30 + row++ * 23, 200, 20).build());
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
