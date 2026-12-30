package com.pyding.trove.mc;

import com.pyding.trove.old.V;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;

public final class ItemStack {
    public static final ItemStack EMPTY = new ItemStack(V.NOTHING);
    private final net.minecraft.item.ItemStack raw;

    private ItemStack(net.minecraft.item.ItemStack raw) {
        this.raw = raw;
    }

    public ItemStack(Item item) {
        this(item, 1);
    }

    public ItemStack(Item item, int count) {
        this(item, count, 0);
    }

    public ItemStack(Item item, int count, int meta) {
        this(new net.minecraft.item.ItemStack(item, count, meta));
    }

    public static ItemStack of(net.minecraft.item.ItemStack raw) {
        return V.isEmpty(raw) ? EMPTY : new ItemStack(raw);
    }

    public static ItemStack of(CompoundTag tag) {
        return of(V.load(tag.raw));
    }

    public net.minecraft.item.ItemStack raw() {
        return isEmpty() ? V.NOTHING : raw;
    }

    public boolean isEmpty() {
        return V.isEmpty(raw);
    }

    public Item getItem() {
        return isEmpty() ? null : raw.getItem();
    }

    public int getMeta() {
        return isEmpty() ? 0 : raw.getItemDamage();
    }

    public int getCount() {
        return isEmpty() ? 0 : V.count(raw);
    }

    public void setCount(int count) {
        if (raw != null) V.setCount(raw, count);
    }

    public void shrink(int amount) {
        setCount(getCount() - amount);
    }

    public ItemStack copy() {
        return isEmpty() ? EMPTY : new ItemStack(raw.copy());
    }

    public int getMaxStackSize() {
        return isEmpty() ? 64 : raw.getMaxStackSize();
    }

    public int getMaxDamage() {
        return isEmpty() ? 0 : raw.getMaxDamage();
    }

    public boolean isEnchanted() {
        return !isEmpty() && raw.isItemEnchanted();
    }

    public Rarity getRarity() {
        return Rarity.values()[raw.getRarity().ordinal()];
    }

    public Component getHoverName() {
        return new TextComponent(isEmpty() ? "" : raw.getDisplayName());
    }

    public boolean hasTag() {
        return !isEmpty() && raw.getTagCompound() != null;
    }

    public CompoundTag getTag() {
        return new CompoundTag(raw.getTagCompound());
    }

    public CompoundTag getOrCreateTag() {
        if (raw.getTagCompound() == null) raw.setTagCompound(new NBTTagCompound());
        return getTag();
    }

    public CompoundTag save(CompoundTag tag) {
        if (!isEmpty()) raw.writeToNBT(tag.raw);
        return tag;
    }

    @Override
    public String toString() {
        return String.valueOf(raw);
    }
}
