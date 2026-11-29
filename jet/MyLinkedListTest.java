
    public class MyLinkedListTest {
    public static void main(String[] args) {
        MyLinkedList<String> list = new MyLinkedList<>();
        MyArrayList<String> array = new MyArrayList<>();
        

        System.out.println("Empty: " + list);           // []
        System.out.println("Size: " + list.size());     // 0

        list.addFirst("c");
        list.addFirst("b");
        list.addFirst("a");
        System.out.println("Add first: " + list);       // [a,b,c]

        System.out.println("Get first: " + list.get(0)); // a
        System.out.println("Get last: " + list.get(2));  // c

        System.out.println("Remove first: " + list.removeFirst()); // a
        System.out.println("List: " + list);            // [b,c]

        list.add("d");
        System.out.println("Add end: " + list);         // [b,c,d]

        list.add(1, "m");
        System.out.println("Add middle: " + list);      // [b,m,c,d]

        list.add(0, "S");
        list.add(list.size(), "E");
        System.out.println("Add front and end: " + list); // [S,b,m,c,d,E]
        System.out.println("Size: " + list.size());     // 6

        System.out.println("Remove middle: " + list.remove(2)); // m
        System.out.println("Remove front: " + list.remove(0));  // S
        System.out.println("Remove last: " + list.remove(list.size() - 1)); // E
        System.out.println("List: " + list);            // [b,c,d]

        list.add("z");
        System.out.println("Add again: " + list);       // [b,c,d,z]

        MyLinkedList<String> empty = new MyLinkedList<>();
        empty.add("x");
        System.out.println("Add to empty: " + empty);   // [x]

        MyLinkedList<Integer> numbers = new MyLinkedList<>();
        for (int i = 0; i < 5; i++) {
            numbers.add(i * 10);
        }

        System.out.println("Numbers: " + numbers);      // [0,10,20,30,40]
        System.out.println("Remove middle: " + numbers.remove(2)); // 20
    }
}

