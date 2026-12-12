package com.stellarith.gaia;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.hash.Hasher;
import com.stellarith.hash.Hashers;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();

        var v = new Visitor<Place>() {
            private final HashMap<Place, Boolean> visited = new HashMap<>(new Hasher<>() {
                @Override
                public int hash(Place value) {
                    return Hashers.STRING.hash(value.getId());
                }

                @Override
                public boolean similar(Place lhs, Place rhs) {
                    return lhs.equals(rhs);
                }
            });

            @Override
            public void visit(Place r) {
                visited.insert(r, true);
            }

            @Override
            public boolean hasVisited(Place r) {
                return visited.containsKey(r);
            }
        };

        var nv = new Visitor<Node>() {
            @Override
            public void visit(Node o) {
                v.visit(o);
            }

            @Override
            public boolean hasVisited(Node o) {
                return v.hasVisited(o);
            }
        };

        AtomicInteger i = new AtomicInteger();
        Graph.of(reg.getNode("D00001"), Node::getConnectedNodes).bfs(
            n -> {
                System.out.println("visited: " + n);
                i.getAndIncrement();
            }, nv
        );
        System.out.println("visited: " + i);
    }
}
