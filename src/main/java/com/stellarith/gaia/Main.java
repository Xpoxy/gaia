package com.stellarith.gaia;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.hash.Hasher;
import com.stellarith.hash.Hashers;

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
                    return Hashers.STRING.similar(lhs.getId(), rhs.getId());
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

        var rv = new Visitor<Road>() {
            @Override
            public void visit(Road o) {
                v.visit(o);
            }

            @Override
            public boolean hasVisited(Road o) {
                return v.hasVisited(o);
            }
        };

        var forward = Graph.of(
            reg.getRoads(),
            Pair::value,
            r -> r.getEnd().getOutboundRoads(),
            Vec::new
        );

        var backward = Graph.of(
            reg.getRoads(),
            Pair::value,
            r -> r.getStart().getInboundRoads(),
            Vec::new
        );

        Graph.bfs(
            forward.iterator(), r -> {
                System.out.println(r);
                return false;
            }, rv
        );

        System.out.println();

        Graph.bfs(
            backward.iterator(), r -> {
                System.out.println(r);
                return false;
            }, rv
        );
    }
}
