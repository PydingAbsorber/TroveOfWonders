package com.pyding.trove.mc;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import net.minecraft.nbt.CompressedStreamTools;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

public class FriendlyByteBuf {
    public final ByteBuf raw;

    public FriendlyByteBuf(ByteBuf raw) {
        this.raw = raw;
    }

    public void writeVarInt(int value) {
        while ((value & -128) != 0) {
            raw.writeByte(value & 127 | 128);
            value >>>= 7;
        }
        raw.writeByte(value);
    }

    public int readVarInt() {
        int value = 0, shift = 0;
        byte part;
        do {
            part = raw.readByte();
            value |= (part & 127) << shift;
            shift += 7;
        } while ((part & 128) != 0 && shift < 35);
        return value;
    }

    public void writeLong(long value) {
        raw.writeLong(value);
    }

    public long readLong() {
        return raw.readLong();
    }

    public void writeFloat(float value) {
        raw.writeFloat(value);
    }

    public float readFloat() {
        return raw.readFloat();
    }

    public void writeBoolean(boolean value) {
        raw.writeBoolean(value);
    }

    public boolean readBoolean() {
        return raw.readBoolean();
    }

    public void writeUtf(String text) {
        byte[] bytes = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        writeVarInt(bytes.length);
        raw.writeBytes(bytes);
    }

    public String readUtf() {
        byte[] bytes = new byte[Math.min(readVarInt(), 32767)];
        raw.readBytes(bytes);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    public void writeBlockPos(BlockPos pos) {
        raw.writeInt(pos.getX());
        raw.writeInt(pos.getY());
        raw.writeInt(pos.getZ());
    }

    public BlockPos readBlockPos() {
        return new BlockPos(raw.readInt(), raw.readInt(), raw.readInt());
    }

    public void writeNbt(CompoundTag tag) {
        raw.writeBoolean(tag != null);
        if (tag == null) return;
        try {
            CompressedStreamTools.write(tag.raw, new ByteBufOutputStream(raw));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public CompoundTag readNbt() {
        if (!raw.readBoolean()) return null;
        try {
            return new CompoundTag(CompressedStreamTools.read(new DataInputStream(new ByteBufInputStream(raw))));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
