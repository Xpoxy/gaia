package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import java.util.function.Supplier;

public interface Infoable {
    List<Pair<String, Supplier<Object>>> getInfoFields();
}
