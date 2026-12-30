package com.pyding.trove.mixin;

import com.pyding.trove.CommonEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public class MobConversionMixin {
    @Inject(method = "convertTo", at = @At("RETURN"))
    private void trove$converted(EntityType<?> type, boolean keepEquipment, CallbackInfoReturnable<Mob> info) {
        if (info.getReturnValue() != null) CommonEvents.onConversion((Mob) (Object) this, info.getReturnValue());
    }
}
