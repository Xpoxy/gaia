package com.stellarith.gaia.sim.registry;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.Constants;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.types.*;
import com.stellarith.hash.Hashers;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public class Registrar {
    private static final Logger logger = Logger.getLogger(Registrar.class.getName());
    private final Path path;
    private final HashMap<String, Node> nodeRegistry = new HashMap<>(Hashers.STRING);
    private final HashMap<String, District> districtRegistry = new HashMap<>(
        Hashers.STRING);
    private final HashMap<String, EvacuationZone> evacuationZoneRegistry = new HashMap<>(
        Hashers.STRING);
    private final HashMap<String, Storage> storageRegistry = new HashMap<>(
        Hashers.STRING);
    private final HashMap<String, Road> roadRegistry = new HashMap<>(Hashers.STRING);
    private final HashMap<String, Association> namedPlaceRegistry = new HashMap<>(
        Hashers.STRING);
    private boolean isLocked = false;

    private double minLatitude = Double.POSITIVE_INFINITY;
    private double maxLatitude = 0;
    private double minLongitude = Double.POSITIVE_INFINITY;
    private double maxLongitude = 0;

    public Registrar(Path path) {
        this.path = path;
    }

    public Scenario createScenario() {
        return new Scenario(
            this.path.resolve(Constants.SCENARIO_FILE),
            this.minLatitude,
            this.maxLatitude,
            this.minLongitude,
            this.maxLongitude
        );
    }

    private void registerNodes() {
        try {
            CSVParser parser = CSVParser.parse(
                this.path.resolve(Constants.NODES_FILE),
                Constants.CHARSET,
                Constants.CSV_FORMAT
            );
            for (CSVRecord record : parser.getRecords()) {
                String id = record.get(0);
                double latitude = Double.parseDouble(record.get(1));
                double longitude = Double.parseDouble(record.get(2));

                if (latitude > this.maxLatitude) {
                    this.maxLatitude = latitude;
                } else if (latitude < this.minLatitude) {
                    this.minLatitude = latitude;
                }

                if (longitude > this.maxLongitude) {
                    this.maxLongitude = longitude;
                } else if (longitude < this.minLongitude) {
                    this.minLongitude = longitude;
                }

                Node node = new Node(id, latitude, longitude);

                nodeRegistry.insert(id, node);
            }
        } catch (IOException exception) {
            logger.log(
                Level.SEVERE,
                "Failed to load NODES from CSV file: " + Constants.NODES_FILE,
                exception
            );
        }
    }

    private void registerDistricts() {
        try {
            CSVParser parser = CSVParser.parse(
                this.path.resolve(Constants.DISTRICTS_FILE),
                Constants.CHARSET,
                Constants.CSV_FORMAT
            );
            for (CSVRecord record : parser.getRecords()) {
                String id = record.get(0);
                String name = record.get(1);
                int population = Integer.parseInt(record.get(2));
                String nodeId = record.get(3);

                Node node = nodeRegistry.get(nodeId);
                District district = new District(id, name, population, node);

                districtRegistry.insert(id, district);
                namedPlaceRegistry.insert(nodeId, district);
            }
        } catch (IOException exception) {
            logger.log(
                Level.SEVERE,
                "Failed to load DISTRICTS from CSV file: " +
                Constants.DISTRICTS_FILE,
                exception
            );
        }
    }

    private void registerEvacuationZones() {
        try {
            CSVParser parser = CSVParser.parse(
                this.path.resolve(Constants.EVACUATION_ZONES_FILE),
                Constants.CHARSET,
                Constants.CSV_FORMAT
            );
            for (CSVRecord record : parser.getRecords()) {
                String id = record.get(0);
                String name = record.get(1);
                int capacity = Integer.parseInt(record.get(2));
                String nodeId = record.get(3);

                Node node = nodeRegistry.get(nodeId);
                EvacuationZone evacuationZone = new EvacuationZone(
                    id,
                    name,
                    capacity,
                    node
                );

                evacuationZoneRegistry.insert(id, evacuationZone);
                namedPlaceRegistry.insert(nodeId, evacuationZone);
            }
        } catch (IOException exception) {
            logger.log(
                Level.SEVERE,
                "Failed to load EVACUATION ZONES from CSV file: " +
                Constants.EVACUATION_ZONES_FILE,
                exception
            );
        }
    }

    private void registerStorages() {
        try {
            CSVParser parser = CSVParser.parse(
                this.path.resolve(Constants.STORAGES_FILE),
                Constants.CHARSET,
                Constants.CSV_FORMAT
            );
            for (CSVRecord record : parser.getRecords()) {
                String id = record.get(0);
                String name = record.get(1);
                String nodeId = record.get(2);

                Node node = nodeRegistry.get(nodeId);
                Storage storage = new Storage(id, name, node);

                storageRegistry.insert(id, storage);
                namedPlaceRegistry.insert(nodeId, storage);
            }
        } catch (IOException exception) {
            logger.log(
                Level.SEVERE,
                "Failed to load STORAGES from CSV file: " +
                Constants.STORAGES_FILE,
                exception
            );
        }
    }

    private void registerRoads() {
        try {
            CSVParser parser = CSVParser.parse(
                this.path.resolve(Constants.ROADS_FILE),
                Constants.CHARSET,
                Constants.CSV_FORMAT
            );
            for (CSVRecord record : parser.getRecords()) {
                String id = record.get(0);
                String startNodeId = record.get(1);
                String endNodeId = record.get(2);
                double length = Double.parseDouble(record.get(3));
                double durability = Double.parseDouble(record.get(4));

                Node startNode = nodeRegistry.get(startNodeId);
                Node endNode = nodeRegistry.get(endNodeId);

                Road road = new Road(
                    id,
                    startNode,
                    endNode,
                    length,
                    durability
                );

                startNode.buildRoad(road);
                endNode.buildRoad(road);

                roadRegistry.insert(id, road);
            }
        } catch (IOException exception) {
            logger.log(
                Level.SEVERE,
                "Failed to load ROADS from CSV file: " + Constants.ROADS_FILE,
                exception
            );
        }
    }

    private void finalizeBuildingRoads() {
        for (Iterator<Pair<String, Node>> it = this.getNodes();
             it.hasNext(); ) {
            Node n = it.next().value();
            n.finalizeBuildingRoads();
        }
    }

    public void forAllPlaces(
        Consumer<Pair<String, ? extends Place>> call
    ) {
        // order is important for mut creation:
        this.getRoads().forEachRemaining(call);
        this.getNodes().forEachRemaining(call);
        this.getDistricts().forEachRemaining(call);
        this.getEvacuationZones().forEachRemaining(call);
        this.getStorages().forEachRemaining(call);
    }

    public Iterator<Pair<String, Node>> getNodes() {
        return nodeRegistry.iterator();
    }

    public Iterator<Pair<String, District>> getDistricts() {
        return districtRegistry.iterator();
    }

    public Iterator<Pair<String, EvacuationZone>> getEvacuationZones() {
        return evacuationZoneRegistry.iterator();
    }

    public Iterator<Pair<String, Storage>> getStorages() {
        return this.storageRegistry.iterator();
    }

    public Iterator<Pair<String, Road>> getRoads() {
        return this.roadRegistry.iterator();
    }

    public Node getNode(String id) {
        return nodeRegistry.get(id);
    }

    public District getDistrict(String id) {
        return districtRegistry.get(id);
    }

    public int getDistrictCount() {
        return this.districtRegistry.length();
    }

    public EvacuationZone getEvacuationZone(String id) {
        return evacuationZoneRegistry.get(id);
    }

    public Storage getStorage(String id) {
        return storageRegistry.get(id);
    }

    public Association getNamedPlace(String id) {
        return namedPlaceRegistry.get(id);
    }

    public Road getRoad(String id) {
        return roadRegistry.get(id);
    }

    public int getRoadCount() {
        return this.roadRegistry.length();
    }

    public Road getRoadBetweenNodes(Node node0, Node node1) {
        Iterator<Road> iter = node0.getConnectedRoads();
        while (iter.hasNext()) {
            Road road = iter.next();
            Node other = road.getStart() == node0
                ? road.getEnd()
                : road.getStart();
            if (other == node1) {
                return road;
            }
        }
        return null;
    }

    private void lock() {
        this.isLocked = true;
    }

    public boolean isLocked() {
        return this.isLocked;
    }

    public void register() {
        if (this.isLocked()) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.registerNodes();
        this.registerDistricts();
        this.registerEvacuationZones();
        this.registerStorages();
        this.registerRoads();
        this.finalizeBuildingRoads();

        this.lock();
    }

    //    public DoublyLinkedList<List<Road>> buildRoadGraph() {
    //        if (!this.isLocked()) {
    //            throw new RuntimeException(new RegistrarNotLockedException());
    //        }
    //        // TODO: maybe add starts too????????????
    //        return this.roadRegistry.toList(
    //            pair -> {
    //                Road r = pair.value();
    //                List<Road> all = (List<Road>) r
    //                    .getEnd()
    //                    .getConnectedRoads(this)
    //                    .clone();
    //                all.insert(NonNegative.of(0), r);
    //                return all;
    //            }, _c -> new DoublyLinkedList<>()
    //        );
    //    }
}
