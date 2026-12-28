package de.pvphelper.mixin;

import de.pvphelper.Config;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ScreenEffectRenderer.class)
public class TotemAnimationMixin {
    private static final String SCALE = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V";

    private static float pvphelper$apply(float value) {
        return Config.INSTANCE.totemPop ? value * Config.INSTANCE.popSize : 0f;
    }

    @ModifyArg(method = {"renderItemActivationAnimation"},
            at = @At(value = "INVOKE", target = SCALE), index = 0, require = 0)
    private float pvphelper$x(float value) {
        return pvphelper$apply(value);
    }

    @ModifyArg(method = {"renderItemActivationAnimation"},
            at = @At(value = "INVOKE", target = SCALE), index = 1, require = 0)
    private float pvphelper$y(float value) {
        return pvphelper$apply(value);
    }

    @ModifyArg(method = {"renderItemActivationAnimation"},
            at = @At(value = "INVOKE", target = SCALE), index = 2, require = 0)
    private float pvphelper$z(float value) {
        return pvphelper$apply(value);
    }
}
