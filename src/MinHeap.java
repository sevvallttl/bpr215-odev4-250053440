import java.util.Arrays;
import java.util.NoSuchElementException;

@SuppressWarnings("unchecked")
public class MinHeap<T extends Comparable<T>> {
    private static final int INITIAL_CAPACITY = 4;

    private Object[] elements;
    private int size;

    public MinHeap() {
        this.elements = new Object[INITIAL_CAPACITY];
        this.size = 0;
    }

    public void insert(T item) {
        if (size == elements.length) {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
        elements[size] = item;
        siftUp(size);
        size++;
    }

    public T removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap boş, çıkarılacak eleman yok.");
        }
        T minimum = (T) elements[0];
        size--;
        elements[0] = elements[size];
        elements[size] = null;
        if (!isEmpty()) {
            siftDown(0);
        }
        return minimum;
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap boş.");
        }
        return (T) elements[0];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void siftUp(int currentIndex) {
        while (currentIndex > 0) {
            int parentIndex = (currentIndex - 1) / 2;
            T currentItem = (T) elements[currentIndex];
            T parentItem = (T) elements[parentIndex];
            if (currentItem.compareTo(parentItem) < 0) {
                swap(currentIndex, parentIndex);
                currentIndex = parentIndex;
            } else {
                break;
            }
        }
    }

    private void siftDown(int currentIndex) {
        while (true) {
            int leftChildIndex = 2 * currentIndex + 1;
            int rightChildIndex = 2 * currentIndex + 2;
            int smallestIndex = currentIndex;

            if (leftChildIndex < size) {
                T leftItem = (T) elements[leftChildIndex];
                T smallestItem = (T) elements[smallestIndex];
                if (leftItem.compareTo(smallestItem) < 0) {
                    smallestIndex = leftChildIndex;
                }
            }

            if (rightChildIndex < size) {
                T rightItem = (T) elements[rightChildIndex];
                T smallestItem = (T) elements[smallestIndex];
                if (rightItem.compareTo(smallestItem) < 0) {
                    smallestIndex = rightChildIndex;
                }
            }

            if (smallestIndex != currentIndex) {
                swap(currentIndex, smallestIndex);
                currentIndex = smallestIndex;
            } else {
                break;
            }
        }
    }

    private void swap(int firstIndex, int secondIndex) {
        Object temp = elements[firstIndex];
        elements[firstIndex] = elements[secondIndex];
        elements[secondIndex] = temp;
    }
}