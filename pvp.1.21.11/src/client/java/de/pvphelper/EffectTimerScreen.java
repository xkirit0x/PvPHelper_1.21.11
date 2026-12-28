package de.pvphelper;

import net.minecraft.client.gui.screens.Screen;

public class EffectTimerScreen extends ToggleScreen {
    public EffectTimerScreen(Screen parent) {
        super(parent, "Effekte");
    }

    @Override
    protected void rows() {
        Config c = Config.INSTANCE;
        toggle("Effekt-Timer", c.effectTimer, () -> c.effectTimer = !c.effectTimer);
        add("Timer verschieben / Größe", () -> minecraft.setScreen(new HudEditScreen(this, HudEditScreen.Part.TIMER)));
        toggle("Meine Effekt-Partikel", !c.hideOwnEffects, () -> c.hideOwnEffects = !c.hideOwnEffects);
        toggle("Partikel von anderen", !c.hideOtherEffects, () -> c.hideOtherEffects = !c.hideOtherEffects);
    }
}
