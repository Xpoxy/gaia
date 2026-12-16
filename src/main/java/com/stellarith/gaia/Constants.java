package com.stellarith.gaia;

import org.apache.commons.csv.CSVFormat;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public record Constants() {
    public static final char CSV_DELIMITER = ';';
    public static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT
        .builder()
        .setDelimiter(CSV_DELIMITER)
        .setHeader()
        .setSkipHeaderRecord(true)
        .build();
    public static final Charset CHARSET = StandardCharsets.UTF_8;

    public static final String STORAGES_FILE = "depolar.csv";
    public static final String NODES_FILE = "dugumler.csv";
    public static final String DISTRICTS_FILE = "mahalleler.csv";
    public static final String EVACUATION_ZONES_FILE = "toplanma_alanlari.csv";
    public static final String ROADS_FILE = "yollar.csv";
    public static final String SCENARIO_FILE = "senaryo.txt";
}
