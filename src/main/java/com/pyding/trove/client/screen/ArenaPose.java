package com.pyding.trove.client.screen;

import net.minecraft.util.Mth;

final class ArenaPose {
    static final int RIGHT_X = 0, RIGHT_Y = 1, RIGHT_Z = 2, LEFT_X = 3, LEFT_Y = 4, LEFT_Z = 5, RIGHT_LEG = 6, LEFT_LEG = 7, SPREAD = 8, LEAN = 9, TWIST = 10, HEAD_X = 11, HEAD_Y = 12,
            WRIST = 13, DROP = 14, TILT = 15, SPIN = 16, SIDE = 17, TUMBLE = 18, SIZE = 19;

    private static final float SWAY = 0.03F;

    final float[] values = new float[SIZE];
    boolean headless;
    private final float[] goal = new float[SIZE];
    private float last = -1;

    float get(int index) {
        return values[index];
    }

    void update(ArenaFight.Frame frame, ArenaFight.Style style, float time, float phase, float intro, int id) {
        float progress = frame.length() <= 0 ? 1 : Mth.clamp((time - frame.start()) / frame.length(), 0, 1), since = time - frame.start();
        ready(frame, style, time, phase, id);
        headless = frame.state() == ArenaFight.State.DEAD && frame.variant() == ArenaFight.BEHEADED;
        switch (frame.state()) {
            case READY -> {
                if (intro < 1) salute(intro, id);
            }
            case WINDUP -> attack(frame.move(), -1 + smooth(progress), style);
            case STRIKE -> attack(frame.move(), frame.move() == ArenaFight.Move.LEAP ? Mth.clamp(progress * 2.4F - 1.3F, 0, 1) : progress, style);
            case RECOVER -> attack(frame.move(), 1 + smooth(progress), style);
            case BLOCK -> block(style);
            case DODGE -> dodge(frame.variant(), progress);
            case STAGGER -> stagger(frame.variant(), progress);
            case KNOCKED -> knocked(since, frame.length());
            case DEAD -> dead(frame.variant(), since, frame.length() < 0.1F);
            case VICTORY -> victory(time, since);
        }
        float dt = last < 0 ? 1 : Math.max(0, time - last);
        last = time;
        float rate = intro < 1 ? 0.35F : 1 - (float) Math.exp(-dt * (frame.state() == ArenaFight.State.STRIKE ? 45 : 22));
        for (int i = 0; i < SIZE; i++) values[i] = i >= DROP ? goal[i] : values[i] + (goal[i] - values[i]) * rate;
    }

    private static float smooth(float t) {
        return t * t * (3 - 2 * t);
    }

    private void set(int first, float... angles) {
        System.arraycopy(angles, 0, goal, first, angles.length);
    }

    private void ready(ArenaFight.Frame frame, ArenaFight.Style style, float time, float phase, int id) {
        float breath = Mth.sin(time * 3 + id) * SWAY, run = Math.min(1, frame.speed() / 3.2F), step = Mth.cos(phase);
        boolean wounded = frame.health() < ArenaFight.WOUNDED && frame.state() != ArenaFight.State.VICTORY;
        set(RIGHT_X, -0.85F + breath + 0.25F * run * step, -0.1F, 0.12F);
        set(LEFT_X, -0.75F - breath - 0.3F * run * step, 0.35F, -0.1F);
        set(RIGHT_LEG, Mth.lerp(run, 0.3F, 0) + run * step * 0.95F, Mth.lerp(run, -0.3F, 0) - run * step * (wounded ? 0.4F : 0.95F));
        set(SPREAD, 0.09F, 0.1F + 0.16F * run, 0.25F - 0.1F * run, 0, -0.2F, 0.35F + breath);
        set(DROP, 0.03F + 0.04F * Math.abs(step) * run, 0, 0, 0, 0);
        if (style == ArenaFight.Style.SHIELD) set(LEFT_X, -0.95F, 0.45F, 0);
        if (style == ArenaFight.Style.RANGED) {
            set(RIGHT_X, -0.55F + breath, -0.35F, 0);
            set(LEFT_X, -0.6F + breath, 0.5F, 0);
            goal[WRIST] = 0;
        }
        if (!wounded) return;
        goal[LEAN] += 0.24F;
        goal[HEAD_X] += 0.15F;
        if (style == ArenaFight.Style.MELEE) set(LEFT_X, -0.75F, 0.95F, 0);
        goal[RIGHT_X] += 0.35F;
        goal[DROP] += 0.03F;
    }

