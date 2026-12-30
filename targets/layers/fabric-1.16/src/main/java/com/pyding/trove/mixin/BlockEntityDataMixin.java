package com.pyding.trove.mixin;

import com.pyding.trove.shim.DataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntity.class)
public class BlockEntityDataMixin implements DataHolder {
    @Unique
    private CompoundTag trove$data;

    @Override
    public CompoundTag trove$data() {
        if (trove$data == null) trove$data = new CompoundTag();
        return trove$data;
    }

    @Override
    public boolean trove$hasData() {
        return trove$data != null && !trove$data.isEmpty();
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void trove$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> info) {
        if (trove$hasData()) tag.put("TroveData", trove$data.copy());
    }

    @Inject(method = "load", at = @At("HEAD"))
    private void trove$load(BlockState state, CompoundTag tag, CallbackInfo info) {
        if (tag.contains("TroveData")) trove$data = tag.getCompound("TroveData").copy();
    }
}
