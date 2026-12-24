package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.mut.Mutable;
import com.stellarith.gaia.sim.types.mut.PlaceMut;
import com.stellarith.hash.Hasher;
import com.stellarith.hash.Hashers;
import com.stellarith.math.EarthquakeMath;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class Place implements Mutable<PlaceMut<?>>, Infoable {
    public static final Hasher<Place> HASHER = new Hasher<>() {
        @Override
        public int hash(Place value) {
            return Hashers.STRING.hash(value.getId());
        }

        @Override
        public boolean similar(Place lhs, Place rhs) {
            return lhs.equals(rhs);
        }
    };

    private final @NotNull String id;
    private final List<@Nullable PlaceMut<?>> muts;
    private final Object mutLock = new Object();

    protected Place(@NotNull String id) {
        this.id = id;
        this.muts = new Vec<>();
    }

    public @NotNull String getId() {
        return this.id;
    }

    public abstract Vector2 getPosition();

    public double calculateImpactIntensity(double magnitude, Vector2 origin) {
        return EarthquakeMath.calculateImpactIntensity(
            magnitude,
            origin,
            this.getPosition()
        );
    }

    public double calculateImpactIntensity(Earthquake earthquake) {
        return EarthquakeMath.calculateImpactIntensity(
            earthquake.magnitude(),
            earthquake.position(),
            this.getPosition()
        );
    }

    @Override
    public String toString() {
        return "Place{" + this.id + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Place place) {
            return this.id.equals(place.id);
        }
        return false;
    }

    @Override
    public @NotNull PlaceMut<?> asMut(int generation) {
        var mut = this.muts.get(NonNegative.of(generation));
        if (mut == null) {
            throw new RuntimeException(new IndexOutOfBoundsException(generation));
        }
        return mut;
    }

    public abstract PlaceMut<?> newMut(int generation);

    @Override
    public PlaceMut<?> generateMut(int generation) {
        synchronized (this.mutLock) {
            if (this.hasMut(generation)) {
                throw new RuntimeException("Generation " +
                                           generation +
                                           " is occupied");
            }
            while (this.muts.length() < generation) {
                this.muts.push((PlaceMut<?>) null);
            }
            var mut = this.newMut(generation);
            this.muts.set(NonNegative.of(generation), mut);
            return mut;
        }
    }

    @Override
    public boolean hasMut(int generation) {
        synchronized (this.mutLock) {
            PlaceMut<?> mut;
            try {
                mut = this.muts.get(NonNegative.of(generation));
            } catch (IndexOutOfBoundsException ignored) {
                return false;
            }
            return mut != null;
        }
    }

    @Override
    public void closeMut(int generation) {
        synchronized (this.mutLock) {
            this.muts.set(NonNegative.of(generation), null);
        }
    }

    @Override
    public void closeMuts() {
        synchronized (this.mutLock) {
            this.muts.clear();
        }
    }

    @NotNull
    @Override
    public List<Pair<String, Supplier<Object>>> getInfoFields() {
        List<Pair<String, Supplier<Object>>> fields = new Vec<>();
        fields.push(Pair.of("place.id", this::getId));
        return fields;
    }
}
