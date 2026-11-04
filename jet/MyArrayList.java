import java.util.Arrays;

public class MyArrayList<T> {
    private Object[] array;
    private int size = 0;

    public MyArrayList() {
        array = new Object[10];
    }
    
    public void add(T object) {
        if (object != null) {
            if (size == array.length) {
            	grow();
            }

            array[size] = (Object) object;
            size++;
        }
    }
    
    public void add(int index, T object) {
    	if (index > size) {
    		throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
    	}
    	
    	if (size == array.length) {
        	grow();
        }
    	
    	Object[] tempArray = Arrays.copyOf(array, array.length);
    	for (int i = index; i < size; i++) {
    		array[i + 1] = tempArray[i];
    	}
    	
    	array[index] = (Object) object;
    	size++;
    }
    
    public Object remove(int index) {
    	Object t = get(index);
    	
    	Object[] tempArray = Arrays.copyOf(array, array.length);
    	for (int i = index; i < size - 1; i++) {
    		array[i] = tempArray[i + 1];
    	}
    	
    	return t;
    }
    
    public Object get(int index) {
    	return array[index];
    }
    
    public int size() {
    	return array.length;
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
