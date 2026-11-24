package com.stellarith.collections;

import com.stellarith.range.NonNegative;

public class DoublyLinkedList<T> {
    public static class Node<T> {
        private final T value;

        private Node<T> prev;
        private Node<T> next;

        public Node(T value, Node<T> prev, Node<T> next) {
            this.value = value;
            this.prev = prev;
            this.next = next;
        }

        public Node(T value, Node<T> prev) {
            this(value, prev, null);
        }

        public Node(T value) {
            this(value, null, null);
        }

        public T getValue() {
            return this.value;
        }

        public Node<T> prev() {
            return this.prev;
        }

        public Node<T> next() {
            return this.next;
        }
    }

    private int length;
    private Node<T> head;
    private Node<T> tail;

    private DoublyLinkedList(int length, Node<T> head, Node<T> tail) {
        this.length = length;
        this.head = head;
        this.tail = tail;
    }

    public DoublyLinkedList() {
        this(0, null, null);
    }

    public int length() {
        return this.length;
    }

    public boolean isEmpty() {
        return this.length() < 1;
    }

    public Node<T> frontNode() {
        return this.head;
    }

    public T front() {
        Node<T> node = this.head;
        if (node == null) {
            return null;
        }
        return node.getValue();
    }

    public Node<T> backNode() {
        return this.tail;
    }

    public T back() {
        Node<T> node = this.tail;
        if (node == null) {
            return null;
        }
        return node.getValue();
    }

    public void pushFront(T value) {
        Node<T> oldHead = this.head;
        Node<T> node = new Node<>(value);
        node.next = oldHead;
        if (oldHead != null) {
            oldHead.prev = node;
        }
        if (this.isEmpty()) {
            this.tail = node;
        }
        this.length++;
        this.head = node;
    }

    public T popFront() {
        Node<T> head = this.head;
        if (head == null) {
            return null;
        }
        Node<T> next = head.next;
        if (next != null) {
            next.prev = null;
        }
        this.head = next;
        this.length--;
        return head.getValue();
    }

    public void pushBack(T value) {
        Node<T> oldTail = this.tail;
        Node<T> node = new Node<>(value);
        node.prev = oldTail;
        if (oldTail != null) {
            oldTail.next = node;
        }
        if (this.isEmpty()) {
            this.head = node;
        }
        this.length++;
        this.tail = node;
    }

    public T popBack() {
        Node<T> tail = this.tail;
        if (tail == null) {
            return null;
        }
        Node<T> prev = tail.prev;
        if (prev != null) {
            prev.next = null;
        }
        this.tail = prev;
        this.length--;
        return tail.getValue();
    }

    public DoublyLinkedList<T> splitOff(NonNegative<Integer> at)
        throws IndexOutOfBoundsException {
        int atValue = at.getValue();
        int len = this.length();
        if (atValue >= len) {
            throw new IndexOutOfBoundsException();
        }

        if (atValue == 0) {
            DoublyLinkedList<T> other = new DoublyLinkedList<>(
                this.length,
                this.head,
                this.tail
            );
            this.head = null;
            this.tail = null;
            this.length = 0;
            return other;
        } else if (atValue == len - 1) {
            Node<T> otherTail = new Node<>(this.popBack());
            return new DoublyLinkedList<>(1, otherTail, otherTail);
        }

        Node<T> cur;
        Node<T> otherHead;
        if (atValue - 1 <= len - 1 - (atValue - 1)) {
            cur = this.head;
            for (int i = 0;
                 i < atValue - 1;
                 i++
            ) {
                cur = cur.next(); // should exist
            }
            otherHead = cur.next();
        } else {
            cur = this.tail;
            for (int i = 0;
                 i < len - 1 - (atValue - 1);
                 i++
            ) {
                cur = cur.prev(); // should exist
            }
            otherHead = cur.prev();
        }
        otherHead.prev = null;
        cur.next = null;
        int otherLen = this.length() - atValue - 1;
        DoublyLinkedList<T> other = new DoublyLinkedList<>(
            otherLen,
            otherHead,
            this.tail
        );
        this.tail = cur;
        this.length = atValue + 1;
        return other;
    }

    public void clear() {
        this.length = 0;
        this.head = null;
        this.tail = null;
    }

    public boolean contains(T value) {
        Node<T> cur = this.head;
        while (cur != null) {
            if (cur.getValue() == value) {
                return true;
            }
            cur = cur.next();
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[ ");
        Node<T> cur = this.head;
        while (cur != null) {
            builder.append(cur.getValue());
            builder.append(", ");
            cur = cur.next();
        }
        builder.setLength(builder.length() - (this.length() > 0 ? 2 : 1));
        builder.append(" ]");
        return builder.toString();
    }
}
