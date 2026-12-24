package com.pyding.trove.client.screen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

final class ArenaFight {
    static final float RADIUS = 7.2F, HEALTH = 100, WOUNDED = 32;

    private static final float STEP = 1 / 60F, AFTERMATH = 9, LIMIT = 32;
    private static final float BODY = 0.38F, SWORD_RANGE = 1.95F, ARROW_SPEED = 17, SPIKES = 4.2F;
    private static final int ATTEMPTS = 500, PATIENCE = 90;

    enum Style {MELEE, RANGED, SHIELD}

    enum State {READY, WINDUP, STRIKE, RECOVER, BLOCK, DODGE, STAGGER, KNOCKED, DEAD, VICTORY}

    enum Move {
        SLASH(0.28F, 0.17F, 0.28F, 2.25F, 1.1F, 12, 2.2F), BACKHAND(0.17F, 0.16F, 0.3F, 2.25F, 1.1F, 11, 2.2F), OVERHEAD(0.46F, 0.16F, 0.42F, 2.3F, 0.6F, 21, 2.6F),
        THRUST(0.3F, 0.13F, 0.34F, 2.7F, 0.4F, 15, 2.8F), SPIN(0.34F, 0.36F, 0.45F, 2.35F, Mth.PI, 14, 3.4F), KICK(0.2F, 0.15F, 0.32F, 1.7F, 0.6F, 5, 7.5F),
        LEAP(0.36F, 0.42F, 0.5F, 2.1F, 0.9F, 24, 5.5F), SHOOT(0.7F, 0.12F, 0.32F, 12, 0.5F, 15, 2.4F), BASH(0.2F, 0.15F, 0.3F, 1.8F, 0.7F, 7, 7);

        final float windup, strike, recover, reach, arc, damage, knock;

        Move(float windup, float strike, float recover, float reach, float arc, float damage, float knock) {
            this.windup = windup;
            this.strike = strike;
            this.recover = recover;
            this.reach = reach;
            this.arc = arc;
            this.damage = damage;
            this.knock = knock;
        }

        boolean heavy() {
            return this == OVERHEAD || this == LEAP;
        }
    }

    enum Kind {SWING, HIT, CRITICAL, BLOCK, PARRY, SHOT, MISSED_ARROW, WALL, FALL, DODGE, DEATH}

    static final int FALL_BACK = 0, FALL_FORWARD = 1, KNEEL = 2, TWIST = 3, BEHEADED = 4;
    static final int ROLL = 0, HOP = 1;

    record Frame(float x, float y, float z, float yaw, float health, float phase, float speed, State state, float start, float length, Move move, int variant, float hurt) {}

    record Event(Kind kind, float time, float x, float y, float z, float dx, float dz, int actor, int victim) {}

    record Arrow(float start, float end, float x0, float y0, float z0, float x1, float y1, float z1) {}

    private static final class Fighter {
        final int id;
        final Style style;
        float x, y, z, vx, vz, yaw, health = HEALTH, phase, start, length, hurt, cooldown, think, strafe, reactAt = -1;
        int variant, combo;
        boolean landed, dodges;
        State state = State.READY;
        Move move = Move.SLASH;
        Fighter target, grudge;

        Fighter(int id, Style style) {
            this.id = id;
            this.style = style;
        }

        boolean alive() {
            return state != State.DEAD;
        }

        float distance(Fighter other) {
            return Mth.sqrt(Mth.square(other.x - x) + Mth.square(other.z - z));
        }

        float angle(Fighter other) {
            return (float) Mth.atan2(other.x - x, other.z - z);
        }

        boolean faces(Fighter other, float arc) {
            return Math.abs(turn(yaw, angle(other))) <= arc;
        }
    }

    private record Shot(Arrow arrow, Fighter shooter, @Nullable Fighter victim) {}

    final List<Event> events = new ArrayList<>();
    final List<Arrow> arrows = new ArrayList<>();
    int winner = -1;
    float end, duel;

    private final RandomSource random;
    private final int favourite;
    private final Fighter[] fighters;
    private final List<Frame[]> frames = new ArrayList<>();
    private final List<Shot> shots = new ArrayList<>();
    private float time;

