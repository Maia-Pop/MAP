package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

// synchronized to work with threads

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("key " + key + " is not in the dictionary");
        }
        return map.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("key " + key + " is not in the dictionary");
        }
        map.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("key " + key + " is not in the dictionary");
        }
        map.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(map);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> copy = new MyDictionary<>();
        copy.map.putAll(map);
        return copy;
    }

    // {a -> 2, b -> 3}
    @Override
    public synchronized String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<K, V> entry : map.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append(" -> ").append(entry.getValue());
            first = false;
        }
        return sb.append("}").toString();
    }
}
