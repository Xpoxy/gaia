package com.stellarith.gaia;

import com.stellarith.collections.HashMap;
import com.stellarith.hash.Hashers;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        HashMap<Integer, String> dict = new HashMap<>(Hashers.INTEGER);
        for (int i = 0;
             i < 200;
             i++
        ) {
            dict.insert(i, "pee");
        }
        for (HashMap.Entry<Integer, String> pair : dict) {
            System.out.println(pair);
        }
    }
}
