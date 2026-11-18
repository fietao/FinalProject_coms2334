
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

    // TODO (Garrett) 1: write timeTraverse(List<Integer> list, int n)
    //   - Same shape as the methods above: fill loop (to n), start, ..., end, return end - start.
    //   - Between start and end: NO 1000 loop. Visit every item once with a for-each loop:
    //       long sum = 0;  for (int x : list) { sum += x; }
    //     (sum makes Java really read each item, so the loop can't be skipped)
    //
    // TODO (Garrett) 2: write timeRandomAccess(List<Integer> list, int n)
    //   - Same shape: fill loop (to n), start, ..., end, return end - start.
    //   - Before start: make a Random with a fixed seed, e.g. new Random(42), so every list gets the same indexes.
    //   - Between start and end: 100 lookups, each list.get(random index from 0 to list.size() - 1). Add each to a sum.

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
        // TODO (Garrett) 3: add two more else-if branches here:
        //   "traverse" -> timeTraverse(list, n)    "randomAccess" -> timeRandomAccess(list, n)
        //   Spell the names exactly like this (case matters; a typo hits the throw below).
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
        // TODO (Garrett) 4: add "traverse" and "randomAccess" to the end of this array.
        // TODO (Jet): put op in the println below: op + " " + name + " avg: " + ...
        String [] ops = {"insertBegin", "insertEnd", "insertMiddle", "deleteBegin", "deleteMiddle", "deleteEnd"};
        for(String op: ops){
        for (String name : names) {
            System.out.println(name + " avg: " + average(name, op, n));
        }}
    }
}
