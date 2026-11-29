import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class Experiment {
    private static final int SEED = 42;

    static Object make(String type, int i) {
        if (type.equals("Integer")) {
            return i;
        } else {
            return "s" + i;
        }
    }

    static long timeInsertBegin(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        Object value = make(type, 100);

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.add(0, value);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeInsertEnd(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        Object value = make(type, 100);

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.add(value);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeInsertMiddle(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        Object value = make(type, 100);

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.add(list.size() / 2, value);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeDeleteBegin(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.remove(0);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeDeleteMiddle(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.remove(list.size() / 2);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeDeleteEnd(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            list.remove(list.size() - 1);
        }
        long end = System.nanoTime();

        return end - start;
    }

    static long timeTraverse(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        long start = System.nanoTime();
        long sum = 0;

        for (Object x : list) {
            sum += x.hashCode();
        }

        long end = System.nanoTime();

        return end - start;
    }

    static long timeRandomAccess(List<Object> list, int n, String type) {
        for (int i = 0; i < n; i++) {
            list.add(make(type, i));
        }

        Random rand = new Random(SEED);

        long start = System.nanoTime();
        long sum = 0;

        for (int i = 0; i < 100; i++) {
            sum += list.get(rand.nextInt(list.size())).hashCode();
        }

        long end = System.nanoTime();

        return end - start;
    }

    static long timeOp(String Op, List<Object> list, int n, String type) {
        if (Op.equals("insertBegin")) {
            return timeInsertBegin(list, n, type);
        } else if (Op.equals("insertEnd")) {
            return timeInsertEnd(list, n, type);
        } else if (Op.equals("insertMiddle")) {
            return timeInsertMiddle(list, n, type);
        } else if (Op.equals("deleteBegin")) {
            return timeDeleteBegin(list, n, type);
        } else if (Op.equals("deleteMiddle")) {
            return timeDeleteMiddle(list, n, type);
        } else if (Op.equals("deleteEnd")) {
            return timeDeleteEnd(list, n, type);
        } else if (Op.equals("traverse")) {
            return timeTraverse(list, n, type);
        } else if (Op.equals("randomAccess")) {
            return timeRandomAccess(list, n, type);
        } else {
            throw new IllegalArgumentException("unknown op: " + Op);
        }
    }

    static List<Object> newList(String name) {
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

    static long average(String name, String op, int n, String type) {
        timeOp(op, newList(name), n, type);

        long total = 0;

        for (int run = 0; run < 10; run++) {
            total += timeOp(op, newList(name), n, type);
        }

        return total / 10;
    }

    public static void main(String[] args) throws IOException {
        int[] n = {10000, 50000, 100000, 300000, 500000};

        String[] names = {
            "MyArrayList", "MyLinkedList",
            "ArrayList", "LinkedList"
        };

        String[] ops = {
            "insertBegin", "insertEnd", "insertMiddle",
            "deleteBegin", "deleteMiddle", "deleteEnd",
            "traverse", "randomAccess"
        };

        String[] types = {"Integer", "String"};

        PrintWriter out = new PrintWriter("../results/results-2026-11-29.csv");

        out.println("size,operation,structure,type,avgNanos");

        for (int N : n) {
            for (String op : ops) {
                for (String name : names) {
                    for (String type : types) {
                        long avg = average(name, op, N, type);

                        System.out.println(N + " " + op + " "
                            + name + " " + type + " avg: " + avg);

                        out.println(N + "," + op + "," 
                            + name + "," + type + "," + avg);
                    }
                }
            }
        }

        out.close();
    }
}