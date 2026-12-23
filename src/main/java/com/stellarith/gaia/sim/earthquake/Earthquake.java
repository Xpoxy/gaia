package com.stellarith.gaia.sim.earthquake;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.EvacuationZone;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gaia.sim.SimulationRound;
import com.stellarith.gaia.sim.types.mut.DistrictMut;
import com.stellarith.gaia.sim.types.mut.EvacuationZoneMut;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.mut.RoadMut;
import com.stellarith.gaia.sim.types.mut.StorageMut;
import com.stellarith.hash.Hasher;
import com.stellarith.i18n.Translator;
import com.stellarith.math.Vector2;
import java.util.Optional;

/**
 * @param position point in space
 */
public record Earthquake(
    Vector2 position,
    double magnitude
)
{
    public static final Hasher<Earthquake> HASHER;
    private static final boolean ENABLE_LINK_LENGTH_BUG = true;

    static {
        HASHER = new Hasher<>() {
            @Override
            public int hash(Earthquake value) {
                long position = Vector2.HASHER.hash(value.position);
                long z = Double.doubleToLongBits(value.magnitude) +
                         position * 0x9e3779b97f4a7c15L;

                // MurmurHash3 64-bit finalizer
                z = (z ^ (z >>> 33)) * 0xff51afd7ed558ccdL;
                z = (z ^ (z >>> 33)) * 0xc4ceb9fe1a85ec53L;
                return (int) (z ^ (z >>> 33));
            }

            @Override
            public boolean similar(Earthquake lhs, Earthquake rhs) {
                return lhs.equals(rhs);
            }
        };
    }

    private static List<Road> getDestroyedRoads(
        Registrar registrar,
        int generation
    ) {
        List<Road> roads = new Vec<>();
        registrar.getRoads().forEachRemaining(pair -> {
            var immutable = pair.value();
            var mut = (RoadMut) immutable.asMut(generation);
            if (mut.isDestroyed()) {
                roads.push(immutable);
            }
        });
        return roads;
    }

    public static List<Road> getCriticalRoads(
        Registrar registrar,
        int generation
    ) throws SimulationRound.InvalidState {
        List<Road> roads = new Vec<>();
        var it = registrar.getRoads();
        while (it.hasNext()) {
            var pair = it.next();
            var immutable = pair.value();
            var mut = (RoadMut) immutable.asMut(generation);
            Optional<Boolean> criticality = mut.getCritical();
            if (criticality.isEmpty()) {
                throw new SimulationRound.InvalidState();
            }
            if (criticality.get()) {
                roads.push(immutable);
            }
        }
        return roads;
    }

    public static List<District> getUnplacedDistricts(
        Registrar registrar,
        int generation
    ) {
        List<District> districts = new Vec<>();
        registrar.getDistricts().forEachRemaining(pair -> {
            var immut = pair.value();
            var mut = (DistrictMut) immut.asMut(generation);
            if (mut.failedEvacuation()) {
                districts.push(immut);
            }
        });
        return districts;
    }

    public static int getEffectiveEvacuatedPopulation(
        Registrar registrar,
        int generation
    ) {
        int total = 0;
        var it = registrar.getEvacuationZones();
        while (it.hasNext()) {
            var pair = it.next();
            var mut = (EvacuationZoneMut) pair.value().asMut(generation);
            total += mut.getPopulation();
        }
        return total;
    }

    public static int getTotalPopulation(Registrar registrar) {
        int total = 0;
        var it = registrar.getDistricts();
        while (it.hasNext()) {
            var pair = it.next();
            total += pair.value().getPopulation();
        }
        return total;
    }

    public static int getTotalIsolatedPopulation(
        Registrar registrar,
        int generation
    ) throws SimulationRound.InvalidState {
        var it = registrar.getDistricts();
        int population = 0;
        while (it.hasNext()) {
            var pair = it.next();
            var immutable = pair.value();
            var mut = (DistrictMut) immutable.asMut(generation);
            Optional<Boolean> isolation = mut.getIsolation();
            if (isolation.isEmpty()) {
                throw new SimulationRound.InvalidState();
            }
            if (isolation.get()) {
                population += mut.getPopulation();
            }
        }
        return population;
    }

    public static Pair<Integer, List<District>> getIsolatedPopulationAndDistricts(Registrar registrar,
                                                                                  int generation
    ) throws SimulationRound.InvalidState {
        List<District> districts = new Vec<>();
        var it = registrar.getDistricts();
        int population = 0;
        while (it.hasNext()) {
            var pair = it.next();
            var immutable = pair.value();
            var mut = (DistrictMut) immutable.asMut(generation);
            Optional<Boolean> isolation = mut.getIsolation();
            if (isolation.isEmpty()) {
                throw new SimulationRound.InvalidState();
            }
            if (isolation.get()) {
                districts.push(immutable);
                population += mut.getPopulation();
            }
        }
        return Pair.of(population, districts);
    }

    private static List<EvacuationZone> getFullEvacuationZones(
        Registrar registrar,
        int generation
    ) {
        List<EvacuationZone> zones = new Vec<>();
        registrar.getEvacuationZones().forEachRemaining(pair -> {
            var immutable = pair.value();
            var mut = (EvacuationZoneMut) immutable.asMut(generation);
            if (mut.isFullyPopulated()) {
                zones.push(immutable);
            }
        });
        return zones;
    }

    private static List<Path> getEvacuationPaths(
        Registrar registrar,
        int generation
    ) {
        List<Path> paths = new Vec<>();
        registrar.getDistricts().forEachRemaining(pair -> {
            var mut = (DistrictMut) pair.value().asMut(generation);
            var path = mut.getEvacuationPath();
            if (path == null) {
                return;
            }
            paths.push(path);
        });
        return paths;
    }

    private static List<Path> getDistributionPaths(
        Registrar registrar,
        int generation
    ) {
        List<Path> paths = new Vec<>();
        registrar.getStorages().forEachRemaining(pair -> {
            var mut = (StorageMut) pair.value().asMut(generation);
            var path = mut.getDistributionPath();
            // we should really get a path hasher but im lazy:
            if (path == null || paths.contains(path)) {
                return;
            }
            paths.push(path);
        });
        return paths;
    }

    public static void strike(SimulationRound simulationRound, int id) {
        var win = Application.getSimWindow();
        win.askForBoolean(
            Application.getTranslator().translate("earthquake.ask_reset_first"),
            false
        ).ifPresent(resetFirst -> {
            if (resetFirst) {
                simulationRound.reset();
            }

            simulationRound.strike(simulationRound
                .getSimulation()
                .getLeyLineQuake(id));
        });
    }

    public static void promptAndStrike(
        SimulationRound simulationRound,
        int min,
        int max
    ) {
        var win = Application.getSimWindow();
        win
            .askForRangedInteger(min, max, "earthquake.ask_id")
            .ifPresent(id -> win.askForBoolean(
                Application
                    .getTranslator()
                    .translate("earthquake.ask_reset_first"), false
            ).ifPresent(resetFirst -> {
                if (resetFirst) {
                    simulationRound.reset();
                }

                simulationRound.strike(simulationRound
                    .getSimulation()
                    .getLeyLineQuake(id));
            }));
    }

    public int getTotalUnevacuatedPopulation(
        Registrar registrar,
        int generation
    ) {
        int total = 0;
        var it = registrar.getDistricts();
        while (it.hasNext()) {
            var pair = it.next();
            var immut = pair.value();
            var mut = (DistrictMut) immut.asMut(generation);
            if (mut.failedEvacuation()) {
                total += immut.getPopulationToEvacuate(this);
            }
        }
        return total;
    }

    public Summary summarize(SimulationRound simulationRound)
        throws SimulationRound.InvalidState {
        var registrar = simulationRound.getSimulation().getRegistrar();
        var generation = simulationRound.getGeneration();
        var isolation = Earthquake.getIsolatedPopulationAndDistricts(
            registrar,
            generation
        );

        return new Summary(
            this.getTotalEvacuatedPopulation(registrar, generation),
            this.getTotalUnevacuatedPopulation(registrar, generation),
            isolation.left(),
            Earthquake.getDestroyedRoads(registrar, generation),
            Earthquake.getCriticalRoads(registrar, generation),
            isolation.right(),
            Earthquake.getUnplacedDistricts(registrar, generation),
            Earthquake.getFullEvacuationZones(registrar, generation),
            Earthquake.getEvacuationPaths(registrar, generation),
            Earthquake.getDistributionPaths(registrar, generation),
            simulationRound.getDistributionLinkLength(),
            this
        );
    }

    public int getTotalEvacuatedPopulation(
        Registrar registrar,
        int generation
    ) {
        int total = 0;
        var it = registrar.getDistricts();
        while (it.hasNext()) {
            var pair = it.next();
            total += pair.right().getPopulationToEvacuate(this);
        }
        return total;
    }

    public static final class Summary {
        private final int totalEvacuatedPopulation;
        private final int totalUnevacuatedPopulation;
        private final int totalIsolatedPopulation;
        private final List<Road> destroyedRoads;
        private final List<Road> criticalRoads;
        private final List<District> isolatedDistricts;
        private final List<District> unplacedDistricts;
        private final List<EvacuationZone> fullEvacuationZones;
        private final List<Path> evacuationPaths;
        private final List<Path> distributionPaths;
        private final Earthquake earthquake;
        private final double distributionLinkLength;
        private double totalEvacuationPathDistance = -1;
        private double totalDistributionPathDistance = -1;

        public Summary(
            int totalEvacuatedPopulation,
            int totalUnevacuatedPopulation,
            int totalIsolatedPopulation,
            List<Road> destroyedRoads,
            List<Road> criticalRoads,
            List<District> isolatedDistricts,
            List<District> unplacedDistricts,
            List<EvacuationZone> fullEvacuationZones,
            List<Path> evacuationPaths,
            List<Path> distributionPaths,
            double distributionLinkLength,
            Earthquake earthquake
        ) {
            this.totalEvacuatedPopulation = totalEvacuatedPopulation;
            this.totalUnevacuatedPopulation = totalUnevacuatedPopulation;
            this.totalIsolatedPopulation = totalIsolatedPopulation;
            this.destroyedRoads = destroyedRoads;
            this.criticalRoads = criticalRoads;
            this.isolatedDistricts = isolatedDistricts;
            this.unplacedDistricts = unplacedDistricts;
            this.fullEvacuationZones = fullEvacuationZones;
            this.evacuationPaths = evacuationPaths;
            this.distributionPaths = distributionPaths;
            this.distributionLinkLength = distributionLinkLength;
            this.earthquake = earthquake;
        }

        public Earthquake getEarthquake() {
            return this.earthquake;
        }

        public double totalEvacuationPathDistance() {
            if (this.totalEvacuationPathDistance != -1) {
                return this.totalEvacuationPathDistance;
            }
            double totalEvacuationPathDistance = 0.0;
            for (Path evacuationPath : this.evacuationPaths) {
                totalEvacuationPathDistance += evacuationPath.getDistance();
            }
            this.totalEvacuationPathDistance = totalEvacuationPathDistance;
            return totalEvacuationPathDistance;
        }

        public double totalDistributionPathDistance() {
            if (this.totalDistributionPathDistance != -1) {
                return this.totalDistributionPathDistance;
            }
            double totalDistributionPathDistance = 0.0;
            for (Path distributionPath : this.distributionPaths) {
                totalDistributionPathDistance += distributionPath.getDistance();
            }
            this.totalDistributionPathDistance = totalDistributionPathDistance;
            return totalDistributionPathDistance;
        }

        public String toMiniString(int generation) {
            return String.join(
                ";",
                String.valueOf(generation),
                String.format("%.6f", this.earthquake.position.x),
                String.format("%.6f", this.earthquake.position.y),
                String.valueOf(this.earthquake.magnitude),
                String.valueOf(this.destroyedRoads.length()),
                String.valueOf(this.totalEvacuatedPopulation),
                String.valueOf(this.totalUnevacuatedPopulation),
                String.valueOf(this.isolatedDistricts.length()),
                String.valueOf(this.criticalRoads.length())
            ) +
                   ";" +
                   (int) (ENABLE_LINK_LENGTH_BUG
                       ? this.distributionLinkLength
                       : this.totalDistributionPathDistance()) +
                   ";" +
                   this.distributionPaths().length();
        }

        public String toPretty() {
            Translator t = Application.getTranslator();
            return String.join(
                "\n",
                t.translate("earthquake.blocked_road_count") +
                ": " +
                this.destroyedRoads.length(),
                t.translate("earthquake.total_evacuated_population") +
                ": " +
                this.totalEvacuatedPopulation,
                t.translate("earthquake.total_unevacuated_population") +
                ": " +
                this.totalUnevacuatedPopulation,
                t.translate("earthquake.total_assigned_path_distance") +
                ": " +
                this.totalEvacuationPathDistance(),
                t.translate("earthquake.total_isolated_population") +
                ": " +
                this.totalIsolatedPopulation,
                t.translate("earthquake.isolated_district_count") +
                ": " +
                this.isolatedDistricts.length(),
                t.translate("earthquake.critical_road_count") +
                ": " +
                this.criticalRoads.length(),
                t.translate("earthquake.total_distribution_path_distance") +
                ": " +
                (ENABLE_LINK_LENGTH_BUG
                    ? this.distributionLinkLength
                    : this.totalDistributionPathDistance()),
                t.translate("earthquake.distribution_path_count") +
                ": " +
                this.distributionPaths.length()
            );
        }

        public int totalEvacuatedPopulation() {
            return this.totalEvacuatedPopulation;
        }

        public int totalUnevacuatedPopulation() {
            return this.totalUnevacuatedPopulation;
        }

        public int totalIsolatedPopulation() {
            return this.totalIsolatedPopulation;
        }

        public List<Road> destroyedRoads() {
            return this.destroyedRoads;
        }

        public List<Road> criticalRoads() {
            return this.criticalRoads;
        }

        public List<District> unplacedDistricts() {
            return this.unplacedDistricts;
        }

        public List<District> isolatedDistricts() {
            return this.isolatedDistricts;
        }

        public List<EvacuationZone> fullEvacuationZones() {
            return this.fullEvacuationZones;
        }

        public List<Path> evacuationPaths() {
            return this.evacuationPaths;
        }

        public List<Path> distributionPaths() {
            return this.distributionPaths;
        }
    }
}
