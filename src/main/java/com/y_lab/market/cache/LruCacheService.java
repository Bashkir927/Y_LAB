package com.y_lab.market.cache;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Реализация LRU-кэша на основе LinkedHashMap с accessOrder.
 */
public class LruCacheService<K, V> implements CacheService<K, V> {

    private final Map<K, V> storage;

    public LruCacheService(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        this.storage = new LinkedHashMap<>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }

    @Override
    public synchronized V get(K key) {
        return storage.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        storage.put(key, value);
    }

    @Override
    public synchronized void invalidate(K key) {
        storage.remove(key);
    }

    @Override
    public synchronized void clear() {
        storage.clear();
    }
}


