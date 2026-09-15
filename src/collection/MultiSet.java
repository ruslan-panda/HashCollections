package collection;

public interface MultiSet<T> extends HashCollection<T> {
    void add(T item);

    void add(T item, int count);

    boolean remove(T item);

    boolean removeAll(T item);

    int countOf(T item);

    int uniqueSize();
}