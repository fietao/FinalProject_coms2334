
public class MyArrayList<T> extends java.util.AbstractList<T>{
    private Object[] array;
    private int size = 0;

    public MyArrayList() {
        array = new Object[10];
    }
    
    public boolean add(T object) {
        if (object != null) {
            if (size == array.length) {
            	grow();
            }

            array[size] = (Object) object;
            size++;
        }
		return true;
    }
    
    public void add(int index, T object) {
    	if (index > size) {
    		throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
    	}
    	
    	if (size == array.length) {
        	grow();
        }
    	
    	System.arraycopy(array, index, array, index + 1, size-index);
    	array[index] = (Object) object;
    	size++;
    }
    
    public T remove(int index ) {
    	T t = get(index);
    	
    	
		System.arraycopy(array, index + 1, array, index , size - index -1);
		size -= 1;
		array[size] =null;

    	
    	return t;
    }
    
    public T get(int index) {
    	return (T) array[index];
    }
    
    public int size() {
    	return size;
    }
    
    public void grow() {
    	Object[] tempArray = array;
    	array = new Object[(int)(array.length * 1.5)];	// Expand the array size by 50%, truncate
    	
    	for (int i = 0; i < size; i++) {
    		array[i] = tempArray[i];
    	}
    }
    
    public String toString() {
    	String arrayString = "";
    	
    	for (int i = 0; i < array.length; i++) {
    		if (array[i] != null) {
    			if (i != 0) {
        			arrayString += ", ";
        		}
    			
    			arrayString += array[i];
    		}
    	}
    	
    	return String.format("[%s]", arrayString);
    }
}