    private ArenaFight(long seed, Style[] styles, int favourite) {
        this.random = RandomSource.create(seed);
        this.favourite = favourite;
        fighters = new Fighter[styles.length];
        for (int i = 0; i < styles.length; i++) {
            Fighter f = fighters[i] = new Fighter(i, styles[i]);
            float angle = Mth.TWO_PI * (i + 0.5F) / styles.length;
            f.x = Mth.sin(angle) * (RADIUS - 1.6F);
            f.z = Mth.cos(angle) * (RADIUS - 1.6F);
            f.yaw = angle + Mth.PI;
            f.strafe = random.nextBoolean() ? 1 : -1;
            f.cooldown = random.nextFloat() * 0.5F;
        }
    }

    static ArenaFight choose(long seed, Style[] styles, int winner) {
        RandomSource seeds = RandomSource.create(seed);
        ArenaFight best = null;
        long deadline = System.currentTimeMillis() + PATIENCE;
        for (int i = 0; i < ATTEMPTS; i++) {
            ArenaFight fight = new ArenaFight(seeds.nextLong(), styles, -1);
            fight.run();
            if (best != null && System.currentTimeMillis() > deadline) break;
            if (fight.winner != winner) continue;
            if (best == null || fight.dullness() < best.dullness()) best = fight;
            if (best.dullness() == 0) break;
        }
        if (best != null && best.end < LIMIT) return best;
        ArenaFight fight = new ArenaFight(seed, styles, winner);
        fight.run();
        return fight;
    }

    private float dullness() {
        float first = events.stream().filter(e -> e.kind == Kind.DEATH).map(Event::time).findFirst().orElse(0F);
        return Math.max(0, 15 - end) + Math.max(0, end - 23) * 2 + Math.max(0, 2.5F - first) + Math.max(0, 3 - (end - duel)) * 2 + Math.max(0, end - duel - 9)
                + Math.max(0, fighters[winner].health - 50) * 0.1F;
    }

    Frame frame(int fighter, float at) {
        return frames.get(Mth.clamp((int) (at / STEP), 0, frames.size() - 1))[fighter];
    }

    Frame next(int fighter, float at) {
        return frames.get(Mth.clamp((int) (at / STEP) + 1, 0, frames.size() - 1))[fighter];
    }

    static float blend(float at) {
        return Mth.frac(at / STEP);
    }

    static float turn(float from, float to) {
        return Mth.positiveModulo(to - from + Mth.PI, Mth.TWO_PI) - Mth.PI;
    }

    private void run() {
        record();
        while (time < LIMIT && (winner < 0 || time < end + AFTERMATH)) {
            time += STEP;
            for (Fighter f : fighters) {
                f.hurt = Math.max(0, f.hurt - STEP);
                if (f.alive()) act(f);
            }
            fly();
            for (Fighter f : fighters) move(f);
            separate();
            record();
            if (winner >= 0) continue;
            List<Fighter> left = Arrays.stream(fighters).filter(Fighter::alive).toList();
            if (left.size() == 2 && duel == 0) duel = time;
            if (left.size() > 1) continue;
            winner = left.getFirst().id;
            end = time;
        }
        if (winner >= 0) return;
        Fighter last = favourite >= 0 ? fighters[favourite] : Arrays.stream(fighters).filter(Fighter::alive).max(Comparator.comparingDouble(f -> f.health)).orElseThrow();
        for (Fighter f : fighters) if (f != last && f.alive()) die(f, last, FALL_BACK);
        winner = last.id;
        end = time;
        record();
    }

    private void record() {
        Frame[] frame = new Frame[fighters.length];
        for (int i = 0; i < frame.length; i++) {
            Fighter f = fighters[i];
            frame[i] = new Frame(f.x, f.y, f.z, f.yaw, f.health, f.phase, Mth.sqrt(f.vx * f.vx + f.vz * f.vz), f.state, f.start, f.length, f.move, f.variant, f.hurt);
        }
        frames.add(frame);
    }

    private void event(Kind kind, Fighter at, float height, float dx, float dz, Fighter actor, @Nullable Fighter victim) {
        events.add(new Event(kind, time, at.x, at.y + height, at.z, dx, dz, actor.id, victim == null ? -1 : victim.id));
    }

