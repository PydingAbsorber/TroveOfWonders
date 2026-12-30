package com.pyding.trove.shim;

import com.pyding.trove.mc.EntityType;
import com.pyding.trove.old.V;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public final class BuiltInRegistries {
    public static final class Items {
        public Iterable<Item> all() {
            return V.items();
        }

        public ResourceLocation getKey(Item item) {
            return new ResourceLocation(V.id(item));
        }
    }

    public static final class Entities {
        public boolean containsKey(ResourceLocation id) {
            return V.knowsEntity(id.toString());
        }

        public EntityType get(ResourceLocation id) {
            return new EntityType(id.toString());
        }
    }

    public static final Items ITEM = new Items();
    public static final Entities ENTITY_TYPE = new Entities();

    private BuiltInRegistries() {}
}