    private void salute(float t, int id) {
        float up = Mth.clamp((t - 0.25F - id * 0.02F) * 6, 0, 1) * Mth.clamp((0.9F - t) * 8, 0, 1);
        goal[RIGHT_X] = Mth.lerp(up, goal[RIGHT_X], -2.8F + 0.12F * Mth.sin(t * 40 + id));
        goal[WRIST] = Mth.lerp(up, goal[WRIST], 1.2F);
        goal[LEAN] = Mth.lerp(up, goal[LEAN], -0.08F);
        goal[HEAD_X] = -0.25F * up;
    }

    private void swing(float t, float[] from, float[] to) {
        float k = t < 0 ? 0 : t > 1 ? 1 : 1 - (1 - t) * (1 - t);
        float weight = t < 0 ? 1 + t : t > 1 ? 2 - t : 1;
        int[] parts = {RIGHT_X, RIGHT_Y, RIGHT_Z, WRIST, TWIST, LEAN, RIGHT_LEG, LEFT_LEG};
        for (int i = 0; i < parts.length; i++) goal[parts[i]] = Mth.lerp(weight, goal[parts[i]], Mth.lerp(k, from[i], to[i]));
        goal[HEAD_Y] = 0;
    }

    private void attack(ArenaFight.Move move, float t, ArenaFight.Style style) {
        float strike = Mth.clamp(t, 0, 1), weight = t < 0 ? 1 + t : t > 1 ? 2 - t : 1;
        switch (move) {
            case SLASH -> swing(t, new float[]{-1.75F, 1.35F, 0, 1.15F, 0.75F, -0.05F, 0.45F, -0.35F}, new float[]{-1.15F, -1.15F, 0, 1.35F, -0.75F, 0.3F, 0.65F, -0.6F});
            case BACKHAND -> swing(t, new float[]{-1.35F, -1.2F, 0, 1.2F, -0.75F, 0.15F, 0.5F, -0.5F}, new float[]{-1.6F, 1.25F, 0, 1.3F, 0.7F, 0.1F, -0.45F, 0.5F});
            case OVERHEAD, LEAP -> {
                swing(t, new float[]{-3, -0.1F, 0, 0.35F, 0.2F, -0.35F, 0.4F, -0.5F}, new float[]{-0.75F, -0.25F, 0, 1.3F, -0.2F, 0.65F, 0.75F, -0.7F});
                if (style != ArenaFight.Style.SHIELD) set(LEFT_X, goal[RIGHT_X] + 0.1F, 0.45F * weight, 0);
            }
            case THRUST -> swing(t, new float[]{-0.75F, 0.85F, 0, 0.95F, 0.85F, 0.05F, 0.35F, -0.3F}, new float[]{-1.5F, -0.1F, 0, 1.5F, -0.6F, 0.4F, 0.85F, -0.95F});
            case SPIN -> {
                swing(t, new float[]{-1.45F, 1.3F, 0, 1.2F, 0.8F, 0.1F, 0.4F, -0.4F}, new float[]{-1.45F, 1.1F, 0, 1.45F, 0.2F, 0.15F, 0.35F, -0.35F});
                goal[SPIN] = t > 0 && t < 1 ? smooth(strike) * Mth.TWO_PI : 0;
            }
            case KICK -> {
                goal[RIGHT_LEG] = t < 0 ? Mth.lerp(1 + t, 0.3F, 0.7F) : Mth.lerp(weight, 0, Mth.lerp(strike, 0.7F, -1.75F));
                goal[LEAN] = Mth.lerp(weight, 0.1F, -0.4F * strike);
                set(LEFT_X, -1.1F, -0.5F * weight, 0);
            }
            case BASH -> {
                set(LEFT_X, Mth.lerp(weight, -0.95F, -1.55F), Mth.lerp(strike, 0.9F, 0.1F), 0);
                goal[TWIST] = Mth.lerp(strike, -0.4F, 0.75F) * weight;
                goal[LEAN] = 0.35F * strike * weight;
                goal[LEFT_LEG] = -0.75F * strike * weight;
            }
            case SHOOT -> {
                float draw = t < 0 ? Math.min(1, (1 + t) * 3) : weight;
                goal[RIGHT_X] = Mth.lerp(draw, goal[RIGHT_X], -1.57F + (t > 0 && t < 1 ? -0.12F : 0));
                goal[RIGHT_Y] = Mth.lerp(draw, goal[RIGHT_Y], -0.1F);
                goal[LEFT_X] = Mth.lerp(draw, goal[LEFT_X], -1.57F);
                goal[LEFT_Y] = Mth.lerp(draw, goal[LEFT_Y], 0.5F);
                goal[TWIST] = 0;
                goal[HEAD_Y] = 0;
                goal[LEAN] = 0;
            }
        }
    }

