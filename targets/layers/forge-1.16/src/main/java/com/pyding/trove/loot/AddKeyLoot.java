package com.pyding.trove.loot;

import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

public class AddKeyLoot extends LootModifier {
    public AddKeyLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected List<ItemStack> doApply(List<ItemStack> loot, LootContext context) {
        return AddKeyModifier.INSTANCE.apply(context.getQueriedLootTableId(), new ObjectArrayList<>(loot), context);
    }

    public static class Serializer extends GlobalLootModifierSerializer<AddKeyLoot> {
        @Override
        public AddKeyLoot read(ResourceLocation id, JsonObject json, LootItemCondition[] conditions) {
            return new AddKeyLoot(conditions);
        }

        @Override
        public JsonObject write(AddKeyLoot instance) {
            return makeConditions(instance.conditions);
        }
    }
}
