import java.util.*;

public class Experiment {

    static long timeInsertBegin(List<Integer> list, int n) {
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.add(0, 100);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeInsertEnd(List<Integer> list, int n) {
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.add(100);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeInsertMiddle(List<Integer> list, int n) {
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.add(list.size() / 2, 100);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeDeleteBegin(List<Integer> list, int n) {
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.remove(0);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeDeleteMiddle(List<Integer> list, int n) {
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.remove(list.size() / 2);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeDeleteEnd(List<Integer> list, int n) {
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.remove(list.size() - 1);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeOp(String Op, List<Integer> list, int n) {
        if (Op.equals("insertBegin")) {
            return timeInsertBegin(list, n);
        } else if (Op.equals("insertEnd")) {
            return timeInsertEnd(list, n);
        } else if (Op.equals("insertMiddle")) {
            return timeInsertMiddle(list, n);
        } else if (Op.equals("deleteBegin")) {
            return timeDeleteBegin(list, n);
        } else if (Op.equals("deleteMiddle")) {
            return timeDeleteMiddle(list, n);
        } else if (Op.equals("deleteEnd")) {
            return timeDeleteEnd(list, n);
        } else {
            throw new IllegalArgumentException("unknown op: " + Op);
        }
    }

    static List<Integer> newList(String name) {
        if (name.equals("MyArrayList")) {
            return new MyArrayList<>();
        } else if (name.equals("MyLinkedList")) {
            return new MyLinkedList<>();
        } else if (name.equals("ArrayList")) {
            return new ArrayList<>();
        } else {
            return new LinkedList<>();
        }
    }

    static long average(String name, String op, int n) {
        timeOp(op, newList(name), n);
        long total = 0;
        for (int run = 0; run < 10; run++) {
            total += timeOp(op, newList(name), n); // fresh list each run
        }
        return total / 10;
    }

    public static void main(String[] args) {
        int n = 10000;
        String[] names = {"MyArrayList", "MyLinkedList", "ArrayList", "LinkedList"};
        for (String name : names) {
            System.out.println(name + " avg: " + average(name, "deleteBegin", n));
        }
    }
}