    private void block(ArenaFight.Style style) {
        if (style == ArenaFight.Style.SHIELD) set(LEFT_X, -1.35F, 0.55F, 0);
        else set(RIGHT_X, -1.75F, -0.85F, 0.1F);
        set(LEAN, -0.08F, style == ArenaFight.Style.SHIELD ? 0.45F : -0.15F, 0.15F, 0, -0.45F);
        goal[DROP] += 0.05F;
        goal[RIGHT_LEG] = 0.5F;
        goal[LEFT_LEG] = -0.45F;
    }

    private void dodge(int variant, float t) {
        if (variant == ArenaFight.HOP) {
            goal[LEAN] = -0.2F;
            goal[DROP] = -0.35F * Mth.sin(t * Mth.PI);
            goal[RIGHT_LEG] = -0.5F;
            goal[LEFT_LEG] = 0.35F;
            return;
        }
        float tuck = Mth.sin(t * Mth.PI);
        goal[TUMBLE] = smooth(t) * Mth.TWO_PI;
        goal[DROP] = 0.38F * tuck;
        goal[RIGHT_LEG] = goal[LEFT_LEG] = -1.7F * tuck;
        goal[LEAN] = 0.95F * tuck;
        goal[HEAD_X] = 0.7F * tuck;
        set(RIGHT_X, -1.4F, -0.3F, 0);
        set(LEFT_X, -1.4F, 0.3F, 0);
    }

    private void stagger(int variant, float t) {
        float k = 1 - t * t, side = variant == 0 ? 1 : -1;
        goal[LEAN] = -0.45F * k;
        goal[TWIST] = 0.65F * side * k;
        goal[HEAD_X] = -0.5F * k;
        goal[HEAD_Y] = 0.5F * side * k;
        set(RIGHT_X, -0.6F * k, 0.6F, 0.9F * k);
        set(LEFT_X, -0.8F * k, -0.5F, -1 * k);
        goal[SIDE] = 0.12F * side * k;
    }

    private void lie(float fall) {
        goal[TILT] = Mth.HALF_PI * fall;
        goal[LEAN] = 0;
        goal[TWIST] = 0;
        goal[RIGHT_LEG] = -0.25F * fall;
        goal[LEFT_LEG] = -0.05F;
        goal[SPREAD] = 0.18F;
        goal[DROP] = -0.14F * fall;
        goal[WRIST] = 1.2F * fall;
        set(RIGHT_X, -0.1F, 0, 1.35F * fall);
        set(LEFT_X, -0.1F, 0, -1.1F * fall);
    }

