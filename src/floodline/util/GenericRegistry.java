package floodline.util;

public class GenericRegistry<T> {
    private Object[] data;
    private int count;

    public GenericRegistry(int initialCapacity) {
        this.data = new Object[Math.max(4, initialCapacity)];
        this.count = 0;
    }

    public void add(T item) {
        if (count == data.length) {
            Object[] bigger = new Object[data.length * 2];
            for (int i = 0; i < count; i++) bigger[i] = data[i];
            data = bigger;
        }
        data[count++] = item;
    }

    public void addRolling(T item, int maxKeep) {
        if (count < maxKeep) {
            add(item);
        } else {
            for (int i = 1; i < maxKeep; i++) data[i - 1] = data[i];
            data[maxKeep - 1] = item;
        }
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= count) throw new IndexOutOfBoundsException("Index: " + index);
        return (T) data[index];
    }

    public int size() { return count; }
}