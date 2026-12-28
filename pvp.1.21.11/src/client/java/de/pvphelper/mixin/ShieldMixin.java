package de.pvphelper.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.pvphelper.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ShieldMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void pvphelper$push(AbstractClientPlayer player, float frame, float xRot, InteractionHand hand,
                                float attack, ItemStack stack, float height, PoseStack pose,
                                SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.pushPose();
        if (!stack.is(Items.SHIELD)) return;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float x = arm == HumanoidArm.RIGHT ? 0.56f : -0.56f;
        float size = Config.INSTANCE.shieldSize;
        // um die Position der Hand skalieren, sonst sieht man keinen Unterschied
        pose.translate(x, -0.52f, -0.72f);
        pose.scale(size, size, size);
        pose.translate(-x, 0.52f, 0.72f);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void pvphelper$pop(AbstractClientPlayer player, float frame, float xRot, InteractionHand hand,
                               float attack, ItemStack stack, float height, PoseStack pose,
                               SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
