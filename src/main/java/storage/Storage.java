package storage;

public interface Storage<K, V> {

    void create();
    void save(K key, V data);
    V read(K key);
    void delete(K key);
    void shutdown();

}
