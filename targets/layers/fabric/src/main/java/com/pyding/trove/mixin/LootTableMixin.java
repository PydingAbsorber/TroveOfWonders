package com.pyding.trove.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pyding.trove.loot.AddKeyModifier;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(LootTable.class)
public class LootTableMixin {
    @WrapOperation(method = {"getRandomItems*", "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootParams;Ljava/util/function/Consumer;)V"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"))
    private void trove$addKeys(LootTable table, LootContext context, Consumer<ItemStack> out, Operation<Void> original) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        original.call(table, context, (Consumer<ItemStack>) loot::add);
        ResourceLocation id = context.getLevel().getServer().reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE).getKey(table);
        (id == null ? loot : AddKeyModifier.INSTANCE.apply(id, loot, context)).forEach(out);
    }
}
