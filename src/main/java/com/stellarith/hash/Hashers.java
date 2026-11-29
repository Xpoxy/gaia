package com.stellarith.hash;

public record Hashers() {
    public static final Hasher<Integer> INTEGER;
    public static final Hasher<Long> LONG;
    public static final Hasher<String> STRING_CASE_INSENSITIVE;
    public static final Hasher<String> STRING;
    private static final int CASE_SENSITIVE_PRIME;
    private static final int CASE_INSENSITIVE_PRIME;
    private static final int MAX_HASH;

    static {
        INTEGER = new Hasher<Integer>() {
            @Override
            public int hash(Integer value) {
                return value;
            }

            @Override
            public boolean similar(Integer lhs, Integer rhs) {
                return lhs.equals(rhs);
            }
        };
        LONG = new Hasher<Long>() {
            @Override
            @SuppressWarnings("all")
            public int hash(Long value) {
                return (int) (value ^ (value >>> 32));
            }

            @Override
            public boolean similar(Long lhs, Long rhs) {
                return lhs.equals(rhs);
            }
        };
        CASE_SENSITIVE_PRIME = 53;
        CASE_INSENSITIVE_PRIME = 31;
        MAX_HASH = (int) 1e9 + 7;
        STRING = new Hasher<String>() {
            @Override
            public int hash(String value) {
                return hashString(value, CASE_SENSITIVE_PRIME);
            }

            @Override
            public boolean similar(String lhs, String rhs) {
                return lhs.equals(rhs);
            }
        };
        STRING_CASE_INSENSITIVE = new Hasher<String>() {
            @Override
            public int hash(String value) {
                return hashStringCaseInsensitive(value, CASE_INSENSITIVE_PRIME);
            }

            @Override
            public boolean similar(String lhs, String rhs) {
                return lhs.equalsIgnoreCase(rhs);
            }
        };
    }

    private static int hashString(String v, int prime) {
        int hash = 0;
        int pPow = 1;
        for (int i = 0;
             i < v.length();
             ++i
        ) {
            hash = (hash + (v.charAt(i) - 'a' + 1) * pPow) % MAX_HASH;
            pPow = (pPow * prime) % MAX_HASH;
        }
        return hash;
    }

    private static int hashStringCaseInsensitive(String v, int prime) {
        int hash = 0;
        int pPow = 1;
        for (int i = 0;
             i < v.length();
             ++i
        ) {
            char c = v.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                c += 'a' - 'A';
            }
            hash = (hash + (c - 'a' + 1) * pPow) % MAX_HASH;
            pPow = (pPow * prime) % MAX_HASH;
        }
        return hash;
    }
}
