package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;
import com.stellarith.range.Deferred;
import java.util.Optional;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public class RoadMut extends PlaceMut<Road> implements Strikeable {
    private final Deferred<Boolean> isCritical;
    private final Defaulted<Boolean> isDestroyed;
    private final Defaulted<Boolean> isFortified;

    public RoadMut(int generation, Road template) {
        super(generation, template);
        this.isCritical = Deferred.of(false);
        this.isDestroyed = Defaulted.of(false);
        this.isFortified = Defaulted.of(false);
    }

    @Override
    public void reset() {
        this.isCritical.revert();
        this.isDestroyed.revert();
        this.isFortified.revert();
    }

    /// Empty if not yet calculated.
    public Optional<Boolean> getCritical() {
        return this.isCritical.asOptional();
    }

    public void touchCritical(boolean isCritical) {
        this.isCritical.setValue(isCritical);
    }

    public boolean isDestroyed() {
        return this.isDestroyed.getValue();
    }

    public void destroy() {
        var immutable = this.asImmutable();
        var generation = this.getGeneration();
        var start = (NodeMut) immutable.getStart().asMut(generation);
        var end = (NodeMut) immutable.getEnd().asMut(generation);
        boolean startRes = start.disconnectRoad(this);
        assert startRes;
        boolean endRes = end.disconnectRoad(this);
        assert endRes;
        this.isDestroyed.setValue(true);
    }

    public boolean isFortified() {
        return this.isFortified.getValue();
    }

    public void fortify() {
        this.isFortified.setValue(true);
    }

    public boolean wouldGetDestroyed(double magnitude, Vector2 origin) {
        if (this.isFortified()) {
            return false;
        }
        var immutable = this.asImmutable();
        return immutable.calculateImpactIntensity(magnitude, origin) >=
               immutable.getDurability();
    }

    /// Whether this road would get destroyed if struct by `earthquake`.
    public boolean wouldGetDestroyed(Earthquake earthquake) {
        return this.wouldGetDestroyed(
            earthquake.magnitude(),
            earthquake.position()
        );
    }

    @Override
    public void strike(Earthquake earthquake) {
        if (this.isDestroyed.getValue()) {
            return;
        }
        if (this.wouldGetDestroyed(
            earthquake.magnitude(),
            earthquake.position()
        )) {
            this.destroy();
        }
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var fields = super.getInfoFields();
        fields.push(Pair.of(
            "road.is_critical",
            () -> this
                .getCritical()
                .map(b -> b ? "yes" : "no")
                .orElse("please_wait")
        ));
        fields.push(Pair.of("road.is_fortified", this::isFortified));
        fields.push(Pair.of("road.is_destroyed", this::isDestroyed));
        return fields;
    }
}
