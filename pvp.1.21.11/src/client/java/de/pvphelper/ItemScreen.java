package de.pvphelper;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ItemScreen extends Screen {
    private static final int COLS = 12, ROWS = 6, CELL = 18, TOP = 52;
    // Items, die man im Survival nicht bekommen kann
    private static final Set<String> NOT_SURVIVAL = Set.of("air", "bedrock", "barrier", "light",
            "command_block", "chain_command_block", "repeating_command_block", "command_block_minecart",
            "structure_block", "structure_void", "jigsaw", "debug_stick", "knowledge_book", "spawner",
            "trial_spawner", "vault", "end_portal_frame", "reinforced_deepslate", "budding_amethyst",
            "petrified_oak_slab", "player_head", "frogspawn", "farmland", "dirt_path", "chorus_plant",
            "suspicious_sand", "suspicious_gravel", "test_block", "test_instance_block");

    private final List<Item> items = new ArrayList<>();
    private String query = "";
    private int scroll;
    private Item selected;
    private Button smaller, bigger;
    private final Screen parent;
    private final boolean sizeMode;
    private final boolean countMode;

    public ItemScreen(Screen parent, boolean sizeMode) {
        this(parent, sizeMode, false);
    }

    public ItemScreen(Screen parent, boolean sizeMode, boolean countMode) {
        super(Component.literal("PvP Helper"));
        this.parent = parent;
        this.sizeMode = sizeMode;
        this.countMode = countMode;
    }

    private int left() {
        return width / 2 - COLS * CELL / 2;
    }

    @Override
    protected void init() {
        EditBox search = new EditBox(font, left(), 30, COLS * CELL, 16, Component.literal("Suche"));
        search.setValue(query);
        search.setHint(Component.literal("Item suchen..."));
        search.setResponder(text -> {
            query = text;
            scroll = 0;
            filter();
        });
        addRenderableWidget(search);

        int y = TOP + ROWS * CELL + 16;
        if (sizeMode) {
            smaller = addRenderableWidget(Button.builder(Component.literal("- Kleiner"), btn -> resize(-0.25f))
                    .bounds(left(), y, 106, 20).build());
            bigger = addRenderableWidget(Button.builder(Component.literal("+ Größer"), btn -> resize(0.25f))
                    .bounds(left() + 110, y, 106, 20).build());
        } else if (countMode) {
            Config c = Config.INSTANCE;
            addRenderableWidget(Button.builder(Component.literal("Counter: " + (c.itemCounter ? "AN" : "AUS")), btn -> {
                c.itemCounter = !c.itemCounter;
                rebuildWidgets();
            }).bounds(left(), y, 106, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Position / Größe"),
                    btn -> minecraft.setScreen(new HudEditScreen(this, HudEditScreen.Part.COUNTER)))
                    .bounds(left() + 110, y, 106, 20).build());
        } else {
            Config c = Config.INSTANCE;
            addRenderableWidget(Button.builder(Component.literal("Item-Lock: " + (c.lockEnabled ? "AN" : "AUS")), btn -> {
                c.lockEnabled = !c.lockEnabled;
                rebuildWidgets();
            }).bounds(left(), y, 106, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Zurück"), btn -> onClose())
                .bounds(left() + 55, y + 24, 106, 20).build());
        filter();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private void filter() {
        items.clear();
        String q = query.toLowerCase(Locale.ROOT).trim();
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).getPath();
            if (item == Items.AIR || NOT_SURVIVAL.contains(id) || id.endsWith("_spawn_egg") || id.startsWith("infested_")) continue;
            String name = new ItemStack(item).getHoverName().getString().toLowerCase(Locale.ROOT);
            if (name.contains(q) || id.contains(q)) items.add(item);
        }
        updateButtons();
    }

    private void updateButtons() {
        if (!sizeMode) return;
        smaller.active = selected != null;
        bigger.active = selected != null;
    }

    private void resize(float step) {
        String id = Config.id(new ItemStack(selected));
        float value = Math.clamp(Config.scale(new ItemStack(selected)) + step, 0.25f, 4f);
        if (value == 1f) Config.INSTANCE.scales.remove(id);
        else Config.INSTANCE.scales.put(id, value);
    }

    private Item itemAt(double mx, double my) {
        int col = Math.floorDiv((int) mx - left(), CELL), row = Math.floorDiv((int) my - TOP, CELL);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return null;
        int i = (scroll + row) * COLS + col;
        return i < items.size() ? items.get(i) : null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Item item = itemAt(event.x(), event.y());
        if (item == null) return super.mouseClicked(event, doubleClick);
        if (sizeMode) {
            selected = item;
            updateButtons();
        } else {
            String id = Config.id(new ItemStack(item));
            Set<String> chosen = countMode ? Config.INSTANCE.counted : Config.INSTANCE.locked;
            if (!chosen.remove(id)) chosen.add(id);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        int max = Math.max(0, (items.size() + COLS - 1) / COLS - ROWS);
        scroll = Math.clamp(scroll - (int) Math.signum(dy), 0, max);
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, sizeMode ? "Item anklicken, dann Größe ändern" : countMode ? "Items anklicken, die gezählt werden" : "Item anklicken: sperren / entsperren", width / 2, 16, 0xFFFFFFFF);
        for (int i = 0; i < COLS * ROWS; i++) {
            int x = left() + i % COLS * CELL, y = TOP + i / COLS * CELL;
            g.fill(x, y, x + 17, y + 17, 0x80808080);
            int index = scroll * COLS + i;
            if (index >= items.size()) continue;
            Item item = items.get(index);
            if (item == selected) g.fill(x, y, x + 17, y + 17, 0xFF55AA55);
            g.renderItem(new ItemStack(item), x + 1, y + 1);
            String id = Config.id(new ItemStack(item));
            if (countMode && Config.INSTANCE.counted.contains(id)) g.fill(x, y + 15, x + 17, y + 17, 0xFF55FF55);
            if (!sizeMode && !countMode && Config.INSTANCE.locked.contains(id)) PvpHelper.drawLock(g, x, y);
        }
        if (selected != null) {
            ItemStack stack = new ItemStack(selected);
            g.drawCenteredString(font, stack.getHoverName().getString() + ": " + Config.scale(stack) + "x",
                    width / 2, TOP + ROWS * CELL + 4, 0xFFFFFFFF);
        }
        Item hovered = itemAt(mouseX, mouseY);
        if (hovered != null) g.setTooltipForNextFrame(font, new ItemStack(hovered).getHoverName(), mouseX, mouseY);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
