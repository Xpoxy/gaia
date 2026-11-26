package com.stellarith.gaia;

import com.stellarith.Math;
import com.stellarith.collections.DoublyLinkedList;
import com.stellarith.range.NonNegative;

public class Main {
    public static void main(String[] args) {
        DoublyLinkedList<Integer> ll = new DoublyLinkedList<>();
        ll.pushBack(5);
        ll.pushBack(12);
        ll.pushBack(8);
        ll.pushBack(24);
        ll.pushFront(87);
        System.out.println(ll);
        System.out.println(ll.splitOff(NonNegative.of(0)));
        System.out.println(ll);
        System.out.println(Math.nextPrime(Math.nextPrime(53 * 2) * 2));
    }
}
