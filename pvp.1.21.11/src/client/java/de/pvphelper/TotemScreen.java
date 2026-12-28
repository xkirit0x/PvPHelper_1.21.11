package de.pvphelper;

import net.minecraft.client.gui.screens.Screen;

public class TotemScreen extends ToggleScreen {
    public TotemScreen(Screen parent) {
        super(parent, "Totem & Schild");
    }

    @Override
    protected void rows() {
        Config c = Config.INSTANCE;
        toggle("Totem-Counter", c.totemCounter, () -> c.totemCounter = !c.totemCounter);
        add("Counter zurücksetzen", PvpHelper.POPS::clear);
        toggle("Totem-Pop-Animation", c.totemPop, () -> c.totemPop = !c.totemPop);
        size("Pop-Größe", c.popSize, value -> c.popSize = value);
        size("Schild-Größe", c.shieldSize, value -> c.shieldSize = value);
    }

    // Klick schaltet durch 25 % bis 200 %
    private void size(String name, float value, java.util.function.Consumer<Float> set) {
        add(name + ": " + Math.round(value * 100) + " %", () -> {
            set.accept(value >= 2f ? 0.25f : value + 0.25f);
            rebuildWidgets();
        });
    }
}
