package com.pyding.trove.mixin;

import com.pyding.trove.compat.TomsStorage;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Pseudo
@Mixin(targets = "com.tom.storagemod.inventory.MultiInventoryAccess", remap = false)
public abstract class MultiInventoryAccessMixin {
    @ModifyVariable(method = "pushStack", at = @At("HEAD"), argsOnly = true, require = 0)
    private ItemStack trove$bulkChestsFirst(ItemStack stack) {
        return TomsStorage.storeBulk(List.copyOf(((com.tom.storagemod.inventory.MultiInventoryAccess) (Object) this).getConnected()), stack);
    }
}
