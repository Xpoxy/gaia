package com.stellarith.hash;

public interface Hasher<T> {
    int hash(T value);

    /// Values `lhs` and `rhs` are _kind of_ equal to each other, and if one
    /// exists in a hash bucket the other should not.
    ///
    /// This assumes their hashes are already colliding.
    boolean similar(T lhs, T rhs);
}
