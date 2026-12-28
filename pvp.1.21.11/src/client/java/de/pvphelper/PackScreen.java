package de.pvphelper;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Links alle Texturen, rechts die Vorschau aus jedem Pack. */
public class PackScreen extends Screen {
    private static final String[][] TABS = {{"Alle", ""}, {"Items", "item/"}, {"Blöcke", "block/"},
            {"Rüstung", "entity/equipment/"}, {"GUI", "gui/"}, {"Mobs", "entity/"}, {"Partikel", "particle/"}};
    private static final int ROW = 20, CARD = 66;

    private record Preview(Identifier id, int width, int height) {
    }

    private final Screen parent;
    private final Map<String, Preview> previews = new HashMap<>();
    private final List<String> shown = new ArrayList<>();
    private Map<String, List<String>> index;
    private String query = "", selected, status = "Textur links wählen, dann ein Pack anklicken";
    private int tab, scroll, packScroll;
    private int nextId;

    public PackScreen(Screen parent) {
        super(Component.literal("Texture Packs"));
        this.parent = parent;
    }

    private int listWidth() {
        return Math.min(170, width / 2 - 12);
    }

    private int visibleRows() {
        return Math.max(1, (height - 90) / ROW);
    }

    private int cardsX() {
        return listWidth() + 16;
    }

    private int columns() {
        return Math.max(1, (width - cardsX() - 8) / CARD);
    }

    @Override
    protected void init() {
        if (index == null) index = PackMixer.index(minecraft.getResourcePackDirectory());
        int tabWidth = (width - 16) / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            int number = i;
            Button button = addRenderableWidget(Button.builder(Component.literal(TABS[i][0]), b -> {
                tab = number;
                scroll = 0;
                rebuildWidgets();
            }).bounds(8 + i * tabWidth, 6, tabWidth - 2, 18).build());
            button.active = i != tab;
        }
        EditBox search = new EditBox(font, 8, 28, listWidth(), 16, Component.literal("Suche"));
        search.setValue(query);
        search.setHint(Component.literal("Suchen..."));
        search.setResponder(text -> {
            query = text;
            scroll = 0;
            filter();
        });
        addRenderableWidget(search);

