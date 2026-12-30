package com.pyding.trove.mixin;

import com.pyding.trove.CommonEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void trove$died(DamageSource source, CallbackInfo info) {
        if (!((LivingEntity) (Object) this).removed) CommonEvents.onDeath((LivingEntity) (Object) this);
    }
}
