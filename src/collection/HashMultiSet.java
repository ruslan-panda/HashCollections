package collection;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class HashMultiSet<T> extends AbstractHashTable<T> implements MultiSet<T> {
    public HashMultiSet() {
        super();
    }

    public HashMultiSet(int initialCapacity) {
        super(initialCapacity);
    }

    @Override
    public void add(T item) {
        add(item, 1);
    }

    @Override
    public void add(T item, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }

        AbstractHashTable.Node<T> node = findNode(item);

        if (node == null) {
            insertNewNode(item, count);
        } else {
			// Если размер превысит лимит, счётчик останется прежним.
			increaseTotalSize(count);
			node.addCount(count);
        }
    }

    @Override
    public boolean remove(T item) {
        AbstractHashTable.Node<T> node = findNode(item);

        if (node == null) {
            return false;
        }

        if (node.getCount() > 1) {
            node.decreaseCount(1);
            decreaseTotalSize(1);
            return true;
        }

        return removeNodeFully(item);
    }

    @Override
    public boolean removeAll(T item) {
        return removeNodeFully(item);
    }

    @Override
    public int countOf(T item) {
        AbstractHashTable.Node<T> node = findNode(item);
        return node == null ? 0 : node.getCount();
    }

    @Override
    public int uniqueSize() {
        return getUniqueSize();
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private final Iterator<AbstractHashTable.Node<T>> nodes = nodeIterator();
            private AbstractHashTable.Node<T> currentNode;
            private int remaining = 0;

            @Override
            public boolean hasNext() {
                while ((currentNode == null || remaining == 0) && nodes.hasNext()) {
                    currentNode = nodes.next();
                    remaining = currentNode.getCount();
                }

                return currentNode != null && remaining > 0;
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                remaining--;
                return currentNode.getValue();
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;

        Iterator<AbstractHashTable.Node<T>> nodes = nodeIterator();

        while (nodes.hasNext()) {
            AbstractHashTable.Node<T> node = nodes.next();

            if (!first) {
                sb.append(", ");
            }

            sb.append(node.getValue() == null ? "null" : node.getValue());
            sb.append('=');
            sb.append(node.getCount());

            first = false;
        }

        return sb.append('}').toString();
    }
}