    private static float bounce(float t) {
        if (t >= 1.35F) return 1;
        return t < 1 ? t * t : 1 - 0.09F * Mth.sin((t - 1) / 0.35F * Mth.PI);
    }

    private void knocked(float since, float length) {
        float rise = smooth(Mth.clamp((since - length + 0.45F) / 0.45F, 0, 1));
        lie(bounce(since / 0.32F) * (1 - rise));
        if (rise <= 0) return;
        goal[LEAN] = 0.7F * Mth.sin(rise * Mth.PI);
        goal[DROP] += 0.3F * Mth.sin(rise * Mth.PI);
        goal[RIGHT_LEG] = -1.1F * Mth.sin(rise * Mth.PI);
    }

    private void kneel(float t) {
        goal[DROP] = 0.62F * t;
        goal[RIGHT_LEG] = goal[LEFT_LEG] = 1.5F * t;
        goal[LEAN] = 0.3F * t;
        goal[HEAD_X] = 0.7F * t;
        goal[TWIST] = 0;
        goal[WRIST] = 0.8F;
        set(RIGHT_X, -0.15F, 0, 0.15F);
        set(LEFT_X, -0.7F, 0.9F, 0);
    }

    private void prone(float t) {
        goal[TILT] = -Mth.HALF_PI * t;
        goal[LEAN] = Mth.lerp(t, goal[LEAN], 0);
        goal[DROP] = Mth.lerp(t, goal[DROP], -0.14F);
        goal[RIGHT_LEG] = Mth.lerp(t, goal[RIGHT_LEG], 0.05F);
        goal[LEFT_LEG] = Mth.lerp(t, goal[LEFT_LEG], 0.12F);
        goal[RIGHT_X] = Mth.lerp(t, goal[RIGHT_X], -2.7F);
        goal[RIGHT_Z] = Mth.lerp(t, goal[RIGHT_Z], 0.5F);
        goal[LEFT_X] = Mth.lerp(t, goal[LEFT_X], -0.2F);
        goal[LEFT_Z] = Mth.lerp(t, goal[LEFT_Z], -0.7F);
        goal[HEAD_Y] = 0.9F * t;
    }

    private void dead(int variant, float since, boolean lying) {
        if (lying) {
            lie(1);
            return;
        }
        switch (variant) {
            case ArenaFight.FALL_FORWARD -> prone(bounce(since / 0.5F));
            case ArenaFight.KNEEL, ArenaFight.BEHEADED -> {
                float still = variant == ArenaFight.BEHEADED ? 0.35F : 0;
                kneel(bounce(Mth.clamp((since - still) / 0.3F, 0, 2)));
                if (since > still + 0.95F) prone(bounce((since - still - 0.95F) / 0.45F));
            }
            case ArenaFight.TWIST -> {
                float fall = bounce(since / 0.6F);
                lie(fall);
                goal[SPIN] = 4 * Math.min(1, since / 0.6F);
            }
            default -> lie(bounce(since / 0.42F));
        }
    }

    private void victory(float time, float since) {
        float up = smooth(Mth.clamp(since * 2.5F, 0, 1)), pump = Mth.sin(time * 7);
        set(RIGHT_X, Mth.lerp(up, -0.85F, -2.95F + 0.18F * pump), 0, 0.15F);
        set(LEFT_X, Mth.lerp(up, -0.75F, -2.2F - 0.25F * pump), 0, -0.45F);
        set(SPREAD, 0.13F, -0.12F, 0, -0.35F, 0.15F * Mth.sin(time * 2), 1.25F);
        goal[RIGHT_LEG] = 0.08F;
        goal[LEFT_LEG] = -0.08F;
        goal[DROP] = -0.09F * Math.abs(Mth.sin(time * 3.5F)) * up;
    }
}
