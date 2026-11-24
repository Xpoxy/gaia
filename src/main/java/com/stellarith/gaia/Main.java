package com.stellarith.gaia;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Vec;
import com.stellarith.hash.Hashers;

public class Main {
    public static void main(String[] args) {
        Vec<Integer> vec = new Vec<>();
        System.out.println(vec);
        for (int i = 1;
             i <= 5;
             i++
        ) {
            vec.push(i);
        }
        System.out.println(vec);
        for (int i = 1;
             i <= 5;
             i++
        ) {
            vec.push(i);
        }
        System.out.println(vec);

        HashMap<Integer, Integer> map = new HashMap<>(Hashers.INTEGER);
        System.out.println(map);
        map.insert(5, 12);
        map.insert(21, 18);
        map.insert(14, 87);
        for (int i = 1;
             i <= 48;
             i++
        ) {
            map.insert(i, i + 1);
        }
        System.out.println(map);
    }
}
