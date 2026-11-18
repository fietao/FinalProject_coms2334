  import java.util.*;

  public class Experiment {


static long timeInsertBegin(List<Integer> list, int n) {
     for (int i = 0; i < n; i++) {
        list.add(i);}
    long start = System.nanoTime();
    for(int i =0; i < 1000; i++){
    list.add(0, 100);}
    long end = System.nanoTime();
   
    return end - start;
}

static long timeInsertEnd(List<Integer> list, int n) {
    for (int i = 0; i < n; i++) {
        list.add(i);
    }
    long start = System.nanoTime();
    for(int i =0; i < 1000; i++){
    list.add( 100);}
    long end = System.nanoTime();

    return end - start;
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
  static long average(String name, int n) {
      //timeInsertBegin(newList(name), n);
      timeInsertEnd(newList(name), n);            // warm-up
      long total = 0;
      for (int run = 0; run < 10; run++) {
        
          total += timeInsertEnd(newList(name), n);   // fresh list each run
      }
      return total / 10;
  }

    public static void main(String[] args) {
        int n = 10000;
        String[] names = {"MyArrayList", "MyLinkedList", "ArrayList", "LinkedList"};
        for (String name : names) {
      System.out.println(name + " avg: " + average(name, n));
        }

    }
}