    private void enter(Fighter f, State state, float length) {
        f.state = state;
        f.start = time;
        f.length = length;
        f.landed = false;
        if (state != State.STRIKE) f.y = 0;
    }

    private float between(float min, float max) {
        return min + random.nextFloat() * (max - min);
    }

    private void act(Fighter f) {
        f.cooldown -= STEP;
        f.think -= STEP;
        float progress = f.length <= 0 ? 1 : (time - f.start) / f.length;
        if (winner >= 0) {
            if (f.state != State.VICTORY && time > end + 0.8F && progress >= 1) enter(f, State.VICTORY, AFTERMATH);
            else if (f.state == State.READY || progress >= 1 && f.state != State.VICTORY) enter(f, State.READY, 0);
            f.vx *= 0.85F;
            f.vz *= 0.85F;
            return;
        }
        if (f.target == null || !f.target.alive() || f.think <= 0) aim(f);
        switch (f.state) {
            case READY -> roam(f);
            case WINDUP -> {
                face(f, 7);
                if (f.move != Move.SHOOT && f.distance(f.target) > 1.5F) push(f, f.yaw, 9 * STEP);
                if (progress >= 1) strike(f);
            }
            case STRIKE -> {
                if (f.move == Move.LEAP) f.y = 1.5F * Mth.sin(Math.min(1, progress) * Mth.PI);
                if (!f.landed && progress >= (f.move == Move.LEAP ? 0.85F : 0.4F)) {
                    f.landed = true;
                    if (f.move != Move.SHOOT) land(f);
                    if (f.state != State.STRIKE) return;
                }
                if (progress < 1) return;
                f.y = 0;
                if (f.combo > 0 && f.distance(f.target) < 2.7F) {
                    f.combo--;
                    windup(f, f.combo > 0 ? Move.BACKHAND : random.nextInt(3) == 0 ? Move.SPIN : random.nextBoolean() ? Move.OVERHEAD : Move.THRUST);
                } else {
                    enter(f, State.RECOVER, f.move.recover);
                }
            }
            case RECOVER, STAGGER, BLOCK, DODGE, KNOCKED -> {
                if (f.state == State.BLOCK) face(f, 6);
                if (progress < 1) return;
                f.cooldown = f.state == State.BLOCK ? 0 : between(0.05F, wounded(f) ? 0.7F : 0.5F);
                enter(f, State.READY, 0);
            }
            default -> {}
        }
    }

    private static boolean wounded(Fighter f) {
        return f.health < WOUNDED;
    }

    private void aim(Fighter f) {
        f.think = between(0.7F, 1.8F);
        float best = Float.MAX_VALUE;
        for (Fighter other : fighters) {
            if (other == f || !other.alive()) continue;
            float score = f.distance(other) + random.nextFloat() * 2 - (other == f.grudge ? 1.6F : 0) - (other.state == State.KNOCKED ? 1 : 0) - (wounded(other) ? 0.8F : 0);
            for (Fighter rival : fighters) if (rival != f && rival.alive() && rival.target == other) score += 1.7F;
            if (score >= best) continue;
            best = score;
            f.target = other;
        }
    }

    private void face(Fighter f, float speed) {
        float turn = turn(f.yaw, f.angle(f.target));
        f.yaw += Mth.clamp(turn, -speed * STEP, speed * STEP);
    }

    private static void push(Fighter f, float angle, float force) {
        f.vx += Mth.sin(angle) * force;
        f.vz += Mth.cos(angle) * force;
    }

