package com.pyding.trove.mc;

import net.minecraft.nbt.NBTTagList;

import java.util.Iterator;

public class ListTag implements Tag, Iterable<Tag> {
    public final NBTTagList raw;

    public ListTag() {
        this(new NBTTagList());
    }

    public ListTag(NBTTagList raw) {
        this.raw = raw;
    }

    public void add(CompoundTag tag) {
        raw.appendTag(tag.raw);
    }

    public int size() {
        return raw.tagCount();
    }

    public CompoundTag getCompound(int index) {
        return new CompoundTag(raw.getCompoundTagAt(index));
    }

    @Override
    public Iterator<Tag> iterator() {
        return java.util.stream.IntStream.range(0, size()).<Tag>mapToObj(this::getCompound).iterator();
    }
}
