package de.pvphelper.mixin;

import de.pvphelper.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleMixin {
    // Partikel wird erzeugt und sofort entfernt (null würde bei Feuerwerk abstürzen)
    @Inject(method = "createParticle", at = @At("RETURN"))
    private void pvphelper$hide(ParticleOptions options, double x, double y, double z,
                                double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
        Particle particle = cir.getReturnValue();
        if (particle == null) return;
        ParticleType<?> type = options.getType();
        Config c = Config.INSTANCE;
        if ((c.hideTotem && type == ParticleTypes.TOTEM_OF_UNDYING)
                || (c.hideRocket && (type == ParticleTypes.FIREWORK || type == ParticleTypes.FLASH))
                || (c.hideMace && (type == ParticleTypes.DUST_PILLAR || type == ParticleTypes.GUST
                        || type == ParticleTypes.GUST_EMITTER_SMALL || type == ParticleTypes.GUST_EMITTER_LARGE))
                || (type == ParticleTypes.ENTITY_EFFECT && (isOwn(x, y, z) ? c.hideOwnEffects : c.hideOtherEffects))) {
            particle.remove();
        }
    }

    // Effekt-Partikel haben keinen Besitzer, deshalb zählt die Position
    private static boolean isOwn(double x, double y, double z) {
        var player = Minecraft.getInstance().player;
        return player != null && player.getBoundingBox().inflate(0.5).contains(x, y, z);
    }
}
