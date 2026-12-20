package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Selectable;
import com.stellarith.gaia.sim.types.Visuality;
import com.stellarith.gaia.sim.SimulationRound;
import com.stellarith.hash.Hasher;
import com.stellarith.hash.Hashers;
import com.stellarith.range.NonNegative;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public abstract class PlaceMut<T extends Place>
    implements Selectable<SimulationRound>
{
    public static final Hasher<PlaceMut<?>> HASHER = new Hasher<>() {
        @Override
        public int hash(PlaceMut<?> value) {
            return Hashers.STRING.hash(value.asImmutable().getId());
        }

        @Override
        public boolean similar(PlaceMut<?> lhs, PlaceMut<?> rhs) {
            return lhs.equals(rhs);
        }
    };

    /// The generation ID of this mutable state, many mutable states of
    /// different generation ID's can be created at once to use the same
    /// template
    private final int generation;
    private final T immutable;

    public PlaceMut(int generation, T immutable) {
        this.generation = generation;
        this.immutable = immutable;
    }

    public static Visitor<PlaceMut<?>> visitor() {
        return new Visitor<>() {
            private final HashMap<PlaceMut<?>, Boolean> visited = new HashMap<>(
                HASHER);

            @Override
            public void visit(PlaceMut<?> r) {
                this.visited.insert(r, true);
            }

            @Override
            public boolean hasVisited(PlaceMut<?> r) {
                return this.visited.containsKey(r);
            }
        };
    }

    public static Supplier<Visitor<PlaceMut<?>>> sharedVisitorFactory() {
        final HashMap<PlaceMut<?>, Boolean> visited = new HashMap<>(HASHER);
        final Object lock = new Object();

        return () -> new Visitor<>() {
            @Override
            public void visit(PlaceMut<?> r) {
                synchronized (lock) {
                    visited.insert(r, true);
                }
            }

            @Override
            public boolean hasVisited(PlaceMut<?> r) {
                synchronized (lock) {
                    return visited.containsKey(r);
                }
            }
        };
    }

    public int getGeneration() {
        return this.generation;
    }

    /// Returns the immutable state of this place.
    public T asImmutable() {
        return this.immutable;
    }

    public abstract void reset();

    @Override
    public byte updateVisualsOnHover() {
        return Visuality.none();
    }

    @Override
    public boolean onHover(SimulationRound arguments) {
        return true;
    }

    @Override
    public byte updateVisualsOnSelect() {
        return Visuality.none();
    }

    @Override
    public boolean onSelect(SimulationRound ignored) {
        return true;
    }

    @NotNull
    @Override
    public List<Pair<String, Supplier<Object>>> getInfoFields() {
        var fields = this.asImmutable().getInfoFields();
        fields.insert(
            NonNegative.of(1),
            Pair.of("place.id", () -> this.asImmutable().getId())
        );
        return fields;
    }
}
