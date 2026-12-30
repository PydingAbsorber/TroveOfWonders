package com.pyding.trove.mc;

import net.minecraft.nbt.NBTTagCompound;

public class CompoundTag implements Tag {
    public final NBTTagCompound raw;

    public CompoundTag() {
        this(new NBTTagCompound());
    }

    public CompoundTag(NBTTagCompound raw) {
        this.raw = raw;
    }

    public boolean contains(String key) {
        return raw.hasKey(key);
    }

    public void remove(String key) {
        raw.removeTag(key);
    }

    public void put(String key, Tag value) {
        raw.setTag(key, value instanceof CompoundTag tag ? tag.raw : ((ListTag) value).raw);
    }

    public void putInt(String key, int value) {
        raw.setInteger(key, value);
    }

    public int getInt(String key) {
        return raw.getInteger(key);
    }

    public void putLong(String key, long value) {
        raw.setLong(key, value);
    }

    public long getLong(String key) {
        return raw.getLong(key);
    }

    public void putBoolean(String key, boolean value) {
        raw.setBoolean(key, value);
    }

    public boolean getBoolean(String key) {
        return raw.getBoolean(key);
    }

    public void putString(String key, String value) {
        raw.setString(key, value);
    }

    public String getString(String key) {
        return raw.getString(key);
    }

    public void putIntArray(String key, java.util.List<Integer> values) {
        raw.setIntArray(key, values.stream().mapToInt(Integer::intValue).toArray());
    }

    public int[] getIntArray(String key) {
        return raw.getIntArray(key);
    }

    public CompoundTag getCompound(String key) {
        return new CompoundTag(raw.getCompoundTag(key));
    }

    public ListTag getList(String key, int type) {
        return new ListTag(raw.getTagList(key, type));
    }
}
