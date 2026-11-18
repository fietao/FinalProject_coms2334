public class MyLinkedList<T> extends java.util.AbstractList<T>{
    private class Node{
        private T data;
        private  Node next;
    }

    private  Node head;
    private int size;
    public void addFirst(T item){
        Node test1 = new Node();
        test1.data = item;
        test1.next = head;
        head = test1;
        size += 1;
    }
    public String toString(){
        String result = "[";
        Node cur = head;
        while(cur != null){
            if(cur != head){
                result += ",";
            }
            result += cur.data;
            cur = cur.next;
        }
        return result + "]";
    }

    public int size(){
        return size;
    }
    
    public T get(int i){
       Node cur = head;
       for(int k = 0; k < i;k ++){
        cur = cur.next;
       }
       return cur.data;

    } 

      public T removeFirst() {
    T saved = head.data;       
      head = head.next;         
      size -= 1;               
    return saved;              
  }

    public boolean  add(T item){
    if(head == null){
        addFirst(item);
        return true; }
    Node test1 = new Node();
    test1.data = item;
    Node cur = head;
    while(cur.next != null){
        cur = cur.next;
    }
    cur.next = test1; size += 1;
    return true;
  }
  public void add(int i, T item){
     if (i == 0) {                    
          addFirst(item);              
          return;
      }
      Node test1 = new Node();        
      test1.data = item;

      Node cur = head;
      for (int k = 0; k < i -1; k++) {    
          cur = cur.next;
      }
      test1.next = cur.next;           
      cur.next = test1;                 
      size += 1;
  }
   public T remove(int i) {
      if (i == 0) {
          return removeFirst();         }
      Node cur = head;
      for (int k = 0; k < i -1; k++) { 
          cur = cur.next;              
      }
      T saved = cur.next.data;        
      cur.next = cur.next.next;        
      size -= 1;
      return saved;
  }
}
/* 

  LinkedList: add a tail pointer (insert at the end goes from 100k steps to 1)

  1. Add a field Node tail; next to head.
  2. Keep tail pointing at the last node. That means updating it in every method that can change the last node:

  ┌──────────────────┬────────────────────────────────────────────────────────────────────────────────────────┐
  │      Method      │                                      What to add                                       │
  ├──────────────────┼────────────────────────────────────────────────────────────────────────────────────────┤
  │ addFirst         │ If the list was empty, tail = the new node too                                         │
  ├──────────────────┼────────────────────────────────────────────────────────────────────────────────────────┤
  │ add(T) (line 49) │ Delete the walking loop. Link the new node after tail, then move tail to the new node. │
  ├──────────────────┼────────────────────────────────────────────────────────────────────────────────────────┤
  │ add(int, T)      │ If i == size, call add(item) instead of walking.                                       │
  ├──────────────────┼────────────────────────────────────────────────────────────────────────────────────────┤
  │ removeFirst      │ If the list is now empty, set tail to null.                                            │
  ├──────────────────┼────────────────────────────────────────────────────────────────────────────────────────┤
  │ remove(int)      │ If you removed the last node, set tail to cur, the node before it.                     │
  └──────────────────┴────────────────────────────────────────────────────────────────────────────────────────┘

  Catch: removing the last node is still slow, because a singly list has no way to step back from tail and has to walk to find the
  node before it. Only doubly linked lists fix that, and the handout says singly. Put that on your poster as a finding: "a tail
  pointer speeds up insert-at-end but not delete-at-end."

  Check: rerun MyLinkedListTest. All the outputs should match the comments as before, and add-at-end in TestCases should drop from ms
  to µs.

  Do one list at a time, run its test, and paste the output. */