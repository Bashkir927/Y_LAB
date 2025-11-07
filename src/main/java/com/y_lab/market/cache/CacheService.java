package com.y_lab.market.cache;

/**
 * Простой интерфейс кэша ключ-значение.
 */
public interface CacheService<K, V> {

    /**
     * Возвращает значение по ключу или null.
     */
    V get(K key);

    /**
     * Кладет значение в кэш.
     */
    void put(K key, V value);

    /**
     * Инвалидирует запись по ключу.
     */
    void invalidate(K key);

    /**
     * Очищает кэш.
     */
    void clear();
}


