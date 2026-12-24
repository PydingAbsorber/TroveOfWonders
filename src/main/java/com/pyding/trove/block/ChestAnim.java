package com.pyding.trove.block;

public enum ChestAnim {
    IDLE_CLOSED("idle_closed"),
    OPEN("open"),
    OPEN_FAST("open_fast"),
    IDLE_OPEN("idle_open"),
    CLOSE("close"),
    REWARD("reward"),
    ROLL_1("roll_1"), ROLL_2("roll_2"), ROLL_3("roll_3"), ROLL_4("roll_4"), ROLL_5("roll_5"), ROLL_6("roll_6");

    public final String key;

    ChestAnim(String key) {
        this.key = key;
    }

    public static ChestAnim roll(int pips) {
        return values()[ROLL_1.ordinal() + pips - 1];
    }

    public ChestAnim next() {
        return switch (this) {
            case OPEN, OPEN_FAST, REWARD -> IDLE_OPEN;
            case CLOSE -> IDLE_CLOSED;
            default -> this;
        };
    }
}
