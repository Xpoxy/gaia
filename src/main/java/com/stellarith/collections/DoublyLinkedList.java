package com.stellarith.collections;

import com.stellarith.range.NonNegative;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DoublyLinkedList<T> extends List<T> {
    private int length;
    private Node<T> head;
    private Node<T> tail;

    @Nullable
    private Node<T> cur;
    private int curIndex;

    private DoublyLinkedList(int length, Node<T> head, Node<T> tail) {
        this.length = length;
        this.head = head;
        this.tail = tail;

        this.cur = null;
        this.curIndex = -1;
    }

    public DoublyLinkedList() {
        this(0, null, null);
    }

    public DoublyLinkedList(DoublyLinkedList<T> contents) {
        this();
        for (T content : contents) {
            this.push(content);
        }
    }

    private void resetCur() {
        this.cur = null;
        this.curIndex = -1;
    }

    private void setCur(Node<T> node, int index) {
        this.cur = node;
        this.curIndex = index;
    }

    @Override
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

    @Override
    public void push(T value) {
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

    /// Remove the node value from the back and return it.
    @Nullable
    private Node<T> popNode() {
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

    /// Remove the node value from the back and return its value.
    @Override
    @Nullable
    public T pop() {
        Node<T> node = this.popNode();
        if (node == null) {
            return null;
        }
        return node.getValue();
    }

    protected Node<T> getNodeRaw(int index) {
        int len = this.length();
        Node<T> node;

        if (this.cur != null && index == this.curIndex) {
            return this.cur;
        } else if (index == 0) {
            node = this.frontNode();
        } else if (index == len - 1) {
            node = this.backNode();
        } else {
            int distTail = len - 1 - index;
            int distCur = this.cur != null
                ? Math.abs(index - this.curIndex)
                : Integer.MAX_VALUE;

            if (distCur < Math.min(index, distTail)) {
                node = index > this.curIndex
                    ? this.cur.skipUnchecked(index -
                                             this.curIndex)
                    : this.cur.reverseSkipUnchecked(this.curIndex - index);
            } else if (this.isCloserToHead(index)) {
                node = this.head.skipUnchecked(index);
            } else {
                node = this.tail.reverseSkipUnchecked(distTail);
            }
        }

        this.setCur(node, index);
        return node;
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
        int at = index.getValue();
        if (at >= this.length()) {
            throw new IndexOutOfBoundsException();
        }
        return this.getNodeRaw(at);
    }

    @Override
    public T get(NonNegative<Integer> index) throws IndexOutOfBoundsException {
        return this.getNode(index).getValue();
    }

    @Override
    public void set(NonNegative<Integer> index, T value)
        throws IndexOutOfBoundsException {
        this.getNode(index).value = value;
    }

    @Override
    public void insert(NonNegative<Integer> index, T value)
        throws IndexOutOfBoundsException {
        int indexValue = index.getValue();

        boolean boundsGuard = this.boundsGuard(
            indexValue,
            1,
            () -> this.pushFront(value),
            () -> this.push(value)
        );
        if (boundsGuard) {
            return;
        }

        Node<T> cur = this.getNodeRaw(indexValue);
        Node<T> inserted = new Node<>(value, cur, cur.next());
        cur.next.prev = inserted;
        cur.next = inserted;
        this.length++;
    }

    public boolean isCloserToHead(int index) {
        return index <= this.length() - 1 - index;
    }

    private Node<T> removeNode(NonNegative<Integer> index)
        throws IndexOutOfBoundsException {
        int indexValue = index.getValue();

        Node<T> boundsGuard = this.boundsGuard(
            indexValue,
            this::popFrontNode,
            this::popNode
        );
        if (boundsGuard != null) {
            return boundsGuard;
        }

        Node<T> removed = this.getNodeRaw(indexValue + 1);
        removed.prev.next = removed.next();
        removed.next.prev = removed.prev();
        //removed.unlinkSelf();
        this.length--;

        if (this.cur == removed) {
            this.resetCur();
        }

        return removed;
    }

    @Override
    public T remove(NonNegative<Integer> index) {
        return this.removeNode(index).getValue();
    }

    @Override
    public @NotNull Iterator<T> iterator() {
        Node<T> start = this.head;
        return new Iterator<>() {
            private Node<T> cursor = start;

            @Override
            public boolean hasNext() {
                return cursor != null;
            }

            @Override
            public T next() {
                if (cursor == null) {
                    throw new NoSuchElementException();
                }
                T value = cursor.getValue();
                cursor = cursor.next();
                return value;
            }
        };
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
                Node<T> otherTail = new Node<>(this.pop());
                return new DoublyLinkedList<>(1, otherTail, otherTail);
            }
        );
        if (boundsGuard != null) {
            return boundsGuard;
        }

        Node<T> cur = this.getNodeRaw(indexValue);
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

        if (this.curIndex >= indexValue) {
            this.resetCur();
        }

        this.tail = cur;
        this.length = indexValue + 1;
        return other;
    }

    @Override
    public void clear() {
        this.length = 0;
        this.head = null;
        this.tail = null;
    }

    @Override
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

    @Override
    public DoublyLinkedList<T> clone() {
        return new DoublyLinkedList<>(this);
    }

    @Override
    @SuppressWarnings("unchecked")
    public T[] toArray() {
        T[] arr = (T[]) new Object[this.length()];
        int i = 0;
        for (T t : this) {
            arr[i] = t;
            i++;
        }
        return arr;
    }

    public static class Node<T> {
        private T value;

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

        public void setValue(T value) {
            this.value = value;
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

        @Override
        public String toString() {
            return "Node{value=" +
                   value +
                   ", prev=" +
                   (prev == null ? null : prev.hashCode()) +
                   ", next=" +
                   (next == null ? null : next.hashCode()) +
                   '}';
        }
    }
}
