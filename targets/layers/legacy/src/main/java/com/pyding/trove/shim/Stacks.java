package com.pyding.trove.shim;

import com.pyding.trove.mc.Attribute;
import com.pyding.trove.mc.AttributeModifier;
import com.pyding.trove.mc.EquipmentSlot;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.V;

import java.util.List;

public final class Stacks {
    public record Modifier(double amount, AttributeModifier.Operation operation) {}

    public record Holder(String path) {
        public boolean is(Attribute attribute) {
            return path.equals(attribute.path());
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
        return new Attributes(V.attributes(stack.raw()));
    }

    private Stacks() {}
}
