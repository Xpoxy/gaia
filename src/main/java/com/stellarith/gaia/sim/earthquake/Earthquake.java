package com.stellarith.gaia.sim.earthquake;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.EvacuationZone;
import com.stellarith.gaia.sim.types.Node;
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
import java.util.Comparator;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

/**
 * @param position point in space
 */
public record Earthquake(
    Vector2 position,
    double magnitude,
    OptionalInt id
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
            if (criticality.get() && !mut.isDestroyed()) {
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
                population += immutable.getPopulation();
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
                population += immutable.getPopulation();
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

    private static List<StorageMut.Network> getDistributionNetworks(
        Registrar registrar,
        int generation
    ) {
        List<StorageMut.Network> networks = new Vec<>();
        registrar.getStorages().forEachRemaining(pair -> {
            var mut = (StorageMut) pair.value().asMut(generation);
            var network = mut.getDistributionNetwork();
            // we should really get a path hasher but im lazy:
            if (network == null || networks.contains(network)) {
                return;
            }
            networks.push(network);
        });
        return networks;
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
            this.id(),
            this.getTotalEvacuatedPopulation(registrar, generation),
            this.getTotalUnevacuatedPopulation(registrar, generation),
            isolation.left(),
            Earthquake.getDestroyedRoads(registrar, generation),
            Earthquake.getCriticalRoads(registrar, generation),
            isolation.right(),
            Earthquake.getUnplacedDistricts(registrar, generation),
            Earthquake.getFullEvacuationZones(registrar, generation),
            Earthquake.getEvacuationPaths(registrar, generation),
            Earthquake.getDistributionNetworks(registrar, generation),
            simulationRound.getDistributionLinkLength(),
            this,
            generation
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
        private final OptionalInt id;
        private final int totalEvacuatedPopulation;
        private final int totalUnevacuatedPopulation;
        private final int totalIsolatedPopulation;
        private final List<Road> destroyedRoads;
        private final List<Road> criticalRoads;
        private final List<District> isolatedDistricts;
        private final List<District> unplacedDistricts;
        private final List<EvacuationZone> fullEvacuationZones;
        private final List<Path> evacuationPaths;
        private final List<StorageMut.Network> distributionNetworks;
        private final Earthquake earthquake;
        private final double distributionLinkLength;
        private final int generation;
        private double totalEvacuationPathDistance = -1;
        private double totalDistributionPathDistance = -1;

        public Summary(
            OptionalInt id,
            int totalEvacuatedPopulation,
            int totalUnevacuatedPopulation,
            int totalIsolatedPopulation,
            List<Road> destroyedRoads,
            List<Road> criticalRoads,
            List<District> isolatedDistricts,
            List<District> unplacedDistricts,
            List<EvacuationZone> fullEvacuationZones,
            List<Path> evacuationPaths,
            List<StorageMut.Network> distributionNetworks,
            double distributionLinkLength,
            Earthquake earthquake,
            int generation
        ) {
            this.id = id;
            this.totalEvacuatedPopulation = totalEvacuatedPopulation;
            this.totalUnevacuatedPopulation = totalUnevacuatedPopulation;
            this.totalIsolatedPopulation = totalIsolatedPopulation;
            this.destroyedRoads = destroyedRoads;
            this.criticalRoads = criticalRoads;
            this.isolatedDistricts = isolatedDistricts;
            this.unplacedDistricts = unplacedDistricts;
            this.fullEvacuationZones = fullEvacuationZones;
            this.evacuationPaths = evacuationPaths;
            this.distributionNetworks = distributionNetworks;
            this.distributionLinkLength = distributionLinkLength;
            this.earthquake = earthquake;
            this.generation = generation;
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
            for (StorageMut.Network distributionPath : this.distributionNetworks) {
                totalDistributionPathDistance += distributionPath
                    .whole()
                    .getDistance();
            }
            this.totalDistributionPathDistance = totalDistributionPathDistance;
            return totalDistributionPathDistance;
        }

        public String toFullString() {
            var translator = Application.getTranslator();
            var placedPopulation = this.totalEvacuatedPopulation -
                                   this.totalUnevacuatedPopulation;
            var evacuationPathDistance = (int) this.totalEvacuationPathDistance;
            var distributionTotalLength = (int) (ENABLE_LINK_LENGTH_BUG
                ? this.distributionLinkLength
                : this.totalDistributionPathDistance());

            return translator.translate(
                "output.earthquake.to_string.closed_road_count") +
                   ';' +
                   this.destroyedRoads.length() +
                   '\n' +
                   translator.translate("output.earthquake.to_string" +
                                        ".total_evacuated_population") +
                   ';' +
                   this.totalEvacuatedPopulation +
                   '\n' +
                   translator.translate(
                       "output.earthquake.to_string.placed_population") +
                   ';' +
                   placedPopulation +
                   '\n' +
                   translator.translate(
                       "output.earthquake.to_string.unplaced_population") +
                   ';' +
                   this.totalUnevacuatedPopulation +
                   '\n' +
                   translator.translate(
                       "output.earthquake.to_string.total_assignment_distance_m") +
                   ';' +
                   evacuationPathDistance +
                   '\n' +
                   translator.translate(
                       "output.earthquake.to_string.isolated_district_count") +
                   ';' +
                   this.isolatedDistricts.length() +
                   '\n' +
                   translator.translate(
                       "output.earthquake.to_string.critical_road_count") +
                   ';' +
                   this.criticalRoads.length() +
                   '\n' +
                   translator.translate(
                       "output.earthquake.to_string.distribution_total_length_m") +
                   ';' +
                   distributionTotalLength +
                   '\n' +
                   translator.translate(
                       "output.earthquake.to_string.distribution_tree_count") +
                   ';' +
                   this.distributionNetworks.length() +
                   '\n';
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
                   this.distributionNetworks.length();
        }

        public String damageReportOutput() {
            StringBuilder content = new StringBuilder();
            this.destroyedRoads.bubbleSort(Comparator.comparing(Road::getId));
            this.destroyedRoads.forEach(road -> {
                content
                    .append(road.getId())
                    .append(";")
                    .append(road.calculateImpactIntensity(this.earthquake))
                    .append(";")
                    .append(road.getDurability())
                    .append("\n");
            });
            return content.toString();
        }

        public String isolatedDistrictsOutput() {
            StringBuilder content = new StringBuilder();
            this.isolatedDistricts.bubbleSort(Comparator.comparing(District::getId));
            this.isolatedDistricts.forEach(district -> {
                content.append(district.getId()).append("\n");
            });
            return content.toString();
        }

        public String criticalRoadsOutput() {
            StringBuilder content = new StringBuilder();
            this.criticalRoads.bubbleSort(Comparator.comparing(Road::getId));
            this.criticalRoads.forEach(road -> {
                content.append(road.getId()).append("\n");
            });
            return content.toString();
        }

        public String assignmentsOutput(Registrar registrar) {
            List<District> districts = new Vec<>();
            registrar.getDistricts().forEachRemaining(pair -> {
                var district = pair.value();
                if (district.getPopulationToEvacuate(this.earthquake) > 0) {
                    districts.push(district);
                }
            });

            districts.bubbleSort((a, b) -> {
                int byPopulation = Integer.compare(
                    b.getPopulationToEvacuate(
                        this.earthquake),
                    a.getPopulationToEvacuate(this.earthquake)
                );
                return byPopulation != 0
                    ? byPopulation
                    : a.getId().compareTo(b.getId());
            });

            StringBuilder content = new StringBuilder();
            districts.forEach(district -> {
                var mut = (DistrictMut) district.asMut(this.generation);
                int goal = district.getPopulationToEvacuate(this.earthquake);
                var path = mut.getEvacuationPath();

                if (mut.failedEvacuation() || path == null) {
                    content.append(String.join(
                        ";",
                        district.getId(),
                        String.valueOf(goal),
                        Application
                            .getTranslator()
                            .translate("earthquake.summary.failed_assignment"),
                        "-",
                        "-"
                    )).append("\n");
                    return;
                }

                Node current = district.getNode();
                StringBuilder route = new StringBuilder(current.getId());
                var roads = path.roads();
                while (roads.hasNext()) {
                    current = roads.next().getOtherEnd(current);
                    route.append(",").append(current.getId());
                }

                content.append(String.join(
                    ";",
                    district.getId(),
                    String.valueOf(goal),
                    current.getAssociated().getId(),
                    String.valueOf((int) path.getDistance()),
                    route.toString()
                )).append("\n");
            });

            return content.isEmpty() ? "-\n" : content.toString();
        }

        public String distributionNetworkOutput() {
            List<String> minis = new Vec<>();
            for (StorageMut.Network distributionNetwork : this.distributionNetworks) {
                for (Path.Edge edge : distributionNetwork.edges()) {
                    minis.push(edge.toMiniString());
                }
            }

            minis.bubbleSort(Comparator.comparing(Function.identity()));

            StringBuilder content = new StringBuilder();
            minis.forEach(mini -> content.append(mini).append("\n"));

            return content.isEmpty() ? "-\n" : content.toString();
        }

        public String toPretty() {
            Translator t = Application.getTranslator();
            AtomicReference<String> pre = new AtomicReference<>("");
            this.id.ifPresent(id -> {
                pre.set(t.translate("earthquake.id") + ": " + id);
            });
            return String.join(
                "\n",
                pre.get(),
                t.translate("earthquake.blocked_road_count") +
                ": " +
                this.destroyedRoads.length(),
                t.translate("earthquake.total_evacuation_goal") +
                ": " +
                this.totalEvacuatedPopulation,
                t.translate("earthquake.total_evacuated_population") +
                ": " +
                (this.totalEvacuatedPopulation -
                 this.totalUnevacuatedPopulation),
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
                this.distributionNetworks.length()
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

        public List<StorageMut.Network> distributionNetworks() {
            return this.distributionNetworks;
        }

        public OptionalInt getId() {
            return this.id;
        }
    }
}
