package com.pyding.trove.mc;

import java.util.function.Function;

public record Either<L, R>(L first, R second) {
    public static <L, R> Either<L, R> left(L value) {
        return new Either<>(value, null);
    }

    public static <L, R> Either<L, R> right(R value) {
        return new Either<>(null, value);
    }

    public <T> T map(Function<? super L, ? extends T> left, Function<? super R, ? extends T> right) {
        return first != null ? left.apply(first) : right.apply(second);
    }
}
