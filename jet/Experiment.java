  import java.util.*;

  public class Experiment {


static long timeInsertBegin(List<Integer> list, int n) {
    for (int i = 0; i < n; i++) {
        list.add(i);
    }

    // 2. Time one insert at index 0
    long start = System.nanoTime();
    list.add(0, 100);
    long end = System.nanoTime();

    // 3. Return time
    return end - start;
}

    public static void main(String[] args) {
        long total = 0;
        int n = 10000;
                timeInsertBegin(new ArrayList<>(), n);

        for(int run = 0; run < 10; run++){
            total += timeInsertBegin(new ArrayList<>(), n);
        }
          System.out.println("MyArrayList avg: " + total /10); 
        System.out.println("MyArrayList:  " + timeInsertBegin(new MyArrayList<>(), n));
        System.out.println("MyLinkedList: " + timeInsertBegin(new MyLinkedList<>(), n));
        System.out.println("ArrayList:    " + timeInsertBegin(new ArrayList<>(), n));
        System.out.println("LinkedList:   " + timeInsertBegin(new LinkedList<>(), n));
    }
}
