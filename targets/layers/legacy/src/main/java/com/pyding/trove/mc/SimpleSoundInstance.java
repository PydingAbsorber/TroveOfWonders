package com.pyding.trove.mc;

public record SimpleSoundInstance(SoundEvent sound, float pitch, float volume) {
    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch, float volume) {
        return new SimpleSoundInstance(sound, pitch, volume);
    }
}
