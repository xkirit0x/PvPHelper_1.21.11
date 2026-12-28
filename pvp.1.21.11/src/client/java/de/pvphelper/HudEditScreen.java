package de.pvphelper;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;

public class HudEditScreen extends Screen {
    public enum Part { ELYTRA, COUNTER, TIMER }

    private final Screen parent;
    private final Part part;

    public HudEditScreen(Screen parent, Part part) {
        super(Component.literal("HUD verschieben"));
        this.parent = parent;
        this.part = part;
    }

    @Override
    protected void init() {
        add(-154, "- Kleiner", () -> resize(-0.25f));
        add(-50, "+ Größer", () -> resize(0.25f));
        add(54, "Fertig", this::onClose);
    }

    private void add(int x, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(width / 2 + x, height - 40, 100, 20).build());
    }

    private void resize(float step) {
        Config c = Config.INSTANCE;
        switch (part) {
            case ELYTRA -> c.elytraStep = Math.clamp(c.elytraStep + (int) Math.signum(step), 0, 4);
            case COUNTER -> c.counterSize = Math.clamp(c.counterSize + step, 0.5f, 4f);
            case TIMER -> c.timerSize = Math.clamp(c.timerSize + step, 0.5f, 4f);
        }
    }

    private boolean move(MouseButtonEvent event) {
        if (event.y() > height - 45) return false;
        Config c = Config.INSTANCE;
        int x = (int) event.x(), y = (int) event.y();
        switch (part) {
            case ELYTRA -> {
                c.elytraX = x - width / 2;
                c.elytraY = y - height / 2;
            }
            case COUNTER -> {
                c.counterX = x;
                c.counterY = y;
            }
            case TIMER -> {
                c.timerRight = width - x;
                c.timerTop = y;
            }
        }
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return move(event) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return move(event) || super.mouseDragged(event, dx, dy);
    }

    // kein Weichzeichnen, damit man das Spiel dahinter sieht
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Mit der Maus ziehen", width / 2, 20, 0xFFFFFFFF);
        Config c = Config.INSTANCE;
        if (part == Part.ELYTRA) {
            // genau dort, wo Vanilla das Crosshair zeichnet
            g.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/crosshair"),
                    (width - 15) / 2, (height - 15) / 2, 15, 15);
            PvpHelper.drawElytra(g, width, height);
            return;
        }
        // Markierung am Ankerpunkt, falls gerade nichts anzuzeigen ist
        int x = part == Part.COUNTER ? c.counterX : width - c.timerRight, y = part == Part.COUNTER ? c.counterY : c.timerTop;
        g.fill(x - 2, y - 2, x, y + 10, 0xFF55FF55);
        if (minecraft.player == null) return;
        if (part == Part.COUNTER) PvpHelper.drawCounter(g);
        else PvpHelper.drawTimers(g);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
