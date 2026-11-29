import java.util.AbstractList;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayList<T> extends AbstractList<T> {
    private Object[] array;
    private int size = 0;

    public MyArrayList() {
        array = new Object[10];
    }

    @Override
    public boolean add(T object) {
        if (size == array.length) {
            grow();
        }

        array[size] = object;
        size++;
        modCount++;

        return true;
    }

    @Override
    public void add(int index, T object) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException(
                "Index: " + index + ", Size: " + size
            );
        }

        if (size == array.length) {
            grow();
        }

        System.arraycopy(array, index, array,
                         index + 1, size - index);

        array[index] = object;
        size++;
        modCount++;
    }

    @Override
    public T remove(int index) {
        T t = get(index);

        System.arraycopy(array, index + 1, array,
                         index, size - index - 1);

        size--;
        array[size] = null;
        modCount++;

        return t;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                "Index: " + index + ", Size: " + size
            );
        }

        return (T) array[index];
    }

    @Override
    public int size() {
        return size;
    }

    public void grow() {
        Object[] tempArray = array;
        array = new Object[(int) (array.length * 1.5)];

        for (int i = 0; i < size; i++) {
            array[i] = tempArray[i];
        }
    }

    @Override
    public String toString() {
        StringBuilder arrayString = new StringBuilder("[");

        for (int i = 0; i < size; i++) {
            if (i != 0) {
                arrayString.append(", ");
            }

            arrayString.append(array[i]);
        }

        return arrayString.append("]").toString();
    }

    // Iterator
    @Override
    public Iterator<T> iterator() {
        return new ArrayListIterator();
    }

    private class ArrayListIterator implements Iterator<T> {
        private int cur = 0;

        @Override
        public boolean hasNext() {
            return cur < size;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            T value = get(cur);
            cur++;

            return value;
        }
    }
}