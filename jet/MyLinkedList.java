public class MyLinkedList <T>{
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
    public void add(T node){
    }
      public T removeFirst() {
    T saved = head.data;       
      head = head.next;         
      size -= 1;               
    return saved;              
  }

  public void add(int i, T item){
    
  }

}
