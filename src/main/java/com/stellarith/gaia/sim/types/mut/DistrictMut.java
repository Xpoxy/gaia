package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.Visuality;
import com.stellarith.range.Defaulted;
import com.stellarith.range.Deferred;
import com.stellarith.util.Opt;
import java.util.Optional;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DistrictMut extends AssociationMut<District>
    implements Strikeable
{
    private final Defaulted<Integer> population;
    private final Defaulted<@Nullable Pair<EvacuationZoneMut, Path>> evacuatedTo;
    private final Defaulted<Boolean> failedEvacuation;
    private final Deferred<Boolean> isIsolated;

    public DistrictMut(int generation, District template) {
        super(generation, template);
        this.population = Defaulted.of(template.getPopulation());
        this.isIsolated = Deferred.of(true);
        this.failedEvacuation = Defaulted.of(false);
        this.evacuatedTo = Defaulted.of(null);
    }

    @Override
    public void reset() {
        this.population.revert();
        this.evacuatedTo.revert();
        this.failedEvacuation.revert();
        this.resetIsolation();
    }

    /// Current population
    public int getPopulation() {
        return this.population.getValue();
    }

    public int getEvacuatedPopulation() {
        return this.asImmutable().getPopulation() - this.getPopulation();
    }

    /// Returns the actual population set after clamping.
    public int setPopulation(int population) {
        int real = Math.clamp(
            population,
            0,
            this.asImmutable().getPopulation()
        );
        this.population.setValue(real);
        return real;
    }

    /// Returns the actual population set after clamping.
    public int removePopulation(int population) {
        return this.setPopulation(this.getPopulation() - population);
    }

    public void touchIsolated(boolean isIsolated) {
        this.isIsolated.setValue(isIsolated);
    }

    public void touchIsolated() {
        this.isIsolated.setValue(this.isIsolated.getValue());
    }

    public void resetIsolation() {
        this.isIsolated.revert();
    }

    /// Empty if isolation is yet to be calculated
    public Optional<Boolean> getIsolation() {
        // TODO: Tahliye nüfusu sıfır olan mahalleler de bu kontrole
        // dahildir?????????????????????????????????
        return this.isIsolated.asOptional();
    }

    /// Returns the real population evacuated.
    public int evacuate(int population) {
        population = Math.min(population, this.getPopulation());
        if (population < 1) {
            return 0;
        }
        Pair<EvacuationZoneMut, Path> evac = this.allocateEvacuationZone(
            population);
        this.evacuatedTo.setValue(evac);
        if (evac == null) {
            return 0;
        }
        EvacuationZoneMut dest = evac.key();
        int real = dest.addPopulation(population);
        this.removePopulation(real);
        return real;
    }

    @Override
    public void strike(Earthquake earthquake) {
        this.evacuate(this.asImmutable().getPopulationToEvacuate(earthquake));
    }

    @Nullable
    public Pair<EvacuationZoneMut, Path> getBestEvacuationZone(int population) {
        HashMap<NodeMut, Path.LinkedBuilder> distances = this
            .getNode()
            .getShortestDistances();

        double shortest = Double.POSITIVE_INFINITY;
        EvacuationZoneMut bestEvacuationZone = null;
        Path.LinkedBuilder bestPathBuilder = null;

        for (Pair<NodeMut, Path.LinkedBuilder> next : distances) {
            NodeMut node = next.left();
            Path.LinkedBuilder pathBuilder = next.right();
            double dist = pathBuilder.getDistance();

            if (node.getAssociated() instanceof EvacuationZoneMut zone &&
                zone.canAllocate(population)) {
                if (dist == shortest && bestEvacuationZone != null) {
                    if (zone
                            .asImmutable()
                            .getId()
                            .compareTo(bestEvacuationZone
                                .asImmutable()
                                .getId()) < 0) {
                        bestEvacuationZone = zone;
                        bestPathBuilder = pathBuilder;
                    }
                } else if (dist < shortest) {
                    shortest = dist;
                    bestEvacuationZone = zone;
                    bestPathBuilder = pathBuilder;
                }
            }
        }

        if (bestEvacuationZone == null) {
            this.failedEvacuation.setValue(true);
            return null;
        }

        return Pair.of(bestEvacuationZone, bestPathBuilder.build());
    }

    public Pair<EvacuationZoneMut, Path> allocateEvacuationZone(
        int population
    ) {
        var pair = this.getBestEvacuationZone(population);
        if (pair == null) {
            return null;
        }
        pair.left().addAllocated(population);
        return pair;
    }

    public boolean failedEvacuation() {
        return this.failedEvacuation.getValue();
    }

    @Nullable
    public Path getEvacuationPath() {
        return Opt.map(this.evacuatedTo.getValue(), Pair::value);
    }

    @Override
    public byte updateVisualsOnHover() {
        return Visuality.ROADS;
    }

    @Override
    public byte updateVisualsOnSelect() {
        return Visuality.ROADS;
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var map = super.getInfoFields();
        map.push(Pair.of(
            "district.is_isolated",
            () -> Application
                .getTranslator()
                .translate(this
                    .getIsolation()
                    .map(b -> b ? "yes" : "no")
                    .orElse("please_wait"))
        ));
        map.push(Pair.of("district.population", this::getPopulation));
        map.push(Pair.of(
            "district.evacuated_population", () -> {
                int evacuatedPopulation = this.getEvacuatedPopulation();
                return String.format(
                    "%d (%.2f%%)",
                    evacuatedPopulation,
                    (double) evacuatedPopulation /
                    (double) this.asImmutable().getPopulation() * 100.0
                );
            }
        ));
        var evacuation = this.evacuatedTo.getValue();
        map.push(Pair.of(
            "district.evacuated_to",
            () -> evacuation == null
                ? "-"
                : evacuation.key().asImmutable().getId()
        ));
        map.push(Pair.of(
            "district.evacuation_distance",
            () -> evacuation == null ? "-" : evacuation.value().getDistance()
        ));
        return map;
    }
}
