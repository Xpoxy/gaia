package com.stellarith.gaia;

import com.stellarith.collections.DoublyLinkedList;
import com.stellarith.collections.Vec;

public class Main {
    public static void main(String[] args) {
        DoublyLinkedList<Integer> dd = new DoublyLinkedList<>();
        dd.push(3);
        dd.push(4);
        dd.push(5);
        System.out.println(dd);
        Vec<Integer> vec = new Vec<>();
        vec.push(24);
        vec.push(12);
        vec.push(3);
        vec.push(4);
        vec.push(dd);
        System.out.println(vec);
    }
}
