package com.stellarith.gaia;

import com.stellarith.collections.HashMap;
import com.stellarith.hash.Hashers;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        AtomicInteger v = new AtomicInteger();
        HashMap<Integer, String> dict = new HashMap<>(Hashers.INTEGER);
        for (int i = 0;
             i < 200;
             i++
        ) {
            dict.insert(i, "pee");
        }
        var s = dict.toString();
        System.out.println(s);
        s.chars().forEach(a -> {
            if (a == ',') {
                v.getAndIncrement();
            }
        });
        System.out.println(v);
    }
}
