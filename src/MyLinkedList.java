import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<T> extends java.util.AbstractList<T> {

    private class Node {
        private T data;
        private Node next;
    }

    private Node head;
    private Node tail;
    private int size;

    public void addFirst(T item) {
        Node test1 = new Node();
        test1.data = item;
        test1.next = head;
        head = test1;

        if (size == 0) {
            tail = test1;
        }

        size++;
    }

    public String toString() {
        String result = "[";
        Node cur = head;

        while (cur != null) {
            if (cur != head) {
                result += ",";
            }

            result += cur.data;
            cur = cur.next;
        }

        return result + "]";
    }

    public int size() {
        return size;
    }

    public T get(int i) {
        if (i < 0 || i >= size) {
            throw new IndexOutOfBoundsException();
        }

        Node cur = head;

        for (int k = 0; k < i; k++) {
            cur = cur.next;
        }

        return cur.data;
    }

    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException();
        }

        T saved = head.data;
        head = head.next;
        size--;

        if (size == 0) {
            tail = null;
        }

        return saved;
    }

    public boolean add(T item) {
        if (head == null) {
            addFirst(item);
            return true;
        }

        Node test1 = new Node();
        test1.data = item;

        tail.next = test1;
        tail = test1;

        size++;

        return true;
    }

    public void add(int i, T item) {
        if (i < 0 || i > size) {
            throw new IndexOutOfBoundsException();
        }

        if (i == 0) {
            addFirst(item);
            return;
        }

        if (i == size) {
            add(item);
            return;
        }

        Node test1 = new Node();
        test1.data = item;

        Node cur = head;

        for (int k = 0; k < i - 1; k++) {
            cur = cur.next;
        }

        test1.next = cur.next;
        cur.next = test1;

        size++;
    }

    public T remove(int i) {
        if (i < 0 || i >= size) {
            throw new IndexOutOfBoundsException();
        }

        if (i == 0) {
            return removeFirst();
        }

        Node cur = head;

        for (int k = 0; k < i - 1; k++) {
            cur = cur.next;
        }

        T saved = cur.next.data;
        cur.next = cur.next.next;

        if (i == size - 1) {
            tail = cur;
        }

        size--;

        return saved;
    }

    @Override
    public Iterator<T> iterator() {
        return new LinkedListIterator();
    }

    private class LinkedListIterator implements Iterator<T> {
        private Node cur = head;

        @Override
        public boolean hasNext() {
            return cur != null;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            T saved = cur.data;
            cur = cur.next;

            return saved;
        }
    }
}