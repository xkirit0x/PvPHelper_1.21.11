package de.pvphelper.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.pvphelper.Config;
import de.pvphelper.ItemScale;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemRendererMixin {
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
            + "Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;"
            + "Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
    private void pvphelper$extract(ItemEntity entity, ItemEntityRenderState state, float delta, CallbackInfo ci) {
        ((ItemScale) state).pvphelper$setScale(Config.scale(entity.getItem()));
    }

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void pvphelper$push(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                                CameraRenderState camera, CallbackInfo ci) {
        float scale = ((ItemScale) state).pvphelper$getScale();
        pose.pushPose();
        pose.scale(scale, scale, scale);
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void pvphelper$pop(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                               CameraRenderState camera, CallbackInfo ci) {
        pose.popPose();
    }
}
