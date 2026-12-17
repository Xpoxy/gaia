package com.stellarith.util;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Opt {
    public static <T> boolean isSome(@Nullable T value) {
        return value != null;
    }

    @NotNull
    public static <T> T getOr(@Nullable T value, Supplier<T> def) {
        return value == null ? def.get() : value;
    }

    public static <T> void and(@Nullable T value, Consumer<T> call) {
        if (value == null) {
            return;
        }
        call.accept(value);
    }

    @Nullable
    public static <T, U> U map(
        @Nullable T value,
        Function<@NotNull T, @Nullable U> mapper
    ) {
        return value == null ? null : mapper.apply(value);
    }

    public static <T, U> U mapOr(
        @Nullable T value,
        Function<@NotNull T, @NotNull U> mapper,
        U def
    ) {
        return value == null ? def : mapper.apply(value);
    }
}
