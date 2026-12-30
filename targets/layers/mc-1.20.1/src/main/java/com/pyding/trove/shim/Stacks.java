package com.pyding.trove.shim;

import com.google.common.collect.Multimap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class Stacks {
    public record Modifier(double amount, AttributeModifier.Operation operation) {}

    public record Holder(Attribute value) {
        public boolean is(Attribute attribute) {
            return value == attribute;
        }

        public String path() {
            return String.valueOf(BuiltInRegistries.ATTRIBUTE.getKey(value));
        }
    }

    public record SlotGroup(EquipmentSlot slot) {
        public boolean test(EquipmentSlot other) {
            return slot == other;
        }
    }

    public record Entry(Holder attribute, Modifier modifier, SlotGroup slot) {}

    public record Attributes(List<Entry> modifiers) {}

    public static Attributes attributes(ItemStack stack) {
        List<Entry> entries = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            Multimap<Attribute, AttributeModifier> modifiers = stack.getAttributeModifiers(slot);
            modifiers.forEach((attribute, m) -> entries.add(new Entry(new Holder(attribute), new Modifier(m.getAmount(), m.getOperation()), new SlotGroup(slot))));
        }
        return new Attributes(entries);
    }

    private Stacks() {}
}
