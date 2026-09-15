package collection;

public interface UniqueSet<T> extends HashCollection<T> {
    boolean add(T item);

    boolean remove(Object item);
}