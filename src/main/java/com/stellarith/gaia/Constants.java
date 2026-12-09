package com.stellarith.gaia;

import org.apache.commons.csv.CSVFormat;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public record Constants() {
    public static final char CSV_DELIMITER = ';';
    public static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder().setDelimiter(CSV_DELIMITER).setHeader().setSkipHeaderRecord(true).build();
    public static final Charset CHARSET = StandardCharsets.UTF_8;

    public static final Path STORAGES_PATH = Path.of("senaryo", "depolar.csv").toAbsolutePath();
    public static final Path NODES_PATH = Path.of("senaryo", "dugumler.csv").toAbsolutePath();
    public static final Path DISTRICTS_PATH = Path.of("senaryo", "mahalleler.csv").toAbsolutePath();
    public static final Path EVACUATION_ZONES_PATH = Path.of("senaryo", "toplanma_alanlari.csv").toAbsolutePath();
    public static final Path ROADS_PATH = Path.of("senaryo", "yollar.csv").toAbsolutePath();
    public static final Path SCENARIO_PATH = Path.of("senaryo", "senaryo.txt").toAbsolutePath();
}
