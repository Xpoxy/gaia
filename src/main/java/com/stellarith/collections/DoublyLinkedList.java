package com.stellarith.collections;

import com.stellarith.range.NonNegative;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

public class DoublyLinkedList<T> {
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

    @Nullable
    public Node<T> frontNode() {
        return this.head;
    }

    @Nullable
    public T front() {
        Node<T> node = this.frontNode();
        if (node == null) {
            return null;
        }
        return node.getValue();
    }

    @Nullable
    public Node<T> backNode() {
        return this.tail;
    }

    @Nullable
    public T back() {
        Node<T> node = this.backNode();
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

    @Nullable
    private Node<T> popFrontNode() {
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
        //head.unlinkSelf();
        return head;
    }

    @Nullable
    public T popFront() {
        Node<T> node = this.popFrontNode();
        if (node == null) {
            return null;
        }
        return node.getValue();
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

    @Nullable
    private Node<T> popBackNode() {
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
        //tail.unlinkSelf();
        return tail;
    }

    @Nullable
    public T popBack() {
        Node<T> node = this.popBackNode();
        if (node == null) {
            return null;
        }
        return node.getValue();
    }

    private Node<T> getNodeUnchecked(int index) {
        Node<T> cur;
        int len = this.length();
        if (this.isCloserToHead(index)) {
            cur = this.head.skipUnchecked(index - 1);
        } else {
            cur = this.tail.reverseSkipUnchecked(len - 1 - (index - 1));
        }
        return cur;
    }

    @Nullable
    private <U> U boundsGuard(int index, Supplier<U> front, Supplier<U> back)
        throws IndexOutOfBoundsException {
        int len = this.length();
        if (index >= len) {
            throw new IndexOutOfBoundsException();
        } else if (index == 0) {
            return front.get();
        } else if (index == len - 1) {
            return back.get();
        }
        return null;
    }

    private boolean boundsGuard(
        int index,
        int lenOffset,
        Runnable front,
        Runnable back
    ) throws IndexOutOfBoundsException {
        int len = this.length() + lenOffset;
        if (index >= len) {
            throw new IndexOutOfBoundsException();
        } else if (index == 0) {
            front.run();
            return true;
        } else if (index == (len - 1)) {
            back.run();
            return true;
        }
        return false;
    }

    private boolean boundsGuard(int index, Runnable front, Runnable back)
        throws IndexOutOfBoundsException {
        return this.boundsGuard(index, 0, front, back);
    }

    public Node<T> getNode(NonNegative<Integer> index)
        throws IndexOutOfBoundsException {
        int indexValue = index.getValue();

        Node<T> boundsGuard = this.boundsGuard(
            indexValue,
            this::frontNode,
            this::backNode
        );
        if (boundsGuard != null) {
            return boundsGuard;
        }

        return this.getNodeUnchecked(index.getValue());
    }

    public T get(NonNegative<Integer> index) {
        return this.getNode(index).getValue();
    }

    public void insert(NonNegative<Integer> index, T value)
        throws IndexOutOfBoundsException {
        int indexValue = index.getValue();

        boolean boundsGuard = this.boundsGuard(
            indexValue,
            1,
            () -> this.pushFront(value),
            () -> this.pushBack(value)
        );
        if (boundsGuard) {
            return;
        }

        Node<T> cur = this.getNodeUnchecked(indexValue);
        Node<T> inserted = new Node<>(value, cur, cur.next());
        cur.next.prev = inserted;
        cur.next = inserted;
        this.length++;
    }

    public boolean isCloserToHead(int index) {
        return index - 1 <= this.length() - 1 - (index - 1);
    }

    private Node<T> removeNode(NonNegative<Integer> index)
        throws IndexOutOfBoundsException {
        int indexValue = index.getValue();

        Node<T> boundsGuard = this.boundsGuard(
            indexValue,
            this::popFrontNode,
            this::popBackNode
        );
        if (boundsGuard != null) {
            return boundsGuard;
        }

        Node<T> cur = this.getNodeUnchecked(indexValue + 1);
        cur.prev.next = cur.next();
        cur.next.prev = cur.prev();
        //cur.unlinkSelf();
        this.length--;
        return cur;
    }

    public T remove(NonNegative<Integer> index) {
        return this.removeNode(index).getValue();
    }

    public DoublyLinkedList<T> splitOff(NonNegative<Integer> index)
        throws IndexOutOfBoundsException {
        int indexValue = index.getValue();

        DoublyLinkedList<T> boundsGuard = this.boundsGuard(
            indexValue, () -> {
                DoublyLinkedList<T> other = new DoublyLinkedList<>(
                    this.length,
                    this.head,
                    this.tail
                );
                this.head = null;
                this.tail = null;
                this.length = 0;
                return other;
            }, () -> {
                Node<T> otherTail = new Node<>(this.popBack());
                return new DoublyLinkedList<>(1, otherTail, otherTail);
            }
        );
        if (boundsGuard != null) {
            return boundsGuard;
        }

        Node<T> cur = this.getNodeUnchecked(indexValue);
        Node<T> otherHead;
        if (this.isCloserToHead(indexValue)) {
            otherHead = cur.next;
        } else {
            otherHead = cur.prev;
        }

        otherHead.prev = null;
        cur.next = null;
        int otherLen = this.length() - indexValue - 1;
        DoublyLinkedList<T> other = new DoublyLinkedList<>(
            otherLen,
            otherHead,
            this.tail
        );
        this.tail = cur;
        this.length = indexValue + 1;
        return other;
    }

    public void clear() {
        this.length = 0;
        this.head = null;
        this.tail = null;
    }

    public Optional<Integer> findFirst(Predicate<T> filter) {
        Node<T> cur = this.head;
        int i = 0;
        while (cur != null) {
            if (filter.test(cur.getValue())) {
                return Optional.of(i);
            }
            cur = cur.next();
            i++;
        }
        return Optional.empty();
    }

    public Optional<Integer> findLast(Predicate<T> filter) {
        Node<T> cur = this.tail;
        int i = this.length() - 1;
        while (cur != null) {
            if (filter.test(cur.getValue())) {
                return Optional.of(i);
            }
            cur = cur.prev();
            i--;
        }
        return Optional.empty();
    }

    public boolean contains(T value) {
        return this.findFirst((v) -> v == value).isPresent();
    }

    public boolean containsEndian(T value) {
        return this.findLast((v) -> v == value).isPresent();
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

    public static class Node<T> {
        private final T value;

        private Node<T> prev;
        private Node<T> next;

        private Node(T value, Node<T> prev, Node<T> next) {
            this.value = value;
            this.prev = prev;
            this.next = next;
        }

        private Node(T value, Node<T> prev) {
            this(value, prev, null);
        }

        public Node(T value) {
            this(value, null, null);
        }

        public T getValue() {
            return this.value;
        }

        @Nullable
        public Node<T> prev() {
            return this.prev;
        }

        @Nullable
        public Node<T> next() {
            return this.next;
        }

        private void unlinkSelf() {
            this.next = null;
            this.prev = null;
        }

        private void unlinkNeighbors() {
            Node<T> next = this.next();
            if (next != null) {
                next.prev = null;
            }
            Node<T> prev = this.prev();
            if (prev != null) {
                prev.next = null;
            }
        }

        private void unlink() {
            this.unlinkNeighbors();
            this.unlinkSelf();
        }

        private Node<T> skipUnchecked(int by) {
            Node<T> cur = this;
            for (int i = 0;
                 i < by;
                 i++
            ) {
                cur = cur.next;
            }
            return cur;
        }

        private Node<T> reverseSkipUnchecked(int by) {
            Node<T> cur = this;
            for (int i = 0;
                 i < by;
                 i++
            ) {
                cur = cur.prev;
            }
            return cur;
        }
    }
}
