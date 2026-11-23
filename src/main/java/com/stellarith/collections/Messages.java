package com.stellarith.collections;

public record Messages() {
    public static final String ARRAY_TOO_LARGE = "Tried to expand an array to" +
                                                 " a smaller length";
    public static final String ARRAY_TOO_SMALL = "Tried to shrink an array to" +
                                                 " a bigger length";
    public static final String VEC_TOO_LARGE = "Tried to allocate too much " +
                                               "memory for a Vec";
}
