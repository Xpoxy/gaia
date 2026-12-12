package com.stellarith.collections;

public interface Visitor<T> {
    void visit(T t);

    boolean hasVisited(T t);
}
