package de.pvphelper;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Hauptmenü im Hotbar-Stil. */
public class MenuScreen extends Screen {
    private static final int SIZE = 24;
    private static final String[] NAMES = {"Item-Lock", "Item-Größen", "Partikel & Elytra", "Texture Packs", "Totem & Schild", "Item-Counter", "Effekte"};

    public MenuScreen() {
        super(Component.literal("PvP Helper"));
    }

    private int slotAt(double mx, double my) {
        int x = (int) mx - (width / 2 - NAMES.length * SIZE / 2), y = (int) my - (height / 2 - SIZE / 2);
        return x < 0 || y < 0 || y >= SIZE || x >= NAMES.length * SIZE ? -1 : x / SIZE;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Screen next = switch (slotAt(event.x(), event.y())) {
            case 0 -> new ItemScreen(this, false);
            case 1 -> new ItemScreen(this, true);
            case 2 -> new EffectsScreen(this);
            case 3 -> new PackScreen(this);
            case 4 -> new TotemScreen(this);
            case 5 -> new ItemScreen(this, false, true);
            case 6 -> new EffectTimerScreen(this);
            default -> null;
        };
        if (next == null) return super.mouseClicked(event, doubleClick);
        minecraft.setScreen(next);
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        ItemStack[] icons = {new ItemStack(Items.TRIPWIRE_HOOK), new ItemStack(Items.SLIME_BALL),
                new ItemStack(Items.ELYTRA), new ItemStack(Items.PAINTING),
                new ItemStack(Items.TOTEM_OF_UNDYING), new ItemStack(Items.CHEST), new ItemStack(Items.CLOCK)};
        int left = width / 2 - NAMES.length * SIZE / 2, y = height / 2 - SIZE / 2;
        int hovered = slotAt(mouseX, mouseY);
        g.fill(left - 2, y - 2, left + NAMES.length * SIZE + 2, y + SIZE + 2, 0xFF000000);
        for (int i = 0; i < NAMES.length; i++) {
            int x = left + i * SIZE;
            g.fill(x, y, x + SIZE, y + SIZE, i == hovered ? 0xFFFFFFFF : 0xFFAAAAAA);
            g.fill(x + 2, y + 2, x + SIZE - 2, y + SIZE - 2, 0xFF555555);
            g.renderItem(icons[i], x + 4, y + 4);
        }
        g.drawCenteredString(font, hovered < 0 ? "PvP Helper" : NAMES[hovered], width / 2, y - 16, 0xFFFFFFFF);
    }
}
