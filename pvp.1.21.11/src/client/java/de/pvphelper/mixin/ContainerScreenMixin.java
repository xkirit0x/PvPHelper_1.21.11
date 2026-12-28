package de.pvphelper.mixin;

import de.pvphelper.Config;
import de.pvphelper.PvpHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class ContainerScreenMixin {
    @Shadow @Final protected AbstractContainerMenu menu;

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void pvphelper$click(Slot slot, int slotId, int button, ClickType input, CallbackInfo ci) {
        boolean throwKey = input == ClickType.THROW && slot != null && Config.isLocked(slot.getItem());
        boolean outside = slotId == -999 && input == ClickType.PICKUP && Config.isLocked(menu.getCarried());
        if (throwKey || outside) ci.cancel();
    }

    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void pvphelper$lock(GuiGraphics g, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (Config.isLocked(slot.getItem())) PvpHelper.drawLock(g, slot.x, slot.y);
    }
}
