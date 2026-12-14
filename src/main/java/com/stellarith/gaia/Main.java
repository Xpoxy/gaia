package com.stellarith.gaia;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.gaia.gui.SimWindow;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.math.Dijkstra;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();

        District someDistrict = reg.getDistricts().next().right();
        System.out.println(someDistrict);
        System.out.println(someDistrict.getClosestEvacuationZone(reg));
    }
}