    private void roam(Fighter f) {
        if (f.reactAt >= 0 && time >= f.reactAt) {
            f.reactAt = -1;
            if (f.dodges) dodge(f);
            else enter(f, State.BLOCK, between(0.35F, 0.7F));
            return;
        }
        face(f, 8);
        float distance = f.distance(f.target), ahead = f.angle(f.target), pace = wounded(f) ? 0.62F : 1;
        boolean archer = f.style == Style.RANGED;
        float forward, side = 0;
        if (archer) {
            forward = distance > 7 ? 2.6F : distance < 3.4F ? -2.7F : 0;
            side = 1.2F * f.strafe;
        } else {
            forward = distance > 4 ? 4.3F : distance > SWORD_RANGE ? 3 : distance < 1.3F ? -1.6F : 0;
            if (f.cooldown > 0 && distance < 3.2F) {
                forward *= 0.35F;
                side = 1.7F * f.strafe;
            }
        }
        if (random.nextInt(90) == 0) f.strafe = -f.strafe;
        float wantX = (Mth.sin(ahead) * forward + Mth.cos(ahead) * side) * pace, wantZ = (Mth.cos(ahead) * forward - Mth.sin(ahead) * side) * pace;
        float edge = Mth.sqrt(f.x * f.x + f.z * f.z);
        if (edge > RADIUS - 1.2F) {
            wantX -= f.x / edge * 2.4F;
            wantZ -= f.z / edge * 2.4F;
        }
        f.vx += (wantX - f.vx) * 0.16F;
        f.vz += (wantZ - f.vz) * 0.16F;
        if (f.cooldown > 0 || !f.faces(f.target, 0.5F)) return;
        if (archer && distance > 2.2F) windup(f, Move.SHOOT);
        else if (archer && distance < 1.7F) windup(f, Move.KICK);
        else if (!archer && distance < 2.2F) windup(f, melee(f));
        else if (!archer && distance > 3 && distance < 4.8F && random.nextInt(70) == 0) windup(f, Move.LEAP);
    }

    private Move melee(Fighter f) {
        int roll = random.nextInt(100);
        f.combo = 0;
        if (f.target.state == State.KNOCKED) return roll < 60 ? Move.OVERHEAD : Move.THRUST;
        if (f.style == Style.SHIELD && roll < 22) return Move.BASH;
        if (roll < 34) {
            f.combo = 1 + random.nextInt(2);
            return Move.SLASH;
        }
        if (roll < 48) return Move.SLASH;
        if (roll < 58) return Move.BACKHAND;
        if (roll < 71) return Move.OVERHEAD;
        if (roll < 84) return Move.THRUST;
        return roll < 91 ? Move.SPIN : Move.KICK;
    }

    private void windup(Fighter f, Move move) {
        f.move = move;
        enter(f, State.WINDUP, move.windup * between(0.9F, 1.2F) * (wounded(f) ? 1.15F : 1));
        Fighter victim = f.target;
        if (victim.state != State.READY && victim.state != State.RECOVER || !victim.faces(f, 1.6F)) return;
        float block = victim.style == Style.SHIELD ? 0.5F : victim.style == Style.RANGED ? 0.05F : 0.24F, dodge = wounded(victim) ? 0.1F : victim.style == Style.RANGED ? 0.35F : 0.2F;
        float roll = random.nextFloat();
        if (roll > block + dodge) return;
        victim.dodges = roll > block;
        victim.reactAt = time + f.length * between(0.65F, 1.15F);
    }

    private void dodge(Fighter f) {
        enter(f, State.DODGE, 0.5F);
        f.variant = random.nextInt(3) == 0 ? HOP : ROLL;
        float away = f.variant == HOP ? f.yaw + Mth.PI : f.yaw + f.strafe * between(1.1F, 2);
        f.vx = f.vz = 0;
        push(f, away, 7);
        if (f.variant == ROLL) f.yaw = away;
        event(Kind.DODGE, f, 0.1F, 0, 0, f, null);
    }

    private void strike(Fighter f) {
        enter(f, State.STRIKE, f.move.strike);
        event(f.move == Move.SHOOT ? Kind.SHOT : Kind.SWING, f, 1.2F, Mth.sin(f.yaw), Mth.cos(f.yaw), f, f.target);
        if (f.move == Move.SHOOT) shoot(f);
        else if (f.move == Move.LEAP) push(f, f.yaw, Mth.clamp((f.distance(f.target) - 1.1F) / f.move.strike, 2, 10));
        else if (f.move == Move.THRUST) push(f, f.yaw, 3.4F);
        else push(f, f.yaw, 1.4F);
    }

