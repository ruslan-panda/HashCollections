package collection;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.NoSuchElementException;

public abstract class AbstractHashTable<T> implements HashCollection<T> {
    protected static final int DEFAULT_CAPACITY = 16;
    protected static final double MAX_LOAD_FACTOR = 0.75;

    private ArrayList<Node<T>>[] buckets;
    private int uniqueSize;
    private int totalSize;

    protected AbstractHashTable() {
        this(DEFAULT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    protected AbstractHashTable(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Начальная ёмкость должна быть больше нуля");
        }

        buckets = (ArrayList<Node<T>>[]) new ArrayList[initialCapacity];
    }

    @Override
    public int size() {
        return totalSize;
    }

    @Override
    public boolean isEmpty() {
        return totalSize == 0;
    }

    @Override
    public boolean contains(Object item) {
        return findNode(item) != null;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }

        uniqueSize = 0;
        totalSize = 0;
    }

    protected Node<T> findNode(Object item) {
        int index = bucketIndex(item);
        ArrayList<Node<T>> bucket = buckets[index];

        if (bucket == null) {
            return null;
        }

        for (Node<T> node : bucket) {
            if (equalsObjects(item, node.getValue())) {
                return node;
            }
        }

        return null;
    }

    protected void insertNewNode(T item, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }

        if (Integer.MAX_VALUE - totalSize < count) {
            throw new IllegalStateException("Превышен максимально допустимый размер коллекции");
        }

        ensureCapacityForNewUniqueElement();

        int index = bucketIndex(item);

        if (buckets[index] == null) {
            buckets[index] = new ArrayList<>();
        }

        buckets[index].add(new Node<>(item, count));

        uniqueSize++;
        totalSize += count;
    }

    protected boolean removeNodeFully(Object item) {
        int index = bucketIndex(item);
        ArrayList<Node<T>> bucket = buckets[index];

        if (bucket == null) {
            return false;
        }

        Iterator<Node<T>> iterator = bucket.iterator();

        while (iterator.hasNext()) {
            Node<T> node = iterator.next();

            if (equalsObjects(item, node.getValue())) {
                iterator.remove();

                uniqueSize--;
                totalSize -= node.getCount();

                if (bucket.isEmpty()) {
                    buckets[index] = null;
                }

                return true;
            }
        }

        return false;
    }

    protected void increaseTotalSize(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Изменение размера должно быть больше нуля");
        }

        if (Integer.MAX_VALUE - totalSize < delta) {
            throw new IllegalStateException("Превышен максимально допустимый размер коллекции");
        }

        totalSize += delta;
    }

    protected void decreaseTotalSize(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Изменение размера должно быть больше нуля");
        }

        if (totalSize < delta) {
            throw new IllegalStateException("Размер коллекции не может стать отрицательным");
        }

        totalSize -= delta;
    }

    protected int getUniqueSize() {
        return uniqueSize;
    }

    protected Iterator<Node<T>> nodeIterator() {
        return new NodeIterator();
    }

    private void ensureCapacityForNewUniqueElement() {
        int threshold = (int) (buckets.length * MAX_LOAD_FACTOR);

        if (uniqueSize + 1 > threshold) {
            resize();
        }
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        ArrayList<Node<T>>[] oldBuckets = buckets;

        buckets = (ArrayList<Node<T>>[]) new ArrayList[oldBuckets.length * 2];
        uniqueSize = 0;
        totalSize = 0;

        for (ArrayList<Node<T>> bucket : oldBuckets) {
            if (bucket == null) {
                continue;
            }

            for (Node<T> node : bucket) {
                int index = bucketIndex(node.getValue());

                if (buckets[index] == null) {
                    buckets[index] = new ArrayList<>();
                }

                buckets[index].add(node);

                uniqueSize++;
                totalSize += node.getCount();
            }
        }
    }

    private int bucketIndex(Object item) {
        return Math.floorMod(hash(item), buckets.length);
    }

    private int hash(Object item) {
        if (item == null) {
            return 0;
        }

        int h = item.hashCode();
        return h ^ (h >>> 16);
    }

    protected boolean equalsObjects(Object left, Object right) {
        if (left == null) {
            return right == null;
        }

        return left.equals(right);
    }

    protected static final class Node<E> {
        private final E value;
        private int count;

        Node(E value, int count) {
            if (count <= 0) {
                throw new IllegalArgumentException("Количество должно быть больше нуля");
            }

            this.value = value;
            this.count = count;
        }

        public E getValue() {
            return value;
        }

        public int getCount() {
            return count;
        }

        public void addCount(int add) {
            if (add <= 0) {
                throw new IllegalArgumentException("Количество должно быть больше нуля");
            }

            count += add;
        }

        public void decreaseCount(int remove) {
            if (remove <= 0) {
                throw new IllegalArgumentException("Количество должно быть больше нуля");
            }

            if (remove > count) {
                throw new IllegalStateException("Нельзя удалить больше копий, чем существует");
            }

            count -= remove;
        }
    }

    private class NodeIterator implements Iterator<Node<T>> {
        private int bucketIndex = 0;
        private Iterator<Node<T>> currentBucketIterator = null;

        @Override
        public boolean hasNext() {
            while (currentBucketIterator == null || !currentBucketIterator.hasNext()) {
                if (bucketIndex >= buckets.length) {
                    return false;
                }

                ArrayList<Node<T>> bucket = buckets[bucketIndex++];

                if (bucket != null && !bucket.isEmpty()) {
                    currentBucketIterator = bucket.iterator();
                }
            }

            return currentBucketIterator != null && currentBucketIterator.hasNext();
        }

        @Override
        public Node<T> next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            return currentBucketIterator.next();
        }
    }
}