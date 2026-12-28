package de.pvphelper;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class PvpHelper implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        // Vanilla-Anzeige ersetzen, damit sich nichts überlappt
        HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (g, delta) -> {
            if (Config.INSTANCE.effectTimer && Minecraft.getInstance().player != null) drawTimers(g);
            else vanilla.render(g, delta);
        });
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pvphelper.open",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pvphelper", "main"))));
        KeyMapping reset = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pvphelper.reset",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_DELETE, open.getCategory()));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (reset.consumeClick()) POPS.clear();
            while (open.consumeClick()) mc.setScreen(new MenuScreen());
        });
    }

    public static final Map<UUID, Integer> POPS = new HashMap<>();

    public static void drawHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Config c = Config.INSTANCE;
        if (c.elytra && mc.options.getCameraType().isFirstPerson() && mc.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
            drawElytra(g, g.guiWidth(), g.guiHeight());
        }
        if (c.itemCounter) drawCounter(g);
        int own = POPS.getOrDefault(mc.player.getUUID(), 0);
        if (c.totemCounter && own > 0) g.drawString(mc.font, "Meine Totem-Pops: " + own, 5, 5, 0xFFFFD040);
    }

    public static void drawCounter(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.INSTANCE;
        g.pose().pushMatrix();
        g.pose().translate(c.counterX, c.counterY);
        g.pose().scale(c.counterSize, c.counterSize);
        int row = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (!c.counted.contains(id)) continue;
            int count = 0;
            var inventory = mc.player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (stack.is(item)) count += stack.getCount();
            }
            g.renderItem(new ItemStack(item), 0, row * 18);
            g.drawString(mc.font, "x" + count, 20, row * 18 + 4, 0xFFFFFFFF);
            row++;
        }
        g.pose().popMatrix();
    }

    /** Wie die Vanilla-Effekte: gute oben, schlechte darunter, dazu die Restzeit. */
    public static void drawTimers(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.INSTANCE;
        g.pose().pushMatrix();
        g.pose().translate(g.guiWidth() - c.timerRight, c.timerTop);
        g.pose().scale(c.timerSize, c.timerSize);
        int good = 0, bad = 0;
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            if (!effect.showIcon()) continue;
            boolean beneficial = effect.getEffect().value().isBeneficial();
            int x = -25 * (beneficial ? ++good : ++bad), y = beneficial ? 0 : 33;
            g.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(
                    effect.isAmbient() ? "hud/effect_background_ambient" : "hud/effect_background"), x, y, 24, 24);
            var icon = effect.getEffect().unwrapKey().map(key -> key.identifier().withPrefix("mob_effect/"));
            if (icon.isPresent()) g.blitSprite(RenderPipelines.GUI_TEXTURED, icon.get(), x + 3, y + 3, 18, 18);
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
            boolean low = !effect.isInfiniteDuration() && seconds < 10;
            g.drawCenteredString(mc.font, time, x + 12, y + 24, low ? 0xFFFF5555 : 0xFFFFFFFF);
            if (effect.getAmplifier() > 0) {
                g.drawString(mc.font, String.valueOf(effect.getAmplifier() + 1), x + 16, y + 2, 0xFFFFFFFF);
            }
        }
        g.pose().popMatrix();
    }

    // nur die Umrandung
    private static final String[] ELYTRA = {
            "...XXXXXXXX...",
            ".XX..XXXX..XX.",
            "X....X..X....X",
            "X....X..X....X",
            "X....X..X....X",
            "X....X..X....X",
            "X....X..X....X",
            ".X...X..X...X.",
            ".X...X..X...X.",
            ".X...X..X...X.",
            "..X.X....X.X..",
            "..XX......XX..",
    };

    private static final String[] ELYTRA_SMALL = {
            "..XXXXXX..",
            ".X..XX..X.",
            "X..X..X..X",
            "X..X..X..X",
            "X..X..X..X",
            "X..X..X..X",
            ".X.X..X.X.",
            ".X.X..X.X.",
            "..XX..XX..",
    };

    public static void drawElytra(GuiGraphics g, int width, int height) {
        Config c = Config.INSTANCE;
        float guiScale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        // ganze Bildschirmpixel, damit nichts verzerrt wird
        String[] shape = c.elytraStep == 1 ? ELYTRA_SMALL : ELYTRA;
        int pixel = new int[]{1, 2, 2, 3, 4}[Math.clamp(c.elytraStep, 0, 4)];
        g.pose().pushMatrix();
        // Mitte des Vanilla-Crosshairs
        g.pose().translate((width - 15) / 2 + 7.5f + c.elytraX, (height - 15) / 2 + 7.5f + c.elytraY);
        g.pose().scale(1f / guiScale, 1f / guiScale);
        int left = -shape[0].length() * pixel / 2, top = -shape.length * pixel / 2;
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length(); col++) {
                if (shape[row].charAt(col) != 'X') continue;
                int x = left + col * pixel, y = top + row * pixel;
                g.fill(x, y, x + pixel, y + pixel, 0xFFFFFFFF);
            }
        }
        g.pose().popMatrix();
    }

    /** Kleines Schloss oben links im Slot. */
    public static void drawLock(GuiGraphics g, int x, int y) {
        g.fill(x + 1, y, x + 4, y + 1, 0xFFDDDDDD);
        g.fill(x, y + 1, x + 1, y + 3, 0xFFDDDDDD);
        g.fill(x + 4, y + 1, x + 5, y + 3, 0xFFDDDDDD);
        g.fill(x, y + 3, x + 5, y + 7, 0xFFFFC830);
        g.fill(x + 2, y + 4, x + 3, y + 6, 0xFF5A3A00);
    }
}
