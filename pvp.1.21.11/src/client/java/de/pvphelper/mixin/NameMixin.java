package de.pvphelper.mixin;

import de.pvphelper.Config;
import de.pvphelper.PvpHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class NameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void pvphelper$name(CallbackInfoReturnable<Component> cir) {
        Player player = (Player) (Object) this;
        int pops = PvpHelper.POPS.getOrDefault(player.getUUID(), 0);
        if (Config.INSTANCE.totemCounter && pops > 0 && player.level().isClientSide()) {
            cir.setReturnValue(cir.getReturnValue().copy()
                    .append(Component.literal(" -" + pops).withStyle(ChatFormatting.GOLD)));
        }
    }
}