    private void shoot(Fighter f) {
        float yaw = f.angle(f.target) + (float) random.nextGaussian() * 0.05F, dx = Mth.sin(yaw), dz = Mth.cos(yaw), reach = f.distance(f.target) + 4;
        Fighter victim = null;
        float hit = reach;
        for (Fighter other : fighters) {
            if (other == f || !other.alive() || other.state == State.KNOCKED) continue;
            float along = (other.x - f.x) * dx + (other.z - f.z) * dz, aside = Math.abs((other.x - f.x) * dz - (other.z - f.z) * dx);
            if (along <= 0 || along >= hit || aside > BODY) continue;
            hit = along;
            victim = other;
        }
        while (hit > 1 && Mth.square(f.x + dx * hit) + Mth.square(f.z + dz * hit) > Mth.square(RADIUS + 0.4F)) hit -= 0.2F;
        Arrow arrow = new Arrow(time, time + hit / ARROW_SPEED, f.x + dx * 0.5F, 1.35F, f.z + dz * 0.5F, f.x + dx * hit, victim == null ? 0.1F : 1.15F, f.z + dz * hit);
        arrows.add(arrow);
        shots.add(new Shot(arrow, f, victim));
    }

    private void fly() {
        for (int i = shots.size() - 1; i >= 0; i--) {
            Shot shot = shots.get(i);
            if (time < shot.arrow.end) continue;
            shots.remove(i);
            Fighter victim = shot.victim;
            Arrow a = shot.arrow;
            if (winner < 0 && victim != null && victim.alive() && Mth.square(victim.x - a.x1) + Mth.square(victim.z - a.z1) < 0.8F) hit(shot.shooter, victim, Move.SHOOT);
            else events.add(new Event(Kind.MISSED_ARROW, time, a.x1, 0.1F, a.z1, 0, 0, shot.shooter.id, -1));
        }
    }

    private void land(Fighter f) {
        if (f.move == Move.LEAP) event(Kind.FALL, f, 0, 0, 0, f, null);
        for (Fighter other : fighters) {
            if (other == f || !other.alive() || f.distance(other) > f.move.reach || !f.faces(other, f.move.arc)) continue;
            if (other != f.target && f.move.arc < 1) continue;
            hit(f, other, f.move);
            if (f.state != State.STRIKE) return;
        }
    }

    private void hit(Fighter f, Fighter victim, Move move) {
        float angle = f.angle(victim), dx = Mth.sin(angle), dz = Mth.cos(angle), since = time - victim.start;
        if (victim.state == State.DODGE && since < 0.4F || victim.state == State.KNOCKED && since < 0.45F) return;
        float power = move.damage * between(0.8F, 1.25F) * (1 + Math.max(0, time - 7) * 0.05F);
        boolean guarded = victim.state == State.BLOCK && victim.faces(f, 1.3F), critical = random.nextInt(9) == 0;
        if (guarded) {
            boolean broken = move.heavy() && victim.style != Style.SHIELD && random.nextInt(5) < 2;
            if (!broken) {
                boolean parry = since < 0.16F && move != Move.SHOOT;
                event(parry ? Kind.PARRY : Kind.BLOCK, victim, 1.2F, -dx, -dz, f, victim);
                push(victim, angle, move.knock * (parry ? 0.2F : 0.7F));
                if (!parry) return;
                enter(f, State.STAGGER, 0.65F);
                push(f, angle, -3.5F);
                enter(victim, State.READY, 0);
                victim.cooldown = 0;
                victim.target = f;
                return;
            }
            power *= 0.5F;
        }
        if (critical) power *= 1.7F;
        victim.health -= power;
        if (victim.id == favourite) victim.health = Math.max(4, victim.health);
        victim.hurt = 0.28F;
        victim.grudge = f;
        victim.reactAt = -1;
        push(victim, angle, move.knock * between(0.9F, 1.3F));
        event(critical || move.heavy() ? Kind.CRITICAL : Kind.HIT, victim, victim.state == State.KNOCKED ? 0.3F : between(0.9F, 1.5F), dx, dz, f, victim);
        if (victim.health <= 0) {
            die(victim, f, end(victim, f, move, critical));
        } else if (victim.state != State.KNOCKED) {
            boolean floored = move == Move.LEAP || move.knock > 6 && random.nextInt(5) < 2 || critical && random.nextInt(3) == 0;
            if (floored) {
                victim.yaw = angle + Mth.PI;
                enter(victim, State.KNOCKED, between(1.15F, 1.5F));
                event(Kind.FALL, victim, 0, 0, 0, victim, null);
            } else if (guarded || critical || move.heavy() || victim.state != State.STRIKE && random.nextInt(5) < 3) {
                victim.variant = random.nextInt(2);
                enter(victim, State.STAGGER, between(0.25F, 0.45F));
            }
        }
    }

