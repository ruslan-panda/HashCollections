package collection;

public interface HashCollection<T> extends Iterable<T> {
    int size();

    boolean isEmpty();

    void clear();

    boolean contains(Object item);
}