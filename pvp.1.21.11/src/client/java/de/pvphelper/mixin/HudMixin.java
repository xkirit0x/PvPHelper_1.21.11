package de.pvphelper.mixin;

import de.pvphelper.Config;
import de.pvphelper.PvpHelper;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class HudMixin {
    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void pvphelper$lock(GuiGraphics g, int x, int y, DeltaTracker delta, Player player,
                                ItemStack stack, int seed, CallbackInfo ci) {
        if (Config.isLocked(stack)) PvpHelper.drawLock(g, x, y);
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"))
    private void pvphelper$elytra(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
        PvpHelper.drawHud(g);
    }
}