    private int end(Fighter victim, Fighter killer, Move move, boolean critical) {
        if (victim.state == State.KNOCKED) return FALL_BACK;
        boolean front = victim.faces(killer, 1.6F);
        if ((move == Move.SLASH || move == Move.BACKHAND || move == Move.SPIN) && (critical || random.nextInt(4) == 0)) return BEHEADED;
        if (move.knock > 5) return front ? FALL_BACK : FALL_FORWARD;
        int roll = random.nextInt(3);
        return roll == 0 ? KNEEL : roll == 1 ? TWIST : front ? FALL_BACK : FALL_FORWARD;
    }

    private void die(Fighter f, Fighter killer, int variant) {
        if (Arrays.stream(fighters).filter(Fighter::alive).count() == 1) {
            f.health = 1;
            return;
        }
        boolean lying = f.state == State.KNOCKED;
        f.health = 0;
        f.variant = variant;
        float angle = killer.angle(f);
        enter(f, State.DEAD, lying ? 0.01F : 1);
        event(Kind.DEATH, f, 1.3F, Mth.sin(angle), Mth.cos(angle), killer, f);
        killer.think = Math.min(killer.think, 0.3F);
    }

    private void move(Fighter f) {
        float drag = f.state == State.STRIKE && f.move == Move.LEAP ? 1 : f.state == State.READY ? 0.99F : f.state == State.DODGE ? 0.96F : 0.9F;
        f.x += f.vx * STEP;
        f.z += f.vz * STEP;
        f.vx *= drag;
        f.vz *= drag;
        float forward = f.vx * Mth.sin(f.yaw) + f.vz * Mth.cos(f.yaw), speed = Mth.sqrt(f.vx * f.vx + f.vz * f.vz);
        f.phase += STEP * 2.9F * (forward < -0.2F ? -speed : speed);
        float edge = Mth.sqrt(f.x * f.x + f.z * f.z), limit = f.alive() && f.state != State.KNOCKED ? RADIUS : RADIUS - 0.7F;
        if (edge <= limit) return;
        float nx = f.x / edge, nz = f.z / edge, impact = f.vx * nx + f.vz * nz;
        f.x = nx * limit;
        f.z = nz * limit;
        f.vx -= nx * impact * 1.3F;
        f.vz -= nz * impact * 1.3F;
        if (impact < SPIKES || !f.alive() || winner >= 0 || f.state != State.STAGGER && f.state != State.KNOCKED && f.hurt <= 0) return;
        f.health -= 14;
        f.hurt = 0.28F;
        if (f.id == favourite) f.health = Math.max(4, f.health);
        event(Kind.WALL, f, 1.1F, -nx, -nz, f, f);
        if (f.health <= 0) die(f, f.grudge == null ? f : f.grudge, KNEEL);
        else if (f.state != State.KNOCKED) enter(f, State.STAGGER, 0.55F);
    }

    private void separate() {
        for (int i = 0; i < fighters.length; i++) {
            for (int j = i + 1; j < fighters.length; j++) {
                Fighter a = fighters[i], b = fighters[j];
                if (!a.alive() || !b.alive() || a.y > 0.5F || b.y > 0.5F) continue;
                float dx = b.x - a.x, dz = b.z - a.z, distance = Mth.sqrt(dx * dx + dz * dz), overlap = BODY * 2 + 0.15F - distance;
                if (overlap <= 0 || distance < 0.001F) continue;
                float push = overlap * 0.25F / distance;
                a.x -= dx * push;
                a.z -= dz * push;
                b.x += dx * push;
                b.z += dz * push;
            }
        }
    }
}