        int y = height - 24, w = (width - 22) / 4;
        add(8, y, w, "Alle gezeigten: dieses Pack", () -> {
            String pack = selected == null ? null : Config.INSTANCE.textures.get(selected);
            if (pack == null) {
                status = "Erst bei einer Textur ein Pack wählen";
                return;
            }
            int count = 0;
            for (String texture : shown) {
                if (!index.get(texture).contains(pack)) continue;
                Config.INSTANCE.textures.put(texture, pack);
                count++;
            }
            status = count + " Texturen auf " + pack + " gesetzt";
        });
        add(10 + w, y, w, "Gezeigte zurücksetzen", () -> shown.forEach(Config.INSTANCE.textures::remove));
        add(12 + w * 2, y, w, "Anwenden", () -> {
            Config.save();
            status = PackMixer.apply(minecraft);
        });
        add(14 + w * 3, y, w, "Zurück", this::onClose);
        filter();
    }

    private void add(int x, int y, int w, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void filter() {
        shown.clear();
        String q = query.toLowerCase(Locale.ROOT).trim().replace(' ', '_');
        for (String texture : index.keySet()) {
            if (texture.startsWith(TABS[tab][1]) && texture.contains(q)) shown.add(texture);
        }
    }

    private String label(String texture, int maxWidth) {
        String name = texture.substring(texture.lastIndexOf('/') + 1, texture.length() - 4);
        return font.plainSubstrByWidth(name, maxWidth);
    }

    /** Lädt das Bild einmal aus dem Pack. */
    private Preview preview(String pack, String texture) {
        String key = pack + "|" + texture;
        if (!previews.containsKey(key)) {
            Preview result = null;
            byte[] data = PackMixer.read(minecraft.getResourcePackDirectory(), pack, texture);
            if (data != null) {
                try {
                    NativeImage image = NativeImage.read(data);
                    Identifier id = Identifier.fromNamespaceAndPath("pvphelper", "preview/" + nextId++);
                    minecraft.getTextureManager().register(id, new DynamicTexture(() -> key, image));
                    result = new Preview(id, image.getWidth(), image.getHeight());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            previews.put(key, result);
        }
        return previews.get(key);
    }

    private void draw(GuiGraphics g, Preview p, String texture, int x, int y, int size) {
        if (p == null) return;
        // Animierte Texturen: nur das erste Bild
        boolean animated = (texture.startsWith("item/") || texture.startsWith("block/")) && p.height() > p.width();
        int srcHeight = animated ? p.width() : p.height();
        int w = size, h = size;
        if (p.width() > srcHeight) h = Math.max(1, size * srcHeight / p.width());
        else w = Math.max(1, size * p.width() / srcHeight);
        g.blit(RenderPipelines.GUI_TEXTURED, p.id(), x + (size - w) / 2, y + (size - h) / 2, 0f, 0f, w, h,
                p.width(), srcHeight, p.width(), p.height());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        for (int i = 0; i < visibleRows() && scroll + i < shown.size(); i++) {
            String texture = shown.get(scroll + i);
            int y = 48 + i * ROW;
            String chosen = Config.INSTANCE.textures.get(texture);
            g.fill(8, y, 8 + listWidth(), y + ROW - 1, texture.equals(selected) ? 0xC0606060 : 0x80000000);
            String pack = chosen != null && index.get(texture).contains(chosen) ? chosen : index.get(texture).get(0);
            draw(g, preview(pack, texture), texture, 10, y + 1, 16);
            g.drawString(font, label(texture, listWidth() - 26), 30, y + 6, chosen == null ? 0xFFFFFFFF : 0xFF55FF55);
        }
        g.drawString(font, font.plainSubstrByWidth(status, width - cardsX()), cardsX(), 32, 0xFFFFFF55);
        if (index.isEmpty()) g.drawString(font, "Keine Packs gefunden", cardsX(), 52, 0xFFFF5555);
        if (selected == null) return;

        String chosen = Config.INSTANCE.textures.get(selected);
        for (int i = 0; i <= index.get(selected).size(); i++) {
            int[] pos = card(i);
            if (pos == null) continue;
            String pack = i == 0 ? null : index.get(selected).get(i - 1);
            boolean active = pack == null ? chosen == null : pack.equals(chosen);
            g.fill(pos[0], pos[1], pos[0] + CARD - 4, pos[1] + CARD + 6, active ? 0xFF55AA55 : 0xFF555555);
            g.fill(pos[0] + 2, pos[1] + 2, pos[0] + CARD - 6, pos[1] + CARD + 4, 0xFF202020);
            if (pack == null) g.drawCenteredString(font, "Standard", pos[0] + 31, pos[1] + 30, 0xFFFFFFFF);
            else {
                draw(g, preview(pack, selected), selected, pos[0] + 7, pos[1] + 6, 48);
                g.drawString(font, font.plainSubstrByWidth(pack.replace(".zip", ""), CARD - 12), pos[0] + 5, pos[1] + 58, 0xFFFFFFFF);
                if (mouseX >= pos[0] && mouseX < pos[0] + CARD - 4 && mouseY >= pos[1] && mouseY < pos[1] + CARD + 6) {
                    g.setTooltipForNextFrame(font, Component.literal(pack), mouseX, mouseY);
                }
            }
        }
    }

    // Position der Karte oder null, wenn sie weggescrollt ist
    private int[] card(int i) {
        int row = i / columns() - packScroll, y = 46 + row * (CARD + 10);
        if (row < 0 || y + CARD + 6 > height - 26) return null;
        return new int[]{cardsX() + i % columns() * CARD, y};
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (mx >= 8 && mx < 8 + listWidth() && my >= 48 && my < 48 + visibleRows() * ROW) {
            int i = scroll + (int) (my - 48) / ROW;
            if (i < shown.size()) {
                selected = shown.get(i);
                packScroll = 0;
                return true;
            }
        }
        if (selected != null) {
            for (int i = 0; i <= index.get(selected).size(); i++) {
                int[] pos = card(i);
                if (pos == null || mx < pos[0] || mx >= pos[0] + CARD - 4 || my < pos[1] || my >= pos[1] + CARD + 6) continue;
                if (i == 0) Config.INSTANCE.textures.remove(selected);
                else Config.INSTANCE.textures.put(selected, index.get(selected).get(i - 1));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        int step = (int) Math.signum(dy);
        if (x < cardsX()) {
            scroll = Math.clamp(scroll - step * 3, 0, Math.max(0, shown.size() - visibleRows()));
        } else if (selected != null) {
            packScroll = Math.clamp(packScroll - step, 0, index.get(selected).size() / columns());
        }
        return true;
    }

    @Override
    public void removed() {
        previews.values().forEach(p -> {
            if (p != null) minecraft.getTextureManager().release(p.id());
        });
        previews.clear();
        Config.save();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
