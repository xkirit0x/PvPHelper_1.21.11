package de.pvphelper.mixin;

import de.pvphelper.ItemScale;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemStateMixin implements ItemScale {
    @Unique private float pvphelper$scale = 1f;

    @Override
    public float pvphelper$getScale() {
        return pvphelper$scale;
    }

    @Override
    public void pvphelper$setScale(float scale) {
        pvphelper$scale = scale;
    }
}
