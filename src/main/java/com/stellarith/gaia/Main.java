package com.stellarith.gaia;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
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

        Graph.of(reg.getNode("D00001"), Node::getConnectedNodes).bfs(
            r -> {
                System.out.println("visited: " + r);
                return false;
            }, nv
        );
    }
}
