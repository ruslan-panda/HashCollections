package collection;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class HashSet<T> extends AbstractHashTable<T> implements UniqueSet<T> {
    public HashSet() {
        super();
    }

    public HashSet(int initialCapacity) {
        super(initialCapacity);
    }

    @Override
    public boolean add(T item) {
        if (findNode(item) != null) {
            return false;
        }

        insertNewNode(item, 1);
        return true;
    }

    @Override
    public boolean remove(Object item) {
        return removeNodeFully(item);
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private final Iterator<AbstractHashTable.Node<T>> nodes = nodeIterator();

            @Override
            public boolean hasNext() {
                return nodes.hasNext();
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                return nodes.next().getValue();
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;

        for (T value : this) {
            if (!first) {
                sb.append(", ");
            }

            sb.append(value == null ? "null" : value);
            first = false;
        }

        return sb.append('}').toString();
    }
}