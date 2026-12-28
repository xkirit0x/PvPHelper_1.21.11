package de.pvphelper.mixin;

import de.pvphelper.PvpHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class TotemPopMixin {
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void pvphelper$pop(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        // 35 = Totem benutzt
        if (!mc.isSameThread() || mc.level == null || packet.getEventId() != 35) return;
        if (packet.getEntity(mc.level) instanceof Player player) {
            PvpHelper.POPS.merge(player.getUUID(), 1, Integer::sum);
        }
    }
}
